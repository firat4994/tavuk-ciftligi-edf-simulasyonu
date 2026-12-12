import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JPanel;

/** 90 saniyelik zaman/doygunluk çizgi grafiği (harici kütüphane kullanılmaz). */
public class ChartPanel extends JPanel {

    private static final Color[] COLORS = {
        new Color(230, 25, 75), new Color(60, 180, 75), new Color(0, 130, 200),
        new Color(245, 130, 48), new Color(145, 30, 180), new Color(70, 190, 190),
        new Color(170, 110, 40), new Color(128, 128, 0), new Color(0, 0, 128),
        new Color(240, 50, 230)
    };

    private final double[][] data; // [tavuk][saniye]
    private final int duration;

    public ChartPanel(double[][] data, int duration) {
        this.data = data;
        this.duration = duration;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int left = 70, right = 130, top = 40, bottom = 50;
        int w = getWidth() - left - right;
        int h = getHeight() - top - bottom;

        g2.setFont(new Font("SansSerif", Font.BOLD, 15));
        g2.setColor(Color.BLACK);
        g2.drawString("Tavukların Zamana Göre Doygunluk Durumu", left, 25);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));

        // Yatay çizgiler (doygunluk)
        for (int v = -100; v <= 100; v += 25) {
            int y = yOf(v, top, h);
            g2.setColor(v == 0 ? Color.DARK_GRAY : new Color(225, 225, 225));
            g2.drawLine(left, y, left + w, y);
            g2.setColor(Color.BLACK);
            g2.drawString((v > 0 ? "+" : "") + v + "%", 22, y + 4);
        }
        // Dikey çizgiler (zaman)
        for (int t = 0; t <= duration; t += 10) {
            int x = xOf(t, left, w);
            g2.setColor(new Color(225, 225, 225));
            g2.drawLine(x, top, x, top + h);
            g2.setColor(Color.BLACK);
            g2.drawString(String.valueOf(t), x - 6, top + h + 16);
        }
        g2.setColor(Color.BLACK);
        g2.drawRect(left, top, w, h);
        g2.drawString("Zaman (sn)", left + w / 2 - 25, top + h + 36);

        // Tavuk çizgileri
        g2.setStroke(new BasicStroke(1.8f));
        for (int i = 0; i < data.length; i++) {
            g2.setColor(COLORS[i % COLORS.length]);
            for (int t = 1; t < data[i].length; t++) {
                g2.drawLine(xOf(t - 1, left, w), yOf(data[i][t - 1], top, h),
                            xOf(t, left, w), yOf(data[i][t], top, h));
            }
            // Açıklama (legend)
            int ly = top + 15 + i * 20;
            g2.fillRect(left + w + 15, ly - 9, 14, 8);
            g2.setColor(Color.BLACK);
            g2.drawString("Tavuk " + i, left + w + 35, ly);
        }
    }

    private int xOf(double t, int left, int w) {
        return left + (int) Math.round(t * w / duration);
    }

    private int yOf(double v, int top, int h) {
        return top + (int) Math.round((100 - v) * h / 200.0);
    }

    /** Grafiği PNG olarak kaydeder (rapor için ekran görüntüsü). */
    public void saveAsPng(String path) {
        BufferedImage img = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        paint(g);
        g.dispose();
        try {
            ImageIO.write(img, "png", new File(path));
            System.out.println("Grafik kaydedildi: " + path);
        } catch (IOException e) {
            System.out.println("Grafik kaydedilemedi: " + e.getMessage());
        }
    }
}
