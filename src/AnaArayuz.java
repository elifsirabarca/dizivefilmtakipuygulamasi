import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.DoubleConsumer;

public class AnaArayuz extends JFrame {
    // RENK PALETİ
    private static final Color BG_TUVAL = new Color(17, 18, 21);         // #111215
    private static final Color BG_SIDEBAR = new Color(23, 25, 30);       // #17191E
    private static final Color BG_KART = new Color(29, 32, 38);          // #1D2026
    private static final Color BG_KART_HOVER = new Color(38, 42, 50);    // #262A32
    private static final Color BG_GIRIS = new Color(40, 44, 52);         // #282C34
    private static final Color KENARLIK = new Color(48, 53, 63);         // #30353F

    private static final Color YAZI_ANA = new Color(245, 245, 247);      // #F5F5F7
    private static final Color YAZI_IKINCIL = new Color(152, 160, 174);  // #98A0AE

    private static final Color KEHRIBAR = new Color(245, 176, 65);       // #F5B041
    private static final Color YILDIZ_BOS = new Color(65, 72, 85);       // #414855
    private static final Color YESIL = new Color(46, 204, 113);          // #2ECC71
    private static final Color MAVI = new Color(52, 152, 219);           // #3498DB
    private static final Color TURUNCU = new Color(230, 126, 34);        // #E67E22
    private static final Color KIRMIZI = new Color(231, 76, 60);         // #E74C3C
    private static final Color MOR = new Color(155, 89, 182);            // #9B59B6
    private static final Color FAVORI_KIRMIZI = new Color(239, 68, 68);  // #EF4444

    private static final String FONT_ANA = "Segoe UI";

    // VERİ YAPILARI
    private final DoublyLinkedList arsiv = new DoublyLinkedList();
    private final IzlemePlaniKuyrugu izlemeKuyrugu = new IzlemePlaniKuyrugu();
    private final Map<Integer, YiginTest> yiginHaritasi = new HashMap<>();

    private int siradakiId = 1;
    private Icerik seciliIcerik = null;
    private String aktifSekme = "TUMU";

    // ANA YERLEŞİM BİLEŞENLERİ
    private JPanel vitrinGridPanel;
    private JScrollPane vitrinScroll;
    private JLabel bolumBaslikEtiketi;
    private JLabel bolumAltEtiketi;
    private JLabel durumCubugu;
    private JLabel solIstatistikEtiketi;
    private final List<NavButon> navButonlari = new ArrayList<>();

    // ARAMA VE SIRALAMA
    private JTextField aramaAlani;
    private JComboBox<String> siralamaKutusu;

    // SAĞ DETAY ÇEKMECESİ BİLEŞENLERİ
    private JLabel detayAfisEtiketi;
    private JLabel detayBaslikEtiketi;
    private JLabel detayMetaEtiketi;
    private JLabel detayDurumEtiketi;
    private JProgressBar detayIlerlemeBari;
    private YildizPaneli yildizPaneli;
    private ModernButon detayFavBtn;
    private ModernButon detayKuyrukBtn;
    private ModernButon detayIlerletBtn;

    // NOT VE BÖLÜM NOTU BİLEŞENLERİ
    private JComboBox<String> bolumNotSecici;
    private CardLayout notKartLayout;
    private JPanel notIcerikKartlari;
    private JTextArea yorumAlani;
    private JLabel okunanNotEtiketi;
    private ModernButon notAksiyonBtn;
    private boolean notDuzenlemeModu = true;

    public AnaArayuz() {
        setTitle("Dizi ve Film Koleksiyonu");
        setSize(1380, 810);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_TUVAL);
        setLayout(new BorderLayout(0, 0));

        verileriBaslat();

        add(solMenuOlustur(), BorderLayout.WEST);
        add(ortaVitrinAlaniOlustur(), BorderLayout.CENTER);
        add(sagDetayCekmecesiOlustur(), BorderLayout.EAST);

        vitriniYenile();
        if (arsiv.getBoyut() > 0) {
            icerikSec(arsiv.diziyeCevir()[0]);
        }
    }

    private void verileriBaslat() {
        int sonraki = DosyaYoneticisi.yukle(arsiv, izlemeKuyrugu, yiginHaritasi);
        if (sonraki == -1) {
            ornekVerileriYukle();
            DosyaYoneticisi.kaydet(arsiv, izlemeKuyrugu);
        } else {
            siradakiId = sonraki;
        }
    }

    private void ornekVerileriYukle() {
        Film f1 = new Film(siradakiId++, "Saiyaara", "Romantik / Drama", 156, "Mohit Suri");
        f1.setFavoriMi(true);
        arsiveEkleVeYiginKur(f1);

        Dizi d1 = new Dizi(siradakiId++, "Zanjeerain", "Romantik / Drama", 0, 39);
        d1.bolumIzle(12);
        d1.setPuan(8.0); // 4.0 yıldız
        d1.setBolumNotu(1, "İlk bölümdeki tanışma sahnesi çok doğal ilerledi.");
        arsiveEkleVeYiginKur(d1);

        Film f2 = new Film(siradakiId++, "Inception", "Bilim Kurgu", 148, "Christopher Nolan");
        f2.izlendiIsaretle(true);
        f2.setPuan(9.0); // 4.5 yıldız
        f2.setFavoriMi(true);
        f2.setYorum("Rüya katmanları kurgusu ve Hans Zimmer müzikleri her izlemede ayrı detay yakalatıyor.");
        arsiveEkleVeYiginKur(f2);

        Dizi d2 = new Dizi(siradakiId++, "Dark", "Gerilim / Bilim Kurgu", 0, 26);
        d2.bolumIzle(10);
        d2.setPuan(8.5); // 4.5 yıldız
        arsiveEkleVeYiginKur(d2);

        izlemeKuyrugu.sirayaEkle(f1);
        izlemeKuyrugu.sirayaEkle(d1);
    }

    private void arsiveEkleVeYiginKur(Icerik icerik) {
        arsiv.ekle(icerik);
        yiginHaritasi.put(icerik.getId(), new YiginTest(icerik));
    }

    private void degisiklikleriKaydet() {
        DosyaYoneticisi.kaydet(arsiv, izlemeKuyrugu);
        istatistikleriGuncelle();
    }

    // 1. SOL DİKEY NAVİGASYON ŞERİDİ
    private JPanel solMenuOlustur() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 12));
        sidebar.setPreferredSize(new Dimension(235, 0));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, KENARLIK),
                new EmptyBorder(18, 14, 14, 14)
        ));

        ModernButon yeniEkleBtn = new ModernButon("+ Yeni Yapım Ekle", KEHRIBAR, new Color(17, 18, 21));
        yeniEkleBtn.setFont(new Font(FONT_ANA, Font.BOLD, 13));
        yeniEkleBtn.setPreferredSize(new Dimension(0, 40));
        yeniEkleBtn.addActionListener(e -> yeniIcerikPenceresiAc());

        JPanel menuListesi = new JPanel();
        menuListesi.setLayout(new BoxLayout(menuListesi, BoxLayout.Y_AXIS));
        menuListesi.setBackground(BG_SIDEBAR);
        menuListesi.setBorder(new EmptyBorder(10, 0, 0, 0));

        menuListesi.add(kategoriBasligi("Koleksiyon"));
        menuListesi.add(navButonuEkle("Tüm Koleksiyon", "TUMU", true));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Favorilerim", "FAVORI", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("İzleme Sırası (Queue)", "KUYRUK", false));

        menuListesi.add(Box.createVerticalStrut(12));
        menuListesi.add(kategoriBasligi("İzleme Durumu"));
        menuListesi.add(navButonuEkle("İzlenecekler", "IZLENECEK", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("İzleniyor", "IZLENIYOR", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Tamamlananlar", "TAMAMLANDI", false));

        menuListesi.add(Box.createVerticalStrut(12));
        menuListesi.add(kategoriBasligi("Türler"));
        menuListesi.add(navButonuEkle("Filmler", "FILM", false));
        menuListesi.add(Box.createVerticalStrut(3));
        menuListesi.add(navButonuEkle("Diziler", "DIZI", false));

        JPanel ozetKart = new JPanel(new BorderLayout());
        ozetKart.setBackground(BG_KART);
        ozetKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK, 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        solIstatistikEtiketi = new JLabel();
        solIstatistikEtiketi.setForeground(YAZI_ANA);
        solIstatistikEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        ozetKart.add(solIstatistikEtiketi, BorderLayout.CENTER);

        JPanel ustVeOrta = new JPanel(new BorderLayout());
        ustVeOrta.setBackground(BG_SIDEBAR);
        ustVeOrta.add(yeniEkleBtn, BorderLayout.NORTH);
        ustVeOrta.add(menuListesi, BorderLayout.CENTER);

        sidebar.add(ustVeOrta, BorderLayout.CENTER);
        sidebar.add(ozetKart, BorderLayout.SOUTH);

        istatistikleriGuncelle();
        return sidebar;
    }

    private JLabel kategoriBasligi(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setForeground(YAZI_IKINCIL);
        lbl.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        lbl.setBorder(new EmptyBorder(0, 10, 6, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private NavButon navButonuEkle(String metin, String sekmeKodu, boolean seciliBaslasin) {
        NavButon btn = new NavButon(metin, sekmeKodu, seciliBaslasin);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btn.addActionListener(e -> {
            aktifSekme = sekmeKodu;
            for (NavButon nb : navButonlari) {
                nb.setAktif(nb == btn);
            }
            vitriniYenile();
        });
        navButonlari.add(btn);
        return btn;
    }

    // 2. ORTA POSTER GALERİSİ ALANI
    private JPanel ortaVitrinAlaniOlustur() {
        JPanel orta = new JPanel(new BorderLayout(0, 14));
        orta.setBackground(BG_TUVAL);
        orta.setBorder(new EmptyBorder(18, 22, 14, 22));

        JPanel ustBar = new JPanel(new BorderLayout(12, 0));
        ustBar.setBackground(BG_TUVAL);

        JPanel solBasliklar = new JPanel(new GridLayout(2, 1, 0, 2));
        solBasliklar.setBackground(BG_TUVAL);

        bolumBaslikEtiketi = new JLabel("Tüm Koleksiyon");
        bolumBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 22));
        bolumBaslikEtiketi.setForeground(YAZI_ANA);

        bolumAltEtiketi = new JLabel("Çift yönlü bağlı listedeki tüm yapımlar");
        bolumAltEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        bolumAltEtiketi.setForeground(YAZI_IKINCIL);

        solBasliklar.add(bolumBaslikEtiketi);
        solBasliklar.add(bolumAltEtiketi);

        JPanel sagAramaBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        sagAramaBar.setBackground(BG_TUVAL);

        aramaAlani = koyuTextFieldOlustur(13);
        aramaAlani.addActionListener(e -> filtreUygula());

        siralamaKutusu = koyuComboBoxOlustur(new String[]{
                "Sıralama: Varsayılan",
                "Ada Göre (A-Z)",
                "Süre (Artan)",
                "Süre (Azalan)",
                "İlerleme (Azalan)"
        });
        siralamaKutusu.addActionListener(e -> vitriniYenile());

        ModernButon araBtn = new ModernButon("Filtrele", BG_GIRIS, YAZI_ANA);
        araBtn.addActionListener(e -> filtreUygula());

        ModernButon temizleBtn = new ModernButon("Temizle", BG_GIRIS, YAZI_IKINCIL);
        temizleBtn.addActionListener(e -> {
            aramaAlani.setText("");
            siralamaKutusu.setSelectedIndex(0);
            vitriniYenile();
            bilgiVer("Filtre temizlendi, tüm yapımlar gösteriliyor.");
        });

        ModernButon binaryBtn = new ModernButon("Tam Ad (Binary)", new Color(41, 98, 255), Color.WHITE);
        binaryBtn.addActionListener(e -> ikiliAramaYap());

        sagAramaBar.add(aramaAlani);
        sagAramaBar.add(siralamaKutusu);
        sagAramaBar.add(araBtn);
        sagAramaBar.add(temizleBtn);
        sagAramaBar.add(binaryBtn);

        ustBar.add(solBasliklar, BorderLayout.WEST);
        ustBar.add(sagAramaBar, BorderLayout.EAST);

        vitrinGridPanel = new JPanel(new GridLayout(0, 3, 16, 16));
        vitrinGridPanel.setBackground(BG_TUVAL);

        JPanel gridSarmalayici = new JPanel(new BorderLayout());
        gridSarmalayici.setBackground(BG_TUVAL);
        gridSarmalayici.add(vitrinGridPanel, BorderLayout.NORTH);

        vitrinScroll = new JScrollPane(gridSarmalayici);
        vitrinScroll.setBorder(null);
        vitrinScroll.getViewport().setBackground(BG_TUVAL);
        vitrinScroll.getVerticalScrollBar().setUnitIncrement(16);

        durumCubugu = new JLabel("Hazır - Veriler arsiv_verileri.txt dosyasına otomatik kaydedilir.");
        durumCubugu.setForeground(YAZI_IKINCIL);
        durumCubugu.setFont(new Font(FONT_ANA, Font.PLAIN, 12));

        orta.add(ustBar, BorderLayout.NORTH);
        orta.add(vitrinScroll, BorderLayout.CENTER);
        orta.add(durumCubugu, BorderLayout.SOUTH);
        return orta;
    }

    // 3. SAĞ DETAY ÇEKMECESİ
    private JPanel sagDetayCekmecesiOlustur() {
        JPanel cekmece = new JPanel(new BorderLayout(0, 12));
        cekmece.setPreferredSize(new Dimension(325, 0));
        cekmece.setBackground(BG_SIDEBAR);
        cekmece.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, KENARLIK),
                new EmptyBorder(18, 16, 16, 16)
        ));

        JPanel ustBilgi = new JPanel(new BorderLayout(12, 0));
        ustBilgi.setBackground(BG_SIDEBAR);

        JPanel afisKutu = new JPanel(new BorderLayout(0, 6));
        afisKutu.setBackground(BG_SIDEBAR);

        detayAfisEtiketi = new JLabel("", SwingConstants.CENTER);
        detayAfisEtiketi.setPreferredSize(new Dimension(105, 152));
        detayAfisEtiketi.setBorder(new LineBorder(KENARLIK, 1));
        detayAfisEtiketi.setOpaque(true);
        detayAfisEtiketi.setBackground(BG_TUVAL);

        ModernButon afisSecBtn = new ModernButon("Afiş Seç", BG_GIRIS, YAZI_ANA);
        afisSecBtn.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        afisSecBtn.addActionListener(e -> afisSecVeYukle());

        afisKutu.add(detayAfisEtiketi, BorderLayout.CENTER);
        afisKutu.add(afisSecBtn, BorderLayout.SOUTH);

        JPanel metinBilgi = new JPanel();
        metinBilgi.setLayout(new BoxLayout(metinBilgi, BoxLayout.Y_AXIS));
        metinBilgi.setBackground(BG_SIDEBAR);

        detayBaslikEtiketi = new JLabel("Seçim Yok");
        detayBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 17));
        detayBaslikEtiketi.setForeground(YAZI_ANA);

        detayMetaEtiketi = new JLabel("<html>Koleksiyondan bir karta tıklayın</html>");
        detayMetaEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        detayMetaEtiketi.setForeground(YAZI_IKINCIL);

        detayDurumEtiketi = new JLabel("");
        detayDurumEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        detayDurumEtiketi.setForeground(KEHRIBAR);

        detayIlerlemeBari = new JProgressBar(0, 100);
        detayIlerlemeBari.setPreferredSize(new Dimension(150, 6));
        detayIlerlemeBari.setMaximumSize(new Dimension(175, 6));
        detayIlerlemeBari.setBackground(BG_GIRIS);
        detayIlerlemeBari.setForeground(KEHRIBAR);
        detayIlerlemeBari.setBorderPainted(false);

        JLabel puanEtiket = new JLabel("Puanla (Sol: Yarım, Sağ: Tam)");
        puanEtiket.setFont(new Font(FONT_ANA, Font.PLAIN, 10));
        puanEtiket.setForeground(YAZI_IKINCIL);

        yildizPaneli = new YildizPaneli(20, secilenYildiz -> {
            if (seciliIcerik == null) return;
            yiginHaritasi.computeIfAbsent(seciliIcerik.getId(), k -> new YiginTest(seciliIcerik)).durumuKaydet();
            double yeniPuan = secilenYildiz * 2.0;
            seciliIcerik.setPuan(yeniPuan);
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            String yildizStr = (secilenYildiz % 1 == 0) ? String.valueOf((int) secilenYildiz) : String.valueOf(secilenYildiz);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" için " + yildizStr + " yıldız (" + yeniPuan + "/10) verildi.");
        });
        yildizPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);

        metinBilgi.add(detayBaslikEtiketi);
        metinBilgi.add(Box.createVerticalStrut(4));
        metinBilgi.add(detayMetaEtiketi);
        metinBilgi.add(Box.createVerticalStrut(8));
        metinBilgi.add(detayDurumEtiketi);
        metinBilgi.add(Box.createVerticalStrut(5));
        metinBilgi.add(detayIlerlemeBari);
        metinBilgi.add(Box.createVerticalStrut(10));
        metinBilgi.add(puanEtiket);
        metinBilgi.add(Box.createVerticalStrut(3));
        metinBilgi.add(yildizPaneli);

        ustBilgi.add(afisKutu, BorderLayout.WEST);
        ustBilgi.add(metinBilgi, BorderLayout.CENTER);

        // Hızlı Aksiyon Butonları
        JPanel aksiyonGrid = new JPanel(new GridLayout(3, 2, 8, 8));
        aksiyonGrid.setBackground(BG_SIDEBAR);

        detayIlerletBtn = new ModernButon("İlerlet", new Color(39, 174, 96), Color.WHITE);
        detayFavBtn = new ModernButon("Favoriye Ekle", FAVORI_KIRMIZI, Color.WHITE);
        detayKuyrukBtn = new ModernButon("Sıraya Al", MAVI, Color.WHITE);
        ModernButon duzenleBtn = new ModernButon("Düzenle", BG_GIRIS, YAZI_ANA);
        ModernButon geriAlBtn = new ModernButon("Geri Al", TURUNCU, Color.WHITE);
        ModernButon puanSifirlaBtn = new ModernButon("Puanı Sıfırla", BG_GIRIS, YAZI_IKINCIL);

        detayIlerletBtn.addActionListener(e -> seciliIcerigiIlerlet());
        detayFavBtn.addActionListener(e -> seciliIcerigiFavorile());
        detayKuyrukBtn.addActionListener(e -> seciliKuyrukDurumuDegistir());
        duzenleBtn.addActionListener(e -> seciliIcerigiDuzenle());
        geriAlBtn.addActionListener(e -> seciliIcerigiGeriAl());
        puanSifirlaBtn.addActionListener(e -> {
            if (seciliIcerik == null) return;
            yiginHaritasi.computeIfAbsent(seciliIcerik.getId(), k -> new YiginTest(seciliIcerik)).durumuKaydet();
            seciliIcerik.setPuan(0.0);
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" puanı sıfırlandı.");
        });

        aksiyonGrid.add(detayIlerletBtn);
        aksiyonGrid.add(detayFavBtn);
        aksiyonGrid.add(detayKuyrukBtn);
        aksiyonGrid.add(duzenleBtn);
        aksiyonGrid.add(geriAlBtn);
        aksiyonGrid.add(puanSifirlaBtn);

        // İZLEME NOTU BÖLÜMÜ
        JPanel gunlukKapsayici = new JPanel(new BorderLayout(0, 6));
        gunlukKapsayici.setBackground(BG_SIDEBAR);
        gunlukKapsayici.setBorder(new EmptyBorder(2, 0, 0, 0));

        JPanel notUstBar = new JPanel(new BorderLayout(6, 0));
        notUstBar.setBackground(BG_SIDEBAR);

        JLabel gunlukBaslik = new JLabel("İzleme Notu");
        gunlukBaslik.setForeground(YAZI_IKINCIL);
        gunlukBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 11));

        bolumNotSecici = koyuComboBoxOlustur(new String[]{"Genel Not"});
        bolumNotSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        bolumNotSecici.setVisible(false);
        bolumNotSecici.addActionListener(e -> seciliBolumNotunuYukle());

        notUstBar.add(gunlukBaslik, BorderLayout.WEST);
        notUstBar.add(bolumNotSecici, BorderLayout.EAST);

        yorumAlani = new JTextArea(4, 20);
        yorumAlani.setLineWrap(true);
        yorumAlani.setWrapStyleWord(true);
        yorumAlani.setBackground(BG_TUVAL);
        yorumAlani.setForeground(YAZI_ANA);
        yorumAlani.setCaretColor(KEHRIBAR);
        yorumAlani.setFont(new Font(FONT_ANA, Font.PLAIN, 12));

        JScrollPane yazmaScroll = new JScrollPane(yorumAlani);
        yazmaScroll.setBackground(BG_TUVAL);
        yazmaScroll.getViewport().setBackground(BG_TUVAL);
        yazmaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        yazmaScroll.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(6, 8, 6, 8)));

        JPanel okumaKarti = new JPanel(new BorderLayout());
        okumaKarti.setBackground(BG_KART);
        okumaKarti.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(8, 10, 8, 10)));

        okunanNotEtiketi = new JLabel();
        okunanNotEtiketi.setForeground(YAZI_ANA);
        okunanNotEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        okunanNotEtiketi.setVerticalAlignment(SwingConstants.TOP);

        JScrollPane okumaScroll = new JScrollPane(okunanNotEtiketi);
        okumaScroll.setBorder(null);
        okumaScroll.getViewport().setBackground(BG_KART);
        okumaScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        okumaKarti.add(okumaScroll, BorderLayout.CENTER);

        notKartLayout = new CardLayout();
        notIcerikKartlari = new JPanel(notKartLayout);
        notIcerikKartlari.setPreferredSize(new Dimension(0, 96));
        notIcerikKartlari.add(yazmaScroll, "YAZMA");
        notIcerikKartlari.add(okumaKarti, "OKUMA");

        notAksiyonBtn = new ModernButon("Notu Kaydet", MOR, Color.WHITE);
        notAksiyonBtn.addActionListener(e -> notButonunaTiklandi());

        gunlukKapsayici.add(notUstBar, BorderLayout.NORTH);
        gunlukKapsayici.add(notIcerikKartlari, BorderLayout.CENTER);
        gunlukKapsayici.add(notAksiyonBtn, BorderLayout.SOUTH);

        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));
        ustBlok.setBackground(BG_SIDEBAR);

        ustBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksiyonGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        gunlukKapsayici.setAlignmentX(Component.LEFT_ALIGNMENT);

        ustBlok.add(ustBilgi);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(aksiyonGrid);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(gunlukKapsayici);

        ModernButon silBtn = new ModernButon("Arşivden Sil", KIRMIZI, Color.WHITE);
        silBtn.addActionListener(e -> seciliIcerigiSil());

        cekmece.add(ustBlok, BorderLayout.NORTH);
        cekmece.add(silBtn, BorderLayout.SOUTH);
        return cekmece;
    }

    // NOT KUTUSU MOD YÖNETİMİ VE BÖLÜM NOTLARI
    private void notButonunaTiklandi() {
        if (seciliIcerik == null) return;

        if (notDuzenlemeModu) {
            String yazilan = yorumAlani.getText().trim();
            int seciliIndeks = bolumNotSecici.isVisible() ? bolumNotSecici.getSelectedIndex() : 0;

            if (seciliIndeks == 0) {
                seciliIcerik.setYorum(yazilan);
            } else if (seciliIcerik instanceof Dizi) {
                ((Dizi) seciliIcerik).setBolumNotu(seciliIndeks, yazilan);
            }
            degisiklikleriKaydet();

            if (yazilan.isEmpty()) {
                notModunuAyarla(true, "");
            } else {
                notModunuAyarla(false, yazilan);
            }
            bilgiVer("\"" + seciliIcerik.getAd() + "\" notu kaydedildi.");
        } else {
            String mevcutMetin = mevcutSeciliNotuGetir();
            notModunuAyarla(true, mevcutMetin);
            yorumAlani.requestFocusInWindow();
        }
    }

    private String mevcutSeciliNotuGetir() {
        if (seciliIcerik == null) return "";
        int seciliIndeks = bolumNotSecici.isVisible() ? bolumNotSecici.getSelectedIndex() : 0;
        if (seciliIndeks == 0) {
            String y = seciliIcerik.getYorum();
            return (y == null || y.trim().equals("-") || y.trim().equals(".")) ? "" : y.trim();
        } else if (seciliIcerik instanceof Dizi) {
            return ((Dizi) seciliIcerik).getBolumNotu(seciliIndeks);
        }
        return "";
    }

    private void seciliBolumNotunuYukle() {
        String metin = mevcutSeciliNotuGetir();
        if (metin.isEmpty()) {
            notModunuAyarla(true, "");
        } else {
            notModunuAyarla(false, metin);
        }
    }

    private void notModunuAyarla(boolean duzenlemeAcik, String metin) {
        this.notDuzenlemeModu = duzenlemeAcik;
        if (duzenlemeAcik) {
            yorumAlani.setText(metin);
            notKartLayout.show(notIcerikKartlari, "YAZMA");
            notAksiyonBtn.setText("Notu Kaydet");
            notAksiyonBtn.setRenkler(MOR, Color.WHITE);
        } else {
            String htmlMetin = "<html><body style='width:200px;'>" + metin.replace("\n", "<br>") + "</body></html>";
            okunanNotEtiketi.setText(htmlMetin);
            notKartLayout.show(notIcerikKartlari, "OKUMA");
            notAksiyonBtn.setText("Notu Düzenle");
            notAksiyonBtn.setRenkler(BG_GIRIS, YAZI_ANA);
        }
    }

    // VİTRİN KARTLARINI OLUŞTURMA VE GÜNCELLEME
    private void vitriniYenile() {
        Icerik[] liste = arsiv.diziyeCevir();

        SorguFiltresi filtre = new SorguFiltresi();
        String aranan = aramaAlani != null ? aramaAlani.getText().trim() : "";
        if (!aranan.isEmpty()) {
            filtre.adIcerir(aranan);
        }
        Icerik[] sonuc = IcerikSorgulayici.sorgula(liste, filtre);

        List<Icerik> suzulmus = new ArrayList<>();
        for (Icerik i : sonuc) {
            if ("FAVORI".equals(aktifSekme) && !i.isFavoriMi()) continue;
            if ("KUYRUK".equals(aktifSekme) && !izlemeKuyrugu.planda(i.getId())) continue;
            if ("IZLENECEK".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.IZLENECEK) continue;
            if ("IZLENIYOR".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.IZLENIYOR) continue;
            if ("TAMAMLANDI".equals(aktifSekme) && i.getDurum() != IzlemeDurumu.TAMAMLANDI) continue;
            if ("FILM".equals(aktifSekme) && !(i instanceof Film)) continue;
            if ("DIZI".equals(aktifSekme) && !(i instanceof Dizi)) continue;
            suzulmus.add(i);
        }
        Icerik[] sonDizi = suzulmus.toArray(new Icerik[0]);

        int siralaSecim = siralamaKutusu != null ? siralamaKutusu.getSelectedIndex() : 0;
        if (siralaSecim == 1) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.AD, true);
        } else if (siralaSecim == 2) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, true);
        } else if (siralaSecim == 3) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, false);
        } else if (siralaSecim == 4) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.TAMAMLANMA, false);
        }

        switch (aktifSekme) {
            case "FAVORI":
                bolumBaslikEtiketi.setText("Favorilerim");
                bolumAltEtiketi.setText("Favori olarak işaretlediğin yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "KUYRUK":
                bolumBaslikEtiketi.setText("İzleme Sırası (Queue - FIFO)");
                bolumAltEtiketi.setText("İzlenip tamamlanan yapımlar bu sıradan otomatik düşer (" + sonDizi.length + " kayıt)");
                break;
            case "IZLENECEK":
                bolumBaslikEtiketi.setText("İzlenecekler");
                bolumAltEtiketi.setText("Henüz başlanmamış yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "IZLENIYOR":
                bolumBaslikEtiketi.setText("İzleniyor");
                bolumAltEtiketi.setText("Devam etmekte olan diziler ve yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "TAMAMLANDI":
                bolumBaslikEtiketi.setText("Tamamlananlar");
                bolumAltEtiketi.setText("İzlenip bitirilen tüm yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "FILM":
                bolumBaslikEtiketi.setText("Filmler");
                bolumAltEtiketi.setText("Koleksiyondaki sinema filmleri (" + sonDizi.length + " kayıt)");
                break;
            case "DIZI":
                bolumBaslikEtiketi.setText("Diziler");
                bolumAltEtiketi.setText("Bölüm bazlı takip edilen diziler (" + sonDizi.length + " kayıt)");
                break;
            default:
                bolumBaslikEtiketi.setText("Tüm Koleksiyon");
                bolumAltEtiketi.setText("Çift yönlü bağlı listedeki tüm yapımlar (" + sonDizi.length + " kayıt)");
                break;
        }

        vitrinGridPanel.removeAll();
        int kuyrukSira = 1;
        for (Icerik icerik : sonDizi) {
            int siraNo = "KUYRUK".equals(aktifSekme) ? kuyrukSira++ : -1;
            vitrinGridPanel.add(posterKartiOlustur(icerik, siraNo));
        }

        vitrinGridPanel.revalidate();
        vitrinGridPanel.repaint();
    }

    private JPanel posterKartiOlustur(Icerik icerik, int kuyrukSiraNo) {
        boolean seciliMi = (seciliIcerik != null && seciliIcerik.getId() == icerik.getId());
        boolean filmMi = icerik instanceof Film;

        JPanel kart = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(seciliMi ? KEHRIBAR : KENARLIK);
                g2.setStroke(new BasicStroke(seciliMi ? 2f : 1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        kart.setOpaque(false);
        kart.setBackground(seciliMi ? BG_KART_HOVER : BG_KART);
        kart.setBorder(new EmptyBorder(12, 12, 12, 12));
        kart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        kart.setPreferredSize(new Dimension(0, 154));

        JLabel miniPoster = new JLabel("", SwingConstants.CENTER);
        miniPoster.setPreferredSize(new Dimension(88, 128));
        miniPoster.setOpaque(true);
        miniPoster.setBorder(new LineBorder(KENARLIK, 1));

        String afisYol = icerik.getAfisYolu();
        if (afisYol != null && !afisYol.isEmpty() && new File(afisYol).exists()) {
            ImageIcon ham = new ImageIcon(afisYol);
            Image olcekli = ham.getImage().getScaledInstance(88, 128, Image.SCALE_SMOOTH);
            miniPoster.setIcon(new ImageIcon(olcekli));
        } else {
            Color[] kapakRenkleri = {
                    new Color(62, 44, 65),
                    new Color(38, 60, 74),
                    new Color(74, 52, 38),
                    new Color(44, 68, 56),
                    new Color(68, 44, 52)
            };
            miniPoster.setBackground(kapakRenkleri[icerik.getId() % kapakRenkleri.length]);
            miniPoster.setForeground(YAZI_ANA);
            miniPoster.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            String kisaAd = icerik.getAd().length() > 14 ? icerik.getAd().substring(0, 13) + "..." : icerik.getAd();
            miniPoster.setText("<html><center><span style='font-size:9px;color:#98A0AE;'>" + (filmMi ? "Film" : "Dizi") + "</span><br><br>" + kisaAd + "</center></html>");
        }

        JPanel icerikBilgi = new JPanel();
        icerikBilgi.setLayout(new BoxLayout(icerikBilgi, BoxLayout.Y_AXIS));
        icerikBilgi.setOpaque(false);

        JPanel ustRozetSatiri = new JPanel(new BorderLayout());
        ustRozetSatiri.setOpaque(false);
        ustRozetSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        ustRozetSatiri.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        JPanel solTipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        solTipPanel.setOpaque(false);

        if (kuyrukSiraNo > 0) {
            JLabel siraLbl = new JLabel("#" + kuyrukSiraNo + " Sırada");
            siraLbl.setForeground(MAVI);
            siraLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
            solTipPanel.add(siraLbl);
        }

        JLabel tipLbl = new JLabel(filmMi ? "Film" : "Dizi");
        tipLbl.setForeground(YAZI_IKINCIL);
        tipLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        solTipPanel.add(tipLbl);

        ustRozetSatiri.add(solTipPanel, BorderLayout.WEST);
        if (icerik.isFavoriMi()) {
            ustRozetSatiri.add(new KalpIkonu(14, FAVORI_KIRMIZI), BorderLayout.EAST);
        }

        JLabel adLbl = new JLabel(icerik.getAd());
        adLbl.setForeground(YAZI_ANA);
        adLbl.setFont(new Font(FONT_ANA, Font.BOLD, 15));
        adLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        String altSatirMetni = filmMi
                ? ((Film) icerik).getYonetmen()
                : ((Dizi) icerik).getIzlenenBolum() + "/" + ((Dizi) icerik).getToplamBolum() + " Bölüm";
        String sureBilgisi = icerik.toplamSure() > 0 ? " - " + icerik.toplamSure() + " dk" : "";
        JLabel altLbl = new JLabel(altSatirMetni + sureBilgisi);
        altLbl.setForeground(YAZI_IKINCIL);
        altLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        altLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel altRozet = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        altRozet.setOpaque(false);
        altRozet.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (icerik.getPuan() > 0) {
            double yildizDegeri = Math.round(icerik.getPuan()) / 2.0; // 0.5'lik adımlarla tam/yarım yıldız
            altRozet.add(new MiniYildizSeridi(yildizDegeri, 12));
        }

        JLabel durumLbl = new JLabel();
        durumLbl.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        if (icerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            durumLbl.setForeground(YESIL);
            durumLbl.setText("Tamamlandı");
        } else if (icerik.getDurum() == IzlemeDurumu.IZLENIYOR) {
            durumLbl.setForeground(KEHRIBAR);
            durumLbl.setText("İzleniyor");
        } else {
            durumLbl.setForeground(MAVI);
            durumLbl.setText("İzlenecek");
        }
        altRozet.add(durumLbl);

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) icerik.tamamlanmaOrani());
        bar.setPreferredSize(new Dimension(120, 5));
        bar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));
        bar.setBackground(BG_GIRIS);
        bar.setForeground(icerik.getDurum() == IzlemeDurumu.TAMAMLANDI ? YESIL : KEHRIBAR);
        bar.setBorderPainted(false);
        bar.setAlignmentX(Component.LEFT_ALIGNMENT);

        icerikBilgi.add(ustRozetSatiri);
        icerikBilgi.add(Box.createVerticalStrut(4));
        icerikBilgi.add(adLbl);
        icerikBilgi.add(Box.createVerticalStrut(3));
        icerikBilgi.add(altLbl);
        icerikBilgi.add(Box.createVerticalGlue());
        icerikBilgi.add(altRozet);
        icerikBilgi.add(Box.createVerticalStrut(6));
        icerikBilgi.add(bar);

        kart.add(miniPoster, BorderLayout.WEST);
        kart.add(icerikBilgi, BorderLayout.CENTER);

        kart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!seciliMi) {
                    kart.setBackground(BG_KART_HOVER);
                    kart.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!seciliMi) {
                    kart.setBackground(BG_KART);
                    kart.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                icerikSec(icerik);
            }
        });

        return kart;
    }

    // SAĞ ÇEKMECEYİ SEÇİLİ İÇERİĞE GÖRE DOLDURMA
    private void icerikSec(Icerik icerik) {
        this.seciliIcerik = icerik;
        vitriniYenile();

        if (icerik == null) {
            detayBaslikEtiketi.setText("Seçim Yok");
            detayMetaEtiketi.setText("Koleksiyondan bir karta tıklayın");
            detayDurumEtiketi.setText("");
            detayIlerlemeBari.setValue(0);
            yildizPaneli.setYildizDegeri(0.0);
            detayAfisEtiketi.setIcon(null);
            detayAfisEtiketi.setText("Afiş Yok");
            bolumNotSecici.setVisible(false);
            notModunuAyarla(true, "");
            return;
        }

        detayBaslikEtiketi.setText(icerik.getAd());
        boolean filmMi = icerik instanceof Film;
        String sureSatiri = icerik.toplamSure() > 0 ? "<br>Süre: " + icerik.toplamSure() + " dk" : "";
        String favSatiri = icerik.isFavoriMi() ? "<br><span style='color:#EF4444;'>Favorilerde</span>" : "";
        String detay = filmMi
                ? "<html>" + icerik.getTur() + "<br>Yönetmen: " + ((Film) icerik).getYonetmen() + sureSatiri + favSatiri + "</html>"
                : "<html>" + icerik.getTur() + "<br>Bölüm: " + ((Dizi) icerik).getIzlenenBolum() + "/" + ((Dizi) icerik).getToplamBolum() + sureSatiri + favSatiri + "</html>";
        detayMetaEtiketi.setText(detay);

        String durumMetin = icerik.getDurum() == IzlemeDurumu.TAMAMLANDI ? "Tamamlandı"
                : (icerik.getDurum() == IzlemeDurumu.IZLENIYOR ? "İzleniyor" : "İzlenecek");
        double yildizDegeri = icerik.getPuan() > 0 ? Math.round(icerik.getPuan()) / 2.0 : 0.0;
        String yildizYazi = (yildizDegeri % 1 == 0) ? String.valueOf((int) yildizDegeri) : String.valueOf(yildizDegeri);
        String puanMetin = yildizDegeri > 0 ? "  -  " + yildizYazi + " Yıldız" : "";
        detayDurumEtiketi.setText(durumMetin + puanMetin);
        detayIlerlemeBari.setValue((int) icerik.tamamlanmaOrani());

        yildizPaneli.setYildizDegeri(yildizDegeri);

        if (!filmMi) {
            Dizi d = (Dizi) icerik;
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("Genel Not");
            for (int b = 1; b <= d.getToplamBolum(); b++) {
                String notVarmiIsareti = !d.getBolumNotu(b).isEmpty() ? " (Notlu)" : "";
                model.addElement(b + ". Bölüm" + notVarmiIsareti);
            }
            bolumNotSecici.setModel(model);
            bolumNotSecici.setVisible(true);
        } else {
            bolumNotSecici.setVisible(false);
        }

        seciliBolumNotunuYukle();

        detayIlerletBtn.setText(filmMi ? (icerik.isIzlendiMi() ? "İzlenmedi Yap" : "İzlendi Yap") : "+1 Bölüm");
        detayFavBtn.setText(icerik.isFavoriMi() ? "Favoriden Çıkar" : "Favoriye Ekle");
        detayKuyrukBtn.setText(izlemeKuyrugu.planda(icerik.getId()) ? "Sıradan Çıkar" : "Sıraya Al");

        String yol = icerik.getAfisYolu();
        if (yol != null && !yol.isEmpty() && new File(yol).exists()) {
            ImageIcon ham = new ImageIcon(yol);
            Image olcekli = ham.getImage().getScaledInstance(105, 152, Image.SCALE_SMOOTH);
            detayAfisEtiketi.setText("");
            detayAfisEtiketi.setIcon(new ImageIcon(olcekli));
        } else {
            detayAfisEtiketi.setIcon(null);
            detayAfisEtiketi.setForeground(YAZI_IKINCIL);
            detayAfisEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
            detayAfisEtiketi.setText("<html><center>Afiş<br>Yok</center></html>");
        }
    }

    // YENİ YAPIM EKLEME
    private void yeniIcerikPenceresiAc() {
        JComboBox<String> tipSec = new JComboBox<>(new String[]{"Film", "Dizi"});
        JTextField adIn = new JTextField(16);
        JTextField turIn = new JTextField(16);
        JTextField sureIn = new JTextField(16);
        JTextField ekstraIn = new JTextField(16);
        JCheckBox favIn = new JCheckBox("Favorilere Ekle");

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setPreferredSize(new Dimension(130, 26));
            p.add(lbl, BorderLayout.WEST);
            p.add(bilesen, BorderLayout.CENTER);
            return p;
        };

        JPanel tipSatiri = satirYap.apply("İçerik Tipi:", tipSec);
        JPanel adSatiri = satirYap.apply("Ad:", adIn);
        JPanel turSatiri = satirYap.apply("Tür:", turIn);
        JPanel sureSatiri = satirYap.apply("Film Süresi (dk):", sureIn);

        JLabel ekstraLbl = new JLabel("Yönetmen:");
        ekstraLbl.setPreferredSize(new Dimension(130, 26));
        JPanel ekstraSatiri = new JPanel(new BorderLayout(10, 0));
        ekstraSatiri.setBorder(new EmptyBorder(4, 0, 4, 0));
        ekstraSatiri.add(ekstraLbl, BorderLayout.WEST);
        ekstraSatiri.add(ekstraIn, BorderLayout.CENTER);

        JPanel favSatiri = satirYap.apply("Favori:", favIn);

        form.add(tipSatiri);
        form.add(adSatiri);
        form.add(turSatiri);
        form.add(sureSatiri);
        form.add(ekstraSatiri);
        form.add(favSatiri);

        tipSec.addActionListener(e -> {
            boolean filmMi = "Film".equals(tipSec.getSelectedItem());
            sureSatiri.setVisible(filmMi);
            ekstraLbl.setText(filmMi ? "Yönetmen:" : "Toplam Bölüm:");
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null) {
                pencere.pack();
            }
        });

        int sonuc = JOptionPane.showConfirmDialog(this, form, "Yeni Yapım Ekle", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) return;

        boolean filmMi = "Film".equals(tipSec.getSelectedItem());
        String ad = adIn.getText().trim();
        String tur = turIn.getText().trim();
        String ekstra = ekstraIn.getText().trim();

        if (ad.isEmpty() || tur.isEmpty() || ekstra.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Lütfen Ad, Tür ve " + (filmMi ? "Yönetmen" : "Toplam Bölüm") + " alanlarını doldurun.");
            return;
        }

        Icerik yeni;
        if (filmMi) {
            int sure;
            try {
                sure = Integer.parseInt(sureIn.getText().trim());
                if (sure <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Film süresi pozitif bir tam sayı olmalıdır (örneğin: 120).");
                return;
            }
            yeni = new Film(siradakiId++, ad, tur, sure, ekstra);
        } else {
            int toplamBolum;
            try {
                toplamBolum = Integer.parseInt(ekstra);
                if (toplamBolum <= 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Toplam bölüm sayısı pozitif bir tam sayı olmalıdır (örneğin: 24).");
                return;
            }
            yeni = new Dizi(siradakiId++, ad, tur, 0, toplamBolum);
        }

        yeni.setPuan(0.0);
        yeni.setFavoriMi(favIn.isSelected());
        arsiveEkleVeYiginKur(yeni);
        degisiklikleriKaydet();

        icerikSec(yeni);
        bilgiVer("\"" + yeni.getAd() + "\" koleksiyona eklendi (izledikten sonra yıldızlarla puanlayabilirsin).");
    }

    // DÜZENLEME PENCERESİ
    private void seciliIcerigiDuzenle() {
        if (seciliIcerik == null) return;
        boolean filmMi = seciliIcerik instanceof Film;

        JTextField adInput = new JTextField(seciliIcerik.getAd(), 16);
        JTextField turInput = new JTextField(seciliIcerik.getTur(), 16);
        JTextField sureInput = new JTextField(String.valueOf(seciliIcerik.getSure()), 16);
        JCheckBox favInput = new JCheckBox("Favori", seciliIcerik.isFavoriMi());

        JTextField yonetmenInput = new JTextField(filmMi ? ((Film) seciliIcerik).getYonetmen() : "", 16);
        JTextField toplamBolumInput = new JTextField(!filmMi ? String.valueOf(((Dizi) seciliIcerik).getToplamBolum()) : "", 16);
        JTextField izlenenBolumInput = new JTextField(!filmMi ? String.valueOf(((Dizi) seciliIcerik).getIzlenenBolum()) : "", 16);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setPreferredSize(new Dimension(130, 26));
            p.add(lbl, BorderLayout.WEST);
            p.add(bilesen, BorderLayout.CENTER);
            return p;
        };

        form.add(satirYap.apply("Ad:", adInput));
        form.add(satirYap.apply("Tür:", turInput));

        if (filmMi) {
            form.add(satirYap.apply("Film Süresi (dk):", sureInput));
            form.add(satirYap.apply("Yönetmen:", yonetmenInput));
        } else {
            form.add(satirYap.apply("Toplam Bölüm:", toplamBolumInput));
            form.add(satirYap.apply("İzlenen Bölüm:", izlenenBolumInput));
        }
        form.add(satirYap.apply("Favori:", favInput));

        int sonuc = JOptionPane.showConfirmDialog(this, form, "Düzenle: " + seciliIcerik.getAd(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (sonuc != JOptionPane.OK_OPTION) return;

        try {
            String yeniAd = adInput.getText().trim();
            String yeniTur = turInput.getText().trim();
            if (yeniAd.isEmpty() || yeniTur.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ad ve Tür alanları boş bırakılamaz.");
                return;
            }

            int yeniSure = filmMi ? Integer.parseInt(sureInput.getText().trim()) : seciliIcerik.getSure();

            yiginHaritasi.computeIfAbsent(seciliIcerik.getId(), k -> new YiginTest(seciliIcerik)).durumuKaydet();
            seciliIcerik.durumuGeriYukle(yeniAd, yeniTur, yeniSure, seciliIcerik.isIzlendiMi(), seciliIcerik.getPuan(), seciliIcerik.getDurum());
            seciliIcerik.setFavoriMi(favInput.isSelected());

            if (filmMi) {
                ((Film) seciliIcerik).setYonetmen(yonetmenInput.getText().trim());
            } else {
                int yeniToplam = Integer.parseInt(toplamBolumInput.getText().trim());
                int yeniIzlenen = Integer.parseInt(izlenenBolumInput.getText().trim());
                if (yeniToplam <= 0 || yeniIzlenen < 0 || yeniIzlenen > yeniToplam) {
                    JOptionPane.showMessageDialog(this, "Bölüm sayıları tutarsız (0 <= İzlenen <= Toplam olmalı).");
                    return;
                }
                Dizi dizi = (Dizi) seciliIcerik;
                dizi.bolumDurumunuGeriYukle(yeniToplam, yeniIzlenen);
                dizi.setDurum(yeniIzlenen == 0 ? IzlemeDurumu.IZLENECEK : (yeniIzlenen >= yeniToplam ? IzlemeDurumu.TAMAMLANDI : IzlemeDurumu.IZLENIYOR));
            }

            if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
                izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            }

            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" güncellendi.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Süre ve bölüm alanlarına geçerli sayılar girin.");
        }
    }

    private void seciliIcerigiIlerlet() {
        if (seciliIcerik == null) return;
        yiginHaritasi.computeIfAbsent(seciliIcerik.getId(), k -> new YiginTest(seciliIcerik)).durumuKaydet();

        if (seciliIcerik instanceof Film) {
            Film f = (Film) seciliIcerik;
            f.izlendiIsaretle(!f.isIzlendiMi());
        } else if (seciliIcerik instanceof Dizi) {
            ((Dizi) seciliIcerik).bolumIlerlet();
        }

        boolean siradanDustu = false;
        if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
            izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            siradanDustu = true;
        }

        degisiklikleriKaydet();
        icerikSec(seciliIcerik);

        if (siradanDustu) {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" tamamlandı ve izleme sırasından otomatik çıkarıldı.");
        } else {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" ilerlemesi güncellendi.");
        }
    }

    private void seciliIcerigiFavorile() {
        if (seciliIcerik == null) return;
        seciliIcerik.setFavoriMi(!seciliIcerik.isFavoriMi());
        degisiklikleriKaydet();
        icerikSec(seciliIcerik);
        bilgiVer(seciliIcerik.isFavoriMi() ? "Favorilere eklendi." : "Favorilerden çıkarıldı.");
    }

    private void seciliKuyrukDurumuDegistir() {
        if (seciliIcerik == null) return;
        if (izlemeKuyrugu.planda(seciliIcerik.getId())) {
            izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            bilgiVer("\"" + seciliIcerik.getAd() + "\" izleme sırasından çıkarıldı.");
        } else {
            izlemeKuyrugu.sirayaEkle(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" izleme sırasına (Queue) eklendi.");
        }
        degisiklikleriKaydet();
        icerikSec(seciliIcerik);
    }

    private void seciliIcerigiGeriAl() {
        if (seciliIcerik == null) return;
        YiginTest yigin = yiginHaritasi.get(seciliIcerik.getId());
        if (yigin != null && yigin.geriAl()) {
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("Yığından (Stack) geri alındı: \"" + seciliIcerik.getAd() + "\" eski haline döndü.");
        } else {
            JOptionPane.showMessageDialog(this, "Bu yapım için yığında geri alınacak işlem yok.");
        }
    }

    private void seciliIcerigiSil() {
        if (seciliIcerik == null) return;
        int id = seciliIcerik.getId();
        String silinenAd = seciliIcerik.getAd();
        arsiv.sil(id);
        izlemeKuyrugu.plandanSil(id);
        yiginHaritasi.remove(id);
        degisiklikleriKaydet();

        Icerik[] kalanlar = arsiv.diziyeCevir();
        icerikSec(kalanlar.length > 0 ? kalanlar[0] : null);
        bilgiVer("\"" + silinenAd + "\" silindi.");
    }

    private void afisSecVeYukle() {
        if (seciliIcerik == null) return;
        JFileChooser secici = new JFileChooser();
        secici.setFileFilter(new FileNameExtensionFilter("Görsel Dosyaları (JPG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            seciliIcerik.setAfisYolu(secici.getSelectedFile().getAbsolutePath());
            degisiklikleriKaydet();
            icerikSec(seciliIcerik);
            bilgiVer("Afiş görseli güncellendi.");
        }
    }

    private void filtreUygula() {
        String aranan = aramaAlani.getText().trim();
        if (aranan.isEmpty()) {
            vitriniYenile();
            bilgiVer("Filtrelemek için arama kutusuna yapım adından bir parça yazın.");
            return;
        }
        vitriniYenile();
        bilgiVer("\"" + aranan + "\" kelimesine göre filtrelendi.");
    }

    private void ikiliAramaYap() {
        String aranan = aramaAlani.getText().trim();
        if (aranan.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Binary Search için tam yapım adını yazın.");
            return;
        }
        Icerik[] sirali = IcerikSiralayici.sirala(arsiv.diziyeCevir(), SiralamaKriteri.AD, true);
        int indeks = IcerikSorgulayici.adaGoreIkiliArama(sirali, aranan);
        if (indeks != -1) {
            icerikSec(sirali[indeks]);
            bilgiVer("Binary Search ile bulundu (indeks: " + indeks + ").");
        } else {
            JOptionPane.showMessageDialog(this, "\"" + aranan + "\" bulunamadı.");
        }
    }

    private void istatistikleriGuncelle() {
        Icerik[] hepsi = arsiv.diziyeCevir();
        int fav = 0, biten = 0, dk = 0;
        for (Icerik i : hepsi) {
            if (i.isFavoriMi()) fav++;
            if (i.getDurum() == IzlemeDurumu.TAMAMLANDI) biten++;
            dk += (i.toplamSure() - i.kalanSure());
        }
        if (solIstatistikEtiketi != null) {
            solIstatistikEtiketi.setText("<html>"
                    + "<span style='color:#98A0AE;font-size:11px;font-weight:bold;'>Koleksiyon Özeti</span><br><br>"
                    + "Toplam Yapım: <b>" + hepsi.length + "</b><br>"
                    + "Tamamlanan: <b style='color:#2ECC71;'>" + biten + "</b><br>"
                    + "Favoriler: <b style='color:#EF4444;'>" + fav + "</b><br>"
                    + "İzlenen Süre: <b style='color:#F5B041;'>" + dk + " dk</b>"
                    + "</html>");
        }
    }

    private void bilgiVer(String mesaj) {
        if (durumCubugu != null) durumCubugu.setText(mesaj);
    }

    // =========================================================================
    // ÖZEL VEKTÖR ÇİZİMLİ İKONLAR (TAM VE YARIM YILDIZ DESTEKLİ)
    // =========================================================================
    private static Shape yildizSekliOlustur(double cx, double cy, double disYaricap, double icYaricap) {
        Path2D yol = new Path2D.Double();
        double aci = -Math.PI / 2;
        double adim = Math.PI / 5;
        for (int i = 0; i < 10; i++) {
            double r = (i % 2 == 0) ? disYaricap : icYaricap;
            double x = cx + Math.cos(aci) * r;
            double y = cy + Math.sin(aci) * r;
            if (i == 0) yol.moveTo(x, y);
            else yol.lineTo(x, y);
            aci += adim;
        }
        yol.closePath();
        return yol;
    }

    // Tek bir yıldızı 0.0 (boş), 0.5 (yarım) veya 1.0 (tam) olarak çizen yardımcı metot
    private static void tekYildizCiz(Graphics2D g2, double cx, double cy, double r, double doluluk) {
        Shape yildiz = yildizSekliOlustur(cx, cy, r, r * 0.42);
        if (doluluk >= 1.0) {
            g2.setColor(KEHRIBAR);
            g2.fill(yildiz);
        } else if (doluluk <= 0.0) {
            g2.setColor(YILDIZ_BOS);
            g2.fill(yildiz);
        } else {
            // Önce tamamını boş gri boya, sonra sol yarısını kırpıp kehribar boya
            g2.setColor(YILDIZ_BOS);
            g2.fill(yildiz);
            Shape eskiKlip = g2.getClip();
            g2.clip(new Rectangle2D.Double(cx - r - 1, cy - r - 1, r + 1, 2 * r + 2));
            g2.setColor(KEHRIBAR);
            g2.fill(yildiz);
            g2.setClip(eskiKlip);
        }
    }

    private static class KalpIkonu extends JComponent {
        private final int boyut;
        private final Color renk;

        public KalpIkonu(int boyut, Color renk) {
            this.boyut = boyut;
            this.renk = renk;
            setPreferredSize(new Dimension(boyut + 2, boyut + 2));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(renk);

            double w = boyut;
            double h = boyut;
            Path2D kalp = new Path2D.Double();
            kalp.moveTo(w / 2.0, h * 0.88);
            kalp.curveTo(w * 0.1, h * 0.62, 0, h * 0.25, w * 0.27, h * 0.14);
            kalp.curveTo(w * 0.42, h * 0.08, w * 0.5, h * 0.22, w / 2.0, h * 0.30);
            kalp.curveTo(w * 0.5, h * 0.22, w * 0.58, h * 0.08, w * 0.73, h * 0.14);
            kalp.curveTo(w, h * 0.25, w * 0.9, h * 0.62, w / 2.0, h * 0.88);
            kalp.closePath();

            g2.fill(kalp);
            g2.dispose();
        }
    }

    private static class MiniYildizSeridi extends JComponent {
        private final double yildizDegeri; // örn: 3.5 veya 4.0
        private final int boyut;

        public MiniYildizSeridi(double yildizDegeri, int boyut) {
            this.yildizDegeri = yildizDegeri;
            this.boyut = boyut;
            int cizilecekAdet = (int) Math.ceil(yildizDegeri);
            setPreferredSize(new Dimension(cizilecekAdet * (boyut + 2), boyut + 2));
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double r = boyut / 2.0;
            int adet = (int) Math.ceil(yildizDegeri);

            for (int i = 0; i < adet; i++) {
                double cx = i * (boyut + 2) + r;
                double cy = r + 1;
                double doluluk = (yildizDegeri - i >= 1.0) ? 1.0 : 0.5;
                tekYildizCiz(g2, cx, cy, r, doluluk);
            }
            g2.dispose();
        }
    }

    private static class YildizPaneli extends JComponent {
        private double yildizDegeri = 0.0;
        private double hoverDegeri = 0.0;
        private final int boyut;
        private final DoubleConsumer tiklamaOlayi;

        public YildizPaneli(int boyut, DoubleConsumer tiklamaOlayi) {
            this.boyut = boyut;
            this.tiklamaOlayi = tiklamaOlayi;
            setPreferredSize(new Dimension(5 * (boyut + 5), boyut + 4));
            setMaximumSize(new Dimension(5 * (boyut + 5), boyut + 4));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setOpaque(false);

            addMouseMotionListener(new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    hoverDegeri = koordinattanYildizHesapla(e.getX());
                    repaint();
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    hoverDegeri = 0.0;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    double secilen = koordinattanYildizHesapla(e.getX());
                    setYildizDegeri(secilen);
                    tiklamaOlayi.accept(secilen);
                }
            });
        }

        private double koordinattanYildizHesapla(int mouseX) {
            int adim = boyut + 5;
            int yildizIndeks = mouseX / adim; // 0..4
            if (yildizIndeks < 0) return 0.5;
            if (yildizIndeks >= 5) return 5.0;

            int yildizIciX = mouseX % adim;
            boolean solYariMi = yildizIciX < (boyut / 2);
            double sonuc = yildizIndeks + (solYariMi ? 0.5 : 1.0);
            return Math.max(0.5, Math.min(5.0, sonuc));
        }

        public void setYildizDegeri(double deger) {
            this.yildizDegeri = deger;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double gosterilecek = hoverDegeri > 0 ? hoverDegeri : yildizDegeri;
            double r = boyut / 2.0;

            for (int i = 0; i < 5; i++) {
                double cx = i * (boyut + 5) + r;
                double cy = r + 2;
                double fark = gosterilecek - i;
                double doluluk = (fark >= 1.0) ? 1.0 : (fark >= 0.5 ? 0.5 : 0.0);
                tekYildizCiz(g2, cx, cy, r, doluluk);
            }
            g2.dispose();
        }
    }

    // YARDIMCI ÖZEL BİLEŞENLER
    private JTextField koyuTextFieldOlustur(int sutun) {
        JTextField tf = new JTextField(sutun);
        tf.setBackground(BG_GIRIS);
        tf.setForeground(YAZI_ANA);
        tf.setCaretColor(KEHRIBAR);
        tf.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        tf.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    private JComboBox<String> koyuComboBoxOlustur(String[] ogeler) {
        JComboBox<String> cb = new JComboBox<>(ogeler);
        cb.setBackground(BG_GIRIS);
        cb.setForeground(YAZI_ANA);
        cb.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        return cb;
    }

    private static class NavButon extends JButton {
        private boolean aktif;

        public NavButon(String metin, String kod, boolean aktif) {
            super(metin);
            this.aktif = aktif;
            setHorizontalAlignment(SwingConstants.LEFT);
            setFont(new Font(FONT_ANA, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(7, 12, 7, 12));
            guncelleRenk();
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            guncelleRenk();
            repaint();
        }

        private void guncelleRenk() {
            setForeground(aktif ? KEHRIBAR : YAZI_IKINCIL);
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (aktif) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_KART_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }

    private static class ModernButon extends JButton {
        private Color normalRenk;
        private Color hoverRenk;

        public ModernButon(String metin, Color arkaPlan, Color yaziRengi) {
            super(metin);
            setRenkler(arkaPlan, yaziRengi);
            setFont(new Font(FONT_ANA, Font.BOLD, 12));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(8, 12, 8, 12));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { setBackground(hoverRenk); repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { setBackground(normalRenk); repaint(); }
            });
        }

        public void setRenkler(Color arkaPlan, Color yaziRengi) {
            this.normalRenk = arkaPlan;
            this.hoverRenk = arkaPlan.brighter();
            setForeground(yaziRengi);
            setBackground(normalRenk);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {}
            new AnaArayuz().setVisible(true);
        });
    }
}
