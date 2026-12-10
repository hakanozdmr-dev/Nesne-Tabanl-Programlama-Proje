import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class PencereYardimcisi {

    private static final Color KOYU_ZUMRUT = new Color(22, 48, 43);
    private static final Color ANA_YESIL = new Color(45, 106, 79);
    private static final Color HOVER_YESIL = new Color(27, 67, 50);
    private static final Color ACIK_ZEMIN = new Color(242, 247, 244);
    private static final Color KENARLIK = new Color(200, 218, 208);

    private static boolean onaySonucu = false;

    // Yeni bitki ekleme penceresi
    public static void yeniBitkiPenceresiGoster(AkilliSaksiUygulamasi parent, List<Bitki> saksilar) {
        if (saksilar.size() >= 4) {
            boolean onay = onayPenceresiGoster(parent, "Saksı Kapasitesi Dolu",
                    "Ana ekranda 4 aktif saksı kartı bulunuyor. Yeni bitki eklemek için ilk saksı listeden çıkarılsın mı?");
            if (!onay) return;
            saksilar.remove(0);
            parent.logEkle("Kapasite nedeniyle en eski saksı listeden çıkarıldı.");
        }

        JDialog dialog = temelDialogOlustur(parent, "Yeni Saksı Ekle", 450, 440);
        dialog.add(ustBaslikOlustur("Yeni Bitki Ekle", "Takip edilecek yeni bir bitki tanımlayın"), BorderLayout.NORTH);

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(ACIK_ZEMIN);
        formPanel.setBorder(new EmptyBorder(18, 24, 14, 24));

        JTextField txtAd = stilizeTextField("");

        String[] turler = {
                "Sukulent (Kaktüs, Aloe Vera vb.)",
                "Tropikal Bitki (Monstera, Orkide vb.)",
                "Çiçekli Bitki (Gül, Menekşe vb.)"
        };
        JComboBox<String> cmbTur = stilizeComboBox(turler);

        JLabel lblTurBilgi = new JLabel("İdeal Nem: %20 - %55  |  İdeal Isı: 10°C - 35°C");
        lblTurBilgi.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblTurBilgi.setForeground(ANA_YESIL);
        lblTurBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);

        cmbTur.addActionListener(e -> {
            int secim = cmbTur.getSelectedIndex();
            if (secim == 0) {
                lblTurBilgi.setText("İdeal Nem: %20 - %55  |  İdeal Isı: 10°C - 35°C");
            } else if (secim == 1) {
                lblTurBilgi.setText("İdeal Nem: %45 - %85  |  İdeal Isı: 18°C - 30°C");
            } else {
                lblTurBilgi.setText("İdeal Nem: %35 - %75  |  İdeal Isı: 12°C - 28°C");
            }
        });

        JPanel degerSatiri = new JPanel(new GridLayout(1, 2, 14, 0));
        degerSatiri.setOpaque(false);
        degerSatiri.setMaximumSize(new Dimension(420, 62));
        degerSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextField txtNem = stilizeTextField("50");
        JTextField txtIsi = stilizeTextField("22");
        degerSatiri.add(etiketliKutu("Başlangıç Nemi (%0 - %100)", txtNem));
        degerSatiri.add(etiketliKutu("Ortam Sıcaklığı (°C)", txtIsi));

        formPanel.add(etiketOlustur("Bitki Adı"));
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(txtAd);
        formPanel.add(Box.createVerticalStrut(12));
        formPanel.add(etiketOlustur("Bitki Türü"));
        formPanel.add(Box.createVerticalStrut(5));
        formPanel.add(cmbTur);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(lblTurBilgi);
        formPanel.add(Box.createVerticalStrut(14));
        formPanel.add(degerSatiri);

        dialog.add(formPanel, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        altPanel.setBackground(Color.WHITE);
        altPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KENARLIK));

        JButton btnIptal = yuvarlakButon("İptal", new Color(108, 117, 125), new Color(73, 80, 87), 100);
        JButton btnKaydet = yuvarlakButon("Saksıyı Ekle", ANA_YESIL, HOVER_YESIL, 140);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            try {
                String ad = txtAd.getText().trim();
                if (ad.isEmpty()) throw new IllegalArgumentException("Bitki adı boş bırakılamaz!");
                int nem = Integer.parseInt(txtNem.getText().trim());
                int isi = Integer.parseInt(txtIsi.getText().trim());

                Bitki yeni;
                int turIndex = cmbTur.getSelectedIndex();
                if (turIndex == 0) {
                    yeni = new Sukulent(ad, nem, isi);
                } else if (turIndex == 1) {
                    yeni = new TropikalBitki(ad, nem, isi);
                } else {
                    yeni = new CicekliBitki(ad, nem, isi);
                }

                saksilar.add(yeni);
                dialog.dispose();
                parent.logEkle("Yeni saksı eklendi: " + yeni.getAd());
                parent.kullaniciEtiketiGuncelle();
                parent.kartlariYenile();
            } catch (NumberFormatException ex) {
                uyariPenceresiGoster(parent, "Veri Giriş Hatası", "Nem ve sıcaklık alanlarına sadece tam sayı giriniz!", true);
            } catch (IllegalArgumentException ex) {
                uyariPenceresiGoster(parent, "Sınır Hatası", ex.getMessage(), true);
            }
        });

        altPanel.add(btnIptal);
        altPanel.add(btnKaydet);
        dialog.add(altPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // Manuel veri girişi penceresi
    public static void manuelVeriPenceresiGoster(AkilliSaksiUygulamasi parent, List<Bitki> saksilar) {
        JDialog dialog = temelDialogOlustur(parent, "Manuel Veri Girişi", 510, 620);
        dialog.add(ustBaslikOlustur("Manuel Veri Girişi", "Toprak nemi ve ortam sıcaklığını değiştirerek durumu test edin"), BorderLayout.NORTH);

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBackground(ACIK_ZEMIN);
        icerik.setBorder(new EmptyBorder(14, 22, 16, 22));

        String[] bitkiAdlari = new String[saksilar.size()];
        for (int i = 0; i < saksilar.size(); i++) {
            bitkiAdlari[i] = saksilar.get(i).getAd();
        }
        JComboBox<String> cmbSecim = stilizeComboBox(bitkiAdlari);

        Bitki ilkBitki = saksilar.get(0);

        JPanel hazirButonlar = new JPanel(new GridLayout(1, 4, 8, 0));
        hazirButonlar.setOpaque(false);
        hazirButonlar.setMaximumSize(new Dimension(466, 32));
        hazirButonlar.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIdeal = yuvarlakButon("İdeal", ANA_YESIL, HOVER_YESIL, 100);
        JButton btnKurak = yuvarlakButon("Kurak (%12)", new Color(217, 93, 57), new Color(185, 72, 40), 105);
        JButton btnSoguk = yuvarlakButon("Soğuk (5°C)", new Color(58, 124, 165), new Color(40, 95, 130), 105);
        JButton btnAsiriNem = yuvarlakButon("Yağış (%92)", new Color(33, 131, 128), new Color(22, 98, 96), 105);

        hazirButonlar.add(btnIdeal);
        hazirButonlar.add(btnKurak);
        hazirButonlar.add(btnSoguk);
        hazirButonlar.add(btnAsiriNem);

        JTextField txtNem = stilizeTextField(String.valueOf(ilkBitki.getNemOrani()));
        txtNem.setHorizontalAlignment(SwingConstants.CENTER);
        txtNem.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtNem.setPreferredSize(new Dimension(64, 30));

        JSlider sldNem = ozelSliderOlustur(0, 100, ilkBitki.getNemOrani(), new Color(33, 131, 128));

        JTextField txtIsi = stilizeTextField(String.valueOf(ilkBitki.getSicaklik()));
        txtIsi.setHorizontalAlignment(SwingConstants.CENTER);
        txtIsi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtIsi.setPreferredSize(new Dimension(64, 30));

        JSlider sldIsi = ozelSliderOlustur(-20, 60, ilkBitki.getSicaklik(), new Color(217, 93, 57));

        JPanel onizlemeKart = new JPanel(new BorderLayout(8, 6));
        onizlemeKart.setBackground(Color.WHITE);
        onizlemeKart.setPreferredSize(new Dimension(466, 76));
        onizlemeKart.setMaximumSize(new Dimension(466, 82));
        onizlemeKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        onizlemeKart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1),
                new EmptyBorder(10, 14, 12, 14)
        ));

        JLabel lblOnizlemeBaslik = new JLabel("DURUM ÖNİZLEMESİ");
        lblOnizlemeBaslik.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblOnizlemeBaslik.setForeground(new Color(100, 118, 108));

        JLabel lblOnizlemeDurum = new JLabel();
        lblOnizlemeDurum.setFont(new Font("Segoe UI", Font.BOLD, 12));

        onizlemeKart.add(lblOnizlemeBaslik, BorderLayout.NORTH);
        onizlemeKart.add(lblOnizlemeDurum, BorderLayout.CENTER);

        sldNem.addChangeListener(e -> {
            txtNem.setText(String.valueOf(sldNem.getValue()));
            onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        });
        txtNem.addActionListener(e -> {
            try {
                int val = Integer.parseInt(txtNem.getText().trim());
                if (val >= 0 && val <= 100) {
                    sldNem.setValue(val);
                }
            } catch (NumberFormatException ignored) {}
            onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        });

        sldIsi.addChangeListener(e -> {
            txtIsi.setText(String.valueOf(sldIsi.getValue()));
            onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        });
        txtIsi.addActionListener(e -> {
            try {
                int val = Integer.parseInt(txtIsi.getText().trim());
                if (val >= -20 && val <= 60) {
                    sldIsi.setValue(val);
                }
            } catch (NumberFormatException ignored) {}
            onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        });

        btnIdeal.addActionListener(e -> { sldNem.setValue(52); sldIsi.setValue(22); });
        btnKurak.addActionListener(e -> { sldNem.setValue(12); sldIsi.setValue(29); });
        btnSoguk.addActionListener(e -> { sldIsi.setValue(5); });
        btnAsiriNem.addActionListener(e -> { sldNem.setValue(92); });

        cmbSecim.addActionListener(e -> {
            Bitki secilen = saksilar.get(cmbSecim.getSelectedIndex());
            sldNem.setValue(secilen.getNemOrani());
            sldIsi.setValue(secilen.getSicaklik());
            onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        });

        icerik.add(etiketOlustur("Bitki Seçimi"));
        icerik.add(Box.createVerticalStrut(5));
        icerik.add(cmbSecim);
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(etiketOlustur("Hazır Değerler"));
        icerik.add(Box.createVerticalStrut(5));
        icerik.add(hazirButonlar);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(sliderKartOlustur("Toprak Nem Oranı (%)", "%0 (Kuru)", "%100 (Islak)", txtNem, sldNem));
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(sliderKartOlustur("Ortam Sıcaklığı (°C)", "-20°C (Don)", "+60°C (Sıcak)", txtIsi, sldIsi));
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(onizlemeKart);

        onizlemeGuncelle(saksilar, cmbSecim, txtNem, txtIsi, lblOnizlemeDurum);
        dialog.add(icerik, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        altPanel.setBackground(Color.WHITE);
        altPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KENARLIK));

        JButton btnIptal = yuvarlakButon("İptal", new Color(108, 117, 125), new Color(73, 80, 87), 100);
        JButton btnUygula = yuvarlakButon("Veriyi Uygula", new Color(58, 124, 165), new Color(38, 92, 128), 145);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnUygula.addActionListener(e -> {
            try {
                Bitki secili = saksilar.get(cmbSecim.getSelectedIndex());
                int nem = Integer.parseInt(txtNem.getText().trim());
                int isi = Integer.parseInt(txtIsi.getText().trim());
                secili.setNemOrani(nem);
                secili.setSicaklik(isi);
                dialog.dispose();
                String analiz = secili.durumAnaliziYap();
                parent.logEkle(secili.getAd() + " manuel veri girildi -> " + analiz);
                parent.kartlariYenile();
                if (analiz.startsWith("KRİTİK") || analiz.startsWith("UYARI")) {
                    uyariPenceresiGoster(parent, secili.getAd() + " - Sistem Uyarısı", analiz, true);
                }
            } catch (NumberFormatException ex) {
                uyariPenceresiGoster(parent, "Veri Hatası", "Lütfen geçerli tam sayı değerleri giriniz!", true);
            } catch (IllegalArgumentException ex) {
                uyariPenceresiGoster(parent, "Sınır Hatası", ex.getMessage(), true);
            }
        });

        altPanel.add(btnIptal);
        altPanel.add(btnUygula);
        dialog.add(altPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    private static void onizlemeGuncelle(List<Bitki> saksilar, JComboBox<String> cmbSecim,
                                         JTextField txtNem, JTextField txtIsi, JLabel lblOnizlemeDurum) {
        try {
            Bitki secili = saksilar.get(cmbSecim.getSelectedIndex());
            int n = Integer.parseInt(txtNem.getText().trim());
            int t = Integer.parseInt(txtIsi.getText().trim());
            if (n < 0 || n > 100 || t < -20 || t > 60) {
                lblOnizlemeDurum.setForeground(new Color(198, 40, 40));
                lblOnizlemeDurum.setText("Geçersiz aralık! Nem %0-100, Isı -20°C ile 60°C olmalıdır.");
                return;
            }
            String mesaj = secili.tahminiDurumMesaji(n, t);
            if (mesaj.contains("DON RİSKİ")) {
                lblOnizlemeDurum.setForeground(new Color(58, 124, 165));
            } else if (mesaj.contains("KURAKLIK")) {
                lblOnizlemeDurum.setForeground(new Color(217, 93, 57));
            } else if (mesaj.contains("AŞIRI NEM")) {
                lblOnizlemeDurum.setForeground(new Color(33, 131, 128));
            } else {
                lblOnizlemeDurum.setForeground(ANA_YESIL);
            }
            lblOnizlemeDurum.setText(mesaj);
        } catch (NumberFormatException ex) {
            lblOnizlemeDurum.setForeground(new Color(198, 40, 40));
            lblOnizlemeDurum.setText("Sayısal değer bekleniyor...");
        }
    }

    // Sistem kayıtları penceresi
    public static void logPenceresiGoster(JFrame parent, DefaultListModel<String> logModel) {
        JDialog dialog = temelDialogOlustur(parent, "Sistem Kayıtları", 540, 420);
        dialog.add(ustBaslikOlustur("Sistem Kayıtları", "Sulama, veri girişi ve uyarı geçmişi"), BorderLayout.NORTH);

        JList<String> liste = new JList<>(logModel);
        liste.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        liste.setBackground(Color.WHITE);
        liste.setFixedCellHeight(28);
        liste.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                String text = value.toString();
                lbl.setBorder(new EmptyBorder(4, 12, 4, 12));
                if (text.contains("KRİTİK") || text.contains("UYARI")) {
                    lbl.setForeground(new Color(198, 40, 40));
                } else if (text.contains("sulandı") || text.contains("sulama")) {
                    lbl.setForeground(new Color(21, 101, 192));
                } else {
                    lbl.setForeground(KOYU_ZUMRUT);
                }
                if (!isSelected) {
                    lbl.setBackground(index % 2 == 0 ? Color.WHITE : new Color(245, 249, 247));
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(liste);
        scroll.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(ACIK_ZEMIN);
        dialog.add(scroll, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        altPanel.setBackground(Color.WHITE);
        altPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KENARLIK));

        JButton btnTemizle = yuvarlakButon("Kayıtları Temizle", new Color(217, 93, 57), new Color(185, 72, 40), 145);
        JButton btnKapat = yuvarlakButon("Kapat", ANA_YESIL, HOVER_YESIL, 100);

        btnTemizle.addActionListener(e -> logModel.clear());
        btnKapat.addActionListener(e -> dialog.dispose());

        altPanel.add(btnTemizle);
        altPanel.add(btnKapat);
        dialog.add(altPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    // Kullanıcı ayarları penceresi
    public static void kullaniciAyarPenceresiGoster(AkilliSaksiUygulamasi parent, String mevcutAd, String mevcutKonum) {
        JDialog dialog = temelDialogOlustur(parent, "Kullanıcı Ayarları", 430, 340);
        dialog.add(ustBaslikOlustur("Kullanıcı ve Konum Bilgileri", "Kullanıcı adını ve konum bilgisini düzenleyin"), BorderLayout.NORTH);

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBackground(ACIK_ZEMIN);
        icerik.setBorder(new EmptyBorder(18, 24, 14, 24));

        JTextField txtAd = stilizeTextField(mevcutAd);
        JTextField txtKonum = stilizeTextField(mevcutKonum);

        icerik.add(etiketOlustur("Kullanıcı Adı Soyadı"));
        icerik.add(Box.createVerticalStrut(6));
        icerik.add(txtAd);
        icerik.add(Box.createVerticalStrut(14));
        icerik.add(etiketOlustur("Ortam / Konum"));
        icerik.add(Box.createVerticalStrut(6));
        icerik.add(txtKonum);

        dialog.add(icerik, BorderLayout.CENTER);

        JPanel altPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        altPanel.setBackground(Color.WHITE);
        altPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, KENARLIK));

        JButton btnIptal = yuvarlakButon("İptal", new Color(108, 117, 125), new Color(73, 80, 87), 100);
        JButton btnKaydet = yuvarlakButon("Bilgileri Kaydet", ANA_YESIL, HOVER_YESIL, 145);

        btnIptal.addActionListener(e -> dialog.dispose());
        btnKaydet.addActionListener(e -> {
            String yeniAd = txtAd.getText().trim();
            String yeniKonum = txtKonum.getText().trim();
            if (yeniAd.isEmpty() || yeniKonum.isEmpty()) {
                uyariPenceresiGoster(parent, "Eksik Bilgi", "Kullanıcı adı ve konum alanı boş bırakılamaz!", true);
                return;
            }
            dialog.dispose();
            parent.kullaniciBilgisiGuncelle(yeniAd, yeniKonum);
        });

        altPanel.add(btnIptal);
        altPanel.add(btnKaydet);
        dialog.add(altPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // Uyarı penceresi
    public static void uyariPenceresiGoster(JFrame parent, String baslik, String mesaj, boolean kritikMi) {
        JDialog dialog = temelDialogOlustur(parent, baslik, 420, 230);
        JPanel ust = new JPanel(new BorderLayout());
        ust.setBackground(kritikMi ? new Color(185, 56, 42) : ANA_YESIL);
        ust.setBorder(new EmptyBorder(12, 20, 12, 20));
        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBaslik.setForeground(Color.WHITE);
        ust.add(lblBaslik, BorderLayout.CENTER);
        dialog.add(ust, BorderLayout.NORTH);

        JLabel lblMesaj = new JLabel("<html><div style='width:340px;'>" + mesaj + "</div></html>");
        lblMesaj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMesaj.setForeground(KOYU_ZUMRUT);
        lblMesaj.setBorder(new EmptyBorder(18, 22, 18, 22));
        dialog.add(lblMesaj, BorderLayout.CENTER);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 10));
        alt.setBackground(Color.WHITE);
        JButton btnTamam = yuvarlakButon("Anlaşıldı", kritikMi ? new Color(185, 56, 42) : ANA_YESIL, KOYU_ZUMRUT, 115);
        btnTamam.addActionListener(e -> dialog.dispose());
        alt.add(btnTamam);
        dialog.add(alt, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // Onay penceresi
    public static boolean onayPenceresiGoster(JFrame parent, String baslik, String mesaj) {
        onaySonucu = false;

        JDialog dialog = temelDialogOlustur(parent, baslik, 430, 240);
        dialog.add(ustBaslikOlustur(baslik, "Lütfen işlemi onaylayın"), BorderLayout.NORTH);

        JLabel lblMesaj = new JLabel("<html><div style='width:350px;'>" + mesaj + "</div></html>");
        lblMesaj.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblMesaj.setForeground(KOYU_ZUMRUT);
        lblMesaj.setBorder(new EmptyBorder(16, 22, 16, 22));
        dialog.add(lblMesaj, BorderLayout.CENTER);

        JPanel alt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        alt.setBackground(Color.WHITE);
        JButton btnHayir = yuvarlakButon("Vazgeç", new Color(108, 117, 125), new Color(73, 80, 87), 100);
        JButton btnEvet = yuvarlakButon("Onayla", ANA_YESIL, HOVER_YESIL, 110);

        btnHayir.addActionListener(e -> dialog.dispose());
        btnEvet.addActionListener(e -> {
            onaySonucu = true;
            dialog.dispose();
        });

        alt.add(btnHayir);
        alt.add(btnEvet);
        dialog.add(alt, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return onaySonucu;
    }

    private static JPanel sliderKartOlustur(String baslik, String minYazi, String maxYazi, JTextField txtDeger, JSlider slider) {
        JPanel kart = new JPanel(new BorderLayout(8, 6));
        kart.setBackground(Color.WHITE);
        kart.setMaximumSize(new Dimension(466, 88));
        kart.setAlignmentX(Component.LEFT_ALIGNMENT);
        kart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1),
                new EmptyBorder(8, 14, 8, 14)
        ));

        JPanel ust = new JPanel(new BorderLayout());
        ust.setOpaque(false);
        JLabel lblBaslik = new JLabel(baslik);
        lblBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblBaslik.setForeground(KOYU_ZUMRUT);
        ust.add(lblBaslik, BorderLayout.WEST);
        ust.add(txtDeger, BorderLayout.EAST);

        JPanel altEtiket = new JPanel(new BorderLayout());
        altEtiket.setOpaque(false);
        JLabel lMin = new JLabel(minYazi);
        lMin.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lMin.setForeground(new Color(120, 135, 128));
        JLabel lMax = new JLabel(maxYazi);
        lMax.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lMax.setForeground(new Color(120, 135, 128));
        altEtiket.add(lMin, BorderLayout.WEST);
        altEtiket.add(lMax, BorderLayout.EAST);

        kart.add(ust, BorderLayout.NORTH);
        kart.add(slider, BorderLayout.CENTER);
        kart.add(altEtiket, BorderLayout.SOUTH);
        return kart;
    }

    private static JSlider ozelSliderOlustur(int min, int max, int val, Color dolguRengi) {
        JSlider slider = new JSlider(min, max, val);
        slider.setOpaque(false);
        slider.setCursor(new Cursor(Cursor.HAND_CURSOR));
        slider.setUI(new BasicSliderUI(slider) {
            @Override
            public void paintTrack(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int y = trackRect.y + (trackRect.height / 2) - 3;
                g2.setColor(new Color(222, 232, 227));
                g2.fillRoundRect(trackRect.x, y, trackRect.width, 6, 6, 6);

                int dolguGenislik = thumbRect.x + (thumbRect.width / 2) - trackRect.x;
                g2.setColor(dolguRengi);
                g2.fillRoundRect(trackRect.x, y, Math.max(0, dolguGenislik), 6, 6, 6);
                g2.dispose();
            }

            @Override
            public void paintThumb(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int cx = thumbRect.x + thumbRect.width / 2;
                int cy = thumbRect.y + thumbRect.height / 2;
                g2.setColor(Color.WHITE);
                g2.fillOval(cx - 8, cy - 8, 16, 16);
                g2.setColor(dolguRengi);
                g2.setStroke(new BasicStroke(2.5f));
                g2.drawOval(cx - 8, cy - 8, 16, 16);
                g2.dispose();
            }
        });
        return slider;
    }

    private static JDialog temelDialogOlustur(JFrame parent, String title, int w, int h) {
        JDialog dialog = new JDialog(parent, title, true);
        dialog.setSize(w, h);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(parent);
        dialog.getContentPane().setBackground(ACIK_ZEMIN);
        dialog.setLayout(new BorderLayout());
        return dialog;
    }

    private static JPanel ustBaslikOlustur(String anaBaslik, String altBaslik) {
        JPanel p = new JPanel(new GridLayout(2, 1, 2, 2));
        p.setBackground(KOYU_ZUMRUT);
        p.setBorder(new EmptyBorder(14, 22, 14, 22));

        JLabel l1 = new JLabel(anaBaslik);
        l1.setFont(new Font("Segoe UI", Font.BOLD, 17));
        l1.setForeground(Color.WHITE);

        JLabel l2 = new JLabel(altBaslik);
        l2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l2.setForeground(new Color(163, 217, 188));

        p.add(l1);
        p.add(l2);
        return p;
    }

    private static JLabel etiketOlustur(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(KOYU_ZUMRUT);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private static JPanel etiketliKutu(String etiket, JComponent alan) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(etiketOlustur(etiket), BorderLayout.NORTH);
        p.add(alan, BorderLayout.CENTER);
        return p;
    }

    private static JTextField stilizeTextField(String varsayilan) {
        JTextField tf = new JTextField(varsayilan);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(Color.WHITE);
        tf.setForeground(KOYU_ZUMRUT);
        tf.setMaximumSize(new Dimension(466, 36));
        tf.setPreferredSize(new Dimension(180, 36));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1),
                new EmptyBorder(4, 10, 4, 10)
        ));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    private static JComboBox<String> stilizeComboBox(String[] elemanlar) {
        JComboBox<String> cb = new JComboBox<>(elemanlar);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(Color.WHITE);
        cb.setForeground(KOYU_ZUMRUT);
        cb.setMaximumSize(new Dimension(466, 36));
        cb.setPreferredSize(new Dimension(420, 36));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        return cb;
    }

    private static JButton yuvarlakButon(String metin, Color normal, Color hover, int genislik) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hover : normal);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(genislik, 34));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
