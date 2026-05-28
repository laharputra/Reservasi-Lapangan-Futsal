package util;

import javax.swing.*;

/**
 * Class BookingTimer - mendemonstrasikan MULTITHREADING.
 * 
 * Thread ini menjalankan timer countdown secara real-time.
 * Timer berjalan di thread terpisah sehingga tidak menghentikan
 * proses lain pada aplikasi (admin tetap bisa CRUD data).
 * 
 * PILAR PBO - MULTITHREADING:
 * - Extends Thread (inheritance dari java.lang.Thread)
 * - Method run() di-override untuk menjalankan countdown
 * - volatile keyword untuk thread-safe variable
 */
public class BookingTimer extends Thread {

    private int remainingSeconds;
    private final JLabel timerLabel;
    private final Runnable onComplete;
    private volatile boolean running;
    private final int reservasiId;

    /**
     * Constructor BookingTimer.
     * 
     * @param reservasiId  ID reservasi yang sedang aktif
     * @param durasiJam    Durasi booking dalam jam
     * @param timerLabel   JLabel untuk menampilkan countdown di GUI
     * @param onComplete   Callback yang dipanggil saat timer selesai
     */
    public BookingTimer(int reservasiId, int durasiJam, JLabel timerLabel, Runnable onComplete) {
        this.reservasiId = reservasiId;
        this.remainingSeconds = durasiJam * 3600; // Konversi jam ke detik
        this.timerLabel = timerLabel;
        this.onComplete = onComplete;
        this.running = true;
        setDaemon(true); // Thread akan berhenti saat aplikasi ditutup
        setName("BookingTimer-Reservasi#" + reservasiId);
    }

    /**
     * Method run() - MULTITHREADING.
     * Menghitung mundur dari durasi booking sampai 0.
     * Update GUI dilakukan via SwingUtilities.invokeLater()
     * untuk thread-safety pada Swing components.
     */
    @Override
    public void run() {
        while (running && remainingSeconds > 0) {
            int hours = remainingSeconds / 3600;
            int minutes = (remainingSeconds % 3600) / 60;
            int seconds = remainingSeconds % 60;
            String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);

            // Update GUI dari thread terpisah (thread-safe)
            SwingUtilities.invokeLater(() -> {
                timerLabel.setText(timeStr);
            });

            try {
                Thread.sleep(1000); // Tunggu 1 detik
            } catch (InterruptedException e) {
                System.out.println("Timer interrupted: " + getName());
                break;
            }

            remainingSeconds--;
        }

        // Timer selesai
        if (remainingSeconds <= 0 && running) {
            SwingUtilities.invokeLater(() -> {
                timerLabel.setText("00:00:00");
                if (onComplete != null) {
                    onComplete.run();
                }
            });
        }
    }

    /**
     * Menghentikan timer secara manual.
     */
    public void stopTimer() {
        running = false;
        this.interrupt();
    }

    /**
     * Mengecek apakah timer masih berjalan.
     */
    public boolean isRunning() {
        return running && remainingSeconds > 0;
    }

    /**
     * Mendapatkan sisa waktu dalam detik.
     */
    public int getRemainingSeconds() {
        return remainingSeconds;
    }

    /**
     * Mendapatkan ID reservasi.
     */
    public int getReservasiId() {
        return reservasiId;
    }

    /**
     * Mendapatkan sisa waktu dalam format HH:MM:SS.
     */
    public String getFormattedTime() {
        int hours = remainingSeconds / 3600;
        int minutes = (remainingSeconds % 3600) / 60;
        int seconds = remainingSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
