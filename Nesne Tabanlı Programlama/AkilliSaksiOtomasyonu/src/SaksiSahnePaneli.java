import javax.swing.*;
import java.awt.*;
import java.util.Random;

public class SaksiSahnePaneli extends JPanel {
    private Bitki aktifBitki;
    private int animasyonAdimi = 0;
    private final Random random = new Random();

    public SaksiSahnePaneli() {
        setPreferredSize(new Dimension(380, 340));
        Timer timer = new Timer(120, e -> {
            animasyonAdimi = (animasyonAdimi + 1) % 100;
            repaint();
        });
        timer.start();
    }

    public void setAktifBitki(Bitki bitki) {
        this.aktifBitki = bitki;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (aktifBitki == null) return;

        String durum = aktifBitki.animasyonDurumuGetir();

        // Arka plan gökyüzü rengi
        switch (durum) {
            case "KAR":
                g2.setColor(new Color(215, 232, 245));
                break;
            case "KURAKLIK":
                g2.setColor(new Color(255, 238, 200));
                break;
            case "YAGMUR":
                g2.setColor(new Color(185, 200, 215));
                break;
            default:
                g2.setColor(new Color(225, 248, 225));
                break;
        }
        g2.fillRect(0, 0, getWidth(), getHeight());

        // Zemin
        g2.setColor(new Color(160, 190, 140));
        g2.fillRect(0, 270, getWidth(), 70);

        // Saksı Çizimi
        g2.setColor(new Color(195, 95, 50));
        int[] xPoints = {135, 245, 230, 150};
        int[] yPoints = {200, 200, 280, 280};
        g2.fillPolygon(xPoints, yPoints, 4);
        g2.setColor(new Color(165, 75, 35));
        g2.fillRoundRect(130, 190, 120, 16, 8, 8);

        // Bitki Gövde ve Yapraklar (Duruma göre renk değiştirir)
        int sallanma = (int) (Math.sin(animasyonAdimi * 0.2) * 4);
        Color yaprakRengi = durum.equals("KURAKLIK") ? new Color(180, 150, 50) : new Color(46, 160, 67);

        g2.setColor(yaprakRengi);
        g2.setStroke(new BasicStroke(6));
        g2.drawLine(190, 190, 190 + sallanma, 130);

        g2.fillOval(150 + sallanma, 125, 42, 26);
        g2.fillOval(188 + sallanma, 125, 42, 26);
        g2.fillOval(172 + sallanma, 100, 36, 36);

        // Hava Durumu Efektleri
        if (durum.equals("YAGMUR")) {
            g2.setColor(new Color(30, 120, 230));
            for (int i = 0; i < 18; i++) {
                int x = 80 + (i * 13);
                int y = (animasyonAdimi * 12 + i * 25) % 260;
                g2.drawLine(x, y, x - 3, y + 10);
            }
        } else if (durum.equals("KAR")) {
            g2.setColor(Color.WHITE);
            for (int i = 0; i < 22; i++) {
                int x = 60 + (i * 12) + (int) (Math.sin(animasyonAdimi + i) * 5);
                int y = (animasyonAdimi * 6 + i * 19) % 270;
                g2.fillOval(x, y, 7, 7);
            }
        } else if (durum.equals("KURAKLIK")) {
            g2.setColor(new Color(255, 165, 0));
            int gunesBoyut = 50 + (animasyonAdimi % 6);
            g2.fillOval(290, 20, gunesBoyut, gunesBoyut);
        } else {
            g2.setColor(new Color(255, 210, 0));
            g2.fillOval(295, 25, 45, 45);
        }

        // Alt Bilgi Yazısı
        g2.setColor(Color.DARK_GRAY);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Mod: " + durum, 20, 30);
    }
}