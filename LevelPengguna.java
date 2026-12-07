package kopmaku;

// Abstract Class (Konsep Inheritance)
abstract class LevelPengguna {
    protected String namaPeran;

    public LevelPengguna(String namaPeran) {
        this.namaPeran = namaPeran;
    }

    public String getNamaPeran() {
        return namaPeran;
    }

    // Method abstrak yang wajib di-override oleh subclass (Konsep Polimorfisme)
    public abstract double hitungDiskon(double totalBelanja);
}

// Subclass 1
class AnggotaKoperasi extends LevelPengguna {
    public AnggotaKoperasi() { super("Anggota"); }
    @Override
    public double hitungDiskon(double totalBelanja) { return totalBelanja * 0.05; }
}

// Subclass 2
class PengurusKoperasi extends LevelPengguna {
    public PengurusKoperasi() { super("Pengurus"); }
    @Override
    public double hitungDiskon(double totalBelanja) { return totalBelanja * 0.10; }
}

// Subclass 3
class PengawasKoperasi extends LevelPengguna {
    public PengawasKoperasi() { super("Pengawas"); }
    @Override
    public double hitungDiskon(double totalBelanja) { return 0; }
}