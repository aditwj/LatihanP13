import java.sql.Connection;
import java.util.List;
import java.util.Scanner;

public class PenjualanMember implements Transaksi {
    private static final double PERSEN_DISKON = 0.10;

    private String kodeTransaksi;
    private String kodeMember;
    private List<Barang> daftarBarang;
    private List<Integer> daftarJumlah;
    private double totalBelanja;
    private Scanner scanner;

    public PenjualanMember() {
    }

    public PenjualanMember(String kodeTransaksi, String kodeMember, List<Barang> daftarBarang,
                           List<Integer> daftarJumlah, double totalBelanja, Scanner scanner) {
        this.kodeTransaksi = kodeTransaksi;
        this.kodeMember = kodeMember;
        this.daftarBarang = daftarBarang;
        this.daftarJumlah = daftarJumlah;
        this.totalBelanja = totalBelanja;
        this.scanner = scanner;
    }

    @Override
    public void prosesTransaksi() {
        System.out.println("=== PENJUALAN MEMBER ===");
        if (daftarBarang == null || daftarBarang.isEmpty()) {
            return;
        }

        double diskon = totalBelanja * PERSEN_DISKON;
        double totalBayar = totalBelanja - diskon;

        System.out.println("Total Belanja : " + Transaksi.formatRupiah(totalBelanja));
        System.out.println("Diskon Member : " + Transaksi.formatRupiah(diskon));
        System.out.println("Total Bayar   : " + Transaksi.formatRupiah(totalBayar));
        System.out.print("Metode Bayar  : ");
        String metodeBayar = scanner.nextLine().trim();
        if (metodeBayar.isEmpty()) {
            metodeBayar = "Tunai";
        }

        try {
            for (int i = 0; i < daftarBarang.size(); i++) {
                daftarBarang.get(i).kurangiStok(daftarJumlah.get(i));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Transaksi dibatalkan: " + e.getMessage());
            return;
        }

        Connection conn = KoneksiDB.getConnection();
        boolean tersimpan = Transaksi.simpanKeDatabase(
                conn, kodeTransaksi, daftarBarang, daftarJumlah,
                totalBelanja, diskon, totalBayar, metodeBayar, "Member"
        );
        if (tersimpan) {
            Transaksi.cetakStruk(
                    kodeTransaksi, daftarBarang, daftarJumlah,
                    totalBelanja, diskon, totalBayar, metodeBayar, "Member (" + kodeMember + ")"
            );
        }
    }
}
