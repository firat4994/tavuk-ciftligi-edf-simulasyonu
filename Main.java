import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Programın giriş noktası.
 * Normal veri seti için:      java Main
 * Güncellenmiş veri seti kullanılır.
 */
public class Main {

    static final int DURATION = 90;           // simülasyon süresi (sn)
    static final long MS_PER_SECOND = 1000;   // 1 simülasyon saniyesi kaç ms
    static final boolean START_HUNGRY = true; // true: hepsi t=0'da aç başlar

    public static void main(String[] args) {
        // Her satır: {C, T, S}
        int[][] data = {
            {14, 5, 6}, {6, 5, 4}, {12, 6, 7}, {5, 5, 3}, {15, 4, 6},
            {7, 6, 4}, {10, 4, 3}, {4, 4, 3}, {12, 5, 5}, {7, 5, 4}
        };
        List<Chicken> chickens = new ArrayList<>();
        for (int i = 0; i < data.length; i++) {
            chickens.add(new Chicken(i, data[i][0], data[i][1], data[i][2]));
        }
        FeederMonitor monitor = new FeederMonitor(chickens, DURATION, START_HUNGRY);

        if (java.util.Arrays.asList(args).contains("test")) {
            for (int i = 0; i < DURATION; i++) {
                monitor.tick();
                long eating = chickens.stream().filter(ch -> ch.state == Chicken.State.EATING).count();
                if (eating > FeederMonitor.CAPACITY) throw new AssertionError("Capacity");
            }
            long dead = chickens.stream().filter(ch -> ch.state == Chicken.State.DEAD).count();
            System.out.println("Hayatta: " + (chickens.size()-dead) + " / " + chickens.size() + "; Olu: " + dead);
            return;
        }
        for (Chicken ch : chickens) {
            new Thread(ch, "Tavuk-" + ch.id).start();
        }
        new Thread(new SimulationClock(monitor, DURATION, MS_PER_SECOND), "Saat").start();

        SwingUtilities.invokeLater(() -> new MainFrame(chickens, monitor, DURATION).setVisible(true));
    }
}
