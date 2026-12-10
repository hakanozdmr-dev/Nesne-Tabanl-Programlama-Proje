import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BitkiDetayPenceresi extends JDialog {
    private final Bitki bitki;
    private final AkilliSaksiUygulamasi anaPencere;
    private JLabel lblNemDeger;
    private JLabel lblIsiDeger;
    private JLabel lblSulamaDeger;
    private JLabel lblZamanDeger;
    private JTextField txtNem;
    private JTextField txtIsi;
    private JPanel grafikPanel;

    public BitkiDetayPenceresi(AkilliSaksiUygulamasi parent, Bitki bitki) {
        super(parent, bitki.getAd() + " - Bitki Detayları", true);
        this.anaPencere = parent;
        this.bitki = bitki;

        setSize(560, 625);
        setResizable(false);
        setLocationRelativeTo(parent);
        getContentPane().setBackground(new Color(240, 246, 243));
        setLayout(new BorderLayout(12, 12));

        // Üst başlık
        JPanel ustBilgi = new JPanel(new GridLayout(2, 1, 4, 4));
        ustBilgi.setBackground(new Color(27, 67, 50));
        ustBilgi.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JLabel lblAd = new JLabel(bitki.getAd() + " (" + bitki.getClass().getSimpleName() + ")");
        lblAd.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAd.setForeground(Color.WHITE);

        JLabel lblIdeal = new JLabel(bitki.idealAralikBilgisi());
        lblIdeal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblIdeal.setForeground(new Color(183, 228, 199));

        ustBilgi.add(lblAd);
        ustBilgi.add(lblIdeal);
        add(ustBilgi, BorderLayout.NORTH);

        // Orta alan
        JPanel ortaPanel = new JPanel();
        ortaPanel.setLayout(new BoxLayout(ortaPanel, BoxLayout.Y_AXIS));
        ortaPanel.setOpaque(false);
        ortaPanel.setBorder(BorderFactory.createEmptyBorder(4, 18, 12, 18));

        JPanel ozetGrid = new JPanel(new GridLayout(2, 2, 10, 10));
        ozetGrid.setOpaque(false);
        lblNemDeger = new JLabel("%" + bitki.getNemOrani());
        lblIsiDeger = new JLabel(bitki.getSicaklik() + " °C");
        lblSulamaDeger = new JLabel(bitki.getSulamaSayisi() + " Kez (" + bitki.getToplamVerilenSuMl() + " ml)");
        lblZamanDeger = new JLabel(bitki.getSonKontrolZamani());

        ozetGrid.add(bilgiKutusu("Anlık Toprak Nemi", lblNemDeger));
        ozetGrid.add(bilgiKutusu("Ortam Sıcaklığı", lblIsiDeger));
        ozetGrid.add(bilgiKutusu("Toplam Sulama", lblSulamaDeger));
        ozetGrid.add(bilgiKutusu("Son Kontrol Saati", lblZamanDeger));

        // Son Ölçümler 2D Çubuk Grafiği
        grafikPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(200, 215, 208));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);

                g2.setColor(new Color(27, 67, 50));
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g2.drawString("Son Sensör Ölçümleri (Nem % Değişimi)", 14, 22);

                List<Integer> gecmis = bitki.getNemGecmisi();
                int barGenislik = 38;
                int baslangicX = 24;
                int tabanY = getHeight() - 22;

                for (int i = 0; i < gecmis.size(); i++) {
                    int deger = gecmis.get(i);
                    int barYukseklik = (int) ((deger / 100.0) * 85);
                    int x = baslangicX + i * (barGenislik + 16);
                    int y = tabanY - barYukseklik;

                    g2.setColor(deger < 25 ? new Color(231, 111, 81) : new Color(45, 106, 79));
                    g2.fillRoundRect(x, y, barGenislik, barYukseklik, 8, 8);

                    g2.setColor(Color.DARK_GRAY);
                    g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                    g2.drawString("%" + deger, x + 7, y - 5);
                }
            }
        };
        grafikPanel.setPreferredSize(new Dimension(510, 145));
        grafikPanel.setMaximumSize(new Dimension(520, 145));
        grafikPanel.setOpaque(false);

        // Veri ve sulama paneli
        JPanel manuelPanel = new JPanel(new GridLayout(2, 1, 6, 8));
        manuelPanel.setBackground(Color.WHITE);
        manuelPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Manuel Veri Girişi"),
                BorderFactory.createEmptyBorder(4, 10, 8, 10)
        ));

        JPanel satir1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 2));
        satir1.setOpaque(false);
        txtNem = new JTextField(String.valueOf(bitki.getNemOrani()), 6);
        txtIsi = new JTextField(String.valueOf(bitki.getSicaklik()), 6);
        satir1.add(new JLabel("Yeni Nem (%):"));
        satir1.add(txtNem);
        satir1.add(new JLabel("Yeni Sıcaklık (°C):"));
        satir1.add(txtIsi);

        JPanel satir2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 2));
        satir2.setOpaque(false);
        JButton btnVeriEkle = new JButton("Veriyi Kaydet");
        btnVeriEkle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnVeriEkle.setBackground(new Color(45, 106, 79));
        btnVeriEkle.setForeground(Color.WHITE);
        btnVeriEkle.setPreferredSize(new Dimension(140, 32));
        btnVeriEkle.setFocusPainted(false);

        JButton btnSula = new JButton("Sulama Yap (+" + bitki.onerilenSuMiktariMl() + " ml)");
        btnSula.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSula.setBackground(new Color(33, 131, 222));
        btnSula.setForeground(Color.WHITE);
        btnSula.setPreferredSize(new Dimension(190, 32));
        btnSula.setFocusPainted(false);

        satir2.add(btnVeriEkle);
        satir2.add(btnSula);

        manuelPanel.add(satir1);
        manuelPanel.add(satir2);

        ortaPanel.add(ozetGrid);
        ortaPanel.add(Box.createVerticalStrut(12));
        ortaPanel.add(grafikPanel);
        ortaPanel.add(Box.createVerticalStrut(12));
        ortaPanel.add(manuelPanel);

        add(ortaPanel, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        altPanel.setBackground(Color.WHITE);
        altPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 218, 208)));

        JButton btnSaksiyiKaldir = new JButton("Saksıyı Kaldır");
        btnSaksiyiKaldir.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnSaksiyiKaldir.setBackground(new Color(217, 93, 57));
        btnSaksiyiKaldir.setForeground(Color.WHITE);
        btnSaksiyiKaldir.setPreferredSize(new Dimension(145, 32));
        btnSaksiyiKaldir.setFocusPainted(false);
        altPanel.add(btnSaksiyiKaldir);
        add(altPanel, BorderLayout.SOUTH);

        btnVeriEkle.addActionListener(e -> btnVeriEkleActionPerformed());
        btnSula.addActionListener(e -> btnSulaActionPerformed());
        btnSaksiyiKaldir.addActionListener(e -> btnSaksiyiKaldirActionPerformed());
    }

    private void btnVeriEkleActionPerformed() {
        try {
            int yeniNem = Integer.parseInt(txtNem.getText().trim());
            int yeniIsi = Integer.parseInt(txtIsi.getText().trim());
            bitki.setNemOrani(yeniNem);
            bitki.setSicaklik(yeniIsi);
            anaPencere.logEkle(bitki.getAd() + " detay panelinden güncellendi.");
            anaPencere.kartlariYenile();
            anaPencere.kullaniciEtiketiGuncelle();
            ekraniGuncelle();
        } catch (NumberFormatException ex) {
            PencereYardimcisi.uyariPenceresiGoster(anaPencere, "Veri Giriş Hatası", "Lütfen geçerli bir tam sayı giriniz!", true);
        } catch (IllegalArgumentException ex) {
            PencereYardimcisi.uyariPenceresiGoster(anaPencere, "Sınır Hatası", ex.getMessage(), true);
        }
    }

    private void btnSulaActionPerformed() {
        bitki.sula();
        anaPencere.logEkle(bitki.getAd() + " detay panelinden sulandı.");
        anaPencere.kartlariYenile();
        anaPencere.kullaniciEtiketiGuncelle();
        ekraniGuncelle();
    }

    private void btnSaksiyiKaldirActionPerformed() {
        boolean onay = PencereYardimcisi.onayPenceresiGoster(anaPencere, "Saksıyı Kaldır",
                bitki.getAd() + " saksısını listeden kaldırmak istediğinize emin misiniz?");
        if (onay) {
            if (anaPencere.saksiKaldir(bitki)) {
                dispose();
            }
        }
    }

    private void ekraniGuncelle() {
        lblNemDeger.setText("%" + bitki.getNemOrani());
        lblIsiDeger.setText(bitki.getSicaklik() + " °C");
        lblSulamaDeger.setText(bitki.getSulamaSayisi() + " Kez (" + bitki.getToplamVerilenSuMl() + " ml)");
        lblZamanDeger.setText(bitki.getSonKontrolZamani());
        txtNem.setText(String.valueOf(bitki.getNemOrani()));
        txtIsi.setText(String.valueOf(bitki.getSicaklik()));
        grafikPanel.repaint();
    }

    private JPanel bilgiKutusu(String baslik, JLabel l2) {
        JPanel p = new JPanel(new GridLayout(2, 1));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(210, 225, 218), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        JLabel l1 = new JLabel(baslik);
        l1.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l1.setForeground(new Color(100, 115, 108));

        l2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l2.setForeground(new Color(27, 67, 50));

        p.add(l1);
        p.add(l2);
        return p;
    }
}