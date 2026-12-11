import java.util.HashMap;
import java.util.Map;

public class YiginTest {
    private final Icerik icerik;

    private Durum tepe;

    private static class Durum {
        private final String ad;
        private final String tur;
        private final int sure;
        private final boolean izlendiMi;
        private final double puan;
        private final IzlemeDurumu izlemeDurumu;
        private final int[] sezonBolumSayilari;
        private final Integer izlenenBolum;
        private final Map<Integer, String> bolumNotlari;
        private final Map<Integer, Double> bolumPuanlari;
        private final Durum onceki;

        private Durum(Icerik icerik, Durum onceki) {
            this.ad = icerik.getAd();
            this.tur = icerik.getTur();
            this.sure = icerik.getSure();
            this.izlendiMi = icerik.isIzlendiMi();
            this.puan = icerik.getPuan();
            this.izlemeDurumu = icerik.getDurum();

            if (icerik instanceof Dizi) {
                Dizi dizi = (Dizi) icerik;
                this.sezonBolumSayilari = dizi.getSezonBolumSayilariDizisi();
                this.izlenenBolum = dizi.getIzlenenBolum();
                this.bolumNotlari = new HashMap<>(dizi.getTumBolumNotlari());
                this.bolumPuanlari = new HashMap<>(dizi.getTumBolumPuanlari());
            } else {
                this.sezonBolumSayilari = null;
                this.izlenenBolum = null;
                this.bolumNotlari = null;
                this.bolumPuanlari = null;
            }

            this.onceki = onceki;
        }
    }

    public YiginTest(Icerik icerik) {
        if (icerik == null) {
            throw new IllegalArgumentException("İçerik null olamaz.");
        }

        this.icerik = icerik;
        this.tepe = null;
    }

    public void durumuKaydet() {
        tepe = new Durum(icerik, tepe);
    }

    public boolean geriAl() {
        if (tepe == null) {
            return false;
        }

        icerik.durumuGeriYukle(
                tepe.ad,
                tepe.tur,
                tepe.sure,
                tepe.izlendiMi,
                tepe.puan,
                tepe.izlemeDurumu
        );

        if (icerik instanceof Dizi && tepe.sezonBolumSayilari != null && tepe.izlenenBolum != null) {
            Dizi dizi = (Dizi) icerik;
            dizi.sezonBolumleriAyarla(tepe.sezonBolumSayilari, tepe.izlenenBolum);
            dizi.bolumNotlariniKopyala(tepe.bolumNotlari);
            dizi.bolumPuanlariniKopyala(tepe.bolumPuanlari);
        }

        tepe = tepe.onceki;
        return true;
    }

    public void gecmisiYazdir() {
        if (tepe == null) {
            System.out.println("Geri alınacak değişiklik yok.");
            return;
        }

        Durum gecici = tepe;
        int sira = 1;

        System.out.println("Değişiklik geçmişi (en son değişiklik önce):");

        while (gecici != null) {
            String bolumBilgisi = "";

            if (gecici.izlenenBolum != null && gecici.sezonBolumSayilari != null) {
                int toplam = 0;
                for (int b : gecici.sezonBolumSayilari) toplam += b;
                bolumBilgisi = ", bölüm: "
                        + gecici.izlenenBolum
                        + "/"
                        + toplam;
            }

            System.out.println(
                    sira + ". " + gecici.ad
                            + ", izlendi: " + gecici.izlendiMi
                            + ", durum: " + gecici.izlemeDurumu
                            + ", puan: " + gecici.puan
                            + bolumBilgisi
            );

            gecici = gecici.onceki;
            sira++;
        }
    }
}
