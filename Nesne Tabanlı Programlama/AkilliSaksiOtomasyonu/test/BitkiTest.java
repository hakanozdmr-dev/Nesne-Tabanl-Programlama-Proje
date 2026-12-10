public class BitkiTest {
    public static void main(String[] args) {
        testSukulentPolimorfizm();
        testTropikalPolimorfizm();
        testCicekliPolimorfizm();
        testSulamaVeBuharlasma();
        testSinirKontrolleri();
        testNemGecmisi();
        System.out.println("Tum testler basariyla gecti!");
    }

    private static void testSukulentPolimorfizm() {
        Bitki kaktus = new Sukulent("Kaktüs", 30, 22);
        assertEsit("NORMAL", kaktus.animasyonDurumuGetir(), "Sukulent normal animasyon");
        assertIcerir("DON RİSKİ", kaktus.tahminiDurumMesaji(30, 5), "Sukulent soguk tahmini");
        assertIcerir("KURAKLIK", kaktus.tahminiDurumMesaji(10, 22), "Sukulent kurak tahmini");
        assertIcerir("AŞIRI NEM", kaktus.tahminiDurumMesaji(70, 22), "Sukulent asiri nem tahmini");
        assertIcerir("İDEAL", kaktus.tahminiDurumMesaji(35, 22), "Sukulent ideal tahmini");
    }

    private static void testTropikalPolimorfizm() {
        Bitki orkide = new TropikalBitki("Orkide", 60, 22);
        assertEsit("NORMAL", orkide.animasyonDurumuGetir(), "Tropikal normal animasyon");
        assertIcerir("DON RİSKİ", orkide.tahminiDurumMesaji(60, 12), "Tropikal soguk tahmini");
        assertIcerir("KURAKLIK", orkide.tahminiDurumMesaji(30, 22), "Tropikal kurak tahmini");
        assertIcerir("AŞIRI NEM", orkide.tahminiDurumMesaji(90, 22), "Tropikal asiri nem tahmini");
        assertIcerir("İDEAL", orkide.tahminiDurumMesaji(60, 22), "Tropikal ideal tahmini");
    }

    private static void testCicekliPolimorfizm() {
        Bitki gul = new CicekliBitki("Gül", 50, 20);
        assertEsit("NORMAL", gul.animasyonDurumuGetir(), "Cicekli normal animasyon");
        assertIcerir("DON RİSKİ", gul.tahminiDurumMesaji(50, 8), "Cicekli soguk tahmini");
        assertIcerir("KURAKLIK", gul.tahminiDurumMesaji(20, 20), "Cicekli kurak tahmini");
        assertIcerir("AŞIRI NEM", gul.tahminiDurumMesaji(80, 20), "Cicekli asiri nem tahmini");
        assertIcerir("İDEAL", gul.tahminiDurumMesaji(50, 20), "Cicekli ideal tahmini");
    }

    private static void testSulamaVeBuharlasma() {
        Bitki b = new Sukulent("Aloe", 50, 22);
        b.sula();
        assertEsit(75, b.getNemOrani(), "Sulama sonrasi nem");
        assertEsit(1, b.getSulamaSayisi(), "Sulama sayisi");
        assertEsit(120, b.getToplamVerilenSuMl(), "Toplam su miktari");

        b.dogalBuharlasma();
        assertEsit(73, b.getNemOrani(), "Buharlasma sonrasi nem");
    }

    private static void testSinirKontrolleri() {
        boolean nemHata = false;
        try {
            new Sukulent("Test", 120, 20);
        } catch (IllegalArgumentException e) {
            nemHata = true;
        }
        if (!nemHata) throw new AssertionError("Gecersiz nem hata vermeliydi");

        boolean isiHata = false;
        try {
            new Sukulent("Test", 50, 80);
        } catch (IllegalArgumentException e) {
            isiHata = true;
        }
        if (!isiHata) throw new AssertionError("Gecersiz sicaklik hata vermeliydi");
    }

    private static void testNemGecmisi() {
        Bitki b = new CicekliBitki("Menekşe", 45, 22);
        assertEsit(1, b.getNemGecmisi().size(), "Baslangic nem gecmisi boyutu");

        b.setSicaklik(24);
        assertEsit(1, b.getNemGecmisi().size(), "Sicaklik degisimi nem gecmisini artirmamali");

        b.sula();
        assertEsit(2, b.getNemGecmisi().size(), "Sulama sonrasi nem gecmisi boyutu");
    }

    private static void assertEsit(Object beklenen, Object gercek, String mesaj) {
        if (!beklenen.equals(gercek)) {
            throw new AssertionError(mesaj + " -> Beklenen: " + beklenen + ", Gercek: " + gercek);
        }
    }

    private static void assertIcerir(String aranan, String metin, String mesaj) {
        if (metin == null || !metin.contains(aranan)) {
            throw new AssertionError(mesaj + " -> Beklenen parca: " + aranan + ", Gercek: " + metin);
        }
    }
}
