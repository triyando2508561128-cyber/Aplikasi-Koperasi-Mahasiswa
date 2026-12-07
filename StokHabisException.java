package kopmaku;

// Custom Exception (Konsep Exception Handling)
public class StokHabisException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public StokHabisException(String namaProduk) {
        super("Stok untuk produk '" + namaProduk + "' sudah habis!");
    }
}