import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;

public class AkilliSaksiUygulamasi extends JFrame {
    private final ArrayList<Bitki> saksilar = new ArrayList<>();
    private final JPanel kartIzgaraPaneli = new JPanel(new GridLayout(2, 2, 18, 18));
    private final DefaultListModel<String> logModel = new DefaultListModel<>();
    private String kullaniciAdi = "Hakan Özdemir";
    private String ortamKonumu = "İstanbul Sera / Ev";
    private final JLabel lblKullaniciAd = new JLabel();
    private final JLabel lblKullaniciAlt = new JLabel();
    private Timer canliSimulasyonTimer;

    public AkilliSaksiUygulamasi() {
        setTitle("7'den 70'e Tarım — Akıllı Saksı Telemetri ve Takip Sistemi");
        setSize(1040, 720);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel anaArkaPlan = new JPanel(new BorderLayout(18, 18)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 48, 43), getWidth(), getHeight(), new Color(42, 86, 72));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        setContentPane(anaArkaPlan);

        // Başlangıç Bitkileri
        saksilar.add(new Sukulent("Kaktüs (Paşa)", 16, 24));
        saksilar.add(new TropikalBitki("Monstera", 68, 22));
        saksilar.add(new TropikalBitki("Orkide", 52, 12));
        saksilar.add(new CicekliBitki("Kırmızı Gül", 60, 21));

        // 1. ÜST BAR
        JPanel ustBar = new JPanel(new BorderLayout(15, 0));
        ustBar.setBackground(new Color(18, 38, 34));
        ustBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(64, 145, 108)),
                BorderFactory.createEmptyBorder(12, 24, 12, 24)
        ));

        JPanel solMarkaAlani = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        solMarkaAlani.setOpaque(false);

        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gp = new GradientPaint(0, 0, new Color(82, 183, 136), 52, 52, new Color(45, 106, 79));
                g2.setPaint(gp);
                g2.fillOval(2, 2, 48, 48);

                g2.setColor(new Color(216, 243, 220));
                g2.fillOval(13, 16, 14, 20);
                g2.setColor(Color.WHITE);
                g2.fillOval(24, 13, 15, 22);
                g2.setStroke(new BasicStroke(2.2f));
                g2.drawLine(26, 38, 26, 22);
            }
        };
        logoPanel.setPreferredSize(new Dimension(52, 52));
        logoPanel.setOpaque(false);

        JPanel sloganKutusu = new JPanel();
        sloganKutusu.setLayout(new BoxLayout(sloganKutusu, BoxLayout.Y_AXIS));
        sloganKutusu.setOpaque(false);

        JLabel lblMarkaAdi = new JLabel("AKILLI TARIM & SAKSI TELEMETRİ SİSTEMİ");
        lblMarkaAdi.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMarkaAdi.setForeground(new Color(149, 213, 178));

        JLabel lblSlogan = new JLabel("7'den 70'e Tarım");
        lblSlogan.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblSlogan.setForeground(Color.WHITE);

        sloganKutusu.add(lblMarkaAdi);
        sloganKutusu.add(lblSlogan);

        solMarkaAlani.add(logoPanel);
        solMarkaAlani.add(sloganKutusu);

        JPanel kullaniciKutusu = new JPanel();
        kullaniciKutusu.setLayout(new BoxLayout(kullaniciKutusu, BoxLayout.Y_AXIS));
        kullaniciKutusu.setBackground(new Color(29, 62, 55));
        kullaniciKutusu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(82, 183, 136), 1),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)
        ));

        lblKullaniciAd.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblKullaniciAd.setForeground(Color.WHITE);
        lblKullaniciAlt.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblKullaniciAlt.setForeground(new Color(183, 228, 199));

        kullaniciKutusu.add(lblKullaniciAd);
        kullaniciKutusu.add(lblKullaniciAlt);
        kullaniciEtiketiGuncelle();

        ustBar.add(solMarkaAlani, BorderLayout.WEST);
        ustBar.add(kullaniciKutusu, BorderLayout.EAST);
        add(ustBar, BorderLayout.NORTH);

        // 2. SOL PANEL: Operasyon Menüsü
        JPanel solDisKapsayici = new JPanel(new BorderLayout());
        solDisKapsayici.setOpaque(false);
        solDisKapsayici.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 0));

        JPanel solMenuPaneli = new JPanel();
        solMenuPaneli.setPreferredSize(new Dimension(255, 0));
        solMenuPaneli.setBackground(new Color(235, 244, 239));
        solMenuPaneli.setLayout(new BoxLayout(solMenuPaneli, BoxLayout.Y_AXIS));
        solMenuPaneli.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(116, 198, 157), 2),
                BorderFactory.createEmptyBorder(18, 16, 18, 16)
        ));

        JLabel lblMenuBaslik = new JLabel("OPERASYON MENÜSÜ");
        lblMenuBaslik.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMenuBaslik.setForeground(new Color(27, 67, 50));
        lblMenuBaslik.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnYeniBitki = modernMenuButonu("+   Yeni Bitki Ekle", new Color(45, 106, 79), new Color(27, 67, 50));
        JButton btnManuelVeri = modernMenuButonu("~   Manuel Veri Ekle", new Color(58, 124, 165), new Color(38, 92, 128));
        JButton btnTumunuSula = modernMenuButonu("*   Tüm Saksıları Sula", new Color(33, 131, 128), new Color(22, 98, 96));
        JButton btnGecmisLog = modernMenuButonu("#   Sistem Logları", new Color(82, 121, 111), new Color(53, 89, 80));
        JButton btnKullaniciAyar = modernMenuButonu("@   Kullanıcı Ayarları", new Color(73, 80, 87), new Color(52, 58, 64));

        JCheckBox chkCanliSimulasyon = new JCheckBox("Canlı Buharlaşma Simülasyonu");
        chkCanliSimulasyon.setFont(new Font("Segoe UI", Font.BOLD, 11));
        chkCanliSimulasyon.setForeground(new Color(27, 67, 50));
        chkCanliSimulasyon.setOpaque(false);
        chkCanliSimulasyon.setAlignmentX(Component.CENTER_ALIGNMENT);

        solMenuPaneli.add(lblMenuBaslik);
        solMenuPaneli.add(Box.createVerticalStrut(16));
        solMenuPaneli.add(btnYeniBitki);
        solMenuPaneli.add(Box.createVerticalStrut(10));
        solMenuPaneli.add(btnManuelVeri);
        solMenuPaneli.add(Box.createVerticalStrut(10));
        solMenuPaneli.add(btnTumunuSula);
        solMenuPaneli.add(Box.createVerticalStrut(10));
        solMenuPaneli.add(btnGecmisLog);
        solMenuPaneli.add(Box.createVerticalStrut(10));
        solMenuPaneli.add(btnKullaniciAyar);
        solMenuPaneli.add(Box.createVerticalStrut(16));
        solMenuPaneli.add(chkCanliSimulasyon);
        solMenuPaneli.add(Box.createVerticalGlue());

        JLabel lblIpucu = new JLabel("<html><center>Detaylı grafik ve veri girişi için<br>saksı kartlarının üzerine tıklayın.</center></html>");
        lblIpucu.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblIpucu.setForeground(new Color(64, 105, 88));
        lblIpucu.setAlignmentX(Component.CENTER_ALIGNMENT);
        solMenuPaneli.add(lblIpucu);

        solDisKapsayici.add(solMenuPaneli, BorderLayout.CENTER);
        add(solDisKapsayici, BorderLayout.WEST);

        // 3. SAĞ PANEL: 2x2 Telemetri Kartları
        kartIzgaraPaneli.setOpaque(false);
        kartIzgaraPaneli.setBorder(BorderFactory.createEmptyBorder(0, 0, 18, 18));
        add(kartIzgaraPaneli, BorderLayout.CENTER);

        // ==========================================
        // MODERN PENCERE OLAYLARI
        // ==========================================
        btnYeniBitki.addActionListener(e -> ModernPencereler.yeniBitkiPenceresiGoster(
                this,
                saksilar,
                yeniBitki -> {
                    logEkle("Yeni saksı eklendi: " + yeniBitki.getAd());
                    kullaniciEtiketiGuncelle();
                    kartlariYenile();
                },
                () -> logEkle("Kapasite nedeniyle en eski saksı slotu boşaltıldı.")
        ));

        btnManuelVeri.addActionListener(e -> ModernPencereler.manuelVeriPenceresiGoster(
                this,
                saksilar,
                secili -> {
                    String analiz = secili.durumAnaliziYap();
                    logEkle(secili.getAd() + " manuel veri girildi -> " + analiz);
                    kartlariYenile();
                    if (analiz.startsWith("KRİTİK") || analiz.startsWith("UYARI")) {
                        Toolkit.getDefaultToolkit().beep();
                        ModernPencereler.uyariPenceresiGoster(this, secili.getAd() + " — Sistem Uyarısı", analiz, true);
                    }
                }
        ));

        btnTumunuSula.addActionListener(e -> {
            for (Bitki b : saksilar) {
                b.sula();
            }
            logEkle("Tüm saksılara önerilen dozda sulama yapıldı.");
            kartlariYenile();
            kullaniciEtiketiGuncelle();
            ModernPencereler.uyariPenceresiGoster(this, "Toplu Sulama Tamamlandı",
                    "Bağlı tüm saksılara bitki türlerine uygun miktarda su verildi.", false);
        });

        btnGecmisLog.addActionListener(e -> ModernPencereler.logPenceresiGoster(this, logModel));

        btnKullaniciAyar.addActionListener(e -> ModernPencereler.kullaniciAyarPenceresiGoster(
                this,
                kullaniciAdi,
                ortamKonumu,
                (yeniAd, yeniKonum) -> {
                    kullaniciAdi = yeniAd;
                    ortamKonumu = yeniKonum;
                    kullaniciEtiketiGuncelle();
                    logEkle("Operatör profili güncellendi: " + kullaniciAdi + " (" + ortamKonumu + ")");
                }
        ));

        canliSimulasyonTimer = new Timer(5000, e -> {
            for (Bitki b : saksilar) {
                b.dogalBuharlasma();
            }
            logEkle("Otomatik sensör taraması: Toprak nem değerleri güncellendi.");
            kartlariYenile();
        });

        chkCanliSimulasyon.addActionListener(e -> {
            if (chkCanliSimulasyon.isSelected()) {
                canliSimulasyonTimer.start();
                logEkle("Canlı buharlaşma simülasyonu başlatıldı (5 sn aralık).");
            } else {
                canliSimulasyonTimer.stop();
                logEkle("Canlı simülasyon durduruldu.");
            }
        });

        logEkle("Telemetri sistemi başlatıldı. 4 saksı sensörü aktif.");
        kartlariYenile();
    }

    private JButton modernMenuButonu(String metin, Color normalRenk, Color hoverRenk) {
        JButton btn = new JButton(metin) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? hoverRenk : normalRenk);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), 18, y);
                g2.dispose();
            }
        };
        btn.setMaximumSize(new Dimension(222, 42));
        btn.setPreferredSize(new Dimension(222, 42));
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    private void kullaniciEtiketiGuncelle() {
        lblKullaniciAd.setText("Operatör: " + kullaniciAdi);
        lblKullaniciAlt.setText(ortamKonumu + "  •  " + saksilar.size() + " Saksı");
    }

    private void kartlariYenile() {
        kartIzgaraPaneli.removeAll();
        int gosterilecekSayi = Math.min(4, saksilar.size());
        for (int i = 0; i < gosterilecekSayi; i++) {
            Bitki b = saksilar.get(i);
            kartIzgaraPaneli.add(new SaksiKarti(
                    b,
                    () -> {
                        logEkle(b.getAd() + " sulandı (+" + b.onerilenSuMiktariMl() + "ml). Nem: %" + b.getNemOrani());
                        kullaniciEtiketiGuncelle();
                    },
                    () -> new BitkiDetayPenceresi(this, b, () -> {
                        logEkle(b.getAd() + " detay panelinden güncellendi.");
                        kartlariYenile();
                        kullaniciEtiketiGuncelle();
                    }).setVisible(true)
            ));
        }
        kartIzgaraPaneli.revalidate();
        kartIzgaraPaneli.repaint();
    }

    private void logEkle(String mesaj) {
        String zaman = saksilar.isEmpty() ? "" : saksilar.get(0).getSonKontrolZamani();
        logModel.add(0, "[" + zaman + "] " + mesaj);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AkilliSaksiUygulamasi().setVisible(true));
    }
}