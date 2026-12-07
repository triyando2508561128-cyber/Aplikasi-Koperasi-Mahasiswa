package kopmaku;

import java.util.ArrayList;
import java.util.List;

/**
 * Skema database KopmaKu (8 tabel; master: anggota, produk, pengguna, jenis_simpanan)
 * dan data contoh. Teks yang sama disalin ke database/kopmaku.sql untuk phpMyAdmin.
 */
final class Schema {
    private Schema() {}

    static final String DDL = """
CREATE TABLE IF NOT EXISTS anggota (
    nim        VARCHAR(20)  NOT NULL PRIMARY KEY,
    nama       VARCHAR(100) NOT NULL,
    prodi      VARCHAR(80)  NOT NULL,
    tgl_daftar DATE         NOT NULL,
    status     VARCHAR(30)  NOT NULL DEFAULT 'Belum diverifikasi'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS produk (
    kode        VARCHAR(10)  NOT NULL PRIMARY KEY,
    nama        VARCHAR(100) NOT NULL,
    kategori    VARCHAR(50)  NOT NULL,
    harga       INT          NOT NULL,
    stok_masuk  INT          NOT NULL DEFAULT 0,
    stok_keluar INT          NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pengguna (
    id       INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nama     VARCHAR(100) NOT NULL,
    username VARCHAR(50)  NOT NULL UNIQUE,
    peran    VARCHAR(20)  NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS jenis_simpanan (
    id      INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    nama    VARCHAR(50)  NOT NULL UNIQUE,
    nominal INT          NOT NULL DEFAULT 0,
    aturan  VARCHAR(150) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS simpanan (
    id       INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    tgl      DATE        NOT NULL,
    nim      VARCHAR(20) NOT NULL,
    id_jenis INT         NOT NULL,
    jumlah   INT         NOT NULL,
    status   VARCHAR(30) NOT NULL DEFAULT 'Menunggu Verifikasi',
    FOREIGN KEY (nim) REFERENCES anggota (nim),
    FOREIGN KEY (id_jenis) REFERENCES jenis_simpanan (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pinjaman (
    id     VARCHAR(10)  NOT NULL PRIMARY KEY,
    nim    VARCHAR(20)  NOT NULL,
    pokok  INT          NOT NULL,
    tenor  INT          NOT NULL,
    tujuan VARCHAR(150) NOT NULL,
    status VARCHAR(30)  NOT NULL DEFAULT 'Menunggu Persetujuan',
    FOREIGN KEY (nim) REFERENCES anggota (nim)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS transaksi (
    no_transaksi VARCHAR(12) NOT NULL PRIMARY KEY,
    tgl          DATE        NOT NULL,
    nim          VARCHAR(20) NOT NULL,
    total        INT         NOT NULL,
    metode       VARCHAR(20) NOT NULL,
    FOREIGN KEY (nim) REFERENCES anggota (nim)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS detail_transaksi (
    id           INT         NOT NULL AUTO_INCREMENT PRIMARY KEY,
    no_transaksi VARCHAR(12) NOT NULL,
    kode_produk  VARCHAR(10) NOT NULL,
    qty          INT         NOT NULL DEFAULT 1,
    harga        INT         NOT NULL,
    FOREIGN KEY (no_transaksi) REFERENCES transaksi (no_transaksi),
    FOREIGN KEY (kode_produk) REFERENCES produk (kode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
""";

        static final String SEED = """
INSERT IGNORE INTO anggota (nim, nama, prodi, tgl_daftar, status) VALUES
('2508561101', 'Fransiskus Mega Triyando', 'Informatika', '2026-06-10', 'Terverifikasi'),
('2508561102', 'I Gede Mertha Dana', 'Sistem Informasi', '2026-07-02', 'Terverifikasi'),
('2508561103', 'I Gede Suta Mandala', 'Informatika', '2026-09-15', 'Terverifikasi');

INSERT IGNORE INTO produk (kode, nama, kategori, harga, stok_masuk, stok_keluar) VALUES
('P01', 'Buku tulis A5', 'Alat tulis', 6000, 60, 52),
('P02', 'Roti cokelat', 'Makanan', 5000, 40, 22),
('P03', 'Air mineral 600 ml', 'Minuman', 3000, 80, 41),
('P04', 'Kaus kampus', 'Merchandise', 95000, 20, 15),
('P05', 'Fotokopi per lembar', 'Jasa', 300, 1000, 640);

INSERT IGNORE INTO pengguna (id, nama, username, peran) VALUES
(1, 'Ketua Pengurus', 'pengurus1', 'Pengurus'),
(2, 'Dosen Pembina', 'pengawas1', 'Pengawas');

INSERT IGNORE INTO jenis_simpanan (id, nama, nominal, aturan) VALUES
(1, 'Pokok', 50000, 'Dibayar sekali saat masuk'),
(2, 'Wajib', 20000, 'Dibayar tiap bulan'),
(3, 'Sukarela', 0, 'Sesuai kemampuan, bisa ditarik');

INSERT IGNORE INTO simpanan (id, tgl, nim, id_jenis, jumlah, status) VALUES
(1, '2026-06-10', '2508561101', 1, 50000, 'Terverifikasi'),
(2, '2026-07-10', '2508561101', 2, 20000, 'Terverifikasi'),
(3, '2026-08-10', '2508561101', 3, 75000, 'Terverifikasi'),
(4, '2026-07-02', '2508561102', 1, 50000, 'Terverifikasi'),
(5, '2026-09-15', '2508561103', 1, 50000, 'Terverifikasi'),
(6, '2026-11-22', '2508561101', 2, 20000, 'Menunggu Verifikasi');

INSERT IGNORE INTO pinjaman (id, nim, pokok, tenor, tujuan, status) VALUES
('PJ-001', '2508561102', 500000, 6, 'Biaya praktikum', 'Disetujui'),
('PJ-002', '2508561103', 300000, 3, 'Beli buku', 'Menunggu Persetujuan');

INSERT IGNORE INTO transaksi (no_transaksi, tgl, nim, total, metode) VALUES
('TRX-001', '2026-06-18', '2508561101', 45000, 'Tunai'),
('TRX-002', '2026-07-21', '2508561102', 120000, 'Transfer'),
('TRX-003', '2026-08-05', '2508561101', 95000, 'Tunai'),
('TRX-004', '2026-09-12', '2508561103', 60000, 'Tunai'),
('TRX-005', '2026-10-03', '2508561102', 210000, 'Transfer'),
('TRX-006', '2026-10-27', '2508561101', 80000, 'Tunai'),
('TRX-007', '2026-11-09', '2508561103', 150000, 'Tunai'),
('TRX-008', '2026-11-24', '2508561102', 35000, 'Tunai');
""";

    /** Memecah teks SQL menjadi pernyataan satu per satu (dipisah titik koma). */
    static List<String> split(String sql) {
        List<String> out = new ArrayList<>();
        for (String s : sql.split(";")) if (!s.isBlank()) out.add(s.trim());
        return out;
    }
}
