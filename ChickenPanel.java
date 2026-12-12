import java.awt.Color;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;

/** Bir tavuğun durumunu gösteren panel: durum etiketi + 3 ilerleme çubuğu. */
public class ChickenPanel extends JPanel {

    private final Chicken chicken;
    private final JLabel stateLabel = new JLabel("", SwingConstants.CENTER);
    private final JProgressBar eatBar = new JProgressBar(0, 100);
    private final JProgressBar satietyBar = new JProgressBar(0, 100);
    private final JProgressBar hungerBar = new JProgressBar(0, 100);

    public ChickenPanel(Chicken chicken) {
        this.chicken = chicken;
        setLayout(new GridLayout(4, 1, 3, 3));
        setBorder(BorderFactory.createTitledBorder(
                "Tavuk " + chicken.id + "  (C=" + chicken.c + " T=" + chicken.t + " S=" + chicken.s + ")"));

        stateLabel.setFont(stateLabel.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        for (JProgressBar bar : new JProgressBar[] {eatBar, satietyBar, hungerBar}) {
            bar.setStringPainted(true);
        }
        eatBar.setForeground(new Color(46, 160, 67));
        satietyBar.setForeground(new Color(30, 110, 200));
        hungerBar.setForeground(new Color(220, 60, 50));

        add(stateLabel);
        add(eatBar);
        add(satietyBar);
        add(hungerBar);
    }

    /** Arka plan rengi duruma göre belirlenir. */
    private static Color colorOf(Chicken.State st) {
        switch (st) {
            case EATING:   return new Color(170, 230, 170);
            case SATIATED: return new Color(170, 205, 245);
            case HUNGRY:   return new Color(255, 215, 150);
            default:       return new Color(190, 190, 190);
        }
    }

    /** Chicken nesnesinden güncel değerleri okuyup arayüzü yeniler (EDT üzerinde çağrılmalı). */
    public void refresh() {
        Chicken.State st = chicken.state;
        double eaten = chicken.eaten;
        double satLeft = chicken.satietyLeft;
        double satTotal = chicken.satietyTotal;
        int hungerLeft = chicken.hungerLeft;

        setBackground(colorOf(st));
        stateLabel.setText(st.getLabel());

        boolean eating = st == Chicken.State.EATING;
        boolean sated = st == Chicken.State.SATIATED;
        boolean hungry = st == Chicken.State.HUNGRY || eating;

        eatBar.setValue((eating || sated) ? (int) Math.round(eaten * 100 / chicken.c) : 0);
        eatBar.setString(String.format("Yeme: %.2f/%d sn", (eating || sated) ? eaten : 0, chicken.c));

        satietyBar.setValue(sated ? (int) Math.round(100 * satLeft / chicken.t) : eating ? (int) Math.round(eaten * 100 / chicken.c) : 0);
        satietyBar.setString(String.format("Tokluk: %.1f sn (%%%d)", sated ? satLeft : eating ? (double) chicken.t * eaten / chicken.c : 0.0, satietyBar.getValue()));

        hungerBar.setValue(st != Chicken.State.DEAD ? hungerLeft * 100 / chicken.s : 0);
        hungerBar.setString("Ölüme kalan: " + (st != Chicken.State.DEAD ? hungerLeft : 0) + " sn");
    }
}
