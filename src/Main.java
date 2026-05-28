

import view.MainFrame;
import javax.swing.*;

/**
 * Main.java - Entry point aplikasi Sistem Reservasi Lapangan Futsal.
 * 
 * Menjalankan GUI pada Event Dispatch Thread (EDT) sesuai best practice Swing.
 */
public class Main {

    public static void main(String[] args) {
        // Set Look and Feel ke Nimbus untuk tampilan modern
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Nimbus L&F tidak tersedia, menggunakan default.");
        }

        // Jalankan GUI di Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            System.out.println("===========================================");
            System.out.println("  SISTEM RESERVASI LAPANGAN FUTSAL");
            System.out.println("  Proyek Akhir Praktikum PBO");
            System.out.println("===========================================");
            System.out.println("Pilar PBO yang diimplementasikan:");
            System.out.println("1. Enkapsulasi   - private fields + getter/setter");
            System.out.println("2. Abstraksi     - abstract class BaseEntity");
            System.out.println("3. Inheritance   - semua model extends BaseEntity");
            System.out.println("4. Polymorphism  - override getInfo(), getDisplayName()");
            System.out.println("5. Multithreading - BookingTimer extends Thread");
            System.out.println("===========================================");

            new MainFrame();
        });
    }
}
