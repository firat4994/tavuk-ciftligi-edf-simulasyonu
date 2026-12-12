import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {

    static final int DURATION = 90;
    static final long MS_PER_SECOND = 1000;
    static final boolean START_HUNGRY = true;

    public static void main(String[] args) {

        boolean testMode =
            java.util.Arrays.asList(args).contains("test");

        // 1. Normal veri seti
        int[][] normal = {
            {15, 20, 25},
            {4, 15, 6},
            {12, 25, 22},
            {5, 12, 7},
            {15, 30, 28},
            {6, 18, 8},
            {10, 22, 15},
            {3, 10, 4},
            {14, 28, 24},
            {7, 19, 10}
        };

        // 2. Zor veri seti
        int[][] zor = {
            {15, 20, 10},
            {4, 15, 6},
            {12, 25, 11},
            {5, 12, 7},
            {15, 30, 28},
            {6, 18, 8},
            {10, 22, 15},  
            {3, 10, 4},
            {14, 28, 12},
            {7, 19, 10}
        };

        // 3. Çok zor veri seti
        int[][] cokZor = {
            {14, 5, 6},
            {6, 5, 4},
            {12, 6, 7},
            {5, 5, 3},
            {15, 4, 6},
            {7, 6, 4},
            {10, 4, 3},
            {4, 4, 3},
            {12, 5, 5},
            {7, 5, 4}
        };

        Scanner scanner = new Scanner(System.in);
        int secim = 0;

        System.out.println("==============================");
        System.out.println(" TAVUK CIFTLIGI SIMULASYONU");
        System.out.println("       EDF + LAXITY");
        System.out.println("==============================");
        System.out.println("1 - Normal veri seti");
        System.out.println("2 - Zor veri seti");
        System.out.println("3 - Cok zor veri seti");
        System.out.println("==============================");

        while (secim < 1 || secim > 3) {
            System.out.print("Deney seciniz (1-3): ");

            if (scanner.hasNextInt()) {
                secim = scanner.nextInt();
            } else if (scanner.hasNext()) {
                scanner.next();
            } else {
                return;
            }

            if (secim < 1 || secim > 3) {
                System.out.println("Gecersiz secim!");
            }
        }

        int[][] data;
        String deneyAdi;

        switch (secim) {
            case 1:
                data = normal;
                deneyAdi = "Normal";
                break;

            case 2:
                data = zor;
                deneyAdi = "Zor";
                break;

            default:
                data = cokZor;
                deneyAdi = "Cok zor";
                break;
        }

        System.out.println("Secilen deney: " + deneyAdi);
        System.out.println("Simulasyon baslatiliyor...");

        List<Chicken> chickens = new ArrayList<>();

        for (int i = 0; i < data.length; i++) {
            chickens.add(new Chicken(
                i,
                data[i][0],
                data[i][1],
                data[i][2]
            ));
        }

        FeederMonitor monitor =
            new FeederMonitor(
                chickens, DURATION, START_HUNGRY
            );

        // Hızlı test modu
        if (testMode) {

            for (int i = 0; i < DURATION; i++) {

                monitor.tick();

                long eating = chickens.stream()
                    .filter(ch ->
                        ch.state == Chicken.State.EATING)
                    .count();

                if (eating > FeederMonitor.CAPACITY) {
                    throw new AssertionError("Capacity");
                }
            }

            long dead = chickens.stream()
                .filter(ch ->
                    ch.state == Chicken.State.DEAD)
                .count();

            System.out.println("Deney: " + deneyAdi);

            System.out.println(
                "Hayatta: " + (chickens.size() - dead)
                + " / " + chickens.size()
                + "; Olu: " + dead
            );

            return;
        }

        // Tavuk thread'lerini başlat
        for (Chicken ch : chickens) {
            new Thread(ch, "Tavuk-" + ch.id).start();
        }

        // Simülasyon saatini başlat
        new Thread(
            new SimulationClock(
                monitor, DURATION, MS_PER_SECOND
            ),
            "Saat"
        ).start();

        // Grafik arayüzünü başlat
        SwingUtilities.invokeLater(() ->
            new MainFrame(
                chickens, monitor, DURATION
            ).setVisible(true)
        );
    }
}
