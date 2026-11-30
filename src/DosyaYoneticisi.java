import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DosyaYoneticisi {
    private static final String DOSYA_ADI = "arsiv_verileri.txt";

    public static void kaydet(DoublyLinkedList arsiv, IzlemePlaniKuyrugu kuyruk) {
        try (PrintWriter yazici = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(DOSYA_ADI), StandardCharsets.UTF_8))) {

            Icerik[] liste = arsiv.diziyeCevir();
            for (Icerik i : liste) {
                boolean kuyruktaMi = kuyruk.planda(i.getId());
                if (i instanceof Film) {
                    Film f = (Film) i;
                    yazici.println(String.join(";",
                            "FILM",
                            String.valueOf(f.getId()),
                            temizle(f.getAd()),
                            temizle(f.getTur()),
                            String.valueOf(f.getSure()),
                            temizle(f.getYonetmen()),
                            String.valueOf(f.isIzlendiMi()),
                            String.valueOf(f.getPuan()),
                            f.getDurum().name(),
                            String.valueOf(kuyruktaMi),
                            temizle(f.getAfisYolu()),
                            temizle(f.getYorum()),
                            String.valueOf(f.isFavoriMi())
                    ));
                } else if (i instanceof Dizi) {
                    Dizi d = (Dizi) i;
                    yazici.println(String.join(";",
                            "DIZI",
                            String.valueOf(d.getId()),
                            temizle(d.getAd()),
                            temizle(d.getTur()),
                            String.valueOf(d.getSure()),
                            String.valueOf(d.getToplamBolum()),
                            String.valueOf(d.getIzlenenBolum()),
                            String.valueOf(d.isIzlendiMi()),
                            String.valueOf(d.getPuan()),
                            d.getDurum().name(),
                            String.valueOf(kuyruktaMi),
                            temizle(d.getAfisYolu()),
                            temizle(d.getYorum()),
                            String.valueOf(d.isFavoriMi()),
                            bolumNotlariniKodla(d.getTumBolumNotlari())
                    ));
                }
            }
        } catch (IOException e) {
            System.err.println("dosya kaydetme hatası: " + e.getMessage());
        }
    }

    public static int yukle(DoublyLinkedList arsiv, IzlemePlaniKuyrugu kuyruk,
                            java.util.Map<Integer, YiginTest> yiginHaritasi) {
        File dosya = new File(DOSYA_ADI);
        if (!dosya.exists()) {
            return -1;
        }

        int enYuksekId = 0;
        try (BufferedReader okuyucu = new BufferedReader(new InputStreamReader(
                new FileInputStream(dosya), StandardCharsets.UTF_8))) {

            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) continue;
                String[] p = satir.split(";", -1);

                String tip = p[0];
                int id = Integer.parseInt(p[1]);
                String ad = p[2];
                String tur = p[3];
                int sure = Integer.parseInt(p[4]);

                if ("FILM".equals(tip) && p.length >= 10) {
                    String yonetmen = p[5];
                    boolean izlendiMi = Boolean.parseBoolean(p[6]);
                    double puan = Double.parseDouble(p[7]);
                    IzlemeDurumu durum = IzlemeDurumu.valueOf(p[8]);
                    boolean kuyruktaMi = Boolean.parseBoolean(p[9]);
                    String afisYolu = p.length >= 11 ? p[10] : "";
                    String yorum = p.length >= 12 ? geriGetir(p[11]) : "";
                    boolean favoriMi = p.length >= 13 && Boolean.parseBoolean(p[12]);

                    Film film = new Film(id, ad, tur, sure, yonetmen);
                    film.durumuGeriYukle(ad, tur, sure, izlendiMi, puan, durum);
                    film.setAfisYolu(afisYolu);
                    film.setYorum(yorum);
                    film.setFavoriMi(favoriMi);

                    arsiv.ekle(film);
                    yiginHaritasi.put(id, new YiginTest(film));
                    if (kuyruktaMi) kuyruk.sirayaEkle(film);

                } else if ("DIZI".equals(tip) && p.length >= 11) {
                    int toplamBolum = Integer.parseInt(p[5]);
                    int izlenenBolum = Integer.parseInt(p[6]);
                    boolean izlendiMi = Boolean.parseBoolean(p[7]);
                    double puan = Double.parseDouble(p[8]);
                    IzlemeDurumu durum = IzlemeDurumu.valueOf(p[9]);
                    boolean kuyruktaMi = Boolean.parseBoolean(p[10]);
                    String afisYolu = p.length >= 12 ? p[11] : "";
                    String yorum = p.length >= 13 ? geriGetir(p[12]) : "";
                    boolean favoriMi = p.length >= 14 && Boolean.parseBoolean(p[13]);

                    Dizi dizi = new Dizi(id, ad, tur, sure, toplamBolum);
                    dizi.durumuGeriYukle(ad, tur, sure, izlendiMi, puan, durum);
                    dizi.bolumDurumunuGeriYukle(toplamBolum, izlenenBolum);
                    dizi.setAfisYolu(afisYolu);
                    dizi.setYorum(yorum);
                    dizi.setFavoriMi(favoriMi);

                    if (p.length >= 15 && !p[14].isEmpty()) {
                        bolumNotlariniCoz(dizi, p[14]);
                    }

                    arsiv.ekle(dizi);
                    yiginHaritasi.put(id, new YiginTest(dizi));
                    if (kuyruktaMi) kuyruk.sirayaEkle(dizi);
                }

                if (id > enYuksekId) {
                    enYuksekId = id;
                }
            }
        } catch (Exception e) {
            System.err.println("dosya okuma hatası: " + e.getMessage());
        }
        return enYuksekId + 1;
    }

    private static String bolumNotlariniKodla(Map<Integer, String> notlar) {
        if (notlar == null || notlar.isEmpty()) return "";
        List<String> parcalar = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : notlar.entrySet()) {
            String temizMetin = temizle(entry.getValue()).replace("|", "/").replace(":", "-");
            parcalar.add(entry.getKey() + ":" + temizMetin);
        }
        return String.join("|", parcalar);
    }

    private static void bolumNotlariniCoz(Dizi dizi, String veri) {
        String[] kayitlar = veri.split("\\|");
        for (String kayit : kayitlar) {
            int ayirac = kayit.indexOf(':');
            if (ayirac > 0) {
                try {
                    int bolumNo = Integer.parseInt(kayit.substring(0, ayirac));
                    String metin = geriGetir(kayit.substring(ayirac + 1));
                    dizi.setBolumNotu(bolumNo, metin);
                } catch (NumberFormatException ignored) {}
            }
        }
    }

    private static String temizle(String metin) {
        if (metin == null) return "";
        return metin.replace(";", ",").replace("\n", "\\n").replace("\r", "");
    }

    private static String geriGetir(String metin) {
        if (metin == null) return "";
        return metin.replace("\\n", "\n");
    }
}
