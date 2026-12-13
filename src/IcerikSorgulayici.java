import java.util.Locale;

// içerik dizileri üzerinde filtreleme ve ikili arama işlemlerini gerçekleştiren yardımcı sınıftır.
public class IcerikSorgulayici {
    private static final Locale TR = Locale.of("tr", "TR");

    public static Icerik[] sorgula(Icerik[] kaynak, SorguFiltresi filtre) {
        if (kaynak == null || kaynak.length == 0) {
            return new Icerik[0];
        }
        int say = 0;
        for (int i = 0; i < kaynak.length; i++) {
            if (filtre == null || filtre.uyuyorMu(kaynak[i])) say++;
        }
        Icerik[] sonuc = new Icerik[say];
        int k = 0;
        for (int i = 0; i < kaynak.length; i++) {
            if (filtre == null || filtre.uyuyorMu(kaynak[i])) sonuc[k++] = kaynak[i];
        }
        return sonuc;
    }

    public static int adaGoreIkiliArama(Icerik[] adaGoreSirali, String ad) {
        if (adaGoreSirali == null || adaGoreSirali.length == 0 || ad == null) {
            return -1;
        }
        Icerik[] siraliDizi = IcerikSiralayici.sirala(adaGoreSirali, SiralamaKriteri.AD, true);
        String aranan = ad.toLowerCase(TR);

        int sol = 0, sag = siraliDizi.length - 1;
        while (sol <= sag) {
            int orta = sol + (sag - sol) / 2;
            String mevcutAd = siraliDizi[orta].getAd() == null ? "" : siraliDizi[orta].getAd().toLowerCase(TR);
            int sonuc = mevcutAd.compareTo(aranan);
            if (sonuc == 0) return orta;
            if (sonuc < 0) sol = orta + 1;
            else sag = orta - 1;
        }
        return -1;
    }
}
