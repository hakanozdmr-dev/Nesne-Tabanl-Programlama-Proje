public class CicekliBitki extends Bitki {
    public CicekliBitki(String ad, int nemOrani, int sicaklik) {
        super(ad, nemOrani, sicaklik);
    }

    @Override
    public String durumAnaliziYap() {
        if (getSicaklik() < 10) return "KRİTİK: Soğuk hava çiçek tomurcuklarına zarar verebilir!";
        if (getNemOrani() < 35) return "UYARI: Toprak nemi azaldı, çiçeklerin solmaması için sulayın.";
        if (getNemOrani() > 75) return "KRİTİK: Fazla su kök çürümesine yol açabilir.";
        return "NORMAL: Çiçekli bitki sağlıklı ve canlı.";
    }

    @Override
    public String animasyonDurumuGetir() {
        if (getSicaklik() < 10) return "KAR";
        if (getNemOrani() < 35) return "KURAKLIK";
        if (getNemOrani() > 75) return "YAGMUR";
        return "NORMAL";
    }

    @Override
    public String idealAralikBilgisi() {
        return "İdeal Nem: %35 - %75  |  İdeal Isı: 12°C - 28°C";
    }

    @Override
    public int onerilenSuMiktariMl() {
        return 180;
    }
}