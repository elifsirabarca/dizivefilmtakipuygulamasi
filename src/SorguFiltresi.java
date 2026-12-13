import java.util.Locale;

// kullanıcının belirlediği kriterlere göre içerikleri filtreleyen sorgu-filtre sınıfı.
public class SorguFiltresi {
    private static final Locale TR = Locale.of("tr", "TR");

    private String ad;
    private String tur;
    private IzlemeDurumu durum;
    private Integer maxKalanSure;

    public SorguFiltresi adIcerir(String ad) { this.ad = ad; return this; }
    public SorguFiltresi turEsit(String tur) { this.tur = tur; return this; }
    public SorguFiltresi durumEsit(IzlemeDurumu durum) { this.durum = durum; return this; }
    public SorguFiltresi maxKalanSure(int dakika) { this.maxKalanSure = dakika; return this; }

    public boolean uyuyorMu(Icerik i) {
        if (i == null) return false;
        if (ad != null) {
            String icerikAd = i.getAd();
            if (icerikAd == null || !icerikAd.toLowerCase(TR).contains(ad.toLowerCase(TR))) return false;
        }
        if (tur != null) {
            String icerikTur = i.getTur();
            if (icerikTur == null || !icerikTur.toLowerCase(TR).equals(tur.toLowerCase(TR))) return false;
        }
        if (durum != null && i.getDurum() != durum) return false;
        if (maxKalanSure != null && i.kalanSure() > maxKalanSure) return false;
        return true;
    }
}
