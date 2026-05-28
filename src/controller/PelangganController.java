package controller;

import model.Pelanggan;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengelola CRUD data Pelanggan.
 * Menghubungkan Model (Pelanggan) dengan View menggunakan JDBC.
 */
public class PelangganController {

    /**
     * Mengambil semua data pelanggan dari database.
     */
    public List<Pelanggan> getAll() {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Pelanggan p = new Pelanggan(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("no_telp"),
                    rs.getString("alamat")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error getAll pelanggan: " + e.getMessage());
        }
        return list;
    }

    /**
     * Mengambil data pelanggan berdasarkan ID.
     */
    public Pelanggan getById(int id) {
        String sql = "SELECT * FROM pelanggan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Pelanggan(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("no_telp"),
                    rs.getString("alamat")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getById pelanggan: " + e.getMessage());
        }
        return null;
    }

    /**
     * Menambahkan data pelanggan baru (CREATE).
     */
    public boolean add(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (nama, no_telp, alamat) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNama());
            pstmt.setString(2, p.getNoTelp());
            pstmt.setString(3, p.getAlamat());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error add pelanggan: " + e.getMessage());
        }
        return false;
    }

    /**
     * Mengupdate data pelanggan (UPDATE).
     */
    public boolean update(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama = ?, no_telp = ?, alamat = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNama());
            pstmt.setString(2, p.getNoTelp());
            pstmt.setString(3, p.getAlamat());
            pstmt.setInt(4, p.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update pelanggan: " + e.getMessage());
        }
        return false;
    }

    /**
     * Menghapus data pelanggan (DELETE).
     */
    public boolean delete(int id) {
        String sql = "DELETE FROM pelanggan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete pelanggan: " + e.getMessage());
        }
        return false;
    }
}
