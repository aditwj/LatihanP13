import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final double HARGA_PAKET_HEMAT_SEHAT = 8000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean berjalan = true;

        while (berjalan) {
            System.out.println("\n=== APLIKASI MINIMARKET ===");
            System.out.println("1. Input Data Barang (Stok Awal)");
            System.out.println("2. Tambah Stok Barang");
            System.out.println("3. Lihat Daftar Barang");
            System.out.println("4. Transaksi Penjualan");
            System.out.println("5. Keluar");
            System.out.print("Pilih menu: ");

            String pilihan = scanner.nextLine().trim();
            System.out.println();

            switch (pilihan) {
                case "1":
                    inputDataBarang(scanner);
                    break;
                case "2":
                    tambahStokBarang(scanner);
                    break;
                case "3":
                    lihatDaftarBarang();
                    break;
                case "4":
                    jalankanTransaksiPenjualan(scanner);
                    break;
                case "5":
                    berjalan = false;
                    System.out.println("Program selesai. Terima kasih!");
                    break;
                default:
                    System.out.println("Pilihan tidak valid, silakan pilih 1-5.");
            }
        }

        scanner.close();
    }

    private static void inputDataBarang(Scanner scanner) {
        System.out.println("=== INPUT DATA BARANG ===");
        System.out.print("ID Barang   : ");
        String idBarang = scanner.nextLine().trim();

        System.out.print("Nama Barang : ");
        String namaBarang = scanner.nextLine().trim();

        double harga = bacaAngkaDesimal(scanner, "Harga       : ");
        int stok = bacaAngkaBulat(scanner, "Stok        : ");

        if (idBarang.isEmpty() || namaBarang.isEmpty() || harga < 0 || stok < 0) {
            System.out.println("Data barang tidak valid!");
            return;
        }

        Barang barang = new Barang(idBarang, namaBarang, harga, stok);

        Connection conn = KoneksiDB.getConnection();
        if (conn == null) {
            return;
        }

        String sql = "INSERT INTO barang (id_barang, nama_barang, harga, stok) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getIdBarang());
            ps.setString(2, barang.getNamaBarang());
            ps.setDouble(3, barang.getHarga());
            ps.setInt(4, barang.getStok());
            ps.executeUpdate();
            System.out.println("Data barang berhasil disimpan!");
        } catch (SQLException e) {
            System.out.println("Gagal menyimpan data barang: " + e.getMessage());
        }
    }

    private static void tambahStokBarang(Scanner scanner) {
        System.out.println("=== TAMBAH STOK BARANG ===");
        System.out.print("ID Barang   : ");
        String idBarang = scanner.nextLine().trim();

        Barang barang = cariBarangById(idBarang);
        if (barang == null) {
            System.out.println("Barang dengan ID " + idBarang + " tidak ditemukan.");
            return;
        }

        System.out.println("Nama Barang : " + barang.getNamaBarang());
        System.out.println("Stok Saat Ini: " + barang.getStok());
        int jumlahTambah = bacaAngkaBulat(scanner, "Tambah Stok : ");

        try {
            barang.tambahStok(jumlahTambah);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
            return;
        }

        Connection conn = KoneksiDB.getConnection();
        if (conn == null) {
            return;
        }

        String sql = "UPDATE barang SET stok = ? WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, barang.getStok());
            ps.setString(2, barang.getIdBarang());
            ps.executeUpdate();
            System.out.println("Stok berhasil diperbarui menjadi: " + barang.getStok());
        } catch (SQLException e) {
            System.out.println("Gagal memperbarui stok: " + e.getMessage());
        }
    }

    private static void lihatDaftarBarang() {
        System.out.println("=== DAFTAR BARANG ===");
        Connection conn = KoneksiDB.getConnection();
        if (conn == null) {
            return;
        }

        String sql = "SELECT id_barang, nama_barang, harga, stok FROM barang ORDER BY id_barang";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean adaData = false;
            while (rs.next()) {
                adaData = true;
                System.out.printf("%s | %s | Rp %.0f | Stok: %d%n",
                        rs.getString("id_barang"),
                        rs.getString("nama_barang"),
                        rs.getDouble("harga"),
                        rs.getInt("stok"));
            }
            if (!adaData) {
                System.out.println("Belum ada data barang.");
            }
        } catch (SQLException e) {
            System.out.println("Gagal mengambil daftar barang: " + e.getMessage());
        }
    }

    private static void jalankanTransaksiPenjualan(Scanner scanner) {
        System.out.println("=== TRANSAKSI PENJUALAN ===");
        System.out.print("Kode Member (kosong jika non-member): ");
        String kodeMember = scanner.nextLine().trim();

        System.out.print("Pilih Paket Bundling? (Y/T): ");
        String pilihBundling = scanner.nextLine().trim();

        List<Barang> daftarBarang = new ArrayList<>();
        List<Integer> daftarJumlah = new ArrayList<>();
        double totalBelanja = 0;

        if (pilihBundling.equalsIgnoreCase("Y")) {
            System.out.println("Pilih Paket: 1. Hemat Sehat (Aqua + Roti) - Rp 8.000");
            System.out.print("Masukkan nomor paket: ");
            String pilihanPaket = scanner.nextLine().trim();

            if (!pilihanPaket.equals("1")) {
                System.out.println("Paket tidak tersedia.");
                return;
            }

            Barang aqua = cariBarangById("BRG001");
            Barang roti = cariBarangById("BRG002");
            if (aqua == null || roti == null) {
                System.out.println("Barang paket belum lengkap di database.");
                System.out.println("Pastikan BRG001 (Aqua 600ml) dan BRG002 (Roti) sudah diinput.");
                return;
            }
            if (aqua.getStok() < 1 || roti.getStok() < 1) {
                System.out.println("Stok salah satu barang dalam paket tidak mencukupi!");
                return;
            }

            daftarBarang.add(aqua);
            daftarJumlah.add(1);
            daftarBarang.add(roti);
            daftarJumlah.add(1);
            totalBelanja = HARGA_PAKET_HEMAT_SEHAT;
        } else {
            boolean tambahLagi = true;
            while (tambahLagi) {
                lihatDaftarBarang();
                System.out.print("ID Barang   : ");
                String idBarang = scanner.nextLine().trim();

                Barang barang = cariBarangById(idBarang);
                if (barang == null) {
                    System.out.println("Barang tidak ditemukan.");
                } else {
                    int jumlah = bacaAngkaBulat(scanner, "Jumlah      : ");
                    int indexAda = cariIndexBarang(daftarBarang, barang.getIdBarang());
                    int totalJumlahBarang = jumlah + (indexAda >= 0 ? daftarJumlah.get(indexAda) : 0);

                    if (jumlah <= 0) {
                        System.out.println("Jumlah harus lebih dari 0.");
                    } else if (barang.getStok() < totalJumlahBarang) {
                        System.out.println("Stok tidak mencukupi! Stok tersedia: " + barang.getStok());
                    } else {
                        if (indexAda >= 0) {
                            daftarJumlah.set(indexAda, totalJumlahBarang);
                        } else {
                            daftarBarang.add(barang);
                            daftarJumlah.add(jumlah);
                        }
                        totalBelanja += barang.getHarga() * jumlah;
                    }
                }

                System.out.print("Tambah barang lagi? (Y/T): ");
                tambahLagi = scanner.nextLine().trim().equalsIgnoreCase("Y");
            }
        }

        if (daftarBarang.isEmpty()) {
            System.out.println("Tidak ada barang yang dibeli.");
            return;
        }

        String kodeTransaksi = buatKodeTransaksi();
        Transaksi transaksi;
        if (kodeMember.isEmpty()) {
            transaksi = new PenjualanReguler(kodeTransaksi, daftarBarang, daftarJumlah, totalBelanja, scanner);
        } else {
            transaksi = new PenjualanMember(kodeTransaksi, kodeMember, daftarBarang, daftarJumlah, totalBelanja, scanner);
        }

        transaksi.prosesTransaksi();
    }

    private static int cariIndexBarang(List<Barang> daftarBarang, String idBarang) {
        for (int i = 0; i < daftarBarang.size(); i++) {
            if (daftarBarang.get(i).getIdBarang().equalsIgnoreCase(idBarang)) {
                return i;
            }
        }
        return -1;
    }

    private static Barang cariBarangById(String idBarang) {
        Connection conn = KoneksiDB.getConnection();
        if (conn == null) {
            return null;
        }

        String sql = "SELECT id_barang, nama_barang, harga, stok FROM barang WHERE id_barang = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idBarang);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Barang(
                            rs.getString("id_barang"),
                            rs.getString("nama_barang"),
                            rs.getDouble("harga"),
                            rs.getInt("stok")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Gagal mencari barang: " + e.getMessage());
        }
        return null;
    }

    private static String buatKodeTransaksi() {
        Connection conn = KoneksiDB.getConnection();
        int nomorBerikutnya = 1;

        if (conn != null) {
            String sql = "SELECT COALESCE(MAX(id_transaksi), 0) + 1 AS next_id FROM transaksi";
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nomorBerikutnya = rs.getInt("next_id");
                }
            } catch (SQLException e) {
                System.out.println("Gagal membuat nomor transaksi otomatis: " + e.getMessage());
            }
        }

        return String.format("TRS%03d", nomorBerikutnya);
    }

    private static int bacaAngkaBulat(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka bulat yang valid!");
            }
        }
    }

    private static double bacaAngkaDesimal(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Masukkan angka yang valid!");
            }
        }
    }
}
