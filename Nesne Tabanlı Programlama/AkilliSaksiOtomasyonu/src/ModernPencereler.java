import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicSliderUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import java.util.function.Consumer;

public class ModernPencereler {

    private static final Color KOYU_ZUMRUT = new Color(22, 48, 43);
    private static final Color ANA_YESIL = new Color(45, 106, 79);
    private static final Color HOVER_YESIL = new Color(27, 67, 50);
    private static final Color ACIK_ZEMIN = new Color(242, 247, 244);
    private static final Color KENARLIK = new Color(200, 218, 208);

    // 1. MODERN YENİ BİTKİ EKLEME PENCERESİ
    public static void yeniBitkiPenceresiGoster(JFrame parent, List<Bitki> saksilar, Consumer<Bitki> onEklendi, Runnable onSlotTemizlendi) {
        if (saksilar.size() >= 4) {
            boolean onay = onayPenceresiGoster(parent, "Saksı Kapasitesi Dolu",
                    "Ana ekranda 4 aktif saksı kartı bulunuyor. Yeni bitki eklemek için ilk saksı listeden çıkarılsın mı?");
            if (!onay) return;
            saksilar.remove(0);
            if (onSlotTemizlendi != null) onSlotTemizlendi.run();
        }

        JDialog dialog = temelDialogOlustur(parent, "Yeni Akıllı Saksı Tanımla", 450, 440);
        dialog.add(ustBaslikOlustur("Yeni Bitki & Saksı Kaydı", "Sisteme yeni bir bitki sensörü tanımlayın"), BorderLayout.NORTH);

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
            switch (cmbTur.getSelectedIndex()) {
                case 0 -> lblTurBilgi.setText("İdeal Nem: %20 - %55  |  İdeal Isı: 10°C - 35°C");
                case 1 -> lblTurBilgi.setText("İdeal Nem: %45 - %85  |  İdeal Isı: 18°C - 30°C");
                default -> lblTurBilgi.setText("İdeal Nem: %35 - %75  |  İdeal Isı: 12°C - 28°C");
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
        formPanel.add(etiketOlustur("Bitki Sınıfı / Türü"));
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

                Bitki yeni = switch (cmbTur.getSelectedIndex()) {
                    case 0 -> new Sukulent(ad, nem, isi);
                    case 1 -> new TropikalBitki(ad, nem, isi);
                    default -> new CicekliBitki(ad, nem, isi);
                };

                saksilar.add(yeni);
                dialog.dispose();
                if (onEklendi != null) onEklendi.accept(yeni);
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

    // 2. GELİŞMİŞ MANUEL SENSÖR VERİSİ & KALİBRASYON PENCERESİ
    public static void manuelVeriPenceresiGoster(JFrame parent, List<Bitki> saksilar, Consumer<Bitki> onGuncellendi) {
        JDialog dialog = temelDialogOlustur(parent, "Manuel Sensör Verisi & Kalibrasyon", 510, 620);
        dialog.add(ustBaslikOlustur("Sensör Verisi Simülasyonu", "Toprak nemi ve ortam sıcaklığını kalibre ederek sistem tepkisini test edin"), BorderLayout.NORTH);

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBackground(ACIK_ZEMIN);
        icerik.setBorder(new EmptyBorder(14, 22, 16, 22));

        String[] bitkiAdlari = saksilar.stream().map(Bitki::getAd).toArray(String[]::new);
        JComboBox<String> cmbSecim = stilizeComboBox(bitkiAdlari);

        Bitki ilkBitki = saksilar.get(0);

        JPanel presetPanel = new JPanel(new GridLayout(1, 4, 8, 0));
        presetPanel.setOpaque(false);
        presetPanel.setMaximumSize(new Dimension(466, 32));
        presetPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnIdeal = yuvarlakButon("İdeal", ANA_YESIL, HOVER_YESIL, 100);
        JButton btnKurak = yuvarlakButon("Kurak (%12)", new Color(217, 93, 57), new Color(185, 72, 40), 105);
        JButton btnSoguk = yuvarlakButon("Soğuk (5°C)", new Color(58, 124, 165), new Color(40, 95, 130), 105);
        JButton btnAsiriNem = yuvarlakButon("Yağış (%92)", new Color(33, 131, 128), new Color(22, 98, 96), 105);

        presetPanel.add(btnIdeal);
        presetPanel.add(btnKurak);
        presetPanel.add(btnSoguk);
        presetPanel.add(btnAsiriNem);

        JTextField txtNem = stilizeTextField(String.valueOf(ilkBitki.getNemOrani()));
        txtNem.setHorizontalAlignment(SwingConstants.CENTER);
        txtNem.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtNem.setPreferredSize(new Dimension(64, 30));

        JSlider sldNem = modernSliderOlustur(0, 100, ilkBitki.getNemOrani(), new Color(33, 131, 128));

        JTextField txtIsi = stilizeTextField(String.valueOf(ilkBitki.getSicaklik()));
        txtIsi.setHorizontalAlignment(SwingConstants.CENTER);
        txtIsi.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtIsi.setPreferredSize(new Dimension(64, 30));

        JSlider sldIsi = modernSliderOlustur(-20, 60, ilkBitki.getSicaklik(), new Color(217, 93, 57));

        JPanel onizlemeKart = new JPanel(new BorderLayout(8, 6));
        onizlemeKart.setBackground(Color.WHITE);
        onizlemeKart.setPreferredSize(new Dimension(466, 76));
        onizlemeKart.setMaximumSize(new Dimension(466, 82));
        onizlemeKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        onizlemeKart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(KENARLIK, 1),
                new EmptyBorder(10, 14, 12, 14)
        ));

        JLabel lblOnizlemeBaslik = new JLabel("CANLI SİMÜLASYON ÖNİZLEMESİ");
        lblOnizlemeBaslik.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblOnizlemeBaslik.setForeground(new Color(100, 118, 108));

        JLabel lblOnizlemeDurum = new JLabel();
        lblOnizlemeDurum.setFont(new Font("Segoe UI", Font.BOLD, 12));

        onizlemeKart.add(lblOnizlemeBaslik, BorderLayout.NORTH);
        onizlemeKart.add(lblOnizlemeDurum, BorderLayout.CENTER);

        Runnable onizlemeGuncelle = () -> {
            try {
                Bitki secili = saksilar.get(cmbSecim.getSelectedIndex());
                int n = Integer.parseInt(txtNem.getText().trim());
                int t = Integer.parseInt(txtIsi.getText().trim());
                if (n < 0 || n > 100 || t < -20 || t > 60) {
                    lblOnizlemeDurum.setForeground(new Color(198, 40, 40));
                    lblOnizlemeDurum.setText("Geçersiz aralık! Nem %0-100, Isı -20°C ile 60°C olmalıdır.");
                    return;
                }
                if (secili instanceof Sukulent) {
                    if (t < 8) { lblOnizlemeDurum.setForeground(new Color(58, 124, 165)); lblOnizlemeDurum.setText("Tahmini Mod: DON RİSKİ (Kar Efekti + Soğuk Alarmı)"); }
                    else if (n < 20) { lblOnizlemeDurum.setForeground(new Color(217, 93, 57)); lblOnizlemeDurum.setText("Tahmini Mod: KURAKLIK (Güneş Efekti + Sulama Uyarısı)"); }
                    else if (n > 55) { lblOnizlemeDurum.setForeground(new Color(33, 131, 128)); lblOnizlemeDurum.setText("Tahmini Mod: AŞIRI NEM (Yağmur Efekti + Drenaj Uyarısı)"); }
                    else { lblOnizlemeDurum.setForeground(ANA_YESIL); lblOnizlemeDurum.setText("Tahmini Mod: İDEAL (Sukulent gelişim değerleri dengeli)"); }
                } else if (secili instanceof TropikalBitki) {
                    if (t < 15) { lblOnizlemeDurum.setForeground(new Color(58, 124, 165)); lblOnizlemeDurum.setText("Tahmini Mod: DON RİSKİ (Kar Efekti + Düşük Isı Alarmı)"); }
                    else if (n < 45) { lblOnizlemeDurum.setForeground(new Color(217, 93, 57)); lblOnizlemeDurum.setText("Tahmini Mod: KURAKLIK (Güneş Efekti + Sulama Uyarısı)"); }
                    else if (n > 85) { lblOnizlemeDurum.setForeground(new Color(33, 131, 128)); lblOnizlemeDurum.setText("Tahmini Mod: AŞIRI NEM (Yağmur Efekti + Fazla Su Uyarısı)"); }
                    else { lblOnizlemeDurum.setForeground(ANA_YESIL); lblOnizlemeDurum.setText("Tahmini Mod: İDEAL (Tropikal nem ve ısı dengesi uygun)"); }
                } else {
                    if (t < 10) { lblOnizlemeDurum.setForeground(new Color(58, 124, 165)); lblOnizlemeDurum.setText("Tahmini Mod: DON RİSKİ (Kar Efekti + Tomurcuk Koruması)"); }
                    else if (n < 35) { lblOnizlemeDurum.setForeground(new Color(217, 93, 57)); lblOnizlemeDurum.setText("Tahmini Mod: KURAKLIK (Güneş Efekti + Sulama Uyarısı)"); }
                    else if (n > 75) { lblOnizlemeDurum.setForeground(new Color(33, 131, 128)); lblOnizlemeDurum.setText("Tahmini Mod: AŞIRI NEM (Yağmur Efekti + Kök Çürüme Riski)"); }
                    else { lblOnizlemeDurum.setForeground(ANA_YESIL); lblOnizlemeDurum.setText("Tahmini Mod: İDEAL (Çiçekli bitki değerleri sağlıklı)"); }
                }
            } catch (NumberFormatException ex) {
                lblOnizlemeDurum.setForeground(new Color(198, 40, 40));
                lblOnizlemeDurum.setText("Sayısal değer bekleniyor...");
            }
        };

        final boolean[] guncelleniyor = {false};
        sldNem.addChangeListener(e -> {
            if (!guncelleniyor[0]) {
                guncelleniyor[0] = true;
                txtNem.setText(String.valueOf(sldNem.getValue()));
                onizlemeGuncelle.run();
                guncelleniyor[0] = false;
            }
        });
        txtNem.getDocument().addDocumentListener(basitListener(() -> {
            if (!guncelleniyor[0]) {
                try {
                    int val = Integer.parseInt(txtNem.getText().trim());
                    if (val >= 0 && val <= 100) {
                        guncelleniyor[0] = true;
                        sldNem.setValue(val);
                        guncelleniyor[0] = false;
                    }
                } catch (NumberFormatException ignored) {}
                onizlemeGuncelle.run();
            }
        }));

        sldIsi.addChangeListener(e -> {
            if (!guncelleniyor[0]) {
                guncelleniyor[0] = true;
                txtIsi.setText(String.valueOf(sldIsi.getValue()));
                onizlemeGuncelle.run();
                guncelleniyor[0] = false;
            }
        });
        txtIsi.getDocument().addDocumentListener(basitListener(() -> {
            if (!guncelleniyor[0]) {
                try {
                    int val = Integer.parseInt(txtIsi.getText().trim());
                    if (val >= -20 && val <= 60) {
                        guncelleniyor[0] = true;
                        sldIsi.setValue(val);
                        guncelleniyor[0] = false;
                    }
                } catch (NumberFormatException ignored) {}
                onizlemeGuncelle.run();
            }
        }));

        btnIdeal.addActionListener(e -> { sldNem.setValue(52); sldIsi.setValue(22); });
        btnKurak.addActionListener(e -> { sldNem.setValue(12); sldIsi.setValue(29); });
        btnSoguk.addActionListener(e -> { sldIsi.setValue(5); });
        btnAsiriNem.addActionListener(e -> { sldNem.setValue(92); });

        cmbSecim.addActionListener(e -> {
            Bitki secilen = saksilar.get(cmbSecim.getSelectedIndex());
            sldNem.setValue(secilen.getNemOrani());
            sldIsi.setValue(secilen.getSicaklik());
            onizlemeGuncelle.run();
        });

        icerik.add(etiketOlustur("Hedef Akıllı Saksı"));
        icerik.add(Box.createVerticalStrut(5));
        icerik.add(cmbSecim);
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(etiketOlustur("Hızlı Test Senaryoları"));
        icerik.add(Box.createVerticalStrut(5));
        icerik.add(presetPanel);
        icerik.add(Box.createVerticalStrut(12));
        icerik.add(sliderKartOlustur("Toprak Nem Oranı (%)", "%0 (Kuru)", "%100 (Islak)", txtNem, sldNem));
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(sliderKartOlustur("Ortam Sıcaklığı (°C)", "-20°C (Don)", "+60°C (Sıcak)", txtIsi, sldIsi));
        icerik.add(Box.createVerticalStrut(10));
        icerik.add(onizlemeKart);

        onizlemeGuncelle.run();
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
                if (onGuncellendi != null) onGuncellendi.accept(secili);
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

    // 3. MODERN SİSTEM LOGLARI PENCERESİ
    public static void logPenceresiGoster(JFrame parent, DefaultListModel<String> logModel) {
        JDialog dialog = temelDialogOlustur(parent, "Sistem Telemetri & Müdahale Logları", 540, 420);
        dialog.add(ustBaslikOlustur("Sistem Log Kayıtları", "Tüm sulama, sensör ve kritik uyarı geçmişi"), BorderLayout.NORTH);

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

    // 4. MODERN KULLANICI / OPERATÖR AYARLARI PENCERESİ
    public static void kullaniciAyarPenceresiGoster(JFrame parent, String mevcutAd, String mevcutKonum, BiConsumerString onKaydet) {
        JDialog dialog = temelDialogOlustur(parent, "Operatör & İstasyon Ayarları", 430, 340);
        dialog.add(ustBaslikOlustur("Profil & Konum Ayarları", "Sistemi yöneten operatör ve ortam bilgisini düzenleyin"), BorderLayout.NORTH);

        JPanel icerik = new JPanel();
        icerik.setLayout(new BoxLayout(icerik, BoxLayout.Y_AXIS));
        icerik.setBackground(ACIK_ZEMIN);
        icerik.setBorder(new EmptyBorder(18, 24, 14, 24));

        JTextField txtAd = stilizeTextField(mevcutAd);
        JTextField txtKonum = stilizeTextField(mevcutKonum);

        icerik.add(etiketOlustur("Operatör Adı Soyadı"));
        icerik.add(Box.createVerticalStrut(6));
        icerik.add(txtAd);
        icerik.add(Box.createVerticalStrut(14));
        icerik.add(etiketOlustur("Sera / Ev Ortam Konumu"));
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
                uyariPenceresiGoster(parent, "Eksik Bilgi", "Operatör adı ve konum alanı boş bırakılamaz!", true);
                return;
            }
            dialog.dispose();
            onKaydet.accept(yeniAd, yeniKonum);
        });

        altPanel.add(btnIptal);
        altPanel.add(btnKaydet);
        dialog.add(altPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }

    // 5. MODERN UYARI / ALARM BİLDİRİM PENCERESİ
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

    // 6. MODERN ONAY PENCERESİ
    public static boolean onayPenceresiGoster(JFrame parent, String baslik, String mesaj) {
        final boolean[] sonuc = {false};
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
        btnEvet.addActionListener(e -> { sonuc[0] = true; dialog.dispose(); });

        alt.add(btnHayir);
        alt.add(btnEvet);
        dialog.add(alt, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return sonuc[0];
    }

    // ÖZEL MODERN SLIDER KARTI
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

    private static JSlider modernSliderOlustur(int min, int max, int val, Color dolguRengi) {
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

    private static DocumentListener basitListener(Runnable islem) {
        return new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { islem.run(); }
            @Override public void removeUpdate(DocumentEvent e) { islem.run(); }
            @Override public void changedUpdate(DocumentEvent e) { islem.run(); }
        };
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

    @FunctionalInterface
    public interface BiConsumerString {
        void accept(String a, String b);
    }
}