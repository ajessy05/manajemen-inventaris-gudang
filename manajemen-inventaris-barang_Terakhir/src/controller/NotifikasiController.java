package controller;

import model.Notifikasi;
import java.sql.*;
import config.DatabaseConnection;

public class NotifikasiController {
    private Connection conn;
    private Statement stm;
    private ResultSet res;

    // Konstruktor
    public NotifikasiController() {
        try {
            // Mendapatkan koneksi dari DatabaseConnection
            conn = DatabaseConnection.getConnection();
            this.stm = conn.createStatement();  // Inisialisasi Statement
        } catch (SQLException e) {
            System.out.println("Gagal membuat statement: " + e.getMessage());
        }
    }

    // Ambil notifikasi dari database satu per satu
    public ResultSet getNotifikasi() {
        Connection conn = null;
        Statement stm = null;
        ResultSet res = null;

        try {
            conn = DatabaseConnection.getConnection();
            if (conn == null) {
                throw new SQLException("Koneksi database gagal.");
            }

            String query = "SELECT * FROM tb_notifikasi";
            stm = conn.createStatement();
            res = stm.executeQuery(query);  // Ambil data notifikasi

        } catch (SQLException e) {
            System.out.println("Terjadi kesalahan: " + e.getMessage());
            e.printStackTrace();
        }

        // Koneksi dan Statement ditutup nanti setelah selesai digunakan di view
        return res;
}

    // Menampilkan informasi barang berdasarkan ID
    public String getBarangInfo(int idBarang) {
        String query = "SELECT nama_barang, stok FROM tb_barang WHERE id_barang = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stm = conn.prepareStatement(query)) {
            stm.setInt(1, idBarang);
            ResultSet res = stm.executeQuery();

            if (res.next()) {
                String namaBarang = res.getString("nama_barang");
                int stok = res.getInt("stok");
                return "Barang: " + namaBarang + " (ID: " + idBarang + "), Stok: " + stok;
            } else {
                return "Barang dengan ID " + idBarang + " tidak ditemukan.";
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return "Error: " + e.getMessage();
        }
    }

    // Menandai notifikasi sebagai 'dibaca'
    public void tandaiDibaca(int idNotifikasi){
        String query = "UPDATE tb_notifikasi SET status = 'dibaca' WHERE id_notifikasi = ?";
        
        try (PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setInt(1, idNotifikasi);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
