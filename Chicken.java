import java.util.concurrent.locks.Condition;

/**
 * Bir tavuğu temsil eder. Her tavuk kendi thread'i olarak çalışır.
 * Durum değişiklikleri FeederMonitor tarafından (kilit altında) yapılır,
 * tavuk thread'i ise monitörün Condition'larında bekleyerek ilerler.
 */
public class Chicken implements Runnable {

    /** Tavuğun olası durumları (arayüzde gösterilen metinle birlikte). */
    public enum State {
        EATING("YİYOR"), SATIATED("TOK"), HUNGRY("ACIKTI"), DEAD("ÖLÜ");

        private final String label;
        State(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    // Sabit zaman parametreleri (saniye)
    public final int id;
    public final int c; // Ci: tam doyma süresi
    public final int t; // Ti: tam tok kalma süresi
    public final int s; // Si: açlığa dayanma süresi

    // Değişken durum alanları (GUI okuduğu için volatile)
    public volatile State state = State.SATIATED;
    public volatile double eaten;            // bu öğünde yemlikte geçen süre
    public volatile double satietyLeft;      // kalan tokluk süresi
    public volatile double satietyTotal = 1; // geçerli tokluk evresinin toplam uzunluğu
    public volatile int hungerLeft;       // ölüme kalan süre
    public volatile double absoluteDeadline; // mutlak deadline (simülasyon saniyesi)

    /** Tavuğun yemlik kuyruğunda beklerken kullandığı Condition (monitör atar). */
    public Condition wake;

    /** Monitör, tavukları kendi kurucusunda kendine bağlar. */
    FeederMonitor monitor;

    public Chicken(int id, int c, int t, int s) {
        this.id = id;
        this.c = c;
        this.t = t;
        this.s = s;
    }

    /** Tavuğu aç duruma geçirir ve deadline'ını hesaplar. */
    void becomeHungry(int now) {
        state = State.HUNGRY;
        eaten = 0;
        hungerLeft = s;
        absoluteDeadline = now + s;
    }

    /** Tavuğu tam tok duruma geçirir. */
    void becomeSatiated(double duration) {
        state = State.SATIATED;
        hungerLeft = s;
        satietyTotal = duration;
        satietyLeft = satietyTotal;
        eaten = c * satietyLeft / t;
    }

    /**
     * Grafik için -100 ile +100 arası doygunluk yüzdesi.
     * Tok: +100'den 0'a iner. Aç: 0'dan -100'e iner. Yiyen: açlık + yeme ilerlemesi.
     */
    double percent() {
        switch (state) {
            case SATIATED:
                return 100.0 * satietyLeft / t;
            case HUNGRY:
                return -100.0 * (s - hungerLeft) / s;
            case EATING:
                double v = 100.0 * eaten / c;
                return Math.max(-100, Math.min(100, v));
            default:
                return -100.0;
        }
    }

    @Override
    public void run() {
        // Tok ise acıkana kadar bekle; acıkınca yemlik talep et ve öğün bitene kadar bekle
        while (monitor.awaitHunger(this)) {
            monitor.awaitMeal(this);
        }
    }
}
