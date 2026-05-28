package controller;

import model.Reservasi;
import util.DatabaseConnection;

import java.sql.*;
import java.util.*;

/**
 * Controller untuk mengelola CRUD data Reservasi.
 */
public class ReservasiController {

    public List<Reservasi> getAll() {
        List<Reservasi> list = new ArrayList<>();
        String sql = "SELECT r.*, p.nama AS nama_pelanggan, l.nama_lapangan AS nama_lapangan "
                   + "FROM reservasi r "
                   + "JOIN pelanggan p ON r.id_pelanggan = p.id "
                   + "JOIN lapangan l ON r.id_lapangan = l.id "
                   + "ORDER BY r.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Reservasi r2 = new Reservasi(
                    rs.getInt("id"),
                    rs.getInt("id_pelanggan"),
                    rs.getInt("id_lapangan"),
                    rs.getString("tanggal"),
                    rs.getString("jam_slots"),
                    rs.getDouble("total_harga"),
                    rs.getString("status")
                );
                r2.setNamaPelanggan(rs.getString("nama_pelanggan"));
                r2.setNamaLapangan(rs.getString("nama_lapangan"));
                list.add(r2);
            }
        } catch (SQLException e) {
            System.err.println("Error getAll reservasi: " + e.getMessage());
        }
        return list;
    }

    public Reservasi getById(int id) {
        String sql = "SELECT r.*, p.nama AS nama_pelanggan, l.nama_lapangan AS nama_lapangan "
                   + "FROM reservasi r "
                   + "JOIN pelanggan p ON r.id_pelanggan = p.id "
                   + "JOIN lapangan l ON r.id_lapangan = l.id "
                   + "WHERE r.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Reservasi r = new Reservasi(
                    rs.getInt("id"),
                    rs.getInt("id_pelanggan"),
                    rs.getInt("id_lapangan"),
                    rs.getString("tanggal"),
                    rs.getString("jam_slots"),
                    rs.getDouble("total_harga"),
                    rs.getString("status")
                );
                r.setNamaPelanggan(rs.getString("nama_pelanggan"));
                r.setNamaLapangan(rs.getString("nama_lapangan"));
                return r;
            }
        } catch (SQLException e) {
            System.err.println("Error getById reservasi: " + e.getMessage());
        }
        return null;
    }

    public boolean add(Reservasi r) {
        String sql = "INSERT INTO reservasi (id_pelanggan, id_lapangan, tanggal, jam_slots, total_harga, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, r.getIdPelanggan());
            pstmt.setInt(2, r.getIdLapangan());
            pstmt.setString(3, r.getTanggal());
            pstmt.setString(4, r.getJamSlots());
            pstmt.setDouble(5, r.getTotalHarga());
            pstmt.setString(6, r.getStatus());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error add reservasi: " + e.getMessage());
        }
        return false;
    }

    public boolean update(Reservasi r) {
        String sql = "UPDATE reservasi SET id_pelanggan=?, id_lapangan=?, tanggal=?, jam_slots=?, "
                   + "total_harga=?, status=? WHERE id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, r.getIdPelanggan());
            pstmt.setInt(2, r.getIdLapangan());
            pstmt.setString(3, r.getTanggal());
            pstmt.setString(4, r.getJamSlots());
            pstmt.setDouble(5, r.getTotalHarga());
            pstmt.setString(6, r.getStatus());
            pstmt.setInt(7, r.getId());
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error update reservasi: " + e.getMessage());
        }
        return false;
    }

    public boolean updateStatus(int id, String status) {
        String sql = "UPDATE reservasi SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updateStatus reservasi: " + e.getMessage());
        }
        return false;
    }

    /**
     * Mendapatkan slot waktu yang sudah dibooking (Lunas/Aktif) untuk lapangan tertentu pada tanggal tertentu.
     */
    public Set<String> getBookedSlots(int idLapangan, String tanggal) {
        Set<String> booked = new HashSet<>();
        String sql = "SELECT jam_slots FROM reservasi WHERE id_lapangan = ? AND tanggal = ? AND status IN ('Lunas', 'Aktif')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idLapangan);
            pstmt.setString(2, tanggal);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String slots = rs.getString("jam_slots");
                if (slots != null && !slots.isEmpty()) {
                    for (String s : slots.split(",")) {
                        booked.add(s.trim());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getBookedSlots: " + e.getMessage());
        }
        return booked;
    }

    /**
     * Mendapatkan slot waktu yang sudah direservasi (Pending/Lunas/Aktif) oleh pelanggan tertentu
     * pada lapangan dan tanggal tertentu.
     * Digunakan untuk mencegah pelanggan yang sama memesan slot yang sama dua kali.
     */
    public Set<String> getPendingSlotsByPelanggan(int idPelanggan, int idLapangan, String tanggal) {
        Set<String> slots = new HashSet<>();
        String sql = "SELECT jam_slots FROM reservasi WHERE id_pelanggan = ? AND id_lapangan = ? AND tanggal = ? AND status IN ('Pending', 'Lunas', 'Aktif')";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPelanggan);
            pstmt.setInt(2, idLapangan);
            pstmt.setString(3, tanggal);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String jamSlots = rs.getString("jam_slots");
                if (jamSlots != null && !jamSlots.isEmpty()) {
                    for (String s : jamSlots.split(",")) {
                        slots.add(s.trim());
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getPendingSlotsByPelanggan: " + e.getMessage());
        }
        return slots;
    }


    /**
     * Menggagalkan reservasi Pending lain yang slot waktunya bertabrakan
     * pada lapangan dan tanggal yang sama.
     */
    public void gagalkanPendingLain(int idLapangan, String tanggal, String paidSlots, int excludeId) {
        Set<String> paidSet = new HashSet<>();
        for (String s : paidSlots.split(",")) {
            paidSet.add(s.trim());
        }

        // Tahap 1: Kumpulkan semua ID reservasi yang bertabrakan
        List<Integer> idsToFail = new ArrayList<>();
        String sql = "SELECT id, jam_slots FROM reservasi WHERE id_lapangan = ? AND tanggal = ? AND status = 'Pending' AND id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idLapangan);
            pstmt.setString(2, tanggal);
            pstmt.setInt(3, excludeId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int resId = rs.getInt("id");
                String slots = rs.getString("jam_slots");
                if (slots == null) continue;
                Set<String> resSlots = new HashSet<>();
                for (String s : slots.split(",")) {
                    resSlots.add(s.trim());
                }
                resSlots.retainAll(paidSet);
                if (!resSlots.isEmpty()) {
                    idsToFail.add(resId);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error gagalkanPendingLain: " + e.getMessage());
        }

        // Tahap 2: Update status setelah ResultSet ditutup (agar tidak mengganggu koneksi singleton)
        for (int resId : idsToFail) {
            updateStatus(resId, "Gagal");
            System.out.println("[INFO] Reservasi #" + resId + " digagalkan (slot bertabrakan)");
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM reservasi WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error delete reservasi: " + e.getMessage());
        }
        return false;
    }

    /**
     * Mendapatkan reservasi yang belum dibayar (untuk dropdown pembayaran).
     * Hanya menampilkan reservasi dengan status Pending (bukan Gagal/Selesai/dll).
     */
    public List<Reservasi> getUnpaid() {
        List<Reservasi> list = new ArrayList<>();
        String sql = "SELECT r.*, p.nama AS nama_pelanggan, l.nama_lapangan AS nama_lapangan "
                   + "FROM reservasi r "
                   + "JOIN pelanggan p ON r.id_pelanggan = p.id "
                   + "JOIN lapangan l ON r.id_lapangan = l.id "
                   + "WHERE r.status = 'Pending' "
                   + "AND r.id NOT IN (SELECT id_reservasi FROM pembayaran) "
                   + "ORDER BY r.id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Reservasi r2 = new Reservasi(
                    rs.getInt("id"),
                    rs.getInt("id_pelanggan"),
                    rs.getInt("id_lapangan"),
                    rs.getString("tanggal"),
                    rs.getString("jam_slots"),
                    rs.getDouble("total_harga"),
                    rs.getString("status")
                );
                r2.setNamaPelanggan(rs.getString("nama_pelanggan"));
                r2.setNamaLapangan(rs.getString("nama_lapangan"));
                list.add(r2);
            }
        } catch (SQLException e) {
            System.err.println("Error getUnpaid reservasi: " + e.getMessage());
        }
        return list;
    }
}
