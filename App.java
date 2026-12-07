package kopmaku;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.*;
import java.util.List;

import kopmaku.Model.*;
import kopmaku.Ui.Btn;
import kopmaku.Ui.Chart;
import kopmaku.Ui.Page;

import static kopmaku.Ui.*;

/** Jendela utama: login peran, sidebar, dan semua halaman. Data selalu dibaca dari database lewat Repo. */
final class App {
    private App() {}

    static final String ME = "2508561101";   // NIM anggota yang sedang "login" pada prototipe

    static final Map<String, String[][]> MENU = Map.of(
            "anggota", new String[][]{{"beranda", "Beranda"}, {"produk", "Produk"}, {"simpanan", "Simpanan Saya"},
                    {"pinjaman", "Simpan Pinjam"}, {"riwayat", "Riwayat"}},
            "pengurus", new String[][]{{"dash", "Dashboard"}, {"master", "Master Data"}, {"laporan", "Laporan"}},
            "pengawas", new String[][]{{"laporan", "Laporan"}, {"kinerja", "Kinerja Pengurus"}});
    static final Map<String, String> ROLE = Map.of("anggota", "Anggota", "pengurus", "Pengurus", "pengawas", "Pengawas");
    static final String[] MT = {"Data Anggota", "Data Produk", "Data Pengguna", "Jenis Simpanan"};
    static final String[] REP = {"Anggota", "Simpanan", "Pinjaman", "Penjualan", "Stok", "Keuangan", "SHU"};

    static JPanel root;
    static JLabel toastLbl;
    static javax.swing.Timer toastTimer;
    static JScrollPane curSp;
    static String role = null, page = "", lastKey = "";
    static int tab = 0;
    static Map<String, String> NM = new HashMap<>();   // NIM -> nama, diisi ulang tiap render

    // ===================== Awal & kerangka =====================
    static void init() {
        root = new JPanel(new BorderLayout()); root.setBackground(BG);
        toastLbl = lbl("", FB, BG); toastLbl.setOpaque(true); toastLbl.setBackground(INK);
        toastLbl.setHorizontalAlignment(SwingConstants.CENTER); toastLbl.setBorder(new EmptyBorder(10, 18, 10, 18));
        toastLbl.setVisible(false);
        Ui.errorHandler = e -> toast(pesan(e));
    }

    static void start() {
        init();
        JFrame fr = new JFrame("KopmaKu - Koperasi Mahasiswa");
        fr.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        fr.setLayout(new BorderLayout());
        fr.add(root, BorderLayout.CENTER); fr.add(toastLbl, BorderLayout.SOUTH);
        fr.setMinimumSize(new Dimension(900, 600)); fr.setSize(1180, 760); fr.setLocationRelativeTo(null);
        render();
        fr.setVisible(true);
    }

    static String pesan(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause())
            if (t instanceof SQLIntegrityConstraintViolationException)
                return "Data bentrok: sudah ada, atau masih dipakai data lain.";
        return "Database bermasalah: " + e.getMessage();
    }

    static void go(String pg) { page = pg; tab = 0; render(); }

    static void toast(String m) {
        toastLbl.setText(m); toastLbl.setVisible(true);
        if (toastTimer != null) toastTimer.stop();
        toastTimer = new javax.swing.Timer(2600, e -> toastLbl.setVisible(false));
        toastTimer.setRepeats(false); toastTimer.start();
    }

    static String nama(String nim) { return NM.getOrDefault(nim, nim); }

    static JPanel tabs(String[] names) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)); p.setOpaque(false);
        for (int i = 0; i < names.length; i++) {
            int k = i;
            p.add(new Btn(names[i], i == tab ? PRI : GHO, () -> { tab = k; render(); }).pad(6, 12));
            p.add(Box.createHorizontalStrut(8));
        }
        return p;
    }

    static void render() {
        String key = role + "/" + page + "/" + tab;
        int keep = (curSp != null && key.equals(lastKey)) ? curSp.getVerticalScrollBar().getValue() : 0;
        lastKey = key;
        root.removeAll();
        if (role == null) {
            curSp = null;
            root.add(login(), BorderLayout.CENTER);
        } else {
            Page content;
            try {
                NM = new HashMap<>();
                for (Anggota a : Repo.anggota()) NM.put(a.nim(), a.nama());
                content = buildPage();
            } catch (DbException e) {
                content = new Page();
                content.put(h2("Database bermasalah")).put(mut(pesan(e)))
                        .put(new Btn("Coba lagi", PRI, App::render));
            }
            JPanel wrap = new JPanel(new BorderLayout());
            wrap.setBackground(BG); wrap.setBorder(new EmptyBorder(24, 28, 24, 28));
            wrap.add(content, BorderLayout.NORTH);
            JScrollPane sp = new JScrollPane(wrap);
            sp.setBorder(null); sp.getVerticalScrollBar().setUnitIncrement(16); sp.getViewport().setBackground(BG);
            curSp = sp;
            root.add(sidebar(), BorderLayout.WEST);
            root.add(sp, BorderLayout.CENTER);
            SwingUtilities.invokeLater(() -> sp.getVerticalScrollBar().setValue(keep));
        }
        root.revalidate(); root.repaint();
    }

    static JPanel login() {
        JPanel p = new JPanel(new GridBagLayout()); p.setBackground(BG);
        JPanel c = new JPanel(); c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS)); c.setOpaque(false);
        JLabel t = lbl("KopmaKu", F.deriveFont(Font.BOLD, 64f), PINK); t.setAlignmentX(0.5f);
        JLabel d = mut("Belanja hemat, usaha bareng, untung bersama. Pilih peran untuk mencoba aplikasi."); d.setAlignmentX(0.5f);
        JPanel roles = new JPanel(new GridLayout(1, 3, 14, 0)); roles.setOpaque(false);
        String[][] r = {{"anggota", "Anggota", "Belanja, simpanan, pinjaman"},
                {"pengurus", "Pengurus", "Master data, persetujuan, laporan"},
                {"pengawas", "Pengawas", "Hanya melihat laporan"}};
        for (String[] x : r) {
            Btn b = new Btn("<html><center><b>" + x[1] + "</b><br><span style='font-weight:normal;font-size:9px;color:#6b5a8a'>"
                    + x[2] + "</span></center></html>",
                    GHO, () -> { role = x[0]; page = MENU.get(x[0])[0][0]; tab = 0; render(); }).pad(16, 16);
            roles.add(b);
        }
        roles.setAlignmentX(0.5f);
        c.add(t); c.add(Box.createVerticalStrut(10)); c.add(d); c.add(Box.createVerticalStrut(28)); c.add(roles);
        p.add(c);
        return p;
    }

    static JPanel sidebar() {
        JPanel s = new JPanel(); s.setLayout(new BoxLayout(s, BoxLayout.Y_AXIS)); s.setBackground(PANEL);
        s.setPreferredSize(new Dimension(260, 100));
        s.setBorder(new CompoundBorder(new MatteBorder(0, 0, 0, 1, LINE), new EmptyBorder(24, 16, 24, 16)));
        JLabel b = lbl("KopmaKu", F.deriveFont(Font.BOLD, 24f), PINK); b.setAlignmentX(0f);
        JLabel r = lbl(ROLE.get(role), F.deriveFont(Font.BOLD, 12f), ACC); r.setAlignmentX(0f);
        s.add(b); s.add(r); s.add(Box.createVerticalStrut(16));
        for (String[] m : MENU.get(role)) {
            Btn n = new Btn(m[1], m[0].equals(page) ? PRI : NAV, () -> go(m[0]));
            n.setHorizontalAlignment(SwingConstants.LEFT); n.setAlignmentX(0f);
            n.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            s.add(n); s.add(Box.createVerticalStrut(4));
        }
        s.add(Box.createVerticalGlue());
        Btn out = new Btn("Ganti peran", GHO, () -> { role = null; render(); });
        out.setAlignmentX(0f); out.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        s.add(out);
        return s;
    }

    static Page buildPage() {
        switch (role) {
            case "anggota":
                switch (page) {
                    case "beranda": return beranda();
                    case "produk": return produkPage();
                    case "simpanan": return simpananPage();
                    case "pinjaman": return pinjamanPage();
                    default: return riwayatPage();
                }
            case "pengurus":
                switch (page) {
                    case "master": return master();
                    case "laporan": return laporan(false);
                    default: return dash();
                }
            default:
                return page.equals("kinerja") ? kinerja() : laporan(true);
        }
    }

    // ===================== Hitungan bersama =====================
    static double[] fin(List<Trx> trx, List<Pinjaman> pin) {
        double jual = sum(trx, t -> t.total());
        double pen = jual + sum(pin.stream().filter(p -> p.status().equals("Disetujui")).toList(), Pinjaman::jasa);
        double biaya = jual * 0.7 + 200000;
        return new double[]{pen, biaya, Math.max(0, pen - biaya)};
    }
    static double mySimp(List<Simpanan> sim, String jenis) {
        return sum(sim.stream().filter(s -> s.nim().equals(ME) && s.jenis().equals(jenis)
                && s.status().equals("Terverifikasi")).toList(), s -> s.jumlah());
    }
    static List<Simpanan> terverifikasi(List<Simpanan> sim) {
        return sim.stream().filter(s -> s.status().equals("Terverifikasi")).toList();
    }

    // ===================== Halaman Anggota =====================
    static JPanel prodGrid(List<Produk> list) {
        List<JComponent> cs = new ArrayList<>();
        for (Produk p : list) {
            JLabel ph = lbl(p.kat(), F, MUT); ph.setHorizontalAlignment(SwingConstants.CENTER);
            ph.setOpaque(true); ph.setBackground(PANEL2); ph.setBorder(new LineBorder(LINE, 1, true));
            ph.setPreferredSize(new Dimension(100, 72)); ph.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
                     Btn beli = new Btn("Beli", PRI, () -> {
             try {
                 Repo.beli(ME, p);
                 toast(p.nama() + " dibeli. Stok tersisa " + (p.stok() - 1) + ".");
             } catch (StokHabisException e) {
                 toast(e.getMessage());
             }
             render();
         });
            beli.setEnabled(p.stok() >= 1);
            cs.add(card(ph, h3(p.nama()), mut("Harga anggota " + rp(p.harga()) + "  |  Stok " + p.stok()), beli));
        }
        return grid(3, cs.toArray(new JComponent[0]));
    }

    static Page beranda() {
        List<Produk> prod = Repo.produk();
        JLabel t = lbl("Belanja hemat, usaha bareng, untung bersama", F.deriveFont(Font.BOLD, 26f), INK);
        JPanel hero = card(t, mut("Jadi anggota koperasi, nikmati harga anggota dan bagi hasil (SHU)."),
                new Btn("Lihat produk", PRI, () -> go("produk")));
        hero.setBackground(PANEL2);
        hero.setBorder(new CompoundBorder(new LineBorder(PINK, 1, true), new EmptyBorder(24, 26, 24, 26)));
        return new Page().put(hero)
                .put(grid(3, card(lbl("Lokasi", FB, INK), mut("Gedung Student Center, lantai 1")),
                        card(lbl("Jam operasional", FB, INK), mut("Senin-Jumat, 08.00-16.00")),
                        card(lbl("Kontak", FB, INK), mut("0361-000-000"))))
                .put(h3("Produk unggulan"))
                .put(prodGrid(prod.subList(0, Math.min(3, prod.size()))));
    }

    static Page produkPage() {
        return new Page().put(h2("Produk")).put(mut("Harga khusus anggota. Pembelian langsung mengurangi stok."))
                .put(prodGrid(Repo.produk()));
    }

    static Page simpananPage() {
        List<Simpanan> sim = Repo.simpanan();
        Page p = new Page();
        p.put(h2("Simpanan Saya")).put(mut("Hanya simpanan yang sudah diverifikasi pengurus yang dihitung."));
        p.put(grid(3, stat(rp(mySimp(sim, "Pokok")), "Simpanan Pokok"), stat(rp(mySimp(sim, "Wajib")), "Simpanan Wajib"),
                stat(rp(mySimp(sim, "Sukarela")), "Simpanan Sukarela")));
        String[] nj = Repo.jenis().stream().map(Jenis::nama).toArray(String[]::new);
        JComboBox<String> jn = cb(nj); JTextField jm = tf("20000", 12);
        p.put(card(h3("Setor simpanan"), row(labeled("Jenis", jn), labeled("Jumlah (Rp)", jm),
                labeled(" ", new Btn("Setor simpanan", PRI, () -> {
                    int v;
                    try { v = num(jm.getText()); } catch (NumberFormatException ex) { toast("Jumlah harus berupa angka."); return; }
                    if (v < 1000) { toast("Jumlah minimal Rp 1.000."); return; }
                    Repo.setorSimpanan(ME, (String) jn.getSelectedItem(), v);
                    toast("Setoran dicatat. Menunggu verifikasi pengurus.");
                    render();
                })))));
        p.put(h3("Riwayat simpanan"));
        List<Object[]> rows = new ArrayList<>();
        for (Simpanan s : sim) if (s.nim().equals(ME)) rows.add(new Object[]{s.tgl(), s.jenis(), rp(s.jumlah()), s.status()});
        p.put(table(new String[]{"Tanggal", "Jenis", "Jumlah", "Status"}, rows));
        return p;
    }

    static Page pinjamanPage() {
        Page p = new Page();
        p.put(h2("Ajuan Pinjaman")).put(mut("Jasa pinjaman 1,5% per bulan (flat). Isi data dan lihat estimasi cicilan."));
        JTextField pk = tf("300000", 14), tj = tf("", 14);
        JComboBox<String> tn = cb("3 bulan", "6 bulan", "12 bulan");
        JLabel e1 = lbl("", FB, INK), e2 = lbl("", FB, INK), e3 = lbl("", FB, INK), e4 = lbl("", FB, INK);
        Runnable calc = () -> {
            int pokok; try { pokok = num(pk.getText()); } catch (NumberFormatException ex) { pokok = 0; }
            int t = Integer.parseInt(((String) tn.getSelectedItem()).split(" ")[0]);
            double j = pokok * 0.015 * t;
            e1.setText(rp(pokok)); e2.setText(rp(j)); e3.setText(rp((pokok + j) / t)); e4.setText(rp(pokok + j));
        };
        pk.getDocument().addDocumentListener(dl(calc));
        tn.addActionListener(e -> calc.run());
        calc.run();
        JPanel form = card(labeled("Jumlah pinjaman (Rp)", pk), labeled("Tenor", tn), labeled("Tujuan pinjaman", tj),
                new Btn("Ajukan", PRI, () -> {
                    int v;
                    try { v = num(pk.getText()); } catch (NumberFormatException ex) { toast("Jumlah harus berupa angka."); return; }
                    if (v < 50000) { toast("Pinjaman minimal Rp 50.000."); return; }
                    if (tj.getText().isBlank()) { toast("Tujuan pinjaman wajib diisi."); return; }
                    int t = Integer.parseInt(((String) tn.getSelectedItem()).split(" ")[0]);
                    Repo.ajukanPinjaman(ME, v, t, tj.getText().trim());
                    toast("Pinjaman diajukan. Menunggu persetujuan.");
                    render();
                }));
        JPanel est = card(h3("Estimasi cicilan"), line("Pokok pinjaman", e1), line("Jasa pinjaman", e2),
                line("Cicilan per bulan", e3), line("Total bayar", e4));
        p.put(grid(2, form, est));
        p.put(h3("Riwayat pinjaman"));
        List<Object[]> rows = new ArrayList<>();
        for (Pinjaman x : Repo.pinjaman())
            if (x.nim().equals(ME)) rows.add(new Object[]{x.id(), rp(x.pokok()), x.tenor() + " bln", rp(x.cicilan()), x.status()});
        p.put(table(new String[]{"ID", "Pokok", "Tenor", "Cicilan/bulan", "Status"}, rows));
        return p;
    }

    static Page riwayatPage() {
        List<Object[]> rows = new ArrayList<>();
        for (Trx t : Repo.trx()) if (t.nim().equals(ME)) rows.add(new Object[]{t.tgl(), t.no(), rp(t.total()), t.metode()});
        return new Page().put(h2("Riwayat")).put(h3("Transaksi belanja"))
                .put(table(new String[]{"Tanggal", "No", "Total", "Metode"}, rows));
    }

    // ===================== Halaman Pengurus =====================
    static Page dash() {
        List<Pinjaman> w = Repo.pinjaman().stream().filter(x -> x.status().startsWith("Menunggu")).toList();
        List<Simpanan> ws = Repo.simpanan().stream().filter(x -> x.status().startsWith("Menunggu")).toList();
        long aktif = Repo.anggota().stream().filter(a -> a.status().equals("Terverifikasi")).count();
        long hariIni = Repo.trx().stream().filter(t -> t.tgl().equals(Repo.today())).count();
        Page p = new Page();
        p.put(h2("Dashboard")).put(mut("Ringkasan operasional hari ini."));
        p.put(grid(4, stat("" + aktif, "Anggota aktif"), stat("" + w.size(), "Pinjaman menunggu"),
                stat("" + ws.size(), "Simpanan menunggu"), stat("" + hariIni, "Transaksi hari ini")));

        p.put(h3("Pengajuan pinjaman (pilih baris, lalu tekan tombol)"));
        List<Object[]> r1 = new ArrayList<>();
        for (Pinjaman x : w) r1.add(new Object[]{nama(x.nim()), rp(x.pokok()), x.tenor() + " bln", x.tujuan()});
        JScrollPane t1 = table(new String[]{"Anggota", "Jumlah", "Tenor", "Tujuan"}, r1);
        p.put(t1);
        p.put(row(new Btn("Setujui", PRI, () -> {
            int i = selRow(t1);
            if (i < 0 || i >= w.size()) { toast("Pilih satu pengajuan dulu."); return; }
            Repo.setStatusPinjaman(w.get(i).id(), "Disetujui"); toast("Pinjaman disetujui."); render();
        }), new Btn("Tolak", GHO, () -> {
            int i = selRow(t1);
            if (i < 0 || i >= w.size()) { toast("Pilih satu pengajuan dulu."); return; }
            Repo.setStatusPinjaman(w.get(i).id(), "Ditolak"); toast("Pinjaman ditolak."); render();
        })));

        p.put(h3("Simpanan menunggu verifikasi"));
        List<Object[]> r2 = new ArrayList<>();
        for (Simpanan s : ws) r2.add(new Object[]{nama(s.nim()), s.jenis(), rp(s.jumlah())});
        JScrollPane t2 = table(new String[]{"Anggota", "Jenis", "Jumlah"}, r2);
        p.put(t2);
        p.put(row(new Btn("Verifikasi", PRI, () -> {
            int i = selRow(t2);
            if (i < 0 || i >= ws.size()) { toast("Pilih satu setoran dulu."); return; }
            Repo.setStatusSimpanan(ws.get(i).id(), "Terverifikasi"); toast("Simpanan diverifikasi."); render();
        })));

        p.put(h3("Stok menipis"));
        List<Object[]> r3 = new ArrayList<>();
        for (Produk x : Repo.produk()) if (x.stok() <= 10) r3.add(new Object[]{x.nama(), x.stok()});
        p.put(table(new String[]{"Produk", "Sisa"}, r3));
        return p;
    }

    record Fld(String label, boolean num, String... opts) {}

    static Page master() {
        Page p = new Page();
        p.put(h2("Master Data")).put(mut("Kelola data pokok koperasi: tambah, hapus, dan verifikasi.")).put(tabs(MT));
        String[] cols; Fld[] fl;
        List<String> keys = new ArrayList<>();            // kunci utama tiap baris, untuk hapus/verifikasi
        List<Object[]> rows = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                cols = new String[]{"NIM", "Nama", "Prodi", "Tgl daftar", "Status"};
                fl = new Fld[]{new Fld("Nama", false), new Fld("NIM", false), new Fld("Prodi", false)};
                for (Anggota a : Repo.anggota()) { keys.add(a.nim()); rows.add(new Object[]{a.nim(), a.nama(), a.prodi(), a.tgl(), a.status()}); }
            }
            case 1 -> {
                cols = new String[]{"Kode", "Nama", "Kategori", "Harga anggota", "Stok"};
                fl = new Fld[]{new Fld("Nama produk", false), new Fld("Kategori", false), new Fld("Harga (Rp)", true), new Fld("Stok awal", true)};
                for (Produk x : Repo.produk()) { keys.add(x.kode()); rows.add(new Object[]{x.kode(), x.nama(), x.kat(), rp(x.harga()), x.stok()}); }
            }
            case 2 -> {
                cols = new String[]{"ID", "Nama", "Username", "Peran"};
                fl = new Fld[]{new Fld("Nama", false), new Fld("Username", false), new Fld("Peran", false, "Pengurus", "Pengawas")};
                for (Pengguna u : Repo.pengguna()) { keys.add("" + u.id()); rows.add(new Object[]{u.id(), u.nama(), u.username(), u.peran()}); }
            }
            default -> {
                cols = new String[]{"ID", "Nama", "Nominal", "Aturan"};
                fl = new Fld[]{new Fld("Nama", false), new Fld("Nominal (Rp)", true), new Fld("Aturan", false)};
                for (Jenis j : Repo.jenis()) { keys.add("" + j.id()); rows.add(new Object[]{j.id(), j.nama(), j.nominal() > 0 ? rp(j.nominal()) : "Bebas", j.aturan()}); }
            }
        }
        final Fld[] ff = fl; final int tb = tab;

        JComponent[] in = new JComponent[ff.length];
        List<Component> comps = new ArrayList<>();
        for (int i = 0; i < ff.length; i++) {
            in[i] = ff[i].opts().length > 0 ? cb(ff[i].opts()) : tf("", 12);
            comps.add(labeled(ff[i].label(), in[i]));
        }
        comps.add(labeled(" ", new Btn("Tambah", PRI, () -> {
            String[] v = new String[in.length];
            for (int i = 0; i < in.length; i++)
                v[i] = in[i] instanceof JComboBox<?> c ? String.valueOf(c.getSelectedItem()) : ((JTextField) in[i]).getText().trim();
            for (String s : v) if (s.isEmpty()) { toast("Semua kolom wajib diisi."); return; }
            try { tambah(tb, v); } catch (NumberFormatException ex) { toast("Kolom angka harus berisi angka."); return; }
            toast("Data ditambahkan."); render();
        })));
        p.put(card(h3("Tambah " + MT[tab].toLowerCase()), row(comps.toArray(new Component[0]))));

        JScrollPane tbl = table(cols, rows);
        p.put(tbl);
        List<Component> acts = new ArrayList<>();
        if (tab == 0) acts.add(new Btn("Verifikasi terpilih", PRI, () -> {
            int i = selRow(tbl);
            if (i < 0 || i >= keys.size()) { toast("Pilih satu baris dulu."); return; }
            Repo.verifikasiAnggota(keys.get(i)); toast("Anggota diverifikasi."); render();
        }));
        acts.add(new Btn("Hapus terpilih", GHO, () -> {
            int i = selRow(tbl);
            if (i < 0 || i >= keys.size()) { toast("Pilih satu baris dulu."); return; }
            Repo.hapus(tb, keys.get(i)); toast("Data dihapus."); render();
        }));
        p.put(row(acts.toArray(new Component[0])));
        return p;
    }

    static void tambah(int t, String[] v) {
        switch (t) {
            case 0 -> Repo.tambahAnggota(v[1], v[0], v[2]);
            case 1 -> Repo.tambahProduk(v[0], v[1], num(v[2]), num(v[3]));
            case 2 -> Repo.tambahPengguna(v[0], v[1], v[2]);
            default -> Repo.tambahJenis(v[0], num(v[1]), v[2]);
        }
    }

    // ===================== Laporan (Pengurus & Pengawas) =====================
    static Page laporan(boolean ro) {
        Page p = new Page();
        p.put(h2("Laporan"));
        if (ro) { p.put(badge("Hanya lihat")); p.put(mut("Pengawas tidak dapat mengubah data.")); }
        else p.put(mut("Pilih jenis laporan. Semua angka dihitung dari data yang tercatat."));
        p.put(tabs(REP)).put(h3("Laporan " + REP[tab]));
        List<Object[]> r = new ArrayList<>();
        switch (tab) {
            case 0 -> {
                for (Anggota a : Repo.anggota()) r.add(new Object[]{a.nim(), a.nama(), a.prodi(), a.tgl(), a.status()});
                p.put(table(new String[]{"NIM", "Nama", "Prodi", "Tgl daftar", "Status"}, r));
            }
            case 1 -> {
                List<Simpanan> sim = Repo.simpanan();
                for (Simpanan s : sim) r.add(new Object[]{s.tgl(), nama(s.nim()), s.jenis(), rp(s.jumlah()), s.status()});
                p.put(table(new String[]{"Tanggal", "Anggota", "Jenis", "Jumlah", "Status"}, r));
                p.put(mut("Total terverifikasi: " + rp(sum(terverifikasi(sim), s -> s.jumlah()))));
            }
            case 2 -> {
                for (Pinjaman x : Repo.pinjaman())
                    r.add(new Object[]{x.id(), nama(x.nim()), rp(x.pokok()), x.tenor() + " bln", rp(x.jasa()), rp(x.cicilan()), x.status()});
                p.put(table(new String[]{"ID", "Anggota", "Pokok", "Tenor", "Jasa", "Cicilan/bulan", "Status"}, r));
            }
            case 3 -> {
                List<Trx> trx = Repo.trx();
                for (Trx t : trx) r.add(new Object[]{t.tgl(), t.no(), nama(t.nim()), rp(t.total()), t.metode()});
                p.put(table(new String[]{"Tanggal", "No transaksi", "Anggota", "Total", "Metode"}, r));
                p.put(mut("Total penjualan: " + rp(sum(trx, t -> t.total()))));
            }
            case 4 -> {
                for (Produk x : Repo.produk())
                    r.add(new Object[]{x.kode(), x.nama(), x.masuk(), x.keluar(), x.stok(), x.stok() <= 10 ? "Menipis" : "Aman"});
                p.put(table(new String[]{"Kode", "Produk", "Masuk", "Keluar", "Sisa", "Status"}, r));
            }
            case 5 -> {
                List<Trx> trx = Repo.trx();
                double[] f = fin(trx, Repo.pinjaman());
                String[] ms = {"2026-06", "2026-07", "2026-08", "2026-09", "2026-10", "2026-11"};
                double[] v = new double[ms.length]; String[] lab = new String[ms.length];
                for (int i = 0; i < ms.length; i++) {
                    String m = ms[i];
                    v[i] = sum(trx.stream().filter(t -> t.tgl().startsWith(m)).toList(), t -> t.total());
                    lab[i] = m.substring(5);
                }
                p.put(grid(3, stat(rp(f[0]), "Pendapatan"), stat(rp(f[1]), "Biaya"), stat(rp(f[2]), "SHU berjalan")));
                Chart ch = new Chart(v, lab); ch.setAlignmentX(0f); ch.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
                p.put(card(h3("Tren penjualan bulanan (ribu rupiah)"), ch));
                p.put(mut("Biaya pada prototipe ini diasumsikan 70% dari penjualan ditambah Rp 200.000 biaya operasional."));
            }
            default -> {
                List<Trx> trx = Repo.trx();
                List<Simpanan> sv = terverifikasi(Repo.simpanan());
                double[] f = fin(trx, Repo.pinjaman());
                double bj = Math.max(1, sum(trx, t -> t.total()));
                double sj = Math.max(1, sum(sv, s -> s.jumlah()));
                p.put(mut("SHU dibagi 60% menurut jasa transaksi dan 40% menurut jasa simpanan."));
                for (Anggota a : Repo.anggota()) {
                    if (!a.status().equals("Terverifikasi")) continue;
                    double b = sum(trx.stream().filter(t -> t.nim().equals(a.nim())).toList(), t -> t.total());
                    double s = sum(sv.stream().filter(x -> x.nim().equals(a.nim())).toList(), x -> x.jumlah());
                    r.add(new Object[]{a.nama(), rp(b), rp(s), rp(f[2] * 0.6 * b / bj + f[2] * 0.4 * s / sj)});
                }
                p.put(table(new String[]{"Anggota", "Belanja", "Simpanan", "SHU diterima"}, r));
            }
        }
        return p;
    }

    static Page kinerja() {
        List<Anggota> ang = Repo.anggota(); List<Pinjaman> pin = Repo.pinjaman();
        List<Simpanan> sim = Repo.simpanan(); List<Produk> prod = Repo.produk();
        long a = ang.stream().filter(x -> x.status().equals("Terverifikasi")).count();
        long pj = pin.stream().filter(x -> !x.status().equals("Menunggu Persetujuan")).count();
        long sm = terverifikasi(sim).size();
        long menipis = prod.stream().filter(x -> x.stok() <= 10).count();
        return new Page().put(h2("Kinerja Pengurus")).put(badge("Hanya lihat"))
                .put(grid(3, stat(a + " dari " + ang.size(), "Anggota terverifikasi"),
                        stat(pj + " dari " + pin.size(), "Pinjaman diproses"),
                        stat(sm + " dari " + sim.size(), "Simpanan terverifikasi"),
                        stat("" + Repo.trx().size(), "Transaksi tercatat"),
                        stat("" + menipis, "Produk stok menipis")));
    }
}
