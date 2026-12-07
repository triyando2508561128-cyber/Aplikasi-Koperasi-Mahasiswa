package kopmaku;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import kopmaku.Model.*;

/** Semua akses data (SELECT / INSERT / UPDATE / DELETE) ada di sini. */
final class Repo {
    private Repo() {}

    static String today() { return LocalDate.now().toString(); }

    // ---------- Baca ----------
    static List<Anggota> anggota() {
        return Db.query("SELECT nim, nama, prodi, tgl_daftar, status FROM anggota ORDER BY tgl_daftar, nim",
                r -> new Anggota(r.getString(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5)));
    }

    static List<Produk> produk() {
        return Db.query("SELECT kode, nama, kategori, harga, stok_masuk, stok_keluar FROM produk ORDER BY kode",
                r -> new Produk(r.getString(1), r.getString(2), r.getString(3), r.getInt(4), r.getInt(5), r.getInt(6)));
    }

    static List<Pengguna> pengguna() {
        return Db.query("SELECT id, nama, username, peran FROM pengguna ORDER BY id",
                r -> new Pengguna(r.getInt(1), r.getString(2), r.getString(3), r.getString(4)));
    }

    static List<Jenis> jenis() {
        return Db.query("SELECT id, nama, nominal, aturan FROM jenis_simpanan ORDER BY id",
                r -> new Jenis(r.getInt(1), r.getString(2), r.getInt(3), r.getString(4)));
    }

    static List<Simpanan> simpanan() {
        return Db.query("SELECT s.id, s.tgl, s.nim, j.nama, s.jumlah, s.status FROM simpanan s "
                        + "JOIN jenis_simpanan j ON j.id = s.id_jenis ORDER BY s.tgl, s.id",
                r -> new Simpanan(r.getInt(1), r.getString(2), r.getString(3), r.getString(4), r.getInt(5), r.getString(6)));
    }

    static List<Pinjaman> pinjaman() {
        return Db.query("SELECT id, nim, pokok, tenor, tujuan, status FROM pinjaman ORDER BY id",
                r -> new Pinjaman(r.getString(1), r.getString(2), r.getInt(3), r.getInt(4), r.getString(5), r.getString(6)));
    }

    static List<Trx> trx() {
        return Db.query("SELECT no_transaksi, tgl, nim, total, metode FROM transaksi ORDER BY tgl, no_transaksi",
                r -> new Trx(r.getString(1), r.getString(2), r.getString(3), r.getInt(4), r.getString(5)));
    }

    // ---------- Tulis: master data ----------
    static void tambahAnggota(String nim, String nama, String prodi) {
        Db.exec("INSERT INTO anggota (nim, nama, prodi, tgl_daftar, status) VALUES (?, ?, ?, ?, 'Belum diverifikasi')",
                nim, nama, prodi, today());
    }

    static void verifikasiAnggota(String nim) {
        Db.exec("UPDATE anggota SET status = 'Terverifikasi' WHERE nim = ?", nim);
    }

    static void tambahProduk(String nama, String kat, int harga, int stok) {
        String kode = nextCode("produk", "kode", "P", 2);
        Db.exec("INSERT INTO produk (kode, nama, kategori, harga, stok_masuk, stok_keluar) VALUES (?, ?, ?, ?, ?, 0)",
                kode, nama, kat, harga, stok);
    }

    static void tambahPengguna(String nama, String username, String peran) {
        Db.exec("INSERT INTO pengguna (nama, username, peran) VALUES (?, ?, ?)", nama, username, peran);
    }

    static void tambahJenis(String nama, int nominal, String aturan) {
        Db.exec("INSERT INTO jenis_simpanan (nama, nominal, aturan) VALUES (?, ?, ?)", nama, nominal, aturan);
    }

    /** tab: 0 anggota, 1 produk, 2 pengguna, 3 jenis simpanan. */
    static void hapus(int tab, String key) {
        switch (tab) {
            case 0 -> Db.exec("DELETE FROM anggota WHERE nim = ?", key);
            case 1 -> Db.exec("DELETE FROM produk WHERE kode = ?", key);
            case 2 -> Db.exec("DELETE FROM pengguna WHERE id = ?", Integer.parseInt(key));
            default -> Db.exec("DELETE FROM jenis_simpanan WHERE id = ?", Integer.parseInt(key));
        }
    }

    // ---------- Tulis: transaksi ----------
    static void setorSimpanan(String nim, String namaJenis, int jumlah) {
        List<Integer> id = Db.query("SELECT id FROM jenis_simpanan WHERE nama = ?", r -> r.getInt(1), namaJenis);
        if (id.isEmpty()) throw new DbException("Jenis simpanan tidak ditemukan.");
        Db.exec("INSERT INTO simpanan (tgl, nim, id_jenis, jumlah, status) VALUES (?, ?, ?, ?, 'Menunggu Verifikasi')",
                today(), nim, id.get(0), jumlah);
    }

    static void setStatusSimpanan(int id, String status) {
        Db.exec("UPDATE simpanan SET status = ? WHERE id = ?", status, id);
    }

    static void ajukanPinjaman(String nim, int pokok, int tenor, String tujuan) {
        String id = nextCode("pinjaman", "id", "PJ-", 3);
        Db.exec("INSERT INTO pinjaman (id, nim, pokok, tenor, tujuan, status) VALUES (?, ?, ?, ?, ?, 'Menunggu Persetujuan')",
                id, nim, pokok, tenor, tujuan);
    }

    static void setStatusPinjaman(String id, String status) {
        Db.exec("UPDATE pinjaman SET status = ? WHERE id = ?", status, id);
    }

    /**
     * Pembelian 1 produk: kurangi stok, catat transaksi dan detailnya dalam satu transaksi database.
     * Mengembalikan false bila stok habis.
     */
    static boolean beli(String nim, Produk p) {
        Connection c = Db.get();
        try {
            c.setAutoCommit(false);
            int n = Db.exec("UPDATE produk SET stok_keluar = stok_keluar + 1 WHERE kode = ? AND stok_masuk - stok_keluar > 0", p.kode());
                        if (n == 0) { 
                c.rollback(); 
                throw new StokHabisException(p.nama()); 
            }
            String no = nextCode("transaksi", "no_transaksi", "TRX-", 3);
            Db.exec("INSERT INTO transaksi (no_transaksi, tgl, nim, total, metode) VALUES (?, ?, ?, ?, 'Tunai')",
                    no, today(), nim, p.harga());
            Db.exec("INSERT INTO detail_transaksi (no_transaksi, kode_produk, qty, harga) VALUES (?, ?, 1, ?)",
                    no, p.kode(), p.harga());
            c.commit();
            return true;
        } catch (Exception e) {
            try { c.rollback(); } catch (SQLException ignore) { /* sudah gagal */ }
            throw e instanceof DbException d ? d : new DbException(e);
        } finally {
            try { c.setAutoCommit(true); } catch (SQLException ignore) { /* koneksi putus */ }
        }
    }

    // ---------- Pembantu ----------
    /** Kode berikutnya, misalnya prefix "P" lebar 2 -> P06 bila terbesar saat ini P05. */
    static String nextCode(String table, String col, String prefix, int width) {
        Pattern p = Pattern.compile("^" + Pattern.quote(prefix) + "(\\d+)$");
        int max = 0;
        for (String k : Db.query("SELECT " + col + " FROM " + table, r -> r.getString(1))) {
            Matcher m = p.matcher(k);
            if (m.matches()) max = Math.max(max, Integer.parseInt(m.group(1)));
        }
        return prefix + String.format("%0" + width + "d", max + 1);
    }
}
