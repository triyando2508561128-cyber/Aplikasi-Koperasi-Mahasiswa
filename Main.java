package kopmaku;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/** Titik masuk aplikasi. Jalankan file ini (Run di atas baris main). */
public class Main {
    public static void main(String[] args) {
        try {
            Db.init();
        } catch (DbException e) {
            JOptionPane.showMessageDialog(null, jelaskan(e), "KopmaKu - Database", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(App::start);
    }

    /** Mengubah error teknis menjadi petunjuk yang bisa langsung dikerjakan. */
    static String jelaskan(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            String m = String.valueOf(t.getMessage());
            if (m.contains("No suitable driver"))
                return "Driver MySQL belum ditemukan.\nLetakkan file mysql-connector-j-xxx.jar di folder lib, "
                        + "lalu jalankan ulang (lihat README.md).";
            if (m.contains("Communications link failure") || m.contains("Connection refused"))
                return "Tidak bisa terhubung ke MySQL.\nBuka XAMPP Control Panel, klik Start pada MySQL, lalu jalankan ulang.";
            if (m.contains("Access denied"))
                return "User atau password MySQL ditolak.\nSesuaikan USER dan PASS di src/kopmaku/Db.java.";
        }
        return "Gagal menyiapkan database:\n" + e.getMessage();
    }
}
