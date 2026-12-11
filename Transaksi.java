import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public interface Transaksi {
    void prosesTransaksi();

    static boolean simpanKeDatabase(Connection conn, String kodeTransaksi,
                                    List<Barang> daftarBarang, List<Integer> daftarJumlah,
                                    double totalBelanja, double diskon, double totalBayar,
                                    String metodeBayar, String statusMember) {
        if (conn == null) {
            System.out.println("Gagal terhubung ke database.");
            return false;
        }

        String sqlTransaksi = "INSERT INTO transaksi "
                + "(kode_transaksi, total, diskon, total_bayar, metode_pembayaran, status_member) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlDetail = "INSERT INTO detail_transaksi "
                + "(id_transaksi, id_barang, jumlah, harga, subtotal) VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateStok = "UPDATE barang SET stok = ? WHERE id_barang = ?";

        try {
            conn.setAutoCommit(false);

            int idTransaksi = 0;
            try (PreparedStatement psTrans = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {
                psTrans.setString(1, kodeTransaksi);
                psTrans.setDouble(2, totalBelanja);
                psTrans.setDouble(3, diskon);
                psTrans.setDouble(4, totalBayar);
                psTrans.setString(5, metodeBayar);
                psTrans.setString(6, statusMember);
                psTrans.executeUpdate();

                try (ResultSet rs = psTrans.getGeneratedKeys()) {
                    if (rs.next()) {
                        idTransaksi = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                 PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok)) {
                for (int i = 0; i < daftarBarang.size(); i++) {
                    Barang barang = daftarBarang.get(i);
                    int jumlah = daftarJumlah.get(i);
                    double subtotal = barang.getHarga() * jumlah;

                    psDetail.setInt(1, idTransaksi);
                    psDetail.setString(2, barang.getIdBarang());
                    psDetail.setInt(3, jumlah);
                    psDetail.setDouble(4, barang.getHarga());
                    psDetail.setDouble(5, subtotal);
                    psDetail.executeUpdate();

                    psStok.setInt(1, barang.getStok());
                    psStok.setString(2, barang.getIdBarang());
                    psStok.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException ex) {
                System.out.println("Gagal rollback transaksi: " + ex.getMessage());
            }
            System.out.println("Gagal menyimpan transaksi: " + e.getMessage());
            return false;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                System.out.println("Gagal mengembalikan auto-commit: " + e.getMessage());
            }
        }
    }

    static void cetakStruk(String kodeTransaksi, List<Barang> daftarBarang,
                           List<Integer> daftarJumlah, double totalBelanja,
                           double diskon, double totalBayar,
                           String metodeBayar, String infoStatus) {
        String tanggal = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"));

        System.out.println();
        System.out.println("=== STRUK TRANSAKSI ===");
        System.out.println("No. Transaksi : " + kodeTransaksi);
        System.out.println("Tanggal       : " + tanggal);
        for (int i = 0; i < daftarBarang.size(); i++) {
            Barang barang = daftarBarang.get(i);
            int jumlah = daftarJumlah.get(i);
            System.out.println("Item          : " + barang.getNamaBarang() + " x " + jumlah);
        }
        System.out.println("Total Belanja : " + formatRupiah(totalBelanja));
        System.out.println("Diskon Member : " + formatRupiah(diskon));
        System.out.println("Total Bayar   : " + formatRupiah(totalBayar));
        System.out.println("Metode Bayar  : " + metodeBayar);
        System.out.println("Status        : " + infoStatus);
        System.out.println("=======================");
    }

    static String formatRupiah(double nominal) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setGroupingSeparator('.');
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        return "Rp " + df.format(nominal);
    }
}
