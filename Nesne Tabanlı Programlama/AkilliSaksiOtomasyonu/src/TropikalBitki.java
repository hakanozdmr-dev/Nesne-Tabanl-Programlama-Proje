public class TropikalBitki extends Bitki {
    public TropikalBitki(String ad, int nemOrani, int sicaklik) {
        super(ad, nemOrani, sicaklik);
    }

    @Override
    public String durumAnaliziYap() {
        if (getSicaklik() < 15) return "KRİTİK: Ortam ısısı düşük! Yaprak dökümü riski.";
        if (getNemOrani() < 45) return "UYARI: Toprak nemi kritik eşiğin altında.";
        if (getNemOrani() > 85) return "KRİTİK: Drenaj uyarısı! Toprak suya doydu.";
        return "NORMAL: Tropikal nem ve ısı dengesi ideal.";
    }

    @Override
    public String animasyonDurumuGetir() {
        if (getSicaklik() < 15) return "KAR";
        if (getNemOrani() < 45) return "KURAKLIK";
        if (getNemOrani() > 85) return "YAGMUR";
        return "NORMAL";
    }

    @Override
    public String idealAralikBilgisi() {
        return "İdeal Nem: %45 - %85  |  İdeal Isı: 18°C - 30°C";
    }

    @Override
    public int onerilenSuMiktariMl() {
        return 250;
    }
}