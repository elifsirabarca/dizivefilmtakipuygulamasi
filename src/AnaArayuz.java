import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.DoubleConsumer;

public class AnaArayuz extends JFrame {
    // düzenli ve gözü yormayan koyu tema paleti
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
    private static final Color MAVI = new Color(66, 133, 244);           // #4285F4
    private static final Color TURUNCU = new Color(217, 119, 6);         // #D97706
    private static final Color KIRMIZI = new Color(224, 108, 117);       // #E06C75
    private static final Color FAVORI_KIRMIZI = new Color(224, 108, 117);

    private static final String FONT_ANA = "Segoe UI";
    private static final String ARAMA_IPUCU = "Ad, tür veya yönetmen ara...";
    private static final String[] BOLUM_PUAN_SECENEKLERI = {
            "Puan",
            "0.5 Yıldız",
            "1 Yıldız",
            "1.5 Yıldız",
            "2 Yıldız",
            "2.5 Yıldız",
            "3 Yıldız",
            "3.5 Yıldız",
            "4 Yıldız",
            "4.5 Yıldız",
            "5 Yıldız"
    };

    // kullanıcı bilgisi ve dosya yolu
    private final GirisArayuzu.Hesap aktifHesap;
    private final String aktifKullaniciAdi;
    private final String kullaniciDosyaAdi;

    // veri yapıları
    private final DoublyLinkedList arsiv = new DoublyLinkedList();
    private final IzlemePlaniKuyrugu izlemeKuyrugu = new IzlemePlaniKuyrugu();
    private final Map<Integer, YiginTest> yiginHaritasi = new HashMap<>();
    private final Map<Integer, List<IcerikAnlikGoruntu>> detayYedekleri = new HashMap<>();
    private final Map<Integer, List<String>> islemGecmisi = new HashMap<>();
    private final Random rastgeleSecici = new Random();

    // görsel önbellekleri (disk okuma gecikmesini önlemek için)
    private final Map<String, ImageIcon> kartAfisOnbellegi = new HashMap<>();
    private final Map<String, ImageIcon> detayAfisOnbellegi = new HashMap<>();
    private final Map<String, Boolean> yatayGorselOnbellegi = new HashMap<>();

    private int siradakiId = 1;
    private Icerik seciliIcerik = null;
    private String aktifSekme = "TUMU";
    private Icerik[] sonListelenenDizi = new Icerik[0];

    // çark animasyonu durumu
    private ModernButon neIzlesemBtn;
    private Timer carkZamanlayicisi;
    private Integer carkVurguluId = null;
    private boolean carkDonuyorMu = false;

    // ana yerleşim bileşenleri
    private JPanel vitrinGridPanel;
    private JScrollPane vitrinScroll;
    private JLabel bolumBaslikEtiketi;
    private JLabel bolumAltEtiketi;
    private JLabel durumCubugu;
    private JLabel solIstatistikEtiketi;
    private final List<NavButon> navButonlari = new ArrayList<>();
    private final Map<Integer, JPanel> vitrinKartHaritasi = new HashMap<>();

    // arama ve sıralama
    private JTextField aramaAlani;
    private JComboBox<String> filtreKriterKutusu;
    private JComboBox<String> siralamaKutusu;

    // sağ detay çekmecesi bileşenleri
    private JComponent sagDetayCekmecesi;
    private JPanel detayAfisKutu;
    private JLabel detayAfisEtiketi;
    private ModernButon afisSecBtn;
    private ModernButon afisKaldirBtn;
    private JLabel detayBaslikEtiketi;
    private JLabel detayMetaEtiketi;
    private JLabel detayDurumEtiketi;
    private JProgressBar detayIlerlemeBari;
    private YildizPaneli yildizPaneli;
    private ModernButon detayFavBtn;
    private ModernButon detayKuyrukBtn;
    private ModernButon detayIlerletBtn;
    private ModernButon geriAlBtn;

    // bölüm seyir grafiği
    private BolumGrafikPaneli bolumGrafikPaneli;

    // sezon + bölüm seçicileri ve not bileşenleri
    private JComboBox<String> sezonNotSecici;
    private JComboBox<String> bolumNotSecici;
    private JComboBox<String> bolumPuanSecici;
    private CardLayout notKartLayout;
    private JPanel notIcerikKartlari;
    private JTextArea yorumAlani;
    private JLabel okunanNotEtiketi;
    private ModernButon notAksiyonBtn;
    private boolean notDuzenlemeModu = true;
    private boolean secicilerGuncelleniyor = false;

    private static class IcerikAnlikGoruntu {
        final boolean favoriMi;
        final String yorum;
        final String afisYolu;
        final int[] sezonDizisi;
        final int izlenenBolum;
        final Map<Integer, String> bolumNotlari;
        final Map<Integer, Double> bolumPuanlari;

        IcerikAnlikGoruntu(Icerik icerik) {
            this.favoriMi = icerik.isFavoriMi();
            this.yorum = icerik.getYorum();
            this.afisYolu = icerik.getAfisYolu();
            if (icerik instanceof Dizi) {
                Dizi d = (Dizi) icerik;
                this.sezonDizisi = d.getSezonBolumSayilariDizisi();
                this.izlenenBolum = d.getIzlenenBolum();
                this.bolumNotlari = new HashMap<>(d.getTumBolumNotlari());
                this.bolumPuanlari = new HashMap<>(d.getTumBolumPuanlari());
            } else {
                this.sezonDizisi = null;
                this.izlenenBolum = 0;
                this.bolumNotlari = null;
                this.bolumPuanlari = null;
            }
        }

        void uygula(Icerik hedef) {
            hedef.setFavoriMi(favoriMi);
            hedef.setYorum(yorum);
            hedef.setAfisYolu(afisYolu);
            if (hedef instanceof Dizi && sezonDizisi != null) {
                Dizi d = (Dizi) hedef;
                d.sezonBolumleriAyarla(sezonDizisi, izlenenBolum);
                d.bolumNotlariniKopyala(bolumNotlari);
                d.bolumPuanlariniKopyala(bolumPuanlari);
            }
        }
    }

    static {
        turkceArayuzMetinleriniAyarla();
    }

    public static void turkceArayuzMetinleriniAyarla() {
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.okButtonText", "Tamam");
        UIManager.put("OptionPane.cancelButtonText", "İptal");
        UIManager.put("OptionPane.titleText", "Bilgi");

        UIManager.put("FileChooser.openButtonText", "Aç");
        UIManager.put("FileChooser.cancelButtonText", "İptal");
        UIManager.put("FileChooser.saveButtonText", "Kaydet");
        UIManager.put("FileChooser.lookInLabelText", "Konum:");
        UIManager.put("FileChooser.fileNameLabelText", "Dosya Adı:");
        UIManager.put("FileChooser.filesOfTypeLabelText", "Dosya Türü:");
        UIManager.put("FileChooser.upFolderToolTipText", "Üst Klasör");
        UIManager.put("FileChooser.homeFolderToolTipText", "Ana Klasör");
        UIManager.put("FileChooser.newFolderToolTipText", "Yeni Klasör");
        UIManager.put("FileChooser.listViewButtonToolTipText", "Liste");
        UIManager.put("FileChooser.detailsViewButtonToolTipText", "Ayrıntılar");
    }

    private void koyuDosyaSeciciUygula(Component bilesen) {
        if (bilesen == null) return;

        if (bilesen instanceof JTextField) {
            JTextField tf = (JTextField) bilesen;
            tf.setOpaque(true);
            tf.setBackground(BG_GIRIS);
            tf.setForeground(Color.WHITE);
            tf.setCaretColor(Color.WHITE);
            tf.setDisabledTextColor(YAZI_IKINCIL);
        } else if (bilesen instanceof JComboBox) {
            @SuppressWarnings("unchecked")
            JComboBox<Object> cb = (JComboBox<Object>) bilesen;
            cb.setOpaque(true);
            cb.setBackground(BG_GIRIS);
            cb.setForeground(Color.WHITE);
            cb.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    lbl.setOpaque(true);
                    lbl.setBackground(isSelected ? BG_KART_HOVER : BG_GIRIS);
                    lbl.setForeground(Color.WHITE);
                    return lbl;
                }
            });
        } else if (bilesen instanceof JList) {
            JList<?> liste = (JList<?>) bilesen;
            liste.setOpaque(true);
            liste.setBackground(BG_TUVAL);
            liste.setForeground(Color.WHITE);
            liste.setSelectionBackground(BG_KART_HOVER);
            liste.setSelectionForeground(Color.WHITE);
        } else if (bilesen instanceof JTable) {
            JTable tablo = (JTable) bilesen;
            tablo.setOpaque(true);
            tablo.setBackground(BG_TUVAL);
            tablo.setForeground(Color.WHITE);
            tablo.setSelectionBackground(BG_KART_HOVER);
            tablo.setSelectionForeground(Color.WHITE);
            if (tablo.getTableHeader() != null) {
                tablo.getTableHeader().setBackground(BG_GIRIS);
                tablo.getTableHeader().setForeground(Color.WHITE);
            }
        } else if (bilesen instanceof JToggleButton) {
            JToggleButton tb = (JToggleButton) bilesen;
            tb.setOpaque(true);
            tb.setBackground(tb.isSelected() ? BG_KART_HOVER : BG_GIRIS);
            tb.setForeground(Color.WHITE);
            tb.setFocusPainted(false);
        } else if (bilesen instanceof JButton) {
            JButton btn = (JButton) bilesen;
            btn.setOpaque(true);
            btn.setBackground(BG_GIRIS);
            btn.setForeground(Color.WHITE);
            btn.setFocusPainted(false);
        } else if (bilesen instanceof JLabel) {
            JLabel lbl = (JLabel) bilesen;
            lbl.setForeground(Color.WHITE);
        } else if (bilesen instanceof JScrollPane) {
            JScrollPane sp = (JScrollPane) bilesen;
            sp.setOpaque(true);
            sp.setBackground(BG_TUVAL);
            sp.getViewport().setOpaque(true);
            sp.getViewport().setBackground(BG_TUVAL);
        } else if (bilesen instanceof JPanel) {
            JPanel p = (JPanel) bilesen;
            p.setOpaque(true);
            p.setBackground(BG_KART);
        } else {
            bilesen.setBackground(BG_KART);
            bilesen.setForeground(Color.WHITE);
        }

        if (bilesen instanceof Container) {
            for (Component alt : ((Container) bilesen).getComponents()) {
                koyuDosyaSeciciUygula(alt);
            }
        }
    }

    private JFileChooser koyuDosyaSeciciHazirla(String baslik) {
        JFileChooser secici = new JFileChooser();
        secici.setDialogTitle(baslik);
        secici.setBackground(BG_KART);
        secici.setForeground(Color.WHITE);
        SwingUtilities.updateComponentTreeUI(secici);
        koyuDosyaSeciciUygula(secici);
        return secici;
    }

    private static String puanMetniBicimle(double puan) {
        if (puan <= 0.0) return "Puan verilmemiş";
        double yuvarlanmis = Math.round(puan * 2.0) / 2.0;
        if (yuvarlanmis % 1.0 == 0.0) {
            return ((int) yuvarlanmis) + "/5";
        }
        return String.format(Locale.US, "%.1f/5", yuvarlanmis);
    }

    private static int puanIndeksiHesapla(double puan) {
        if (puan <= 0.0) return 0;
        int indeks = (int) Math.round(puan * 2.0);
        return Math.max(0, Math.min(BOLUM_PUAN_SECENEKLERI.length - 1, indeks));
    }

    private static String sezonBolumMetniniKisaBicimle(Dizi d) {
        String ham = d.sezonBolumleriMetni();
        if (ham == null || ham.trim().isEmpty()) {
            return d.getSezonSayisi() + " sezon";
        }
        String[] parcalar = ham.split(",");
        if (parcalar.length <= 4) {
            return ham.replace(",", ", ");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parcalar.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(parcalar[i].trim());
            if ((i + 1) % 4 == 0 && i + 1 < parcalar.length) {
                sb.append("<br>");
            }
        }
        return sb.toString();
    }

    // =========================================================================
    // koyu temalı özel diyalog yardımcıları
    // =========================================================================
    private JDialog koyuDiyalogHazirla(String baslik, Component icerik, Color vurguRengi, int genislik) {
        JDialog dialog = new JDialog(this, baslik, true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.getContentPane().setBackground(BG_TUVAL);

        JPanel kabuk = new JPanel(new BorderLayout(0, 14));
        kabuk.setBackground(BG_KART);
        kabuk.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK, 1),
                new EmptyBorder(18, 22, 18, 22)
        ));

        JLabel baslikLbl = new JLabel(baslik);
        baslikLbl.setFont(new Font(FONT_ANA, Font.BOLD, 16));
        baslikLbl.setForeground(vurguRengi);

        kabuk.add(baslikLbl, BorderLayout.NORTH);
        kabuk.add(icerik, BorderLayout.CENTER);

        dialog.setContentPane(kabuk);
        dialog.setMinimumSize(new Dimension(Math.max(380, genislik), 160));
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        return dialog;
    }

    private void diyalogKisayollariniEkle(JDialog dialog, JButton varsayilanOnayBtn, Runnable iptalAksiyonu) {
        JRootPane root = dialog.getRootPane();
        if (varsayilanOnayBtn != null) {
            root.setDefaultButton(varsayilanOnayBtn);
        }

        KeyStroke escStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escStroke, "kapatEsc");
        root.getActionMap().put("kapatEsc", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (iptalAksiyonu != null) {
                    iptalAksiyonu.run();
                }
                dialog.dispose();
            }
        });

        if (varsayilanOnayBtn != null) {
            KeyStroke enterStroke = KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0);
            root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(enterStroke, "onaylaEnter");
            root.getActionMap().put("onaylaEnter", new AbstractAction() {
                @Override
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    Component odakli = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                    if (odakli instanceof JTextArea) {
                        return;
                    }
                    varsayilanOnayBtn.doClick();
                }
            });
        }
    }

    private void koyuBilgiDiyalogu(String baslik, String mesaj, Color vurguRengi) {
        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setBackground(BG_KART);

        JLabel mesajLbl = new JLabel("<html><div style='line-height:1.45;'>" + mesaj.replace("\n", "<br>") + "</div></html>");
        mesajLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 13));
        mesajLbl.setForeground(YAZI_ANA);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        altBar.setBackground(BG_KART);

        Color yazi = (vurguRengi == KEHRIBAR || vurguRengi == YESIL) ? BG_TUVAL : Color.WHITE;
        ModernButon tamamBtn = new ModernButon("Tamam", vurguRengi, yazi);
        tamamBtn.setPreferredSize(new Dimension(110, 34));

        JDialog[] ref = new JDialog[1];
        tamamBtn.addActionListener(e -> {
            if (ref[0] != null) ref[0].dispose();
        });
        altBar.add(tamamBtn);

        icerik.add(mesajLbl, BorderLayout.CENTER);
        icerik.add(altBar, BorderLayout.SOUTH);

        JDialog dialog = koyuDiyalogHazirla(baslik, icerik, vurguRengi, 410);
        ref[0] = dialog;
        diyalogKisayollariniEkle(dialog, tamamBtn, null);
        dialog.setVisible(true);
    }

    private boolean koyuOnayDiyalogu(String baslik, String mesaj, Color onayRengi) {
        final boolean[] sonuc = {false};
        JPanel icerik = new JPanel(new BorderLayout(0, 16));
        icerik.setBackground(BG_KART);

        JLabel mesajLbl = new JLabel("<html><div style='line-height:1.45;'>" + mesaj.replace("\n", "<br>") + "</div></html>");
        mesajLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 13));
        mesajLbl.setForeground(YAZI_ANA);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        altBar.setBackground(BG_KART);

        ModernButon vazgecBtn = new ModernButon("İptal", BG_GIRIS, YAZI_IKINCIL);
        vazgecBtn.setPreferredSize(new Dimension(105, 34));

        Color yazi = (onayRengi == KEHRIBAR || onayRengi == YESIL) ? BG_TUVAL : Color.WHITE;
        ModernButon onaylaBtn = new ModernButon("Onayla", onayRengi, yazi);
        onaylaBtn.setPreferredSize(new Dimension(115, 34));

        JDialog[] ref = new JDialog[1];
        Runnable iptalEt = () -> sonuc[0] = false;
        vazgecBtn.addActionListener(e -> {
            iptalEt.run();
            if (ref[0] != null) ref[0].dispose();
        });
        onaylaBtn.addActionListener(e -> {
            sonuc[0] = true;
            if (ref[0] != null) ref[0].dispose();
        });

        altBar.add(vazgecBtn);
        altBar.add(onaylaBtn);

        icerik.add(mesajLbl, BorderLayout.CENTER);
        icerik.add(altBar, BorderLayout.SOUTH);

        JDialog dialog = koyuDiyalogHazirla(baslik, icerik, onayRengi, 430);
        ref[0] = dialog;
        diyalogKisayollariniEkle(dialog, onaylaBtn, iptalEt);
        dialog.setVisible(true);
        return sonuc[0];
    }

    private int koyuSecenekDiyalogu(String baslik, String mesaj, String[] secenekler, Color vurguRengi) {
        final int[] secilenIndeks = {-1};
        JPanel icerik = new JPanel(new BorderLayout(0, 14));
        icerik.setBackground(BG_KART);

        JLabel mesajLbl = new JLabel(mesaj);
        mesajLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 13));
        mesajLbl.setForeground(YAZI_ANA);

        JPanel butonSatiri = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        butonSatiri.setBackground(BG_KART);

        JDialog[] ref = new JDialog[1];
        ModernButon ilkButon = null;
        for (int i = 0; i < secenekler.length; i++) {
            final int idx = i;
            boolean sonMu = (i == secenekler.length - 1);
            Color arka = (i == 0) ? vurguRengi : (sonMu ? BG_GIRIS : MAVI);
            Color yazi = (i == 0 && (vurguRengi == KEHRIBAR || vurguRengi == YESIL)) ? BG_TUVAL : (sonMu ? YAZI_IKINCIL : Color.WHITE);

            ModernButon b = new ModernButon(secenekler[i], arka, yazi);
            if (i == 0) ilkButon = b;
            b.setPreferredSize(new Dimension(150, 34));
            b.addActionListener(e -> {
                secilenIndeks[0] = idx;
                if (ref[0] != null) ref[0].dispose();
            });
            butonSatiri.add(b);
        }

        icerik.add(mesajLbl, BorderLayout.CENTER);
        icerik.add(butonSatiri, BorderLayout.SOUTH);

        JDialog dialog = koyuDiyalogHazirla(baslik, icerik, vurguRengi, 470);
        ref[0] = dialog;
        diyalogKisayollariniEkle(dialog, ilkButon, () -> secilenIndeks[0] = -1);
        dialog.setVisible(true);
        return secilenIndeks[0];
    }

    private void koyuFormStilUygula(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) c;
                sp.setOpaque(true);
                sp.setBackground(BG_KART);
                sp.getViewport().setOpaque(true);
                sp.getViewport().setBackground(BG_KART);
                sp.setBorder(new LineBorder(KENARLIK));
                koyuFormStilUygula(sp.getViewport());
            } else if (c instanceof JPanel) {
                ((JPanel) c).setOpaque(true);
                c.setBackground(BG_KART);
                koyuFormStilUygula((Container) c);
            } else if (c instanceof JLabel) {
                ((JLabel) c).setForeground(YAZI_IKINCIL);
                ((JLabel) c).setFont(new Font(FONT_ANA, Font.BOLD, 12));
            } else if (c instanceof JTextField) {
                ((JTextField) c).setOpaque(true);
                c.setBackground(BG_GIRIS);
                c.setForeground(YAZI_ANA);
                ((JTextField) c).setCaretColor(KEHRIBAR);
                ((JTextField) c).setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(5, 8, 5, 8)));
            } else if (c instanceof JComboBox) {
                ((JComboBox<?>) c).setOpaque(true);
                c.setBackground(BG_GIRIS);
                c.setForeground(YAZI_ANA);
            } else if (c instanceof JCheckBox) {
                ((JCheckBox) c).setOpaque(true);
                c.setBackground(BG_KART);
                c.setForeground(YAZI_ANA);
                ((JCheckBox) c).setFocusPainted(false);
            }
        }
    }

    private boolean koyuFormDiyalogu(String baslik, JPanel form, Color onayRengi) {
        final boolean[] onaylandi = {false};
        koyuFormStilUygula(form);

        JPanel sarmalayici = new JPanel(new BorderLayout(0, 14));
        sarmalayici.setBackground(BG_KART);
        sarmalayici.add(form, BorderLayout.CENTER);

        JPanel altBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        altBar.setBackground(BG_KART);

        ModernButon iptalBtn = new ModernButon("İptal", BG_GIRIS, YAZI_IKINCIL);
        iptalBtn.setPreferredSize(new Dimension(105, 34));

        Color yazi = (onayRengi == KEHRIBAR || onayRengi == YESIL) ? BG_TUVAL : Color.WHITE;
        ModernButon kaydetBtn = new ModernButon("Kaydet", onayRengi, yazi);
        kaydetBtn.setPreferredSize(new Dimension(115, 34));

        JDialog[] ref = new JDialog[1];
        Runnable iptalEt = () -> onaylandi[0] = false;
        iptalBtn.addActionListener(e -> {
            iptalEt.run();
            if (ref[0] != null) ref[0].dispose();
        });
        kaydetBtn.addActionListener(e -> {
            onaylandi[0] = true;
            if (ref[0] != null) ref[0].dispose();
        });

        altBar.add(iptalBtn);
        altBar.add(kaydetBtn);
        sarmalayici.add(altBar, BorderLayout.SOUTH);

        JDialog dialog = koyuDiyalogHazirla(baslik, sarmalayici, onayRengi, 460);
        ref[0] = dialog;
        diyalogKisayollariniEkle(dialog, kaydetBtn, iptalEt);
        dialog.setVisible(true);
        return onaylandi[0];
    }

    public static List<Object[]> kullaniciArsivOzetiGetir(String kimlik) {
        List<Object[]> satirlar = new ArrayList<>();
        String dosyaAdi = DosyaYoneticisi.dosyaAdiOlustur(kimlik);
        DoublyLinkedList geciciArsiv = new DoublyLinkedList();
        IzlemePlaniKuyrugu geciciKuyruk = new IzlemePlaniKuyrugu();
        Map<Integer, YiginTest> geciciYigin = new HashMap<>();

        DosyaYoneticisi.yukle(dosyaAdi, geciciArsiv, geciciKuyruk, geciciYigin);
        for (Icerik icerik : geciciArsiv.diziyeCevir()) {
            boolean filmMi = icerik instanceof Film;
            String tip = filmMi ? "Film" : "Dizi";
            String durum = icerik.getDurum() == IzlemeDurumu.TAMAMLANDI ? "Tamamlandı"
                    : (icerik.getDurum() == IzlemeDurumu.IZLENIYOR ? "İzleniyor" : "İzlenecek");
            String ilerleme = filmMi
                    ? (icerik.isIzlendiMi() ? "%100" : "%0")
                    : ((Dizi) icerik).mevcutSezonBolumEtiketi() + " (" + ((Dizi) icerik).getIzlenenBolum() + "/" + ((Dizi) icerik).getToplamBolum() + ")";
            double yildiz = icerik.getPuan() > 0 ? Math.round(icerik.getPuan()) / 2.0 : 0.0;
            String puanMetin = yildiz > 0 ? yildiz + " / 5" : "-";

            satirlar.add(new Object[]{tip, icerik.getAd(), icerik.getTur(), durum, ilerleme, puanMetin});
        }
        return satirlar;
    }

    public AnaArayuz() {
        this(null);
    }

    public AnaArayuz(GirisArayuzu.Hesap aktifKullanici) {
        turkceArayuzMetinleriniAyarla();
        this.aktifHesap = aktifKullanici;

        if (aktifKullanici != null) {
            this.aktifKullaniciAdi = aktifKullanici.ad + " " + aktifKullanici.soyad;
            this.kullaniciDosyaAdi = DosyaYoneticisi.dosyaAdiOlustur(aktifKullanici.kimlik);
            setTitle("Dizi ve Film Koleksiyonu - " + this.aktifKullaniciAdi);
        } else {
            this.aktifKullaniciAdi = "Misafir";
            this.kullaniciDosyaAdi = "arsiv_verileri.txt";
            setTitle("Dizi ve Film Koleksiyonu");
        }

        setSize(1410, 840);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_TUVAL);
        setLayout(new BorderLayout(0, 0));

        this.siradakiId = DosyaYoneticisi.yukle(kullaniciDosyaAdi, arsiv, izlemeKuyrugu, yiginHaritasi);

        sagDetayCekmecesi = sagDetayCekmecesiOlustur();
        add(solMenuOlustur(), BorderLayout.WEST);
        add(ortaVitrinAlaniOlustur(), BorderLayout.CENTER);
        add(sagDetayCekmecesi, BorderLayout.EAST);

        vitriniYenile();
        icerikSec(null);

        KeyStroke escCekmece = KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(escCekmece, "cekmeceKapatEsc");
        getRootPane().getActionMap().put("cekmeceKapatEsc", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!carkDonuyorMu && sagDetayCekmecesi != null && sagDetayCekmecesi.isVisible()) {
                    icerikSec(null);
                }
            }
        });
    }

    private void arsiveEkleVeYiginKur(Icerik icerik) {
        arsiv.ekle(icerik);
        yiginHaritasi.put(icerik.getId(), new YiginTest(icerik));
    }

    private void yiginaIslemKaydet(Icerik icerik, String aciklama) {
        if (icerik == null) return;
        yiginHaritasi.computeIfAbsent(icerik.getId(), k -> new YiginTest(icerik)).durumuKaydet();
        detayYedekleri.computeIfAbsent(icerik.getId(), k -> new ArrayList<>()).add(new IcerikAnlikGoruntu(icerik));
        islemGecmisi.computeIfAbsent(icerik.getId(), k -> new ArrayList<>()).add(aciklama);
    }

    private void geriAlIpucuGuncelle() {
        if (geriAlBtn == null) return;
        if (seciliIcerik == null) {
            geriAlBtn.setToolTipText(null);
            return;
        }
        List<String> gecmis = islemGecmisi.get(seciliIcerik.getId());
        if (gecmis != null && !gecmis.isEmpty()) {
            String sonIslem = gecmis.get(gecmis.size() - 1);
            geriAlBtn.setToolTipText("Geri alınacak son işlem (" + gecmis.size() + " adım): " + sonIslem);
        } else {
            geriAlBtn.setToolTipText("Bu yapım için geri alınacak kayıtlı adım yok");
        }
    }

    private void degisiklikleriKaydet() {
        DosyaYoneticisi.kaydet(kullaniciDosyaAdi, arsiv, izlemeKuyrugu);
        istatistikleriGuncelle();
    }

    // 1. sol dikey navigasyon şeridi
    private JPanel solMenuOlustur() {
        JPanel sidebar = new JPanel(new BorderLayout(0, 10));
        sidebar.setPreferredSize(new Dimension(248, 0));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, KENARLIK),
                new EmptyBorder(14, 14, 12, 14)
        ));

        ModernButon yeniEkleBtn = new ModernButon("+ Yeni Yapım Ekle", KEHRIBAR, new Color(17, 18, 21));
        yeniEkleBtn.setFont(new Font(FONT_ANA, Font.BOLD, 13));
        yeniEkleBtn.setPreferredSize(new Dimension(0, 38));
        yeniEkleBtn.addActionListener(e -> yeniIcerikPenceresiAc());

        JPanel menuListesi = new JPanel();
        menuListesi.setLayout(new BoxLayout(menuListesi, BoxLayout.Y_AXIS));
        menuListesi.setBackground(BG_SIDEBAR);
        menuListesi.setBorder(new EmptyBorder(6, 0, 0, 0));

        menuListesi.add(kategoriBasligi("Koleksiyon"));
        menuListesi.add(navButonuEkle("Tüm Koleksiyon", "TUMU", true));
        menuListesi.add(Box.createVerticalStrut(2));
        menuListesi.add(navButonuEkle("Favorilerim", "FAVORI", false));
        menuListesi.add(Box.createVerticalStrut(2));
        menuListesi.add(navButonuEkle("İzleme Sırası", "KUYRUK", false));

        menuListesi.add(Box.createVerticalStrut(9));
        menuListesi.add(kategoriBasligi("İzleme Durumu"));
        menuListesi.add(navButonuEkle("İzlenecekler", "IZLENECEK", false));
        menuListesi.add(Box.createVerticalStrut(2));
        menuListesi.add(navButonuEkle("İzleniyor", "IZLENIYOR", false));
        menuListesi.add(Box.createVerticalStrut(2));
        menuListesi.add(navButonuEkle("Tamamlananlar", "TAMAMLANDI", false));

        menuListesi.add(Box.createVerticalStrut(9));
        menuListesi.add(kategoriBasligi("Türler"));
        menuListesi.add(navButonuEkle("Filmler", "FILM", false));
        menuListesi.add(Box.createVerticalStrut(2));
        menuListesi.add(navButonuEkle("Diziler", "DIZI", false));

        JPanel altBlok = new JPanel();
        altBlok.setLayout(new BoxLayout(altBlok, BoxLayout.Y_AXIS));
        altBlok.setBackground(BG_SIDEBAR);

        JPanel ozetKart = new JPanel(new BorderLayout());
        ozetKart.setBackground(BG_KART);
        ozetKart.setPreferredSize(new Dimension(0, 126));
        ozetKart.setMinimumSize(new Dimension(0, 126));
        ozetKart.setMaximumSize(new Dimension(Integer.MAX_VALUE, 134));
        ozetKart.setAlignmentX(Component.LEFT_ALIGNMENT);
        ozetKart.setBorder(new CompoundBorder(
                new LineBorder(KENARLIK, 1),
                new EmptyBorder(9, 12, 9, 12)
        ));

        solIstatistikEtiketi = new JLabel();
        solIstatistikEtiketi.setForeground(YAZI_ANA);
        solIstatistikEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        ozetKart.add(solIstatistikEtiketi, BorderLayout.CENTER);

        altBlok.add(ozetKart);
        altBlok.add(Box.createVerticalStrut(7));

        ModernButon yedekAlBtn = new ModernButon("Yedek Al / Geri Yükle", BG_GIRIS, YAZI_ANA);
        yedekAlBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        yedekAlBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        yedekAlBtn.addActionListener(e -> yedeklemeSecenegiAc());
        altBlok.add(yedekAlBtn);
        altBlok.add(Box.createVerticalStrut(5));

        if (aktifHesap != null && aktifHesap.yonetici) {
            ModernButon yoneticiPanelBtn = new ModernButon("Yönetici Paneli", MAVI, Color.WHITE);
            yoneticiPanelBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            yoneticiPanelBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            yoneticiPanelBtn.addActionListener(e -> {
                try {
                    GirisArayuzu panelPenceresi = new GirisArayuzu();
                    panelPenceresi.adminPaneliniCiz(aktifHesap);
                    panelPenceresi.setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    koyuBilgiDiyalogu("Hata", "Yönetici paneli açılamadı: " + ex.getMessage(), KIRMIZI);
                }
            });
            altBlok.add(yoneticiPanelBtn);
            altBlok.add(Box.createVerticalStrut(5));
        }

        ModernButon cikisBtn = new ModernButon("Oturumu Kapat", BG_GIRIS, YAZI_IKINCIL);
        cikisBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        cikisBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        cikisBtn.addActionListener(e -> {
            try {
                GirisArayuzu.oturumuTemizle();
                new GirisArayuzu().setVisible(true);
                dispose();
            } catch (Exception ex) {
                koyuBilgiDiyalogu("Hata", "Giriş ekranına dönülemedi: " + ex.getMessage(), KIRMIZI);
            }
        });
        altBlok.add(cikisBtn);

        if (aktifHesap != null) {
            altBlok.add(Box.createVerticalStrut(5));
            ModernButon hesabimiSilBtn = new ModernButon("Hesabımı Sil", BG_GIRIS, KIRMIZI);
            hesabimiSilBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            hesabimiSilBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
            hesabimiSilBtn.addActionListener(e -> aktifHesabiSil());
            altBlok.add(hesabimiSilBtn);
        }

        JPanel ustVeOrta = new JPanel(new BorderLayout());
        ustVeOrta.setBackground(BG_SIDEBAR);
        ustVeOrta.add(yeniEkleBtn, BorderLayout.NORTH);
        ustVeOrta.add(menuListesi, BorderLayout.CENTER);

        sidebar.add(ustVeOrta, BorderLayout.CENTER);
        sidebar.add(altBlok, BorderLayout.SOUTH);

        istatistikleriGuncelle();
        return sidebar;
    }

    private void yedeklemeSecenegiAc() {
        int secim = koyuSecenekDiyalogu(
                "Koleksiyon Yedekleme",
                "Koleksiyon verilerinizi yedekleyin veya mevcut bir yedekten geri yükleyin:",
                new String[]{"Yedek Dışa Aktar", "Yedekten Geri Yükle", "İptal"},
                KEHRIBAR
        );

        if (secim == 0) {
            JFileChooser fc = koyuDosyaSeciciHazirla("Koleksiyon Yedeğini Kaydet");
            fc.setSelectedFile(new File("yedek_" + kullaniciDosyaAdi));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    DosyaYoneticisi.kaydet(kullaniciDosyaAdi, arsiv, izlemeKuyrugu);
                    Files.copy(Paths.get(kullaniciDosyaAdi), fc.getSelectedFile().toPath(), StandardCopyOption.REPLACE_EXISTING);
                    bilgiVer("Koleksiyon yedeği \"" + fc.getSelectedFile().getName() + "\" dosyasına kaydedildi.");
                } catch (IOException ex) {
                    koyuBilgiDiyalogu("Hata", "Yedek alınırken hata oluştu: " + ex.getMessage(), KIRMIZI);
                }
            }
        } else if (secim == 1) {
            JFileChooser fc = koyuDosyaSeciciHazirla("Yedek Dosyası Seç");
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                if (!koyuOnayDiyalogu(
                        "Geri Yükleme Onayı",
                        "Seçilen yedek mevcut koleksiyonunuzun üzerine yüklenecek. Devam etmek istiyor musunuz?",
                        TURUNCU
                )) return;

                try {
                    Files.copy(fc.getSelectedFile().toPath(), Paths.get(kullaniciDosyaAdi), StandardCopyOption.REPLACE_EXISTING);
                    DoublyLinkedList yeniArsiv = new DoublyLinkedList();
                    IzlemePlaniKuyrugu yeniKuyruk = new IzlemePlaniKuyrugu();
                    Map<Integer, YiginTest> yeniYigin = new HashMap<>();
                    int yeniId = DosyaYoneticisi.yukle(kullaniciDosyaAdi, yeniArsiv, yeniKuyruk, yeniYigin);

                    for (Icerik eski : arsiv.diziyeCevir()) {
                        arsiv.sil(eski.getId());
                    }
                    for (Icerik yuklenen : yeniArsiv.diziyeCevir()) {
                        arsiv.ekle(yuklenen);
                        yiginHaritasi.put(yuklenen.getId(), new YiginTest(yuklenen));
                    }
                    detayYedekleri.clear();
                    islemGecmisi.clear();
                    this.siradakiId = yeniId;
                    kartAfisOnbellegi.clear();
                    detayAfisOnbellegi.clear();
                    yatayGorselOnbellegi.clear();

                    vitriniYenile();
                    icerikSec(null);
                    istatistikleriGuncelle();
                    bilgiVer("Yedek başarıyla geri yüklendi.");
                } catch (IOException ex) {
                    koyuBilgiDiyalogu("Hata", "Yedek geri yüklenemedi: " + ex.getMessage(), KIRMIZI);
                }
            }
        }
    }

    private void aktifHesabiSil() {
        if (aktifHesap == null) return;

        GirisArayuzu girisPenceresi = new GirisArayuzu();
        String engelNedeni = girisPenceresi.hesapSilmeEngelNedeni(aktifHesap.kimlik);
        if (engelNedeni != null) {
            girisPenceresi.dispose();
            koyuBilgiDiyalogu("Silme Engellendi", engelNedeni, KEHRIBAR);
            return;
        }

        if (!koyuOnayDiyalogu(
                "Hesap Silme Onayı",
                "\"" + aktifHesap.ad + " " + aktifHesap.soyad + "\" (" + aktifHesap.kimlik + ") hesabınızı ve arşiv dosyalarınızı kalıcı olarak silmek istediğinize emin misiniz?\nBu işlem geri alınamaz.",
                KIRMIZI
        )) {
            girisPenceresi.dispose();
            return;
        }

        try {
            boolean silindi = girisPenceresi.hesabiSilVeOturumuKapat(aktifHesap.kimlik);
            if (silindi) {
                koyuBilgiDiyalogu("Hesap Silindi", "Hesabınız ve arşiv dosyalarınız silindi.", YESIL);
                girisPenceresi.setVisible(true);
                dispose();
            } else {
                girisPenceresi.dispose();
                koyuBilgiDiyalogu("Bilgi", "Hesap kaydı bulunamadı.", KEHRIBAR);
            }
        } catch (Exception ex) {
            girisPenceresi.dispose();
            koyuBilgiDiyalogu("Hata", "Hesap silinirken hata oluştu: " + ex.getMessage(), KIRMIZI);
        }
    }

    private JLabel kategoriBasligi(String metin) {
        JLabel lbl = new JLabel(metin);
        lbl.setForeground(YAZI_IKINCIL);
        lbl.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        lbl.setBorder(new EmptyBorder(0, 10, 4, 0));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private NavButon navButonuEkle(String metin, String sekmeKodu, boolean seciliBaslasin) {
        NavButon btn = new NavButon(metin, sekmeKodu, seciliBaslasin);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 31));
        btn.addActionListener(e -> {
            if (carkDonuyorMu) return;
            aktifSekme = sekmeKodu;
            for (NavButon nb : navButonlari) {
                nb.setAktif(nb == btn);
            }
            vitriniYenile();
        });
        navButonlari.add(btn);
        return btn;
    }

    // 2. orta poster galerisi alanı
    private JPanel ortaVitrinAlaniOlustur() {
        JPanel orta = new JPanel(new BorderLayout(0, 14));
        orta.setBackground(BG_TUVAL);
        orta.setBorder(new EmptyBorder(18, 22, 14, 22));

        JPanel ustKapsayici = new JPanel();
        ustKapsayici.setLayout(new BoxLayout(ustKapsayici, BoxLayout.Y_AXIS));
        ustKapsayici.setBackground(BG_TUVAL);

        JPanel baslikSatiri = new JPanel(new BorderLayout(10, 0));
        baslikSatiri.setBackground(BG_TUVAL);
        baslikSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel solMetinler = new JPanel(new GridLayout(2, 1, 0, 2));
        solMetinler.setBackground(BG_TUVAL);

        bolumBaslikEtiketi = new JLabel("Tüm Koleksiyon");
        bolumBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 22));
        bolumBaslikEtiketi.setForeground(YAZI_ANA);

        bolumAltEtiketi = new JLabel("Çift yönlü bağlı listedeki tüm yapımlar");
        bolumAltEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        bolumAltEtiketi.setForeground(YAZI_IKINCIL);

        solMetinler.add(bolumBaslikEtiketi);
        solMetinler.add(bolumAltEtiketi);

        neIzlesemBtn = new ModernButon("Ne İzlesem?", BG_GIRIS, KEHRIBAR);
        neIzlesemBtn.setToolTipText("Tamamlanmamış yapımlar arasında çarkla rastgele bir öneri seçer");
        neIzlesemBtn.addActionListener(e -> rastgeleOneriSec());

        JPanel sagOneriKutu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        sagOneriKutu.setBackground(BG_TUVAL);
        sagOneriKutu.add(neIzlesemBtn);

        baslikSatiri.add(solMetinler, BorderLayout.CENTER);
        baslikSatiri.add(sagOneriKutu, BorderLayout.EAST);

        JPanel kontrolSatiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        kontrolSatiri.setBackground(BG_TUVAL);
        kontrolSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);

        filtreKriterKutusu = koyuComboBoxOlustur(new String[]{
                "Ara: Tümü",
                "Ada Göre",
                "Türe Göre",
                "Yönetmene Göre"
        });
        filtreKriterKutusu.addActionListener(e -> vitriniYenile());

        aramaAlani = aramaKutusuOlustur();

        siralamaKutusu = koyuComboBoxOlustur(new String[]{
                "Sıralama: Varsayılan",
                "Ada Göre (A-Z)",
                "Puana Göre (Yüksek-Düşük)",
                "Süre (Artan)",
                "Süre (Azalan)",
                "İlerleme (Azalan)"
        });
        siralamaKutusu.addActionListener(e -> vitriniYenile());

        ModernButon temizleBtn = new ModernButon("Temizle", BG_GIRIS, YAZI_IKINCIL);
        temizleBtn.addActionListener(e -> {
            if (carkDonuyorMu) return;
            aramaAlani.setText(ARAMA_IPUCU);
            aramaAlani.setForeground(YAZI_IKINCIL);
            filtreKriterKutusu.setSelectedIndex(0);
            siralamaKutusu.setSelectedIndex(0);
            vitriniYenile();
            bilgiVer("Filtre temizlendi, tüm yapımlar gösteriliyor.");
        });

        ModernButon ikiliAramaBtn = new ModernButon("Tam Ad Arama", BG_GIRIS, YAZI_ANA);
        ikiliAramaBtn.addActionListener(e -> ikiliAramaYap());

        kontrolSatiri.add(filtreKriterKutusu);
        kontrolSatiri.add(aramaAlani);
        kontrolSatiri.add(siralamaKutusu);
        kontrolSatiri.add(temizleBtn);
        kontrolSatiri.add(ikiliAramaBtn);

        ustKapsayici.add(baslikSatiri);
        ustKapsayici.add(Box.createVerticalStrut(10));
        ustKapsayici.add(kontrolSatiri);

        vitrinGridPanel = new JPanel(new GridLayout(0, 4, 16, 16));
        vitrinGridPanel.setBackground(BG_TUVAL);

        JPanel gridSarmalayici = new JPanel(new BorderLayout());
        gridSarmalayici.setBackground(BG_TUVAL);
        gridSarmalayici.add(vitrinGridPanel, BorderLayout.NORTH);

        vitrinScroll = new JScrollPane(gridSarmalayici);
        vitrinScroll.setBorder(null);
        vitrinScroll.getViewport().setBackground(BG_TUVAL);
        vitrinScroll.getVerticalScrollBar().setUnitIncrement(16);

        durumCubugu = new JLabel("Aktif Profil: " + aktifKullaniciAdi + "  |  Veriler " + kullaniciDosyaAdi + " dosyasına kaydedilir.");
        durumCubugu.setForeground(YAZI_IKINCIL);
        durumCubugu.setFont(new Font(FONT_ANA, Font.PLAIN, 12));

        orta.add(ustKapsayici, BorderLayout.NORTH);
        orta.add(vitrinScroll, BorderLayout.CENTER);
        orta.add(durumCubugu, BorderLayout.SOUTH);
        return orta;
    }

    private void vitrinSutunSayisiniGuncelle() {
        if (vitrinGridPanel == null) return;
        boolean cekmeceAcikMi = sagDetayCekmecesi != null && sagDetayCekmecesi.isVisible();
        int hedefSutun = cekmeceAcikMi ? 3 : 4;
        LayoutManager mevcutDuzen = vitrinGridPanel.getLayout();
        if (mevcutDuzen instanceof GridLayout) {
            GridLayout gl = (GridLayout) mevcutDuzen;
            if (gl.getColumns() != hedefSutun) {
                gl.setColumns(hedefSutun);
                vitrinGridPanel.revalidate();
            }
        }
    }

    private void rastgeleOneriSec() {
        if (carkDonuyorMu) return;

        if (sonListelenenDizi == null || sonListelenenDizi.length == 0) {
            koyuBilgiDiyalogu("Öneri Bulunamadı", "Öneri yapılabilecek yapım bulunamadı. Önce koleksiyona yapım ekleyin veya filtreyi temizleyin.", KEHRIBAR);
            return;
        }

        List<Icerik> izlenmemisHavuz = new ArrayList<>();
        for (Icerik i : sonListelenenDizi) {
            if (i.getDurum() != IzlemeDurumu.TAMAMLANDI) {
                izlenmemisHavuz.add(i);
            }
        }

        boolean sadeceTamamlanmamisMi = !izlenmemisHavuz.isEmpty();
        Icerik[] havuz = sadeceTamamlanmamisMi
                ? izlenmemisHavuz.toArray(new Icerik[0])
                : sonListelenenDizi;

        if (havuz.length == 1) {
            Icerik tekIcerik = havuz[0];
            icerikSec(tekIcerik);
            bilgiVer("Listede tek bir uygun yapım var, doğrudan \"" + tekIcerik.getAd() + "\" seçildi.");
            return;
        }

        int hedefIndeks = rastgeleSecici.nextInt(havuz.length);
        if (seciliIcerik != null && havuz[hedefIndeks].getId() == seciliIcerik.getId()) {
            hedefIndeks = (hedefIndeks + 1) % havuz.length;
        }

        final Icerik hedefIcerik = havuz[hedefIndeks];
        final int toplamAdim = Math.max(havuz.length * 2 + hedefIndeks + 3, 12);
        final int[] mevcutAdim = {0};
        final int[] baslangicIndeksi = {0};

        if (seciliIcerik != null) {
            for (int i = 0; i < havuz.length; i++) {
                if (havuz[i].getId() == seciliIcerik.getId()) {
                    baslangicIndeksi[0] = (i + 1) % havuz.length;
                    break;
                }
            }
        }

        carkDonuyorMu = true;
        if (neIzlesemBtn != null) {
            neIzlesemBtn.setEnabled(false);
        }
        bilgiVer("Çark dönüyor, senin için bir yapım seçiliyor...");

        if (carkZamanlayicisi != null && carkZamanlayicisi.isRunning()) {
            carkZamanlayicisi.stop();
        }

        carkZamanlayicisi = new Timer(55, null);
        carkZamanlayicisi.addActionListener(e -> {
            int aktifIndeks = (baslangicIndeksi[0] + mevcutAdim[0]) % havuz.length;
            carkVurguluId = havuz[aktifIndeks].getId();
            kartVurgulariniGuncelle();

            mevcutAdim[0]++;
            double ilerleme = (double) mevcutAdim[0] / toplamAdim;
            int sonrakiGecikme = (int) (55 + Math.pow(ilerleme, 2.2) * 210);
            carkZamanlayicisi.setDelay(sonrakiGecikme);

            if (mevcutAdim[0] >= toplamAdim) {
                carkZamanlayicisi.stop();
                carkVurguluId = null;
                carkDonuyorMu = false;
                if (neIzlesemBtn != null) {
                    neIzlesemBtn.setEnabled(true);
                }
                icerikSec(hedefIcerik);
                if (sadeceTamamlanmamisMi) {
                    bilgiVer("Öneri (İzlenmemiş): \"" + hedefIcerik.getAd() + "\" (" + hedefIcerik.getTur() + ") senin için seçildi.");
                } else {
                    bilgiVer("Listedeki tüm yapımlar tamamlanmış; arşivden \"" + hedefIcerik.getAd() + "\" seçildi.");
                }
            }
        });
        carkZamanlayicisi.start();
    }

    private JTextField aramaKutusuOlustur() {
        JTextField tf = new JTextField(ARAMA_IPUCU, 15);
        tf.setPreferredSize(new Dimension(185, 34));
        tf.setBackground(BG_GIRIS);
        tf.setForeground(YAZI_IKINCIL);
        tf.setCaretColor(KEHRIBAR);
        tf.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        tf.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(5, 10, 5, 10)));

        tf.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (ARAMA_IPUCU.equals(tf.getText())) {
                    tf.setText("");
                    tf.setForeground(YAZI_ANA);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (tf.getText().trim().isEmpty()) {
                    tf.setText(ARAMA_IPUCU);
                    tf.setForeground(YAZI_IKINCIL);
                }
            }
        });

        tf.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { vitriniYenile(); }
            @Override public void removeUpdate(DocumentEvent e) { vitriniYenile(); }
            @Override public void changedUpdate(DocumentEvent e) { vitriniYenile(); }
        });

        return tf;
    }

    private String aktifAramaMetniniGetir() {
        if (aramaAlani == null) return "";
        String metin = aramaAlani.getText().trim();
        if (metin.isEmpty() || ARAMA_IPUCU.equals(metin)) return "";
        return metin;
    }

    // 3. sağ detay çekmecesi (ferah yerleşim ve kaydırma desteği)
    private JComponent sagDetayCekmecesiOlustur() {
        JPanel cekmece = new JPanel(new BorderLayout(0, 12));
        cekmece.setBackground(BG_SIDEBAR);
        cekmece.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel ustBilgi = new JPanel(new BorderLayout(12, 0));
        ustBilgi.setBackground(BG_SIDEBAR);

        detayAfisKutu = new JPanel();
        detayAfisKutu.setLayout(new BoxLayout(detayAfisKutu, BoxLayout.Y_AXIS));
        detayAfisKutu.setBackground(BG_SIDEBAR);

        detayAfisEtiketi = new JLabel("", SwingConstants.CENTER);
        detayAfisEtiketi.setPreferredSize(new Dimension(105, 152));
        detayAfisEtiketi.setMinimumSize(new Dimension(60, 60));
        detayAfisEtiketi.setMaximumSize(new Dimension(160, 160));
        detayAfisEtiketi.setBorder(new LineBorder(KENARLIK, 1));
        detayAfisEtiketi.setOpaque(true);
        detayAfisEtiketi.setBackground(BG_TUVAL);
        detayAfisEtiketi.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel afisButonSatiri = new JPanel(new GridLayout(1, 0, 4, 0));
        afisButonSatiri.setBackground(BG_SIDEBAR);
        afisButonSatiri.setAlignmentX(Component.LEFT_ALIGNMENT);
        afisButonSatiri.setMaximumSize(new Dimension(160, 28));

        afisSecBtn = new ModernButon("Afiş Ekle", BG_GIRIS, YAZI_ANA);
        afisSecBtn.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        afisSecBtn.setBorder(new EmptyBorder(5, 6, 5, 6));
        afisSecBtn.addActionListener(e -> afisSecVeYukle());

        afisKaldirBtn = new ModernButon("Kaldır", KIRMIZI, Color.WHITE);
        afisKaldirBtn.setFont(new Font(FONT_ANA, Font.BOLD, 10));
        afisKaldirBtn.setBorder(new EmptyBorder(5, 6, 5, 6));
        afisKaldirBtn.setVisible(false);
        afisKaldirBtn.addActionListener(e -> afisKaldir());

        afisButonSatiri.add(afisSecBtn);
        afisButonSatiri.add(afisKaldirBtn);

        detayAfisKutu.add(detayAfisEtiketi);
        detayAfisKutu.add(Box.createVerticalStrut(6));
        detayAfisKutu.add(afisButonSatiri);

        JPanel metinBilgi = new JPanel();
        metinBilgi.setLayout(new BoxLayout(metinBilgi, BoxLayout.Y_AXIS));
        metinBilgi.setBackground(BG_SIDEBAR);

        JPanel baslikUstSatir = new JPanel(new BorderLayout(6, 0));
        baslikUstSatir.setBackground(BG_SIDEBAR);
        baslikUstSatir.setAlignmentX(Component.LEFT_ALIGNMENT);
        baslikUstSatir.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

        detayBaslikEtiketi = new JLabel("Seçim Yok");
        detayBaslikEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 16));
        detayBaslikEtiketi.setForeground(YAZI_ANA);

        ModernButon cekmeceKapatBtn = new ModernButon("×", BG_GIRIS, YAZI_IKINCIL);
        cekmeceKapatBtn.setFont(new Font(FONT_ANA, Font.BOLD, 13));
        cekmeceKapatBtn.setBorder(new EmptyBorder(4, 9, 4, 9));
        cekmeceKapatBtn.setToolTipText("Detay panelini kapat ve seçimi kaldır");
        cekmeceKapatBtn.addActionListener(e -> {
            if (!carkDonuyorMu) {
                icerikSec(null);
            }
        });

        baslikUstSatir.add(detayBaslikEtiketi, BorderLayout.CENTER);
        baslikUstSatir.add(cekmeceKapatBtn, BorderLayout.EAST);

        detayMetaEtiketi = new JLabel("<html>Koleksiyondan bir karta tıklayın</html>");
        detayMetaEtiketi.setFont(new Font(FONT_ANA, Font.PLAIN, 12));
        detayMetaEtiketi.setForeground(YAZI_IKINCIL);
        detayMetaEtiketi.setAlignmentX(Component.LEFT_ALIGNMENT);

        detayDurumEtiketi = new JLabel("");
        detayDurumEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        detayDurumEtiketi.setForeground(KEHRIBAR);
        detayDurumEtiketi.setAlignmentX(Component.LEFT_ALIGNMENT);

        detayIlerlemeBari = new JProgressBar(0, 100);
        detayIlerlemeBari.setPreferredSize(new Dimension(150, 6));
        detayIlerlemeBari.setMaximumSize(new Dimension(190, 6));
        detayIlerlemeBari.setBackground(BG_GIRIS);
        detayIlerlemeBari.setForeground(KEHRIBAR);
        detayIlerlemeBari.setBorderPainted(false);
        detayIlerlemeBari.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel puanEtiket = new JLabel("Genel Puan");
        puanEtiket.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        puanEtiket.setForeground(YAZI_IKINCIL);
        puanEtiket.setAlignmentX(Component.LEFT_ALIGNMENT);

        yildizPaneli = new YildizPaneli(20, secilenYildiz -> {
            if (seciliIcerik == null) return;
            double eskiYildiz = seciliIcerik.getPuan() / 2.0;
            if (Math.abs(eskiYildiz - secilenYildiz) < 0.001) {
                yiginaIslemKaydet(seciliIcerik, "Puan sıfırlandı");
                seciliIcerik.setPuan(0.0);
                yildizPaneli.setYildizDegeri(0.0);
                degisiklikleriKaydet();
                vitriniYenile();
                icerikSec(seciliIcerik);
                bilgiVer("\"" + seciliIcerik.getAd() + "\" puanı sıfırlandı.");
                return;
            }
            double yeniPuan = secilenYildiz * 2.0;
            yiginaIslemKaydet(seciliIcerik, "Puan (" + eskiYildiz + " -> " + secilenYildiz + " yıldız)");
            seciliIcerik.setPuan(yeniPuan);
            degisiklikleriKaydet();
            vitriniYenile();
            icerikSec(seciliIcerik);
            String yildizStr = (secilenYildiz % 1 == 0) ? String.valueOf((int) secilenYildiz) : String.valueOf(secilenYildiz);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" için " + yildizStr + " yıldız (" + yeniPuan + "/10) verildi.");
        });
        yildizPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);

        metinBilgi.add(baslikUstSatir);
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

        ustBilgi.add(detayAfisKutu, BorderLayout.WEST);
        ustBilgi.add(metinBilgi, BorderLayout.CENTER);

        JPanel aksiyonGrid = new JPanel(new GridLayout(3, 2, 8, 8));
        aksiyonGrid.setBackground(BG_SIDEBAR);

        detayIlerletBtn = new ModernButon("İlerlet", YESIL, new Color(17, 18, 21));
        detayFavBtn = new ModernButon("Favoriye Ekle", FAVORI_KIRMIZI, Color.WHITE);
        detayKuyrukBtn = new ModernButon("Sıraya Al", MAVI, Color.WHITE);
        ModernButon duzenleBtn = new ModernButon("Düzenle", BG_GIRIS, YAZI_ANA);
        geriAlBtn = new ModernButon("Geri Al", TURUNCU, Color.WHITE);
        ModernButon puanSifirlaBtn = new ModernButon("Puanı Sıfırla", BG_GIRIS, YAZI_IKINCIL);

        detayIlerletBtn.addActionListener(e -> seciliIcerigiIlerlet());
        detayFavBtn.addActionListener(e -> seciliIcerigiFavorile());
        detayKuyrukBtn.addActionListener(e -> seciliKuyrukDurumuDegistir());
        duzenleBtn.addActionListener(e -> seciliIcerigiDuzenle());
        geriAlBtn.addActionListener(e -> seciliIcerigiGeriAl());
        puanSifirlaBtn.addActionListener(e -> {
            if (seciliIcerik == null) return;
            if (seciliIcerik.getPuan() <= 0.0) {
                bilgiVer("\"" + seciliIcerik.getAd() + "\" için zaten genel puan verilmemiş.");
                return;
            }
            yiginaIslemKaydet(seciliIcerik, "Puan sıfırlandı");
            seciliIcerik.setPuan(0.0);
            yildizPaneli.setYildizDegeri(0.0);
            degisiklikleriKaydet();
            vitriniYenile();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" puanı sıfırlandı.");
        });

        aksiyonGrid.add(detayIlerletBtn);
        aksiyonGrid.add(detayFavBtn);
        aksiyonGrid.add(detayKuyrukBtn);
        aksiyonGrid.add(duzenleBtn);
        aksiyonGrid.add(geriAlBtn);
        aksiyonGrid.add(puanSifirlaBtn);

        bolumGrafikPaneli = new BolumGrafikPaneli();
        bolumGrafikPaneli.setVisible(false);

        JPanel gunlukKapsayici = new JPanel();
        gunlukKapsayici.setLayout(new BoxLayout(gunlukKapsayici, BoxLayout.Y_AXIS));
        gunlukKapsayici.setBackground(BG_SIDEBAR);
        gunlukKapsayici.setBorder(new EmptyBorder(4, 0, 0, 0));

        JPanel notUstBar = new JPanel(new BorderLayout(4, 0));
        notUstBar.setBackground(BG_SIDEBAR);
        notUstBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        notUstBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel gunlukBaslik = new JLabel("İzleme Notu");
        gunlukBaslik.setForeground(YAZI_IKINCIL);
        gunlukBaslik.setFont(new Font(FONT_ANA, Font.BOLD, 11));
        notUstBar.add(gunlukBaslik, BorderLayout.WEST);

        JPanel bolumSeciciler = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        bolumSeciciler.setBackground(BG_SIDEBAR);
        bolumSeciciler.setAlignmentX(Component.LEFT_ALIGNMENT);
        bolumSeciciler.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        sezonNotSecici = koyuComboBoxOlustur(new String[]{"Genel"});
        sezonNotSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        sezonNotSecici.setPreferredSize(new Dimension(80, 28));
        sezonNotSecici.setVisible(false);
        sezonNotSecici.addActionListener(e -> sezonSecimiDegisti());

        bolumNotSecici = koyuComboBoxOlustur(new String[]{"B1"});
        bolumNotSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        bolumNotSecici.setPreferredSize(new Dimension(76, 28));
        bolumNotSecici.setVisible(false);
        bolumNotSecici.addActionListener(e -> seciliBolumNotunuYukle());

        bolumPuanSecici = koyuComboBoxOlustur(BOLUM_PUAN_SECENEKLERI);
        bolumPuanSecici.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        bolumPuanSecici.setPreferredSize(new Dimension(98, 28));
        bolumPuanSecici.setVisible(false);
        bolumPuanSecici.addActionListener(e -> seciliBolumePuanVer());

        bolumSeciciler.add(sezonNotSecici);
        bolumSeciciler.add(bolumNotSecici);
        bolumSeciciler.add(bolumPuanSecici);

        yorumAlani = new JTextArea(3, 20);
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
        notIcerikKartlari.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        notIcerikKartlari.setAlignmentX(Component.LEFT_ALIGNMENT);
        notIcerikKartlari.add(yazmaScroll, "YAZMA");
        notIcerikKartlari.add(okumaKarti, "OKUMA");

        notAksiyonBtn = new ModernButon("Notu Kaydet", BG_GIRIS, KEHRIBAR);
        notAksiyonBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        notAksiyonBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        notAksiyonBtn.addActionListener(e -> notButonunaTiklandi());

        gunlukKapsayici.add(notUstBar);
        gunlukKapsayici.add(Box.createVerticalStrut(6));
        gunlukKapsayici.add(bolumSeciciler);
        gunlukKapsayici.add(Box.createVerticalStrut(6));
        gunlukKapsayici.add(notIcerikKartlari);
        gunlukKapsayici.add(Box.createVerticalStrut(8));
        gunlukKapsayici.add(notAksiyonBtn);

        JPanel ustBlok = new JPanel();
        ustBlok.setLayout(new BoxLayout(ustBlok, BoxLayout.Y_AXIS));
        ustBlok.setBackground(BG_SIDEBAR);

        ustBilgi.setAlignmentX(Component.LEFT_ALIGNMENT);
        aksiyonGrid.setAlignmentX(Component.LEFT_ALIGNMENT);
        bolumGrafikPaneli.setAlignmentX(Component.LEFT_ALIGNMENT);
        gunlukKapsayici.setAlignmentX(Component.LEFT_ALIGNMENT);

        ustBlok.add(ustBilgi);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(aksiyonGrid);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(bolumGrafikPaneli);
        ustBlok.add(Box.createVerticalStrut(12));
        ustBlok.add(gunlukKapsayici);

        ModernButon silBtn = new ModernButon("Arşivden Sil", KIRMIZI, Color.WHITE);
        silBtn.addActionListener(e -> seciliIcerigiSil());

        cekmece.add(ustBlok, BorderLayout.NORTH);
        cekmece.add(silBtn, BorderLayout.SOUTH);

        JScrollPane cekmeceScroll = new JScrollPane(cekmece);
        cekmeceScroll.setPreferredSize(new Dimension(465, 0));
        cekmeceScroll.setMinimumSize(new Dimension(465, 0));
        cekmeceScroll.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, KENARLIK));
        cekmeceScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        cekmeceScroll.getViewport().setBackground(BG_SIDEBAR);
        cekmeceScroll.getVerticalScrollBar().setUnitIncrement(16);
        return cekmeceScroll;
    }

    private void sezonSecimiDegisti() {
        if (secicilerGuncelleniyor || !(seciliIcerik instanceof Dizi)) return;
        Dizi d = (Dizi) seciliIcerik;
        int sezonIndeks = sezonNotSecici.getSelectedIndex();

        secicilerGuncelleniyor = true;
        if (sezonIndeks <= 0) {
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
        } else {
            int bolumAdet = d.getSezonBolumSayisi(sezonIndeks);
            DefaultComboBoxModel<String> bolumModel = new DefaultComboBoxModel<>();
            for (int b = 1; b <= bolumAdet; b++) {
                String isaret = !d.getSezonBolumNotu(sezonIndeks, b).isEmpty() ? " *" : "";
                bolumModel.addElement("B" + b + isaret);
            }
            bolumNotSecici.setModel(bolumModel);
            bolumNotSecici.setSelectedIndex(0);
            bolumNotSecici.setVisible(true);
            bolumPuanSecici.setVisible(true);
        }
        secicilerGuncelleniyor = false;

        bolumGrafikPaneli.setDizi(d, sezonIndeks);
        seciliBolumNotunuYukle();
    }

    private void seciliBolumePuanVer() {
        if (secicilerGuncelleniyor) return;
        if (!(seciliIcerik instanceof Dizi)) return;
        int sezonNo = sezonNotSecici.getSelectedIndex();
        if (sezonNo <= 0 || !bolumNotSecici.isVisible()) return;

        int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
        Dizi dizi = (Dizi) seciliIcerik;
        int secim = bolumPuanSecici.getSelectedIndex();
        double yeniPuan = secim * 0.5;
        yiginaIslemKaydet(dizi, String.format("S%02dB%02d puan güncellendi", sezonNo, bolumNo));
        dizi.setSezonBolumPuani(sezonNo, bolumNo, yeniPuan);

        degisiklikleriKaydet();
        bolumGrafikPaneli.setDizi(dizi, sezonNo);
        if (yeniPuan > 0.0) {
            bilgiVer(String.format("S%02dB%02d bölüm puanı %s olarak güncellendi.", sezonNo, bolumNo, puanMetniBicimle(yeniPuan)));
        } else {
            bilgiVer(String.format("S%02dB%02d bölüm puanı temizlendi.", sezonNo, bolumNo));
        }
    }

    private ImageIcon afisIkonuHazirla(File dosya, boolean detayCekmecesiMi) {
        String anahtar = dosya.getAbsolutePath() + "|" + dosya.lastModified();
        Map<String, ImageIcon> hedefOnbellek = detayCekmecesiMi ? detayAfisOnbellegi : kartAfisOnbellegi;
        if (hedefOnbellek.containsKey(anahtar)) {
            return hedefOnbellek.get(anahtar);
        }

        try {
            BufferedImage img = ImageIO.read(dosya);
            if (img == null) return null;

            int w = img.getWidth();
            int h = img.getHeight();
            boolean yatayMi = w > h;
            yatayGorselOnbellegi.put(anahtar, yatayMi);

            int hedefGenislik;
            int hedefYukseklik;

            if (detayCekmecesiMi) {
                if (yatayMi) {
                    hedefGenislik = 148;
                    hedefYukseklik = 96;
                } else {
                    hedefGenislik = 105;
                    hedefYukseklik = 152;
                }
            } else {
                if (yatayMi) {
                    hedefGenislik = 124;
                    hedefYukseklik = 82;
                } else {
                    hedefGenislik = 88;
                    hedefYukseklik = 128;
                }
            }

            double oran = Math.min((double) hedefGenislik / w, (double) hedefYukseklik / h);
            int yeniW = Math.max(1, (int) Math.round(w * oran));
            int yeniH = Math.max(1, (int) Math.round(h * oran));

            Image olcekli = img.getScaledInstance(yeniW, yeniH, Image.SCALE_SMOOTH);
            ImageIcon ikon = new ImageIcon(olcekli);
            hedefOnbellek.put(anahtar, ikon);
            return ikon;
        } catch (IOException e) {
            return null;
        }
    }

    private boolean gorselYatayMi(File dosya) {
        String anahtar = dosya.getAbsolutePath() + "|" + dosya.lastModified();
        if (yatayGorselOnbellegi.containsKey(anahtar)) {
            return yatayGorselOnbellegi.get(anahtar);
        }
        try {
            BufferedImage img = ImageIO.read(dosya);
            boolean yatay = img != null && img.getWidth() > img.getHeight();
            yatayGorselOnbellegi.put(anahtar, yatay);
            return yatay;
        } catch (IOException e) {
            return false;
        }
    }

    private void notButonunaTiklandi() {
        if (seciliIcerik == null) return;

        if (notDuzenlemeModu) {
            String yazilan = yorumAlani.getText().trim();
            int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;

            yiginaIslemKaydet(seciliIcerik, "Not güncellendi");
            if (sezonIndeks <= 0) {
                seciliIcerik.setYorum(yazilan);
            } else if (seciliIcerik instanceof Dizi) {
                int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
                ((Dizi) seciliIcerik).setSezonBolumNotu(sezonIndeks, bolumNo, yazilan);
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
        int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;
        if (sezonIndeks <= 0) {
            String y = seciliIcerik.getYorum();
            return (y == null || y.trim().equals("-") || y.trim().equals(".")) ? "" : y.trim();
        } else if (seciliIcerik instanceof Dizi) {
            int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
            return ((Dizi) seciliIcerik).getSezonBolumNotu(sezonIndeks, bolumNo);
        }
        return "";
    }

    private void seciliBolumNotunuYukle() {
        if (secicilerGuncelleniyor) return;
        int sezonIndeks = sezonNotSecici.isVisible() ? sezonNotSecici.getSelectedIndex() : 0;

        if (seciliIcerik instanceof Dizi && sezonIndeks > 0 && bolumNotSecici.isVisible()) {
            int bolumNo = bolumNotSecici.getSelectedIndex() + 1;
            bolumPuanSecici.setVisible(true);
            secicilerGuncelleniyor = true;
            double puan = ((Dizi) seciliIcerik).getSezonBolumPuani(sezonIndeks, bolumNo);
            bolumPuanSecici.setSelectedIndex(puanIndeksiHesapla(puan));
            secicilerGuncelleniyor = false;
        } else {
            bolumPuanSecici.setVisible(false);
        }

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
            notAksiyonBtn.setRenkler(BG_GIRIS, KEHRIBAR);
        } else {
            String htmlMetin = "<html><body style='width:235px;'>" + metin.replace("\n", "<br>") + "</body></html>";
            okunanNotEtiketi.setText(htmlMetin);
            notKartLayout.show(notIcerikKartlari, "OKUMA");
            notAksiyonBtn.setText("Notu Düzenle");
            notAksiyonBtn.setRenkler(BG_GIRIS, YAZI_ANA);
        }
    }

    private void kartVurgulariniGuncelle() {
        for (Map.Entry<Integer, JPanel> entry : vitrinKartHaritasi.entrySet()) {
            int id = entry.getKey();
            JPanel kart = entry.getValue();
            boolean vurguluMu = (carkVurguluId != null)
                    ? (carkVurguluId == id)
                    : (seciliIcerik != null && seciliIcerik.getId() == id);
            kart.putClientProperty("vurguluMu", vurguluMu);
            kart.setBackground(vurguluMu ? BG_KART_HOVER : BG_KART);
            kart.repaint();
        }
    }

    private void vitriniYenile() {
        if (vitrinGridPanel == null) return;
        vitrinSutunSayisiniGuncelle();
        Icerik[] liste = arsiv.diziyeCevir();
        Locale tr = Locale.of("tr", "TR");
        String aranan = aktifAramaMetniniGetir().toLowerCase(tr);
        int kriterIndeks = filtreKriterKutusu != null ? filtreKriterKutusu.getSelectedIndex() : 0;

        List<Icerik> suzulmus = new ArrayList<>();
        for (Icerik i : liste) {
            if (!aranan.isEmpty()) {
                boolean adEslesir = i.getAd().toLowerCase(tr).contains(aranan);
                boolean turEslesir = i.getTur().toLowerCase(tr).contains(aranan);
                boolean yonetmenEslesir = (i instanceof Film)
                        && ((Film) i).getYonetmen().toLowerCase(tr).contains(aranan);

                if (kriterIndeks == 1 && !adEslesir) continue;
                else if (kriterIndeks == 2 && !turEslesir) continue;
                else if (kriterIndeks == 3 && !yonetmenEslesir) continue;
                else if (kriterIndeks == 0 && !adEslesir && !turEslesir && !yonetmenEslesir) continue;
            }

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
            Arrays.sort(sonDizi, (a, b) -> Double.compare(b.getPuan(), a.getPuan()));
        } else if (siralaSecim == 3) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, true);
        } else if (siralaSecim == 4) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.SURE, false);
        } else if (siralaSecim == 5) {
            sonDizi = IcerikSiralayici.sirala(sonDizi, SiralamaKriteri.TAMAMLANMA, false);
        }

        this.sonListelenenDizi = sonDizi;

        switch (aktifSekme) {
            case "FAVORI":
                bolumBaslikEtiketi.setText("Favorilerim");
                bolumAltEtiketi.setText("Favori olarak işaretlediğin yapımlar (" + sonDizi.length + " kayıt)");
                break;
            case "KUYRUK":
                bolumBaslikEtiketi.setText("İzleme Sırası");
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
                bolumAltEtiketi.setText("Sezon ve bölüm bazlı takip edilen diziler (" + sonDizi.length + " kayıt)");
                break;
            default:
                bolumBaslikEtiketi.setText("Tüm Koleksiyon");
                if (arsiv.getBoyut() == 0) {
                    bolumAltEtiketi.setText("Koleksiyonun şu an boş. Sol üstteki '+ Yeni Yapım Ekle' butonuna basarak başlayabilirsin.");
                } else {
                    bolumAltEtiketi.setText("Koleksiyondaki tüm yapımlar (" + sonDizi.length + " kayıt)");
                }
                break;
        }

        vitrinGridPanel.removeAll();
        vitrinKartHaritasi.clear();
        int kuyrukSira = 1;
        for (Icerik icerik : sonDizi) {
            int siraNo = "KUYRUK".equals(aktifSekme) ? kuyrukSira++ : -1;
            JPanel kart = posterKartiOlustur(icerik, siraNo);
            vitrinGridPanel.add(kart);
            vitrinKartHaritasi.put(icerik.getId(), kart);
        }

        vitrinGridPanel.revalidate();
        vitrinGridPanel.repaint();
    }

    private JPanel posterKartiOlustur(Icerik icerik, int kuyrukSiraNo) {
        boolean vurguluMu = (carkVurguluId != null)
                ? (carkVurguluId == icerik.getId())
                : (seciliIcerik != null && seciliIcerik.getId() == icerik.getId());
        boolean filmMi = icerik instanceof Film;

        JPanel kart = new JPanel(new BorderLayout(12, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean aktifVurgu = Boolean.TRUE.equals(getClientProperty("vurguluMu"));
                g2.setColor(getBackground());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 16, 16));
                g2.setColor(aktifVurgu ? KEHRIBAR : KENARLIK);
                g2.setStroke(new BasicStroke(aktifVurgu ? 2f : 1f));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 16, 16));
                g2.dispose();
            }
        };
        kart.putClientProperty("vurguluMu", vurguluMu);
        kart.setOpaque(false);
        kart.setBackground(vurguluMu ? BG_KART_HOVER : BG_KART);
        kart.setBorder(new EmptyBorder(12, 12, 12, 12));
        kart.setCursor(new Cursor(Cursor.HAND_CURSOR));
        kart.setPreferredSize(new Dimension(0, 154));

        JLabel miniPoster = new JLabel("", SwingConstants.CENTER);
        miniPoster.setOpaque(true);
        miniPoster.setBackground(BG_TUVAL);
        miniPoster.setBorder(new LineBorder(KENARLIK, 1));

        String afisYol = icerik.getAfisYolu();
        File afisDosyasi = (afisYol != null && !afisYol.isEmpty()) ? new File(afisYol) : null;

        if (afisDosyasi != null && afisDosyasi.exists()) {
            boolean yatay = gorselYatayMi(afisDosyasi);
            miniPoster.setPreferredSize(yatay ? new Dimension(124, 82) : new Dimension(88, 128));
            ImageIcon ikon = afisIkonuHazirla(afisDosyasi, false);
            miniPoster.setIcon(ikon);
        } else {
            miniPoster.setPreferredSize(new Dimension(88, 128));
            Color[] kapakRenkleri = {
                    new Color(46, 52, 64),
                    new Color(38, 52, 62),
                    new Color(58, 48, 38),
                    new Color(40, 56, 48),
                    new Color(56, 40, 46)
            };
            miniPoster.setBackground(kapakRenkleri[icerik.getId() % kapakRenkleri.length]);
            miniPoster.setForeground(YAZI_ANA);
            miniPoster.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            String kisaAd = icerik.getAd().length() > 14 ? icerik.getAd().substring(0, 13) + "..." : icerik.getAd();
            miniPoster.setText("<html><center><span style='font-size:9px;color:#98A0AE;'>" + (filmMi ? "Film" : "Dizi") + "</span><br><br>" + kisaAd + "</center></html>");
        }

        JPanel posterSarmalayici = new JPanel(new GridBagLayout());
        posterSarmalayici.setOpaque(false);
        posterSarmalayici.add(miniPoster);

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

        JLabel tipLbl = new JLabel(filmMi ? "Film" : ((Dizi) icerik).getSezonSayisi() + " Sezon Dizi");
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

        String altSatirMetni;
        if (filmMi) {
            String sureBilgisi = icerik.toplamSure() > 0 ? " - " + icerik.toplamSure() + " dk" : "";
            altSatirMetni = ((Film) icerik).getYonetmen() + sureBilgisi;
        } else {
            Dizi d = (Dizi) icerik;
            altSatirMetni = d.mevcutSezonBolumEtiketi() + " (" + d.getIzlenenBolum() + "/" + d.getToplamBolum() + ")";
        }
        JLabel altLbl = new JLabel(altSatirMetni);
        altLbl.setForeground(YAZI_IKINCIL);
        altLbl.setFont(new Font(FONT_ANA, Font.PLAIN, 11));
        altLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel altRozet = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        altRozet.setOpaque(false);
        altRozet.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (icerik.getPuan() > 0) {
            double yildizDegeri = Math.round(icerik.getPuan()) / 2.0;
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
            durumLbl.setForeground(YAZI_IKINCIL);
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

        kart.add(posterSarmalayici, BorderLayout.WEST);
        kart.add(icerikBilgi, BorderLayout.CENTER);

        kart.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!carkDonuyorMu && !Boolean.TRUE.equals(kart.getClientProperty("vurguluMu"))) {
                    kart.setBackground(BG_KART_HOVER);
                    kart.repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!carkDonuyorMu && !Boolean.TRUE.equals(kart.getClientProperty("vurguluMu"))) {
                    kart.setBackground(BG_KART);
                    kart.repaint();
                }
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                if (carkDonuyorMu) return;
                boolean zatenAcikMi = seciliIcerik != null
                        && seciliIcerik.getId() == icerik.getId()
                        && sagDetayCekmecesi != null
                        && sagDetayCekmecesi.isVisible();
                icerikSec(zatenAcikMi ? null : icerik);
            }
        });

        return kart;
    }

    private void icerikSec(Icerik icerik) {
        this.seciliIcerik = icerik;
        kartVurgulariniGuncelle();
        geriAlIpucuGuncelle();

        if (icerik == null) {
            if (sagDetayCekmecesi != null && sagDetayCekmecesi.isVisible()) {
                sagDetayCekmecesi.setVisible(false);
                vitrinSutunSayisiniGuncelle();
                revalidate();
                repaint();
            }
            return;
        }

        if (sagDetayCekmecesi != null && !sagDetayCekmecesi.isVisible()) {
            sagDetayCekmecesi.setVisible(true);
            vitrinSutunSayisiniGuncelle();
            revalidate();
            repaint();
        }

        detayBaslikEtiketi.setText(icerik.getAd());
        boolean filmMi = icerik instanceof Film;
        String favSatiri = icerik.isFavoriMi() ? "<br><span style='color:#E06C75;'>Favorilerde</span>" : "";

        String yol = icerik.getAfisYolu();
        File afisDosyasi = (yol != null && !yol.isEmpty()) ? new File(yol) : null;
        boolean yatayAfis = afisDosyasi != null && afisDosyasi.exists() && gorselYatayMi(afisDosyasi);
        int metinGenislik = yatayAfis ? 215 : 235;

        String detay;
        if (filmMi) {
            String sureSatiri = icerik.toplamSure() > 0 ? "<br>Süre: " + icerik.toplamSure() + " dk" : "";
            detay = "<html><div style='width:" + metinGenislik + "px;'>Tür: " + icerik.getTur() + "<br>Yönetmen: " + ((Film) icerik).getYonetmen() + sureSatiri + favSatiri + "</div></html>";
        } else {
            Dizi d = (Dizi) icerik;
            detay = "<html><div style='width:" + metinGenislik + "px;'>Tür: " + d.getTur()
                    + "<br>Sezon Bölümleri: " + sezonBolumMetniniKisaBicimle(d)
                    + "<br>İlerleme: " + d.mevcutSezonBolumEtiketi() + " (" + d.getIzlenenBolum() + "/" + d.getToplamBolum() + ")"
                    + favSatiri + "</div></html>";
        }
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
            secicilerGuncelleniyor = true;
            DefaultComboBoxModel<String> sezonModel = new DefaultComboBoxModel<>();
            sezonModel.addElement("Genel");
            for (int s = 1; s <= d.getSezonSayisi(); s++) {
                String notIsareti = d.sezondaNotVarMi(s) ? " *" : "";
                sezonModel.addElement("S" + s + notIsareti);
            }
            sezonNotSecici.setModel(sezonModel);
            sezonNotSecici.setSelectedIndex(0);
            sezonNotSecici.setVisible(true);
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
            secicilerGuncelleniyor = false;

            bolumGrafikPaneli.setDizi(d, 0);
            bolumGrafikPaneli.setVisible(true);
        } else {
            sezonNotSecici.setVisible(false);
            bolumNotSecici.setVisible(false);
            bolumPuanSecici.setVisible(false);
            bolumGrafikPaneli.setVisible(false);
        }

        seciliBolumNotunuYukle();

        if (icerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            detayIlerletBtn.setText("Tekrar İzle");
        } else {
            detayIlerletBtn.setText(filmMi ? "İzlendi Yap" : "+1 Bölüm");
        }

        detayFavBtn.setText(icerik.isFavoriMi() ? "Favoriden Çıkar" : "Favoriye Ekle");
        detayKuyrukBtn.setText(izlemeKuyrugu.planda(icerik.getId()) ? "Sıradan Çıkar" : "Sıraya Al");

        ImageIcon ikon = (afisDosyasi != null && afisDosyasi.exists()) ? afisIkonuHazirla(afisDosyasi, true) : null;
        if (ikon != null) {
            Dimension gorselBoyutu = new Dimension(ikon.getIconWidth(), ikon.getIconHeight());
            detayAfisEtiketi.setPreferredSize(gorselBoyutu);
            detayAfisEtiketi.setMinimumSize(gorselBoyutu);
            detayAfisEtiketi.setMaximumSize(gorselBoyutu);
            detayAfisEtiketi.setText("");
            detayAfisEtiketi.setIcon(ikon);
            afisSecBtn.setText("Değiştir");
            afisKaldirBtn.setVisible(true);
        } else {
            Dimension bosBoyut = new Dimension(105, 152);
            detayAfisEtiketi.setPreferredSize(bosBoyut);
            detayAfisEtiketi.setMinimumSize(bosBoyut);
            detayAfisEtiketi.setMaximumSize(bosBoyut);
            detayAfisEtiketi.setIcon(null);
            detayAfisEtiketi.setForeground(YAZI_IKINCIL);
            detayAfisEtiketi.setFont(new Font(FONT_ANA, Font.BOLD, 11));
            detayAfisEtiketi.setText("<html><center>Afiş<br>Yok</center></html>");
            afisSecBtn.setText("Afiş Ekle");
            afisKaldirBtn.setVisible(false);
        }
        if (detayAfisKutu != null) {
            detayAfisKutu.revalidate();
            detayAfisKutu.repaint();
        }
        detayAfisEtiketi.revalidate();
        detayAfisEtiketi.repaint();
    }

    private int sezonScrollYuksekligiHesapla(int sezonSayisi) {
        return Math.min(160, Math.max(38, sezonSayisi * 34 + 6));
    }

    private JPanel sezonKutulariniOlustur(int adet, int[] mevcutDegerler, List<JTextField> ciktiAlanlari) {
        JPanel listePaneli = new JPanel();
        listePaneli.setLayout(new BoxLayout(listePaneli, BoxLayout.Y_AXIS));
        listePaneli.setOpaque(true);
        listePaneli.setBackground(BG_KART);
        ciktiAlanlari.clear();

        int guvenliAdet = Math.max(1, Math.min(200, adet));
        for (int i = 0; i < guvenliAdet; i++) {
            int varsayilan = (mevcutDegerler != null && i < mevcutDegerler.length) ? mevcutDegerler[i] : 1;
            JTextField tf = new JTextField(String.valueOf(varsayilan), 8);
            tf.setOpaque(true);
            tf.setBackground(BG_GIRIS);
            tf.setForeground(YAZI_ANA);
            tf.setCaretColor(KEHRIBAR);
            tf.setPreferredSize(new Dimension(120, 28));
            tf.setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(4, 8, 4, 8)));

            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setOpaque(true);
            row.setBackground(BG_KART);
            row.setBorder(new EmptyBorder(3, 0, 3, 0));

            JLabel lbl = new JLabel((i + 1) + ". Sezon Bölüm Sayısı:");
            lbl.setForeground(YAZI_IKINCIL);
            lbl.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            lbl.setPreferredSize(new Dimension(165, 24));

            row.add(lbl, BorderLayout.WEST);
            row.add(tf, BorderLayout.CENTER);
            listePaneli.add(row);
            ciktiAlanlari.add(tf);
        }
        return listePaneli;
    }

    // yeni yapım ekleme
    private void yeniIcerikPenceresiAc() {
        JComboBox<String> tipSec = new JComboBox<>(new String[]{"Film", "Dizi"});
        JTextField adIn = new JTextField(16);
        JTextField turIn = new JTextField(16);
        JTextField sureIn = new JTextField(16);
        JTextField yonetmenIn = new JTextField(16);
        JTextField sezonSayisiIn = new JTextField("1", 16);
        JCheckBox favIn = new JCheckBox("Favorilere Ekle");

        List<JTextField> sezonBolumAlanlari = new ArrayList<>();
        JPanel sezonAlanlariKapsayici = new JPanel(new BorderLayout());
        sezonAlanlariKapsayici.setOpaque(true);
        sezonAlanlariKapsayici.setBackground(BG_KART);

        JScrollPane sezonScroll = new JScrollPane(sezonAlanlariKapsayici);
        sezonScroll.setPreferredSize(new Dimension(360, sezonScrollYuksekligiHesapla(1)));
        sezonScroll.setOpaque(true);
        sezonScroll.setBackground(BG_KART);
        sezonScroll.getViewport().setOpaque(true);
        sezonScroll.getViewport().setBackground(BG_KART);
        sezonScroll.setBorder(new LineBorder(KENARLIK));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setOpaque(true);
            p.setBackground(BG_KART);
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setForeground(YAZI_IKINCIL);
            lbl.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            lbl.setPreferredSize(new Dimension(165, 26));
            p.add(lbl, BorderLayout.WEST);
            p.add(bilesen, BorderLayout.CENTER);
            return p;
        };

        JPanel tipSatiri = satirYap.apply("İçerik Tipi:", tipSec);
        JPanel adSatiri = satirYap.apply("Ad:", adIn);
        JPanel turSatiri = satirYap.apply("Tür:", turIn);
        JPanel sureSatiri = satirYap.apply("Film Süresi (dk):", sureIn);
        JPanel yonetmenSatiri = satirYap.apply("Yönetmen:", yonetmenIn);
        JPanel sezonSayisiSatiri = satirYap.apply("Sezon Sayısı:", sezonSayisiIn);
        JPanel favSatiri = satirYap.apply("Favori:", favIn);

        sezonSayisiSatiri.setVisible(false);
        sezonScroll.setVisible(false);

        final int[] sonKutuAdedi = {-1};
        Runnable sezonKutulariniYenile = () -> {
            int[] eskiDegerler = new int[sezonBolumAlanlari.size()];
            for (int i = 0; i < sezonBolumAlanlari.size(); i++) {
                try {
                    eskiDegerler[i] = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                } catch (NumberFormatException ignored) {
                    eskiDegerler[i] = 1;
                }
            }
            int yeniAdet;
            try {
                yeniAdet = Integer.parseInt(sezonSayisiIn.getText().trim());
                if (yeniAdet < 1 || yeniAdet > 200) yeniAdet = 1;
            } catch (NumberFormatException ex) {
                yeniAdet = 1;
            }
            if (yeniAdet == sonKutuAdedi[0]) return;
            sonKutuAdedi[0] = yeniAdet;

            sezonAlanlariKapsayici.removeAll();
            sezonAlanlariKapsayici.add(sezonKutulariniOlustur(yeniAdet, eskiDegerler, sezonBolumAlanlari), BorderLayout.CENTER);
            sezonScroll.setPreferredSize(new Dimension(360, sezonScrollYuksekligiHesapla(yeniAdet)));
            sezonAlanlariKapsayici.revalidate();
            sezonAlanlariKapsayici.repaint();
            sezonScroll.revalidate();
            sezonScroll.repaint();
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null && pencere.isShowing()) {
                pencere.pack();
            }
        };

        sezonKutulariniYenile.run();

        sezonSayisiIn.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
            @Override public void removeUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
            @Override public void changedUpdate(DocumentEvent e) { sezonKutulariniYenile.run(); }
        });

        form.add(tipSatiri);
        form.add(adSatiri);
        form.add(turSatiri);
        form.add(sureSatiri);
        form.add(yonetmenSatiri);
        form.add(sezonSayisiSatiri);
        form.add(sezonScroll);
        form.add(favSatiri);

        tipSec.addActionListener(e -> {
            boolean filmMi = "Film".equals(tipSec.getSelectedItem());
            sureSatiri.setVisible(filmMi);
            yonetmenSatiri.setVisible(filmMi);
            sezonSayisiSatiri.setVisible(!filmMi);
            sezonScroll.setVisible(!filmMi);
            Window pencere = SwingUtilities.getWindowAncestor(form);
            if (pencere != null && pencere.isShowing()) {
                pencere.pack();
            }
        });

        while (true) {
            if (!koyuFormDiyalogu("Yeni Yapım Ekle", form, KEHRIBAR)) return;

            boolean filmMi = "Film".equals(tipSec.getSelectedItem());
            String ad = adIn.getText().trim();
            String tur = turIn.getText().trim();

            if (ad.isEmpty() || tur.isEmpty()) {
                koyuBilgiDiyalogu("Eksik Bilgi", "Lütfen Ad ve Tür alanlarını doldurun.", KEHRIBAR);
                continue;
            }

            boolean ayniKayitVarMi = false;
            for (Icerik mevcut : arsiv.diziyeCevir()) {
                boolean ayniTipMi = (filmMi && mevcut instanceof Film) || (!filmMi && mevcut instanceof Dizi);
                if (ayniTipMi && mevcut.getAd().trim().equalsIgnoreCase(ad)) {
                    ayniKayitVarMi = true;
                    break;
                }
            }
            if (ayniKayitVarMi) {
                koyuBilgiDiyalogu(
                        "Zaten Mevcut",
                        "\"" + ad + "\" adlı bir " + (filmMi ? "film" : "dizi") + " zaten koleksiyonunuzda kayıtlı; aynı yapımı ikinci kez ekleyemezsiniz.",
                        KEHRIBAR
                );
                adIn.requestFocusInWindow();
                continue;
            }

            Icerik yeni;
            if (filmMi) {
                String yonetmen = yonetmenIn.getText().trim();
                if (yonetmen.isEmpty()) {
                    koyuBilgiDiyalogu("Eksik Bilgi", "Lütfen Yönetmen alanını doldurun.", KEHRIBAR);
                    yonetmenIn.requestFocusInWindow();
                    continue;
                }
                int sure;
                try {
                    sure = Integer.parseInt(sureIn.getText().trim());
                    if (sure < 1 || sure > 10000) throw new NumberFormatException();
                } catch (NumberFormatException ex) {
                    koyuBilgiDiyalogu("Geçersiz Süre", "Film süresi 1 ile 10.000 dakika arasında olmalıdır (örneğin: 120).", KEHRIBAR);
                    sureIn.requestFocusInWindow();
                    continue;
                }
                yeni = new Film(siradakiId++, ad, tur, sure, yonetmen);
            } else {
                int sezonSayisi;
                try {
                    sezonSayisi = Integer.parseInt(sezonSayisiIn.getText().trim());
                    if (sezonSayisi < 1 || sezonSayisi > 200 || sezonBolumAlanlari.size() != sezonSayisi) {
                        throw new NumberFormatException();
                    }
                } catch (NumberFormatException ex) {
                    koyuBilgiDiyalogu("Geçersiz Sezon Sayısı", "Sezon sayısı 1 ile 200 arasında bir tam sayı olmalıdır.", KEHRIBAR);
                    sezonSayisiIn.requestFocusInWindow();
                    continue;
                }

                int[] sezonBolumleri = new int[sezonSayisi];
                boolean hataliSezonBolumu = false;
                for (int i = 0; i < sezonSayisi; i++) {
                    try {
                        int b = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        if (b < 1 || b > 1000) {
                            hataliSezonBolumu = true;
                            break;
                        }
                        sezonBolumleri[i] = b;
                    } catch (NumberFormatException ex) {
                        hataliSezonBolumu = true;
                        break;
                    }
                }
                if (hataliSezonBolumu) {
                    koyuBilgiDiyalogu(
                            "Geçersiz Bölüm Sayısı",
                            "Her sezonun bölüm sayısı 1 ile 1000 arasında bir tam sayı olmalıdır.",
                            KEHRIBAR
                    );
                    continue;
                }
                yeni = new Dizi(siradakiId++, ad, tur, sezonBolumleri);
            }

            yeni.setPuan(0.0);
            yeni.setFavoriMi(favIn.isSelected());
            arsiveEkleVeYiginKur(yeni);
            degisiklikleriKaydet();

            vitriniYenile();
            icerikSec(yeni);
            bilgiVer("\"" + yeni.getAd() + "\" koleksiyonuna eklendi.");
            break;
        }
    }

    // düzenleme penceresi (mükerrer isim kontrolü dahil)
    private void seciliIcerigiDuzenle() {
        if (seciliIcerik == null) return;
        boolean filmMi = seciliIcerik instanceof Film;

        JTextField adInput = new JTextField(seciliIcerik.getAd(), 16);
        JTextField turInput = new JTextField(seciliIcerik.getTur(), 16);
        JTextField sureInput = new JTextField(String.valueOf(seciliIcerik.getSure()), 16);
        JCheckBox favInput = new JCheckBox("Favori", seciliIcerik.isFavoriMi());

        JTextField yonetmenInput = new JTextField(filmMi ? ((Film) seciliIcerik).getYonetmen() : "", 16);
        Dizi mevcutDizi = !filmMi ? (Dizi) seciliIcerik : null;
        JTextField sezonSayisiInput = new JTextField(mevcutDizi != null ? String.valueOf(mevcutDizi.getSezonSayisi()) : "1", 16);
        JTextField izlenenBolumInput = new JTextField(mevcutDizi != null ? String.valueOf(mevcutDizi.getIzlenenBolum()) : "0", 16);

        int[] baslangicBolumleri = mevcutDizi != null ? mevcutDizi.getSezonBolumSayilariDizisi() : new int[]{1};
        List<JTextField> sezonBolumAlanlari = new ArrayList<>();
        JPanel sezonAlanlariKapsayici = new JPanel(new BorderLayout());
        sezonAlanlariKapsayici.setOpaque(true);
        sezonAlanlariKapsayici.setBackground(BG_KART);

        JScrollPane sezonScroll = new JScrollPane(sezonAlanlariKapsayici);
        sezonScroll.setPreferredSize(new Dimension(360, sezonScrollYuksekligiHesapla(baslangicBolumleri.length)));
        sezonScroll.setOpaque(true);
        sezonScroll.setBackground(BG_KART);
        sezonScroll.getViewport().setOpaque(true);
        sezonScroll.getViewport().setBackground(BG_KART);
        sezonScroll.setBorder(new LineBorder(KENARLIK));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        BiFunction<String, JComponent, JPanel> satirYap = (etiket, bilesen) -> {
            JPanel p = new JPanel(new BorderLayout(10, 0));
            p.setOpaque(true);
            p.setBackground(BG_KART);
            p.setBorder(new EmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(etiket);
            lbl.setForeground(YAZI_IKINCIL);
            lbl.setFont(new Font(FONT_ANA, Font.BOLD, 12));
            lbl.setPreferredSize(new Dimension(165, 26));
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
            form.add(satirYap.apply("Sezon Sayısı:", sezonSayisiInput));
            form.add(sezonScroll);
            form.add(satirYap.apply("Toplam İzlenen Bölüm:", izlenenBolumInput));

            sezonAlanlariKapsayici.add(sezonKutulariniOlustur(baslangicBolumleri.length, baslangicBolumleri, sezonBolumAlanlari), BorderLayout.CENTER);

            final int[] sonKutuAdedi = {baslangicBolumleri.length};
            sezonSayisiInput.getDocument().addDocumentListener(new DocumentListener() {
                private void guncelle() {
                    int[] eskiDegerler = new int[sezonBolumAlanlari.size()];
                    for (int i = 0; i < sezonBolumAlanlari.size(); i++) {
                        try {
                            eskiDegerler[i] = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        } catch (NumberFormatException ignored) {
                            eskiDegerler[i] = 1;
                        }
                    }
                    int yeniAdet;
                    try {
                        yeniAdet = Integer.parseInt(sezonSayisiInput.getText().trim());
                        if (yeniAdet < 1 || yeniAdet > 200) yeniAdet = 1;
                    } catch (NumberFormatException ex) {
                        yeniAdet = 1;
                    }
                    if (yeniAdet == sonKutuAdedi[0]) return;
                    sonKutuAdedi[0] = yeniAdet;

                    sezonAlanlariKapsayici.removeAll();
                    sezonAlanlariKapsayici.add(sezonKutulariniOlustur(yeniAdet, eskiDegerler, sezonBolumAlanlari), BorderLayout.CENTER);
                    sezonScroll.setPreferredSize(new Dimension(360, sezonScrollYuksekligiHesapla(yeniAdet)));
                    sezonAlanlariKapsayici.revalidate();
                    sezonAlanlariKapsayici.repaint();
                    sezonScroll.revalidate();
                    sezonScroll.repaint();
                    Window pencere = SwingUtilities.getWindowAncestor(form);
                    if (pencere != null && pencere.isShowing()) {
                        pencere.pack();
                    }
                }

                @Override public void insertUpdate(DocumentEvent e) { guncelle(); }
                @Override public void removeUpdate(DocumentEvent e) { guncelle(); }
                @Override public void changedUpdate(DocumentEvent e) { guncelle(); }
            });
        }
        form.add(satirYap.apply("Favori:", favInput));

        while (true) {
            if (!koyuFormDiyalogu("Düzenle: " + seciliIcerik.getAd(), form, KEHRIBAR)) return;

            try {
                String yeniAd = adInput.getText().trim();
                String yeniTur = turInput.getText().trim();
                if (yeniAd.isEmpty() || yeniTur.isEmpty()) {
                    koyuBilgiDiyalogu("Eksik Bilgi", "Ad ve Tür alanları boş bırakılamaz.", KEHRIBAR);
                    continue;
                }

                boolean baskasindaVarMi = false;
                for (Icerik mevcut : arsiv.diziyeCevir()) {
                    if (mevcut.getId() == seciliIcerik.getId()) continue;
                    boolean ayniTipMi = (filmMi && mevcut instanceof Film) || (!filmMi && mevcut instanceof Dizi);
                    if (ayniTipMi && mevcut.getAd().trim().equalsIgnoreCase(yeniAd)) {
                        baskasindaVarMi = true;
                        break;
                    }
                }
                if (baskasindaVarMi) {
                    koyuBilgiDiyalogu(
                            "Zaten Mevcut",
                            "\"" + yeniAd + "\" adlı başka bir " + (filmMi ? "film" : "dizi") + " zaten koleksiyonunuzda kayıtlı.",
                            KEHRIBAR
                    );
                    adInput.requestFocusInWindow();
                    continue;
                }

                int yeniSure = 0;
                if (filmMi) {
                    yeniSure = Integer.parseInt(sureInput.getText().trim());
                    if (yeniSure < 1 || yeniSure > 10000) {
                        koyuBilgiDiyalogu("Geçersiz Süre", "Film süresi 1 ile 10.000 dakika arasında olmalıdır.", KEHRIBAR);
                        sureInput.requestFocusInWindow();
                        continue;
                    }
                    if (yonetmenInput.getText().trim().isEmpty()) {
                        koyuBilgiDiyalogu("Eksik Bilgi", "Yönetmen alanı boş bırakılamaz.", KEHRIBAR);
                        yonetmenInput.requestFocusInWindow();
                        continue;
                    }
                    yiginaIslemKaydet(seciliIcerik, "Düzenleme öncesi (" + seciliIcerik.getAd() + ")");
                } else {
                    int yeniSezonSayisi = Integer.parseInt(sezonSayisiInput.getText().trim());
                    if (yeniSezonSayisi < 1 || yeniSezonSayisi > 200 || sezonBolumAlanlari.size() != yeniSezonSayisi) {
                        koyuBilgiDiyalogu("Geçersiz Sezon Sayısı", "Sezon sayısı 1 ile 200 arasında bir tam sayı olmalıdır.", KEHRIBAR);
                        continue;
                    }

                    int[] yeniSezonBolumleri = new int[yeniSezonSayisi];
                    int yeniToplam = 0;
                    for (int i = 0; i < yeniSezonSayisi; i++) {
                        int b = Integer.parseInt(sezonBolumAlanlari.get(i).getText().trim());
                        if (b < 1 || b > 1000) {
                            throw new NumberFormatException();
                        }
                        yeniSezonBolumleri[i] = b;
                        yeniToplam += b;
                    }

                    int yeniIzlenen = Integer.parseInt(izlenenBolumInput.getText().trim());
                    if (yeniIzlenen < 0 || yeniIzlenen > yeniToplam) {
                        koyuBilgiDiyalogu(
                                "Geçersiz Bölüm Sayısı",
                                "İzlenen bölüm sayısı 0 ile " + yeniToplam + " arasında olmalıdır.",
                                KEHRIBAR
                        );
                        continue;
                    }
                    yiginaIslemKaydet(seciliIcerik, "Düzenleme öncesi (" + seciliIcerik.getAd() + ")");
                    mevcutDizi.sezonBolumleriAyarla(yeniSezonBolumleri, yeniIzlenen);
                }

                seciliIcerik.durumuGeriYukle(yeniAd, yeniTur, yeniSure, seciliIcerik.isIzlendiMi(), seciliIcerik.getPuan(), seciliIcerik.getDurum());
                seciliIcerik.setFavoriMi(favInput.isSelected());

                if (filmMi) {
                    ((Film) seciliIcerik).setYonetmen(yonetmenInput.getText().trim());
                }

                if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
                    izlemeKuyrugu.plandanSil(seciliIcerik.getId());
                }

                degisiklikleriKaydet();
                vitriniYenile();
                icerikSec(seciliIcerik);
                bilgiVer("\"" + seciliIcerik.getAd() + "\" güncellendi.");
                break;
            } catch (NumberFormatException ex) {
                koyuBilgiDiyalogu("Geçersiz Sayı", "Süre, sezon ve bölüm alanlarına 1-1000 arası geçerli tam sayılar girin.", KEHRIBAR);
            }
        }
    }

    private void seciliIcerigiIlerlet() {
        if (seciliIcerik == null) return;

        if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI) {
            yiginaIslemKaydet(seciliIcerik, "Tekrar izlemeye alındı (TAMAMLANDI -> IZLENECEK)");
            seciliIcerik.setDurum(IzlemeDurumu.IZLENECEK);
            seciliIcerik.setIzlendiMi(false);
            degisiklikleriKaydet();
            vitriniYenile();
            icerikSec(seciliIcerik);
            bilgiVer("\"" + seciliIcerik.getAd() + "\" tekrar izlenmek üzere listeye döndürüldü.");
            return;
        }

        if (seciliIcerik instanceof Film) {
            Film f = (Film) seciliIcerik;
            yiginaIslemKaydet(seciliIcerik, f.isIzlendiMi() ? "İzlendi -> İzlenmedi" : "İzlenmedi -> İzlendi");
            f.izlendiIsaretle(!f.isIzlendiMi());
        } else if (seciliIcerik instanceof Dizi) {
            Dizi d = (Dizi) seciliIcerik;
            String oncekiEtiket = d.mevcutSezonBolumEtiketi();
            d.bolumIlerlet();
            yiginaIslemKaydet(seciliIcerik, "Bölüm ilerletme (" + oncekiEtiket + " -> " + d.mevcutSezonBolumEtiketi() + ")");
        }

        boolean siradanDustu = false;
        if (seciliIcerik.getDurum() == IzlemeDurumu.TAMAMLANDI && izlemeKuyrugu.planda(seciliIcerik.getId())) {
            izlemeKuyrugu.plandanSil(seciliIcerik.getId());
            siradanDustu = true;
        }

        degisiklikleriKaydet();
        vitriniYenile();
        icerikSec(seciliIcerik);

        if (siradanDustu) {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" tamamlandı ve izleme sırasından otomatik çıkarıldı.");
        } else {
            bilgiVer("\"" + seciliIcerik.getAd() + "\" ilerlemesi güncellendi.");
        }
    }

    private void seciliIcerigiFavorile() {
        if (seciliIcerik == null) return;
        yiginaIslemKaydet(seciliIcerik, seciliIcerik.isFavoriMi() ? "Favoriden çıkarıldı" : "Favoriye eklendi");
        seciliIcerik.setFavoriMi(!seciliIcerik.isFavoriMi());
        degisiklikleriKaydet();
        vitriniYenile();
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
            bilgiVer("\"" + seciliIcerik.getAd() + "\" izleme sırasına eklendi.");
        }
        degisiklikleriKaydet();
        vitriniYenile();
        icerikSec(seciliIcerik);
    }

    private void seciliIcerigiGeriAl() {
        if (seciliIcerik == null) return;
        YiginTest yigin = yiginHaritasi.get(seciliIcerik.getId());
        if (yigin != null && yigin.geriAl()) {
            List<IcerikAnlikGoruntu> yedekListe = detayYedekleri.get(seciliIcerik.getId());
            if (yedekListe != null && !yedekListe.isEmpty()) {
                yedekListe.remove(yedekListe.size() - 1).uygula(seciliIcerik);
            }
            List<String> gecmis = islemGecmisi.get(seciliIcerik.getId());
            String geriAlinanAciklama = (gecmis != null && !gecmis.isEmpty())
                    ? gecmis.remove(gecmis.size() - 1)
                    : "Son işlem";
            degisiklikleriKaydet();
            vitriniYenile();
            icerikSec(seciliIcerik);
            bilgiVer("Yığından geri alındı: " + geriAlinanAciklama);
        } else {
            koyuBilgiDiyalogu("Bilgi", "Bu yapım için yığında geri alınacak işlem yok.", KEHRIBAR);
        }
    }

    private void seciliIcerigiSil() {
        if (seciliIcerik == null) return;
        String silinenAd = seciliIcerik.getAd();

        if (!koyuOnayDiyalogu(
                "Silme Onayı",
                "\"" + silinenAd + "\" yapımını arşivden silmek istediğinize emin misiniz?\nVarsa tüm puan ve bölüm notları da silinecektir.",
                KIRMIZI
        )) return;

        yerelAfisDosyasiniSil(seciliIcerik.getAfisYolu());
        int id = seciliIcerik.getId();
        arsiv.sil(id);
        izlemeKuyrugu.plandanSil(id);
        yiginHaritasi.remove(id);
        detayYedekleri.remove(id);
        islemGecmisi.remove(id);
        degisiklikleriKaydet();

        vitriniYenile();
        icerikSec(null);
        bilgiVer("\"" + silinenAd + "\" arşivden silindi.");
    }

    private void yerelAfisDosyasiniSil(String yol) {
        if (yol != null && yol.startsWith("afisler/")) {
            try {
                Files.deleteIfExists(Paths.get(yol));
            } catch (IOException ignored) {}
        }
    }

    private void afisSecVeYukle() {
        if (seciliIcerik == null) return;
        JFileChooser secici = koyuDosyaSeciciHazirla("Afiş Görseli Seç");
        secici.setFileFilter(new FileNameExtensionFilter("Görsel Dosyaları (JPG, PNG, WEBP)", "jpg", "jpeg", "png", "webp"));
        koyuDosyaSeciciUygula(secici);
        if (secici.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File kaynakDosya = secici.getSelectedFile();
            String eskiYol = seciliIcerik.getAfisYolu();
            yiginaIslemKaydet(seciliIcerik, "Afiş görseli değiştirildi");
            try {
                Path afisKlasoru = Paths.get("afisler");
                if (!Files.exists(afisKlasoru)) {
                    Files.createDirectories(afisKlasoru);
                }
                String dosyaAdi = kaynakDosya.getName();
                int nokta = dosyaAdi.lastIndexOf('.');
                String uzanti = nokta >= 0 ? dosyaAdi.substring(nokta) : ".jpg";
                String yeniAd = seciliIcerik.getId() + "_" + System.currentTimeMillis() + uzanti;
                Path hedefYol = afisKlasoru.resolve(yeniAd);

                Files.copy(kaynakDosya.toPath(), hedefYol, StandardCopyOption.REPLACE_EXISTING);
                seciliIcerik.setAfisYolu("afisler/" + yeniAd);
                yerelAfisDosyasiniSil(eskiYol);
            } catch (IOException ex) {
                seciliIcerik.setAfisYolu(kaynakDosya.getAbsolutePath());
            }

            degisiklikleriKaydet();
            vitriniYenile();
            icerikSec(seciliIcerik);
            bilgiVer("Afiş görseli güncellendi.");
        }
    }

    private void afisKaldir() {
        if (seciliIcerik == null) return;
        if (!koyuOnayDiyalogu(
                "Afiş Kaldırma Onayı",
                "\"" + seciliIcerik.getAd() + "\" yapımının afiş görselini kaldırmak istediğinize emin misiniz?",
                KIRMIZI
        )) return;

        yiginaIslemKaydet(seciliIcerik, "Afiş görseli kaldırıldı");
        yerelAfisDosyasiniSil(seciliIcerik.getAfisYolu());
        seciliIcerik.setAfisYolu("");
        degisiklikleriKaydet();
        vitriniYenile();
        icerikSec(seciliIcerik);
        bilgiVer("Afiş görseli kaldırıldı.");
    }

    private void ikiliAramaYap() {
        String aranan = aktifAramaMetniniGetir();
        if (aranan.isEmpty()) {
            koyuBilgiDiyalogu("Tam Ad Arama", "Tam ad arama için arama kutusuna tam yapım adını yazın.", KEHRIBAR);
            aramaAlani.requestFocusInWindow();
            return;
        }
        Icerik[] sirali = IcerikSiralayici.sirala(arsiv.diziyeCevir(), SiralamaKriteri.AD, true);
        int indeks = IcerikSorgulayici.adaGoreIkiliArama(sirali, aranan);
        if (indeks != -1) {
            icerikSec(sirali[indeks]);
            bilgiVer("Arama ile bulundu (kayıt sırası: " + (indeks + 1) + ").");
        } else {
            koyuBilgiDiyalogu("Bulunamadı", "\"" + aranan + "\" bulunamadı.", KEHRIBAR);
        }
    }

    private void istatistikleriGuncelle() {
        Icerik[] hepsi = arsiv.diziyeCevir();
        int fav = 0, biten = 0, devam = 0;
        for (Icerik i : hepsi) {
            if (i.isFavoriMi()) fav++;
            if (i.getDurum() == IzlemeDurumu.TAMAMLANDI) biten++;
            else if (i.getDurum() == IzlemeDurumu.IZLENIYOR) devam++;
        }
        if (solIstatistikEtiketi != null) {
            solIstatistikEtiketi.setText("<html><div style='line-height:1.45;'>"
                    + "<span style='color:#98A0AE;font-size:11px;font-weight:bold;'>" + aktifKullaniciAdi + "</span><br>"
                    + "Toplam Yapım: <b>" + hepsi.length + "</b><br>"
                    + "İzleniyor: <b style='color:#F5B041;'>" + devam + "</b><br>"
                    + "Tamamlanan: <b style='color:#2ECC71;'>" + biten + "</b><br>"
                    + "Favoriler: <b style='color:#E06C75;'>" + fav + "</b>"
                    + "</div></html>");
        }
    }

    private void bilgiVer(String mesaj) {
        if (durumCubugu != null) durumCubugu.setText(mesaj);
    }

    // =========================================================================
    // bölüm bazlı mini seyir grafiği (genel veya seçili sezon görünümü)
    // =========================================================================
    private static class BolumGrafikPaneli extends JPanel {
        private static final Color DUSUK_MERCAN = new Color(224, 108, 117);
        private static final Color ORTA_ADACAYI = new Color(120, 185, 145);
        private static final Color YUKSEK_KEHRIBAR = new Color(245, 176, 65);

        private Dizi dizi;
        private int aktifSezonNo = 0;

        public BolumGrafikPaneli() {
            setPreferredSize(new Dimension(0, 56));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
            setBackground(BG_KART);
            setBorder(new CompoundBorder(new LineBorder(KENARLIK), new EmptyBorder(5, 8, 5, 8)));
            setToolTipText("Bölüm Seyir Grafiği");

            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    if (dizi == null) return;
                    int alanX = 8;
                    int alanW = Math.max(1, getWidth() - 16);
                    int bolumSayisi = bolumAdediniGetir();
                    if (e.getX() >= alanX && e.getX() <= alanX + alanW && bolumSayisi > 0) {
                        double oran = (double) (e.getX() - alanX) / alanW;
                        int bolumNo = Math.max(1, Math.min(bolumSayisi, (int) Math.ceil(oran * bolumSayisi)));
                        double puan = bolumPuaniniGetir(bolumNo);
                        String puanYazi = puan > 0.0 ? puanMetniBicimle(puan) : "Puan verilmemiş";
                        String etiket = genelBolumEtiketiOlustur(bolumNo);
                        setToolTipText(etiket + " - " + puanYazi);
                    }
                }
            });
        }

        private String genelBolumEtiketiOlustur(int bolumNo) {
            if (aktifSezonNo >= 1 && aktifSezonNo <= dizi.getSezonSayisi()) {
                return String.format("B%02d", bolumNo);
            }

            int kalan = bolumNo;
            int sezonSayisi = dizi.getSezonSayisi();
            for (int s = 1; s <= sezonSayisi; s++) {
                int sezonBolumAdedi = dizi.getSezonBolumSayisi(s);
                if (kalan <= sezonBolumAdedi) {
                    return String.format("S%02dB%02d", s, kalan);
                }
                kalan -= sezonBolumAdedi;
            }
            return String.format("B%02d", bolumNo);
        }

        public void setDizi(Dizi dizi, int sezonNo) {
            this.dizi = dizi;
            this.aktifSezonNo = Math.max(0, sezonNo);
            repaint();
        }

        private int bolumAdediniGetir() {
            if (dizi == null) return 0;
            if (aktifSezonNo >= 1 && aktifSezonNo <= dizi.getSezonSayisi()) {
                return dizi.getSezonBolumSayisi(aktifSezonNo);
            }
            return dizi.getToplamBolum();
        }

        private double bolumPuaniniGetir(int bolumNo) {
            if (dizi == null) return 0.0;
            if (aktifSezonNo >= 1 && aktifSezonNo <= dizi.getSezonSayisi()) {
                return dizi.getSezonBolumPuani(aktifSezonNo, bolumNo);
            }
            return dizi.getBolumPuani(bolumNo);
        }

        private double ortalamaPuaniGetir() {
            if (dizi == null) return 0.0;
            if (aktifSezonNo >= 1 && aktifSezonNo <= dizi.getSezonSayisi()) {
                int adet = dizi.getSezonBolumSayisi(aktifSezonNo);
                double toplam = 0.0;
                int puanliAdet = 0;
                for (int b = 1; b <= adet; b++) {
                    double p = dizi.getSezonBolumPuani(aktifSezonNo, b);
                    if (p > 0.0) {
                        toplam += p;
                        puanliAdet++;
                    }
                }
                return puanliAdet > 0 ? toplam / puanliAdet : 0.0;
            }
            return dizi.ortalamaBolumPuani();
        }

        private Color puanGrubuRengi(double puan) {
            if (puan >= 4.5) return YUKSEK_KEHRIBAR;
            if (puan >= 2.5) return ORTA_ADACAYI;
            return DUSUK_MERCAN;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (dizi == null) return;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(YAZI_IKINCIL);
            g2.setFont(new Font(FONT_ANA, Font.BOLD, 10));
            double ort = ortalamaPuaniGetir();
            String kapsami = (aktifSezonNo >= 1 && aktifSezonNo <= dizi.getSezonSayisi())
                    ? "S" + aktifSezonNo + " Seyir Grafiği"
                    : "Bölüm Seyir Grafiği";
            String baslik = ort > 0.0
                    ? (kapsami + " (Ort: " + puanMetniBicimle(ort) + ")")
                    : kapsami;
            g2.drawString(baslik, 8, 14);

            int toplam = bolumAdediniGetir();
            int alanX = 8;
            int alanY = 20;
            int alanW = getWidth() - 16;
            int alanH = getHeight() - 25;

            if (toplam > 0 && alanW > 0) {
                int aralik = toplam <= 40 ? 2 : 1;
                int cubukW = Math.max(2, (alanW - (toplam - 1) * aralik) / toplam);
                for (int b = 1; b <= toplam; b++) {
                    double puan = bolumPuaniniGetir(b);
                    int x = alanX + (int) Math.round(((b - 1.0) / toplam) * alanW);
                    int w = Math.max(2, Math.min(cubukW, alanX + alanW - x));
                    if (x >= alanX + alanW) break;

                    if (puan > 0.0) {
                        int h = Math.max(4, (int) Math.round((puan / 5.0) * alanH));
                        g2.setColor(puanGrubuRengi(puan));
                        g2.fillRoundRect(x, alanY + (alanH - h), w, h, 2, 2);
                    } else {
                        g2.setColor(BG_GIRIS);
                        g2.fillRoundRect(x, alanY + alanH - 3, w, 3, 2, 2);
                    }
                }
            }
            g2.dispose();
        }
    }

    // =========================================================================
    // özel vektör çizimli ikonlar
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

    private static void tekYildizCiz(Graphics2D g2, double cx, double cy, double r, double doluluk) {
        Shape yildiz = yildizSekliOlustur(cx, cy, r, r * 0.42);
        if (doluluk >= 1.0) {
            g2.setColor(KEHRIBAR);
            g2.fill(yildiz);
        } else if (doluluk <= 0.0) {
            g2.setColor(YILDIZ_BOS);
            g2.fill(yildiz);
        } else {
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
        private final double yildizDegeri;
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
                    tiklamaOlayi.accept(secilen);
                }
            });
        }

        private double koordinattanYildizHesapla(int mouseX) {
            int adim = boyut + 5;
            int yildizIndeks = mouseX / adim;
            if (yildizIndeks < 0) return 0.5;
            if (yildizIndeks >= 5) return 5.0;

            int yildizIciX = mouseX % adim;
            boolean solYariMi = yildizIciX < (boyut / 2);
            double sonuc = yildizIndeks + (solYariMi ? 0.5 : 1.0);
            return Math.max(0.5, Math.min(5.0, sonuc));
        }

        public void setYildizDegeri(double deger) {
            this.yildizDegeri = Math.max(0.0, deger);
            if (this.yildizDegeri <= 0.0) {
                this.hoverDegeri = 0.0;
            }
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

    // yardımcı özel bileşenler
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
            turkceArayuzMetinleriniAyarla();
            new AnaArayuz().setVisible(true);
        });
    }
}
