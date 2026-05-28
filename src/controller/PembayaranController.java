package controller;

import model.Pembayaran;
import util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller untuk mengelola CRUD data Pembayaran.
 */
public class PembayaranController {

    public List<Pembayaran> getAll() {
        List<Pembayaran> list = new ArrayList<>();
        String sql = "SELECT b.*, CONCAT('Reservasi #', r.id, ' - ', p.nama, ' - ', l.nama_lapangan) AS info_reservasi "
                   + "FROM pembayaran b "
                   + "JOIN reservasi r ON b.id_reservasi = r.id "
                   + "JOIN pelanggan p ON r.id_pelanggan = p.id "
                   + "JOIN lapangan l ON r.id_lapangan = l.id "
                   + "ORDER BY b.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Pembayaran pb = new Pembayaran(
                    rs.getInt("id"),
                    rs.getInt("id_reservasi"),
                    rs.getString("metode_pembayaran"),
                    rs.getDouble("jumlah_bayar"),
                    rs.getString("tanggal_bayar")
                );
                pb.setInfoReservasi(rs.getString("info_reservasi"));
                list.add(pb);
            }
        } catch (SQLException e) {
            System.err.println("Error getAll pembayaran: " + e.getMessage());
        }
        return list;
    }

    public boolean add(Pembayaran pb) {
        String sql = "INSERT INTO pembayaran (id_reservasi, metode_pembayaran, jumlah_bayar) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, pb.getIdReservasi());
            pstmt.setString(2, pb.getMetodePembayaran());
            pstmt.setDouble(3, pb.getJumlahBayar());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error add pembayaran: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Pembayaran pb) {
        String sql = "UPDATE pembayaran SET id_reservasi=?, metode_pembayaran=?, jumlah_bayar=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, pb.getIdReservasi());
            pstmt.setString(2, pb.getMetodePembayaran());
            pstmt.setDouble(3, pb.getJumlahBayar());
            pstmt.setInt(4, pb.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update pembayaran: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM pembayaran WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete pembayaran: " + e.getMessage());
        }
        return false;
    }
}
