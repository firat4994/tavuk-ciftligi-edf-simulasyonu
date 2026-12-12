import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

/** Ana pencere: 10 tavuk paneli. Simülasyon bitince grafiği gösterir. */
public class MainFrame extends JFrame {

    private final FeederMonitor monitor;
    private final int duration;
    private final List<ChickenPanel> panels = new ArrayList<>();
    private final JLabel timeLabel = new JLabel("", SwingConstants.CENTER);
    private final Timer uiTimer;

    public MainFrame(List<Chicken> chickens, FeederMonitor monitor, int duration) {
        super("Kesintili (Preemptive) EDF Tavuk Çiftliği");
        this.monitor = monitor;
        this.duration = duration;

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        timeLabel.setFont(timeLabel.getFont().deriveFont(java.awt.Font.BOLD, 18f));
        add(timeLabel, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 5, 6, 6));
        for (Chicken ch : chickens) {
            ChickenPanel p = new ChickenPanel(ch);
            panels.add(p);
            grid.add(p);
        }
        add(grid, BorderLayout.CENTER);

        setSize(1450, 650);
        setLocationRelativeTo(null);

        // Arayüzü 100 ms'de bir yenile
        uiTimer = new Timer(100, e -> refreshAll());
        uiTimer.start();
    }

    private void refreshAll() {
        for (ChickenPanel p : panels) {
            p.refresh();
        }
        timeLabel.setText("Süre: " + monitor.getNow() + " / " + duration + " sn");
        if (monitor.isFinished()) {
            uiTimer.stop();
            showChart();
        }
    }

    private void showChart() {
        ChartPanel chart = new ChartPanel(monitor.getHistory(), duration);
        JFrame f = new JFrame("Zaman / Doygunluk Grafiği");
        f.add(chart);
        f.setSize(1100, 650);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
        // Pencere çizildikten sonra rapor için PNG olarak kaydet
        javax.swing.SwingUtilities.invokeLater(() -> chart.saveAsPng("grafik.png"));
    }
}
