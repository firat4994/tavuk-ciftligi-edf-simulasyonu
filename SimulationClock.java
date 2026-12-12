/**
 * Simülasyon saati: belirli aralıklarla monitörün tick() metodunu çağırır.
 * Başlangıç zamanına göre hizalandığı için gecikmeler birikmez.
 */
public class SimulationClock implements Runnable {

    private final FeederMonitor monitor;
    private final int duration;
    private final long msPerSecond;

    public SimulationClock(FeederMonitor monitor, int duration, long msPerSecond) {
        this.monitor = monitor;
        this.duration = duration;
        this.msPerSecond = msPerSecond;
    }

    @Override
    public void run() {
        long start = System.currentTimeMillis();
        for (int i = 1; i <= duration; i++) {
            long wait = start + i * msPerSecond - System.currentTimeMillis();
            try {
                if (wait > 0) Thread.sleep(wait);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            monitor.tick();
        }
    }
}
