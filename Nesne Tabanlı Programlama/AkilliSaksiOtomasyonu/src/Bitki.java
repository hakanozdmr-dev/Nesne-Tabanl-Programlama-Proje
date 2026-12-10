import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public abstract class Bitki {
    private String ad;
    private int nemOrani;
    private int sicaklik;
    private String sonKontrolZamani;
    private int sulamaSayisi;
    private int toplamVerilenSuMl;
    private final List<Integer> nemGecmisi = new ArrayList<>();

    public Bitki(String ad, int nemOrani, int sicaklik) {
        this.ad = ad;
        this.sulamaSayisi = 0;
        this.toplamVerilenSuMl = 0;
        setNemOrani(nemOrani);
        setSicaklik(sicaklik);
    }

    public abstract String durumAnaliziYap();
    public abstract String animasyonDurumuGetir();
    public abstract String tahminiDurumMesaji(int nem, int sicaklik);
    public abstract String idealAralikBilgisi();
    public abstract int onerilenSuMiktariMl();

    public void sula() {
        int eklenecekSu = onerilenSuMiktariMl();
        this.toplamVerilenSuMl += eklenecekSu;
        this.sulamaSayisi++;
        setNemOrani(Math.min(100, this.nemOrani + 25));
    }

    public void dogalBuharlasma() {
        if (this.nemOrani > 5) {
            this.nemOrani -= 2;
            kayitEkle();
        }
    }

    private void zamanGuncelle() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm:ss");
        this.sonKontrolZamani = LocalDateTime.now().format(dtf);
    }

    private void kayitEkle() {
        zamanGuncelle();
        nemGecmisi.add(this.nemOrani);
        if (nemGecmisi.size() > 8) {
            nemGecmisi.remove(0);
        }
    }

    public String getAd() { return ad; }
    public int getNemOrani() { return nemOrani; }

    public void setNemOrani(int nemOrani) {
        if (nemOrani < 0 || nemOrani > 100) {
            throw new IllegalArgumentException("Nem oranı %0 ile %100 arasında olmalıdır!");
        }
        this.nemOrani = nemOrani;
        kayitEkle();
    }

    public int getSicaklik() { return sicaklik; }

    public void setSicaklik(int sicaklik) {
        if (sicaklik < -20 || sicaklik > 60) {
            throw new IllegalArgumentException("Sıcaklık -20°C ile 60°C arasında olmalıdır!");
        }
        this.sicaklik = sicaklik;
        zamanGuncelle();
    }

    public String getSonKontrolZamani() { return sonKontrolZamani; }
    public int getSulamaSayisi() { return sulamaSayisi; }
    public int getToplamVerilenSuMl() { return toplamVerilenSuMl; }
    public List<Integer> getNemGecmisi() { return nemGecmisi; }
}