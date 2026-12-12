import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Yemlik (paylaşılan kaynak). Hem monitör hem de EDF zamanlayıcı görevi görür.
 * Kapasite 3'tür. Her saniye tick() çağrılır; zaman ilerler, durumlar güncellenir
 * ve schedule() ile EDF + preemption kararı verilir.
 */
public class FeederMonitor {

    public static final int CAPACITY = 3;

    private final ReentrantLock lock = new ReentrantLock();
    private final List<Chicken> chickens;
    private final int duration;
    private final double[][] history; // [tavuk][saniye] doygunluk yüzdesi
    private int now = 0;
    private volatile boolean finished = false;

    public FeederMonitor(List<Chicken> chickens, int duration, boolean startHungry) {
        this.chickens = chickens;
        this.duration = duration;
        this.history = new double[chickens.size()][duration + 1];

        lock.lock();
        try {
            for (Chicken ch : chickens) {
                ch.monitor = this;
                ch.wake = lock.newCondition(); // her tavuğun kendi Condition'ı
                if (startHungry) {
                    ch.becomeHungry(0);
                } else {
                    ch.becomeSatiated(ch.t);
                }
            }
            schedule();
            record(0);
        } finally {
            lock.unlock();
        }
    }

    // ---------------- Tavuk thread'lerinin çağırdığı metotlar ----------------

    /** Tavuk tok olduğu sürece bekler. Hâlâ yaşıyorsa ve simülasyon sürüyorsa true döner. */
    public boolean awaitHunger(Chicken ch) {
        lock.lock();
        try {
            while (!finished && ch.state == Chicken.State.SATIATED) {
                ch.wake.await();
            }
            return !finished && ch.state != Chicken.State.DEAD;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Tavuk aç/yemlikte olduğu sürece bekler. Öğün bitince (tam tok), kovulunca
     * (kısmi tok) ya da ölünce döner.
     */
    public void awaitMeal(Chicken ch) {
        lock.lock();
        try {
            while (!finished && (ch.state == Chicken.State.HUNGRY || ch.state == Chicken.State.EATING)) {
                ch.wake.await();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            lock.unlock();
        }
    }

    // ---------------- Saat thread'inin çağırdığı metot ----------------

    /** Simülasyonu 1 saniye ilerletir. */
    public void tick() {
        lock.lock();
        try {
            now++;
            for (Chicken ch : chickens) {
                advance(ch);
            }
            schedule();
            record(now);
            if (now >= duration) {
                finished = true;
                for (Chicken ch : chickens) {
                    ch.wake.signalAll();
                }
            }
        } finally {
            lock.unlock();
        }
    }

    /** Tek bir tavuğun durumunu 1 saniye ilerletir. */
    private void advance(Chicken ch) {
        switch (ch.state) {
            case SATIATED:
                ch.satietyLeft = Math.max(0, ch.satietyLeft - 1);
                ch.eaten = ch.c * ch.satietyLeft / ch.t;
                if (ch.satietyLeft <= 0) {
                    ch.becomeHungry(now);
                    log("Tavuk " + ch.id + " acıktı (deadline=" + ch.absoluteDeadline + ")");
                    ch.wake.signalAll();
                }
                break;
            case HUNGRY:
                ch.hungerLeft--;
                if (ch.hungerLeft <= 0) {
                    die(ch);
                }
                break;
            case EATING:
                ch.eaten = Math.min(ch.c, ch.eaten + 1);
                ch.satietyLeft = ch.t * ch.eaten / ch.c;
                // Yem yerken açlık sayacı durur.
                ch.hungerLeft = ch.s;
                // Açlık başlangıcındaki mutlak deadline sabit kalır.
                if (ch.eaten >= ch.c) {
                    // Tam doydu (aynı saniyede deadline dolsa bile yaşar)
                    ch.becomeSatiated(ch.t);
                    log("Tavuk " + ch.id + " tam doydu");
                    ch.wake.signalAll();

                }
                break;
            default:
                break;
        }
    }

    private void die(Chicken ch) {
        ch.state = Chicken.State.DEAD;
        log("Tavuk " + ch.id + " ÖLDÜ");
        ch.wake.signalAll();
    }

    /** EDF kuyruğu + güvenli bekleme (laxity) kontrolü.
     * Bir saniye yem almak açlık sayacını yeniler; tam öğün zorunlu değildir.
     * Bu nedenle kurtarma laxity = deadline - now - 1 kullanılır.
     */
    private void schedule() {
        List<Chicken> waiting = new ArrayList<>();
        List<Chicken> eating = new ArrayList<>();
        for (Chicken ch : chickens) {
            if (ch.state == Chicken.State.HUNGRY) waiting.add(ch);
            if (ch.state == Chicken.State.EATING) eating.add(ch);
        }
        waiting.sort(Comparator.comparingDouble((Chicken ch) -> ch.absoluteDeadline)
                .thenComparingInt(ch -> ch.id));
        while (!waiting.isEmpty() && eating.size() < CAPACITY) {
            Chicken ch = waiting.remove(0);
            admit(ch); eating.add(ch);
        }
        while (!waiting.isEmpty() && !eating.isEmpty()) {
            Chicken urgent = waiting.get(0);
            double rescueLaxity = urgent.absoluteDeadline - now - 1;
            // Son güvenli giriş anına kadar mevcut öğünleri kesme.
            if (rescueLaxity > 0) break;
            Chicken victim = eating.stream().filter(ch -> ch.eaten > 0)
                .max(Comparator.comparingDouble((Chicken ch) -> now + ch.s + ch.satietyLeft)
                    .thenComparingDouble(ch -> ch.c - ch.eaten)).orElse(null);
            if (victim == null) break;
            log("Kritik laxity=" + rescueLaxity + "; Tavuk " + urgent.id + " öncelikli");
            preempt(victim); eating.remove(victim);
            waiting.remove(0); admit(urgent); eating.add(urgent);
        }
    }

    private void admit(Chicken ch) {
        ch.state = Chicken.State.EATING;
        log("Tavuk " + ch.id + " yemliğe girdi");
        ch.wake.signalAll();
    }

    /**
     * Kovulma: yediği süre orantılı tokluğa çevrilir (Tyeni = T * yenen / C).
     * Hiç yememişse (aynı saniyede girip çıkmışsa) tekrar aç kuyruğuna döner.
     */
    private void preempt(Chicken ch) {
        if (ch.eaten == 0) {
            ch.state = Chicken.State.HUNGRY;
            return;
        }
        double newSatiety = (double) ch.t * ch.eaten / ch.c;
        log("Tavuk " + ch.id + " KOVULDU (yediği=" + ch.eaten + "/" + ch.c + ", yeni tokluk=" + newSatiety + ")");
        ch.becomeSatiated(newSatiety);
        ch.wake.signalAll();
    }

    private void record(int second) {
        for (int i = 0; i < chickens.size(); i++) {
            history[i][second] = chickens.get(i).percent();
        }
    }

    private void log(String msg) {
        System.out.printf("[t=%2d] %s%n", now, msg);
    }

    // ---------------- Okuma metotları ----------------

    public boolean isFinished() { return finished; }

    public int getNow() {
        lock.lock();
        try { return now; } finally { lock.unlock(); }
    }

    public double[][] getHistory() {
        lock.lock();
        try {
            double[][] copy = new double[history.length][];
            for (int i = 0; i < history.length; i++) {
                copy[i] = history[i].clone();
            }
            return copy;
        } finally {
            lock.unlock();
        }
    }
}
