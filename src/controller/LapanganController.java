package controller;

import model.Lapangan;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengelola CRUD data Lapangan.
 */
public class LapanganController {

    public List<Lapangan> getAll() {
        List<Lapangan> list = new ArrayList<>();
        String sql = "SELECT * FROM lapangan ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Lapangan l = new Lapangan(
                    rs.getInt("id"),
                    rs.getString("nama_lapangan"),
                    rs.getString("jenis"),
                    rs.getDouble("harga_per_jam"),
                    rs.getString("status")
                );
                list.add(l);
            }
        } catch (SQLException e) {
            System.err.println("Error getAll lapangan: " + e.getMessage());
        }
        return list;
    }

    public Lapangan getById(int id) {
        String sql = "SELECT * FROM lapangan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Lapangan(
                    rs.getInt("id"),
                    rs.getString("nama_lapangan"),
                    rs.getString("jenis"),
                    rs.getDouble("harga_per_jam"),
                    rs.getString("status")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getById lapangan: " + e.getMessage());
        }
        return null;
    }

    public List<Lapangan> getAvailable() {
        List<Lapangan> list = new ArrayList<>();
        String sql = "SELECT * FROM lapangan WHERE status = 'Tersedia' ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Lapangan l = new Lapangan(
                    rs.getInt("id"),
                    rs.getString("nama_lapangan"),
                    rs.getString("jenis"),
                    rs.getDouble("harga_per_jam"),
                    rs.getString("status")
                );
                list.add(l);
            }
        } catch (SQLException e) {
            System.err.println("Error getAvailable lapangan: " + e.getMessage());
        }
        return list;
    }

    public boolean add(Lapangan l) {
        String sql = "INSERT INTO lapangan (nama_lapangan, jenis, harga_per_jam, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, l.getNamaLapangan());
            pstmt.setString(2, l.getJenis());
            pstmt.setDouble(3, l.getHargaPerJam());
            pstmt.setString(4, l.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error add lapangan: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Lapangan l) {
        String sql = "UPDATE lapangan SET nama_lapangan = ?, jenis = ?, harga_per_jam = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, l.getNamaLapangan());
            pstmt.setString(2, l.getJenis());
            pstmt.setDouble(3, l.getHargaPerJam());
            pstmt.setString(4, l.getStatus());
            pstmt.setInt(5, l.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update lapangan: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE lapangan SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updateStatus lapangan: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM lapangan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete lapangan: " + e.getMessage());
        }
        return false;
    }
}
