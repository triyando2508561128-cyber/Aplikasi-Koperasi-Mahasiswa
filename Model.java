package kopmaku;

/** Kumpulan model data (satu record per tabel yang ditampilkan). */
final class Model {
    private Model() {}

    record Anggota(String nim, String nama, String prodi, String tgl, String status) {}

    record Produk(String kode, String nama, String kat, int harga, int masuk, int keluar) {
        int stok() { return masuk - keluar; }
    }

    record Pengguna(int id, String nama, String username, String peran) {}

    record Jenis(int id, String nama, int nominal, String aturan) {}

    record Simpanan(int id, String tgl, String nim, String jenis, int jumlah, String status) {}

    record Pinjaman(String id, String nim, int pokok, int tenor, String tujuan, String status) {
        double jasa() { return pokok * 0.015 * tenor; }
        double cicilan() { return (pokok + jasa()) / tenor; }
    }

    record Trx(String no, String tgl, String nim, int total, String metode) {}
}
