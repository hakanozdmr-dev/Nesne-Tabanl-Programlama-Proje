import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.RoundRectangle2D;

public class SaksiKarti extends JPanel {
    private final Bitki bitki;
    private int animasyonAdimi = 0;
    private boolean uzerindeMi = false;
    private final AkilliSaksiUygulamasi anaPencere;
    private final Timer animasyonTimer;

    public SaksiKarti(AkilliSaksiUygulamasi anaPencere, Bitki bitki) {
        this.anaPencere = anaPencere;
        this.bitki = bitki;

        setPreferredSize(new Dimension(285, 275));
        setOpaque(false);
        setLayout(null);
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                uzerindeMi = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                uzerindeMi = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (anaPencere != null) {
                    new BitkiDetayPenceresi(anaPencere, bitki).setVisible(true);
                }
            }
        });

        // Sula butonu
        JButton btnHizliSula = new JButton("Sula") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(22, 98, 96) : new Color(33, 131, 128));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));

                g2.setColor(new Color(180, 240, 250));
                g2.fillOval(12, 9, 6, 7);
                int[] dx = {12, 18, 15};
                int[] dy = {12, 12, 5};
                g2.fillPolygon(dx, dy, 3);

                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                g2.drawString(getText(), 24, 17);
                g2.dispose();
            }
        };
        btnHizliSula.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnHizliSula.setContentAreaFilled(false);
        btnHizliSula.setBorderPainted(false);
        btnHizliSula.setFocusPainted(false);
        btnHizliSula.addActionListener(e -> {
            bitki.sula();
            repaint();
            if (anaPencere != null) {
                anaPencere.logEkle(bitki.getAd() + " sulandı (+" + bitki.onerilenSuMiktariMl() + "ml). Nem: %" + bitki.getNemOrani());
                anaPencere.kullaniciEtiketiGuncelle();
            }
        });

        // Sıcaklık düşür butonu
        JButton btnIsiDusur = miniIsiButonu("-2°", new Color(58, 124, 165), new Color(40, 95, 130));
        btnIsiDusur.setToolTipText("Ortam sıcaklığını 2°C düşür (Soğutucu)");
        btnIsiDusur.addActionListener(e -> {
            if (bitki.getSicaklik() - 2 >= -20) {
                bitki.setSicaklik(bitki.getSicaklik() - 2);
                repaint();
                if (anaPencere != null) {
                    anaPencere.logEkle(bitki.getAd() + " sıcaklığı düşürüldü (-2°C). Yeni sıcaklık: " + bitki.getSicaklik() + "°C");
                    anaPencere.kullaniciEtiketiGuncelle();
                }
            }
        });

        // Sıcaklık artır butonu
        JButton btnIsiArtir = miniIsiButonu("+2°", new Color(217, 93, 57), new Color(185, 72, 40));
        btnIsiArtir.setToolTipText("Ortam sıcaklığını 2°C artır (Isıtıcı)");
        btnIsiArtir.addActionListener(e -> {
            if (bitki.getSicaklik() + 2 <= 60) {
                bitki.setSicaklik(bitki.getSicaklik() + 2);
                repaint();
                if (anaPencere != null) {
                    anaPencere.logEkle(bitki.getAd() + " sıcaklığı artırıldı (+2°C). Yeni sıcaklık: " + bitki.getSicaklik() + "°C");
                    anaPencere.kullaniciEtiketiGuncelle();
                }
            }
        });

        add(btnHizliSula);
        add(btnIsiDusur);
        add(btnIsiArtir);

        // Kart boyutu değiştikçe butonları alt satırlara tam hizala
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = getWidth();
                btnHizliSula.setBounds(w - 86, 178, 68, 24);
                btnIsiDusur.setBounds(w - 86, 212, 32, 24);
                btnIsiArtir.setBounds(w - 50, 212, 32, 24);
            }
        });

        animasyonTimer = new Timer(110, e -> {
            animasyonAdimi = (animasyonAdimi + 1) % 120;
            repaint();
        });
        animasyonTimer.start();
    }

    public void animasyonuDurdur() {
        animasyonTimer.stop();
    }

    private JButton miniIsiButonu(String metin, Color normal, Color hover) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hover : normal);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 10));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        String durum = bitki.animasyonDurumuGetir();

        Color vurguRengi;
        if (durum.equals("KAR")) {
            vurguRengi = new Color(58, 124, 165);
        } else if (durum.equals("KURAKLIK")) {
            vurguRengi = new Color(217, 93, 57);
        } else if (durum.equals("YAGMUR")) {
            vurguRengi = new Color(33, 131, 128);
        } else {
            vurguRengi = new Color(45, 106, 79);
        }

        // Kart Gövdesi
        g2.setColor(new Color(243, 248, 245));
        g2.fillRoundRect(2, 2, w - 6, h - 6, 24, 24);
        g2.setColor(uzerindeMi ? new Color(116, 198, 157) : vurguRengi);
        g2.setStroke(new BasicStroke(uzerindeMi ? 2.6f : 1.8f));
        g2.drawRoundRect(2, 2, w - 6, h - 6, 24, 24);

        // İç Sahne
        int kutuX = 16;
        int kutuY = 14;
        int kutuW = w - 38;
        int kutuH = 128;

        GradientPaint gokyuzu;
        if (durum.equals("KAR")) {
            gokyuzu = new GradientPaint(0, kutuY, new Color(189, 218, 238), 0, kutuY + kutuH, new Color(228, 240, 248));
        } else if (durum.equals("KURAKLIK")) {
            gokyuzu = new GradientPaint(0, kutuY, new Color(252, 213, 165), 0, kutuY + kutuH, new Color(255, 239, 214));
        } else if (durum.equals("YAGMUR")) {
            gokyuzu = new GradientPaint(0, kutuY, new Color(165, 190, 208), 0, kutuY + kutuH, new Color(208, 222, 232));
        } else {
            gokyuzu = new GradientPaint(0, kutuY, new Color(202, 238, 216), 0, kutuY + kutuH, new Color(234, 248, 239));
        }
        g2.setPaint(gokyuzu);
        g2.fillRoundRect(kutuX, kutuY, kutuW, kutuH, 16, 16);

        // Zemin Toprağı
        g2.setColor(durum.equals("KURAKLIK") ? new Color(196, 164, 104) : new Color(116, 198, 157));
        g2.fillRoundRect(kutuX, kutuY + kutuH - 20, kutuW, 20, 12, 12);

        int merkezX = kutuX + kutuW / 2;
        int saksiUstY = kutuY + 80;
        int sallanma = (int) (Math.sin(animasyonAdimi * 0.18) * 2);

        detayliBitkiCiz(g2, merkezX, saksiUstY, sallanma, durum);

        // Seramik Saksı
        g2.setColor(new Color(188, 98, 62));
        int[] sx = {merkezX - 24, merkezX + 24, merkezX + 18, merkezX - 18};
        int[] sy = {saksiUstY + 6, saksiUstY + 6, kutuY + 116, kutuY + 116};
        g2.fillPolygon(sx, sy, 4);
        g2.setColor(new Color(158, 76, 44));
        g2.fillRoundRect(merkezX - 27, saksiUstY, 54, 8, 6, 6);

        // Saksı LED Göstergesi
        g2.setColor(vurguRengi);
        g2.fillOval(merkezX - 4, saksiUstY + 16, 8, 8);

        // Hava Durumu Efektleri
        if (durum.equals("YAGMUR")) {
            g2.setColor(new Color(33, 131, 222));
            g2.setStroke(new BasicStroke(1.8f));
            for (int i = 0; i < 12; i++) {
                int x = kutuX + 20 + (i * 16);
                int y = kutuY + 14 + ((animasyonAdimi * 7 + i * 17) % (kutuH - 32));
                g2.drawLine(x, y, x - 2, y + 7);
            }
        } else if (durum.equals("KAR")) {
            g2.setColor(Color.WHITE);
            for (int i = 0; i < 15; i++) {
                int x = kutuX + 14 + (i * 14) + (int) (Math.sin(animasyonAdimi * 0.3 + i) * 3);
                int y = kutuY + 8 + ((animasyonAdimi * 4 + i * 13) % (kutuH - 22));
                g2.fillOval(x, y, 5, 5);
            }
        } else if (durum.equals("KURAKLIK")) {
            g2.setColor(new Color(231, 111, 81));
            g2.fillOval(kutuX + kutuW - 36, kutuY + 10, 22, 22);
        }

        // Durum Rozeti & Detay İpucu
        String rozetMetni;
        if (durum.equals("KAR")) {
            rozetMetni = "DON RİSKİ";
        } else if (durum.equals("KURAKLIK")) {
            rozetMetni = "SU İSTİYOR";
        } else if (durum.equals("YAGMUR")) {
            rozetMetni = "AŞIRI NEM";
        } else {
            rozetMetni = "İDEAL";
        }
        g2.setColor(vurguRengi);
        g2.fillRoundRect(kutuX + 10, kutuY + 10, 72, 20, 10, 10);
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString(rozetMetni, kutuX + 17, kutuY + 24);

        g2.setColor(new Color(35, 70, 55, 200));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.drawString("Detay & Veri Ekle >", kutuX + kutuW - 102, kutuY + kutuH - 6);

        // Alt bilgi: Bitki adı, nem ve sıcaklık satırları
        g2.setColor(new Color(22, 48, 43));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        g2.drawString(bitki.getAd(), 18, 164);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(100, 118, 108));
        String sonKontrol = "Son: " + bitki.getSonKontrolZamani();
        int sonGenislik = g2.getFontMetrics().stringWidth(sonKontrol);
        g2.drawString(sonKontrol, w - 18 - sonGenislik, 163);

        int barX = 18;
        int barW = w - 114;

        // SATIR 1: NEM GÖSTERGESİ (y = 180)
        Color nemRenk = (bitki.getNemOrani() < 25) ? new Color(217, 93, 57) : new Color(33, 131, 128);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(nemRenk);
        g2.drawString("Nem: %" + bitki.getNemOrani(), barX, 187);

        g2.setColor(new Color(214, 228, 220));
        g2.fillRoundRect(barX, 192, barW, 7, 6, 6);
        g2.setColor(nemRenk);
        int nemDoluluk = (int) (barW * (bitki.getNemOrani() / 100.0));
        g2.fillRoundRect(barX, 192, Math.max(8, nemDoluluk), 7, 6, 6);

        // SATIR 2: SICAKLIK GÖSTERGESİ (y = 214)
        int isi = bitki.getSicaklik();
        Color isiRenk = (isi < 12) ? new Color(58, 124, 165) : (isi > 32 ? new Color(217, 93, 57) : new Color(45, 106, 79));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
        g2.setColor(isiRenk);
        g2.drawString("Sıcaklık: " + isi + "°C", barX, 221);

        g2.setColor(new Color(214, 228, 220));
        g2.fillRoundRect(barX, 226, barW, 7, 6, 6);
        g2.setColor(isiRenk);
        double isiOran = Math.max(0.05, Math.min(1.0, (isi + 20) / 80.0));
        int isiDoluluk = (int) (barW * isiOran);
        g2.fillRoundRect(barX, 226, Math.max(8, isiDoluluk), 7, 6, 6);
    }

    private void detayliBitkiCiz(Graphics2D g2, int cx, int tabanY, int sallanma, String durum) {
        String ad = bitki.getAd().toLowerCase();
        boolean kuruMu = durum.equals("KURAKLIK");
        Color anaYesil = kuruMu ? new Color(165, 140, 55) : new Color(45, 106, 79);
        Color acikYesil = kuruMu ? new Color(195, 170, 75) : new Color(82, 183, 136);

        if (ad.contains("kaktüs") || ad.contains("kaktus")) {
            g2.setColor(anaYesil);
            g2.fillRoundRect(cx - 11, tabanY - 56, 22, 58, 20, 20);
            g2.fillRoundRect(cx - 25, tabanY - 40, 14, 9, 8, 8);
            g2.fillRoundRect(cx - 25, tabanY - 52, 9, 18, 8, 8);
            g2.fillRoundRect(cx + 11, tabanY - 34, 14, 9, 8, 8);
            g2.fillRoundRect(cx + 16, tabanY - 48, 9, 20, 8, 8);

            g2.setColor(acikYesil);
            g2.setStroke(new BasicStroke(1.3f));
            g2.drawLine(cx - 4, tabanY - 52, cx - 4, tabanY);
            g2.drawLine(cx + 4, tabanY - 52, cx + 4, tabanY);

            g2.setColor(Color.WHITE);
            for (int y = tabanY - 46; y < tabanY - 6; y += 10) {
                g2.drawLine(cx - 11, y, cx - 15, y - 2);
                g2.drawLine(cx + 11, y, cx + 15, y - 2);
            }
            g2.setColor(new Color(230, 57, 70));
            g2.fillOval(cx - 5, tabanY - 63, 10, 9);
            g2.setColor(new Color(255, 209, 102));
            g2.fillOval(cx - 2, tabanY - 60, 4, 4);

        } else if (ad.contains("gül") || ad.contains("gul") || bitki instanceof CicekliBitki) {
            g2.setColor(anaYesil);
            g2.setStroke(new BasicStroke(3.2f));
            g2.drawLine(cx, tabanY, cx + sallanma, tabanY - 48);

            g2.setColor(acikYesil);
            g2.fillOval(cx - 18 + sallanma, tabanY - 30, 18, 9);
            g2.fillOval(cx + 2 + sallanma, tabanY - 24, 18, 9);

            int gx = cx + sallanma;
            int gy = tabanY - 58;
            g2.setColor(new Color(180, 22, 44));
            g2.fillOval(gx - 13, gy - 2, 26, 22);
            g2.setColor(new Color(220, 47, 68));
            g2.fillOval(gx - 10, gy, 20, 17);
            g2.setColor(new Color(242, 92, 108));
            g2.fillOval(gx - 6, gy + 3, 12, 10);

        } else if (ad.contains("aloe")) {
            int[][] yapraklar = {
                    {cx, tabanY, cx - 26 + sallanma, tabanY - 44, cx - 8, tabanY},
                    {cx, tabanY, cx + 26 + sallanma, tabanY - 44, cx + 8, tabanY},
                    {cx - 5, tabanY, cx - 14 + sallanma, tabanY - 58, cx + 3, tabanY},
                    {cx - 3, tabanY, cx + 14 + sallanma, tabanY - 58, cx + 5, tabanY},
                    {cx - 4, tabanY, cx + sallanma, tabanY - 65, cx + 4, tabanY}
            };
            for (int i = 0; i < yapraklar.length; i++) {
                g2.setColor(i % 2 == 0 ? anaYesil : acikYesil);
                int[] px = {yapraklar[i][0], yapraklar[i][2], yapraklar[i][4]};
                int[] py = {yapraklar[i][1], yapraklar[i][3], yapraklar[i][5]};
                g2.fillPolygon(px, py, 3);
            }

        } else if (ad.contains("orkide")) {
            g2.setColor(anaYesil);
            g2.fillOval(cx - 22, tabanY - 12, 22, 11);
            g2.fillOval(cx, tabanY - 12, 22, 11);

            g2.setStroke(new BasicStroke(2.6f));
            QuadCurve2D dal = new QuadCurve2D.Float(cx, tabanY - 5, cx - 12, tabanY - 38, cx + 14 + sallanma, tabanY - 62);
            g2.draw(dal);

            int[] cicekX = {cx - 2 + sallanma, cx + 12 + sallanma};
            int[] cicekY = {tabanY - 44, tabanY - 60};
            for (int i = 0; i < 2; i++) {
                g2.setColor(Color.WHITE);
                g2.fillOval(cicekX[i] - 9, cicekY[i] - 6, 18, 12);
                g2.fillOval(cicekX[i] - 6, cicekY[i] - 9, 12, 18);
                g2.setColor(new Color(181, 23, 158));
                g2.fillOval(cicekX[i] - 3, cicekY[i] - 3, 6, 6);
            }

        } else {
            g2.setColor(anaYesil);
            g2.setStroke(new BasicStroke(3.2f));
            g2.drawLine(cx - 4, tabanY, cx - 14 + sallanma, tabanY - 36);
            g2.drawLine(cx + 4, tabanY, cx + 14 + sallanma, tabanY - 42);

            g2.fillOval(cx - 32 + sallanma, tabanY - 52, 28, 24);
            g2.setColor(acikYesil);
            g2.fillOval(cx + 2 + sallanma, tabanY - 60, 30, 26);

            g2.setColor(new Color(220, 245, 230));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawLine(cx - 26 + sallanma, tabanY - 42, cx - 19 + sallanma, tabanY - 40);
            g2.drawLine(cx + 22 + sallanma, tabanY - 48, cx + 15 + sallanma, tabanY - 46);
        }
    }
}