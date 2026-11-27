package paket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Scanner;

public class Main {

    static Scanner input = new Scanner(System.in);

    public static String rupiah(double nilai) {
        NumberFormat format = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        format.setMaximumFractionDigits(0);
        format.setMinimumFractionDigits(0);
        return format.format(nilai);
    }

    public static double bacaAngka(String pesan) {
        while (true) {
            System.out.print(pesan);
            String teks = input.nextLine().trim().replace(",", ".");
            try {
                double nilai = Double.parseDouble(teks);

                if (Double.isFinite(nilai) && nilai >= 0) {
                    return nilai;
                }
                System.out.println("Masukkan angka nol atau lebih.");
            } catch (NumberFormatException e) {
                System.out.println("Input harus berupa angka yang valid.");
            }
        }
    }

    public static String bacaLayanan() {
        while (true) {
            System.out.println("Pilih Jenis Layanan:");
            System.out.println("1. REGULER (Rp5.000 / kg)");
            System.out.println("2. EXPRESS (Rp8.000 / kg)");
            System.out.print("Pilihan layanan (1/2): ");
            String pilih = input.nextLine().trim();

            if (pilih.equals("1") || pilih.equalsIgnoreCase("REGULER")) {
                return "REGULER";
            } else if (pilih.equals("2") || pilih.equalsIgnoreCase("EXPRESS") || pilih.equalsIgnoreCase("EKSPRES")) {
                return "EXPRESS";
            }
            System.out.println("Pilihan tidak valid. Masukkan 1 atau 2.");
        }
    }

    public static void inputPengiriman() throws SQLException {
        System.out.println("\n=== INPUT PENGIRIMAN BARU ===");

        String kodePaket;
        while (true) {
            System.out.print("Kode Paket    : ");
            kodePaket = input.nextLine().trim().toUpperCase();
            if (kodePaket.isEmpty()) {
                System.out.println("Kode paket tidak boleh kosong.");
                continue;
            }
            if (cariPaket(kodePaket) != null) {
                System.out.println("Kode paket sudah terdaftar. Gunakan kode lain.");
                continue;
            }
            break;
        }

        String namaPenerima;
        while (true) {
            System.out.print("Nama Penerima : ");
            namaPenerima = input.nextLine().trim();
            if (!namaPenerima.isEmpty()) {
                break;
            }
            System.out.println("Nama penerima tidak boleh kosong.");
        }

        double berat;
        while (true) {
            berat = bacaAngka("Berat (kg)    : ");
            if (berat > 0) {
                break;
            }
            System.out.println("Berat paket harus lebih dari 0 kg.");
        }

        String jenisLayanan = bacaLayanan();

        String sql = "INSERT INTO paket (kode_paket, nama_penerima, berat, jenis_layanan) VALUES (?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePaket);
            ps.setString(2, namaPenerima);
            ps.setDouble(3, berat);
            ps.setString(4, jenisLayanan);

            int baris = ps.executeUpdate();
            if (baris > 0) {
                System.out.println("Data pengiriman berhasil disimpan.");
                Paket paketBaru = new Paket(kodePaket, namaPenerima, berat, jenisLayanan);
                System.out.print("Proses pembayaran/transaksi sekarang? (y/n): ");
                if (input.nextLine().trim().equalsIgnoreCase("y")) {
                    prosesTransaksi(paketBaru);
                }
            }
        }
    }

    public static boolean tampilkanPaket() throws SQLException {
        String sql = "SELECT kode_paket, nama_penerima, berat, jenis_layanan FROM paket ORDER BY id_paket";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            System.out.println("\n=== DAFTAR PENGIRIMAN ===");
            System.out.printf("%-12s %-22s %12s %-12s%n", "Kode", "Penerima", "Berat (kg)", "Layanan");
            System.out.println("---------------------------------------------------------------------");

            boolean adaData = false;
            while (rs.next()) {
                adaData = true;
                System.out.printf("%-12s %-22s %12.2f %-12s%n",
                        rs.getString("kode_paket"),
                        rs.getString("nama_penerima"),
                        rs.getDouble("berat"),
                        rs.getString("jenis_layanan"));
            }

            if (!adaData) {
                System.out.println("Belum ada data pengiriman.");
            }
            return adaData;
        }
    }

    public static void lihatPengiriman() throws SQLException {
        boolean adaData = tampilkanPaket();
        if (!adaData) {
            return;
        }

        System.out.print("\nMasukkan kode paket untuk transaksi/struk (atau tekan Enter untuk kembali): ");
        String kode = input.nextLine().trim();
        if (kode.isEmpty()) {
            return;
        }

        Paket paket = cariPaket(kode);
        if (paket == null) {
            System.out.println("Paket dengan kode '" + kode + "' tidak ditemukan.");
            return;
        }

        prosesTransaksi(paket);
    }

    public static void hapusPengiriman() throws SQLException {
        boolean adaData = tampilkanPaket();
        if (!adaData) {
            return;
        }

        System.out.print("\nMasukkan kode paket yang akan dihapus: ");
        String kode = input.nextLine().trim();
        if (kode.isEmpty()) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }

        Paket paket = cariPaket(kode);
        if (paket == null) {
            System.out.println("Paket dengan kode '" + kode + "' tidak ditemukan.");
            return;
        }

        System.out.println("Paket ditemukan: " + paket.getKodePaket() + " - " + paket.getNamaPenerima()
                + " (" + paket.getJenisLayanan() + ", " + paket.getBerat() + " kg)");
        System.out.print("Yakin ingin menghapus data ini? (y/n): ");
        String konfirmasi = input.nextLine().trim();
        if (!konfirmasi.equalsIgnoreCase("y")) {
            System.out.println("Penghapusan dibatalkan.");
            return;
        }

        String sql = "DELETE FROM paket WHERE kode_paket = ?";
        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, paket.getKodePaket());
            int terhapus = ps.executeUpdate();
            if (terhapus > 0) {
                System.out.println("Data pengiriman berhasil dihapus.");
            } else {
                System.out.println("Data pengiriman gagal dihapus.");
            }
        }
    }

    public static Paket cariPaket(String kode) throws SQLException {
        String sql = "SELECT kode_paket, nama_penerima, berat, jenis_layanan FROM paket WHERE kode_paket = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Paket(
                            rs.getString("kode_paket"),
                            rs.getString("nama_penerima"),
                            rs.getDouble("berat"),
                            rs.getString("jenis_layanan")
                    );
                }
            }
        }
        return null;
    }

    public static Pengiriman pilihLayanan(String jenis) {
        if (jenis == null) {
            return null;
        }
        if (jenis.equalsIgnoreCase("REGULER")) {
            return new Reguler();
        } else if (jenis.equalsIgnoreCase("EXPRESS") || jenis.equalsIgnoreCase("EKSPRES")) {
            return new Express();
        }
        return null;
    }

    public static void prosesTransaksi(Paket p) {
        Pengiriman layanan = pilihLayanan(p.getJenisLayanan());

        if (layanan == null) {
            System.out.println("Jenis layanan tidak dikenali: " + p.getJenisLayanan());
            return;
        }

        double biaya = layanan.hitungBiaya(p.getBerat());
        System.out.println("\n=== RINGKASAN PENGIRIMAN ===");
        System.out.println("Kode Paket    : " + p.getKodePaket());
        System.out.println("Nama Penerima : " + p.getNamaPenerima());
        System.out.printf("Berat         : %.2f kg%n", p.getBerat());
        System.out.println("Jenis Layanan : " + layanan.getNamaLayanan());
        System.out.println("Biaya Kirim   : " + rupiah(biaya));

        double dp;
        while (true) {
            dp = bacaAngka("Masukkan DP   : ");
            if (dp <= biaya) {
                break;
            }
            System.out.println("DP tidak boleh melebihi biaya pengiriman.");
        }

        double sisaTagihan = biaya - dp;
        System.out.println("Sisa Tagihan  : " + rupiah(sisaTagihan));

        double pelunasan;
        while (true) {
            pelunasan = bacaAngka("Masukkan pembayaran pelunasan: ");
            if (pelunasan >= sisaTagihan) {
                break;
            }
            System.out.println("Pembayaran belum mencukupi sisa tagihan.");
        }

        double totalBayar = dp + pelunasan;
        double kembalian = totalBayar - biaya;

        System.out.println("\n===========================================");
        System.out.println("           STRUK PENGIRIMAN PAKET");
        System.out.println("===========================================");
        System.out.println("Biaya Kirim   : " + rupiah(biaya));
        System.out.println("DP            : " + rupiah(dp));
        System.out.println("Sisa Tagihan  : " + rupiah(sisaTagihan));
        System.out.println("Pelunasan     : " + rupiah(pelunasan));
        System.out.println("Total Bayar   : " + rupiah(totalBayar));
        System.out.println("Kembalian     : " + rupiah(kembalian));
        System.out.println("===========================================");
    }

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n====================================");
            System.out.println("     SISTEM LAYANAN PENGIRIMAN");
            System.out.println("====================================");
            System.out.println("1. Input Pengiriman");
            System.out.println("2. Lihat Pengiriman");
            System.out.println("3. Hapus Pengiriman");
            System.out.println("0. Keluar dari Sistem");
            System.out.print("Pilih menu: ");
            String pilihan = input.nextLine().trim();

            try {
                switch (pilihan) {
                    case "1":
                        inputPengiriman();
                        break;
                    case "2":
                        lihatPengiriman();
                        break;
                    case "3":
                        hapusPengiriman();
                        break;
                    case "0":
                        System.out.println("Terima kasih. Keluar dari sistem.");
                        System.exit(0);
                    default:
                        System.out.println("Pilihan menu tidak valid. Silakan pilih 0 - 3.");
                        break;
                }
            } catch (SQLException e) {
                System.out.println("Terjadi masalah pada database.");
                System.out.println("Detail: " + e.getMessage());
                System.out.println("Periksa koneksi database serta struktur tabel paket.");
            }
        }
    }
}