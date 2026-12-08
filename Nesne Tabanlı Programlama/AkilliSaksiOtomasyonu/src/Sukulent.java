public class Sukulent extends Bitki {
    public Sukulent(String ad, int nemOrani, int sicaklik) {
        super(ad, nemOrani, sicaklik);
    }

    @Override
    public String durumAnaliziYap() {
        if (getSicaklik() < 8) return "KRİTİK: Ortam çok soğuk! Donma riski.";
        if (getNemOrani() < 20) return "UYARI: Toprak kurudu, sulama gerekli.";
        if (getNemOrani() > 55) return "KRİTİK: Aşırı nem! Kök çürümesi riski.";
        return "NORMAL: Sukulent gelişim değerleri ideal.";
    }

    @Override
    public String animasyonDurumuGetir() {
        if (getSicaklik() < 8) return "KAR";
        if (getNemOrani() < 20) return "KURAKLIK";
        if (getNemOrani() > 55) return "YAGMUR";
        return "NORMAL";
    }

    @Override
    public String tahminiDurumMesaji(int nem, int sicaklik) {
        if (sicaklik < 8) return "Tahmini Durum: DON RİSKİ (Soğuk uyarısı)";
        if (nem < 20) return "Tahmini Durum: KURAKLIK (Sulama gerekli)";
        if (nem > 55) return "Tahmini Durum: AŞIRI NEM (Kök çürüme riski)";
        return "Tahmini Durum: İDEAL (Sukulent için uygun)";
    }

    @Override
    public String idealAralikBilgisi() {
        return "İdeal Nem: %20 - %55  |  İdeal Isı: 10°C - 35°C";
    }

    @Override
    public int onerilenSuMiktariMl() {
        return 120;
    }
}