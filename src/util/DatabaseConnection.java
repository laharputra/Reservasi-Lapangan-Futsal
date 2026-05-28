package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class untuk koneksi database MySQL menggunakan JDBC.
 * Menggunakan Singleton pattern untuk memastikan hanya satu koneksi aktif.
 */
public class DatabaseConnection {

    // Konfigurasi database - sesuaikan dengan setup MySQL Anda
    private static final String URL = "jdbc:mysql://localhost:3306/futsal_reservation";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static Connection connection;

    /**
     * Mendapatkan koneksi ke database MySQL.
     * Jika koneksi belum ada atau sudah tertutup, buat koneksi baru.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Koneksi database berhasil!");
            } catch (ClassNotFoundException e) {
                System.err.println("MySQL JDBC Driver tidak ditemukan!");
                throw new SQLException("Driver tidak ditemukan: " + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Menutup koneksi database.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("Koneksi database ditutup.");
            } catch (SQLException e) {
                System.err.println("Error menutup koneksi: " + e.getMessage());
            }
        }
    }
}
