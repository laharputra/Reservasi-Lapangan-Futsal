package view;

import controller.ReservasiController;
import controller.PelangganController;
import controller.LapanganController;
import model.Reservasi;
import model.Pelanggan;
import model.Lapangan;
import util.BookingTimer;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

public class ReservasiPanel extends JPanel {

    private static final Color BG_DARK = new Color(26, 26, 46);
    private static final Color BG_CARD = new Color(30, 39, 73);
    private static final Color BG_INPUT = new Color(22, 33, 62);
    private static final Color ACCENT_GREEN = new Color(76, 175, 80);
    private static final Color ACCENT_RED = new Color(231, 76, 60);
    private static final Color ACCENT_BLUE = new Color(52, 152, 219);
    private static final Color ACCENT_ORANGE = new Color(243, 156, 18);
    private static final Color TEXT_WHITE = new Color(236, 240, 241);
    private static final Color TEXT_GRAY = new Color(149, 165, 166);
    private static final Color TABLE_HEADER_BG = new Color(15, 52, 96);

    private static final String[] TIME_SLOTS = {
        "06:00-07:00", "07:00-08:00", "08:00-09:00", "09:00-10:00",
        "10:00-11:00", "11:00-12:00", "12:00-13:00", "13:00-14:00",
        "14:00-15:00", "15:00-16:00", "16:00-17:00", "17:00-18:00",
        "18:00-19:00", "19:00-20:00", "20:00-21:00", "21:00-22:00",
        "22:00-23:00"
    };

    private JComboBox<Pelanggan> cmbPelanggan;
    private JComboBox<Lapangan> cmbLapangan;
    private JTextField txtTanggal;
    private JLabel lblTotalHarga;
    private JCheckBox[] slotCheckboxes;
    private JTable table;
    private DefaultTableModel tableModel;

    private ReservasiController reservasiCtrl;
    private PelangganController pelangganCtrl;
    private LapanganController lapanganCtrl;
    private int selectedId = -1;

    // Timer tracking
    private Map<Integer, BookingTimer> activeTimers = new HashMap<>();
    private Map<Integer, JPanel> timerCards = new HashMap<>();
    private JPanel timerContainerPanel;

    public ReservasiPanel() {
        reservasiCtrl = new ReservasiController();
        pelangganCtrl = new PelangganController();
        lapanganCtrl = new LapanganController();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 8));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(15, 20, 15, 20));

        // === TOP: Header + Form ===
        JPanel topPanel = new JPanel(new BorderLayout(0, 8));
        topPanel.setBackground(BG_DARK);

        JLabel header = new JLabel("  \uD83D\uDCC5  Manajemen Reservasi");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(TEXT_WHITE);
        topPanel.add(header, BorderLayout.NORTH);

        JPanel formWrapper = new JPanel(new BorderLayout(0, 10));
        formWrapper.setBackground(BG_CARD);
        formWrapper.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(255,255,255,30),1,true), new EmptyBorder(15,20,15,20)));

        // === Field Panel ===
        JPanel fieldPanel = new JPanel(new GridBagLayout());
        fieldPanel.setBackground(BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5,8,5,8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Row 0: Pelanggan + Tanggal
        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0;
        fieldPanel.add(createLabel("Pelanggan"), gbc);
        gbc.gridx=1; gbc.weightx=1;
        cmbPelanggan = new JComboBox<>();
        cmbPelanggan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbPelanggan.setBackground(BG_INPUT); cmbPelanggan.setForeground(TEXT_WHITE);
        cmbPelanggan.addActionListener(e -> refreshSlots());
        fieldPanel.add(cmbPelanggan, gbc);

        gbc.gridx=2; gbc.weightx=0;
        fieldPanel.add(createLabel("Tanggal (YYYY-MM-DD)"), gbc);
        gbc.gridx=3; gbc.weightx=1;
        txtTanggal = createTextField();
        txtTanggal.setText(LocalDate.now().toString());
        txtTanggal.addActionListener(e -> refreshSlots()); // Enter key refreshes
        fieldPanel.add(txtTanggal, gbc);

        // Row 1: Lapangan + Total Harga
        gbc.gridx=0; gbc.gridy=1; gbc.weightx=0;
        fieldPanel.add(createLabel("Lapangan"), gbc);
        gbc.gridx=1; gbc.weightx=1;
        cmbLapangan = new JComboBox<>();
        cmbLapangan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbLapangan.setBackground(BG_INPUT); cmbLapangan.setForeground(TEXT_WHITE);
        cmbLapangan.addActionListener(e -> refreshSlots());
        fieldPanel.add(cmbLapangan, gbc);

        gbc.gridx=2; gbc.weightx=0;
        fieldPanel.add(createLabel("Total Harga"), gbc);
        gbc.gridx=3; gbc.weightx=1;
        lblTotalHarga = new JLabel("Rp 0");
        lblTotalHarga.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalHarga.setForeground(ACCENT_GREEN);
        fieldPanel.add(lblTotalHarga, gbc);

        formWrapper.add(fieldPanel, BorderLayout.NORTH);

        // === Slot Selection Panel ===
        JPanel slotWrapper = new JPanel(new BorderLayout(0, 5));
        slotWrapper.setBackground(BG_CARD);

        JLabel slotHeader = new JLabel("  \u23F0  Pilih Waktu Booking (centang jam yang diinginkan):");
        slotHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        slotHeader.setForeground(ACCENT_GREEN);
        slotWrapper.add(slotHeader, BorderLayout.NORTH);

        JPanel slotPanel = new JPanel(new GridLayout(0, 4, 8, 4));
        slotPanel.setBackground(BG_CARD);
        slotPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        slotCheckboxes = new JCheckBox[TIME_SLOTS.length];
        for (int i = 0; i < TIME_SLOTS.length; i++) {
            slotCheckboxes[i] = new JCheckBox(TIME_SLOTS[i]);
            slotCheckboxes[i].setFont(new Font("Segoe UI", Font.PLAIN, 12));
            slotCheckboxes[i].setBackground(BG_CARD);
            slotCheckboxes[i].setForeground(TEXT_WHITE);
            slotCheckboxes[i].setFocusPainted(false);
            slotCheckboxes[i].addActionListener(e -> hitungTotal());
            slotPanel.add(slotCheckboxes[i]);
        }

        JScrollPane slotScroll = new JScrollPane(slotPanel);
        slotScroll.setBorder(new LineBorder(new Color(255,255,255,20),1,true));
        slotScroll.getViewport().setBackground(BG_CARD);
        slotScroll.setPreferredSize(new Dimension(0, 110));
        slotWrapper.add(slotScroll, BorderLayout.CENTER);

        formWrapper.add(slotWrapper, BorderLayout.CENTER);

        // === Buttons ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        btnPanel.setBackground(BG_CARD);
        JButton btnTambah = createButton("Tambah", ACCENT_GREEN);
        JButton btnHapus = createButton("Hapus", ACCENT_RED);
        JButton btnMulai = createButton("Mulai Booking", ACCENT_BLUE);
        JButton btnStop = createButton("Stop Timer", ACCENT_ORANGE);
        JButton btnClear = createButton("Clear", new Color(108, 117, 125));
        JButton btnRefresh = createButton("Refresh", new Color(155, 89, 182));
        btnTambah.addActionListener(e -> tambahReservasi());
        btnHapus.addActionListener(e -> hapusReservasi());
        btnMulai.addActionListener(e -> mulaiBooking());
        btnStop.addActionListener(e -> stopBooking());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> { loadData(); loadComboBoxes(); refreshSlots(); });
        btnPanel.add(btnTambah); btnPanel.add(btnHapus);
        btnPanel.add(btnMulai); btnPanel.add(btnStop);
        btnPanel.add(btnClear); btnPanel.add(btnRefresh);
        formWrapper.add(btnPanel, BorderLayout.SOUTH);

        topPanel.add(formWrapper, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // === CENTER: Table ===
        String[] cols = {"ID", "Pelanggan", "Lapangan", "Tanggal", "Waktu Booking", "Durasi", "Total Harga", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                selectedId = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
            }
        });
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new LineBorder(new Color(255,255,255,30),1,true));
        sp.getViewport().setBackground(BG_DARK);
        sp.setPreferredSize(new Dimension(0, 160));
        add(sp, BorderLayout.CENTER);

        // === BOTTOM: Active Timers ===
        JPanel timerWrapper = new JPanel(new BorderLayout());
        timerWrapper.setBackground(BG_DARK);
        JLabel timerHeader2 = new JLabel("  \u23F1  Timer Booking Aktif (MULTITHREADING)");
        timerHeader2.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timerHeader2.setForeground(ACCENT_GREEN);
        timerHeader2.setBorder(new EmptyBorder(8, 0, 4, 0));
        timerWrapper.add(timerHeader2, BorderLayout.NORTH);

        timerContainerPanel = new JPanel();
        timerContainerPanel.setLayout(new BoxLayout(timerContainerPanel, BoxLayout.Y_AXIS));
        timerContainerPanel.setBackground(BG_DARK);
        JScrollPane timerScroll = new JScrollPane(timerContainerPanel);
        timerScroll.setBorder(new LineBorder(new Color(255,255,255,30),1,true));
        timerScroll.getViewport().setBackground(BG_DARK);
        timerScroll.setPreferredSize(new Dimension(0, 80));
        timerWrapper.add(timerScroll, BorderLayout.CENTER);
        add(timerWrapper, BorderLayout.SOUTH);

        loadComboBoxes();
    }

    private void loadComboBoxes() {
        cmbPelanggan.removeAllItems();
        for (Pelanggan p : pelangganCtrl.getAll()) cmbPelanggan.addItem(p);
        cmbLapangan.removeAllItems();
        for (Lapangan l : lapanganCtrl.getAll()) {
            if (!"Maintenance".equals(l.getStatus())) cmbLapangan.addItem(l);
        }
    }

    /**
     * Refresh slot checkboxes berdasarkan lapangan, tanggal, dan pelanggan yang dipilih.
     * - Slot yang sudah dibooking (Lunas/Aktif) oleh siapapun → disabled + strikethrough merah "(Terisi)"
     * - Slot yang sudah di-pending oleh pelanggan yang sama → disabled + strikethrough oranye "(Sudah Dipesan)"
     */
    private void refreshSlots() {
        Lapangan lap = (Lapangan) cmbLapangan.getSelectedItem();
        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();

        // Reset semua checkbox
        for (int i = 0; i < slotCheckboxes.length; i++) {
            slotCheckboxes[i].setSelected(false);
            slotCheckboxes[i].setEnabled(true);
            slotCheckboxes[i].setForeground(TEXT_WHITE);
            // Reset text ke plain (tanpa HTML)
            slotCheckboxes[i].setText(TIME_SLOTS[i]);
        }

        if (lap == null || tanggal.isEmpty()) return;

        // Query slot yang sudah dibooking (Lunas/Aktif) oleh siapapun
        Set<String> booked = reservasiCtrl.getBookedSlots(lap.getId(), tanggal);

        // Query slot yang sudah direservasi (Pending/Lunas/Aktif) oleh pelanggan yang sama
        Set<String> pelangganSlots = new HashSet<>();
        if (pel != null) {
            pelangganSlots = reservasiCtrl.getPendingSlotsByPelanggan(pel.getId(), lap.getId(), tanggal);
        }

        for (int i = 0; i < TIME_SLOTS.length; i++) {
            if (booked.contains(TIME_SLOTS[i])) {
                // Slot sudah dibayar/aktif oleh siapapun → tidak bisa dipilih
                slotCheckboxes[i].setEnabled(false);
                slotCheckboxes[i].setSelected(false);
                slotCheckboxes[i].setForeground(ACCENT_RED);
                slotCheckboxes[i].setText("<html><s>" + TIME_SLOTS[i] + "</s> (Terisi)</html>");
            } else if (pelangganSlots.contains(TIME_SLOTS[i])) {
                // Slot sudah di-pending oleh pelanggan yang sama → tidak bisa dipilih lagi
                slotCheckboxes[i].setEnabled(false);
                slotCheckboxes[i].setSelected(false);
                slotCheckboxes[i].setForeground(ACCENT_ORANGE);
                slotCheckboxes[i].setText("<html><s>" + TIME_SLOTS[i] + "</s> (Sudah Dipesan)</html>");
            }
        }

        hitungTotal();
    }

    private void hitungTotal() {
        try {
            Lapangan lap = (Lapangan) cmbLapangan.getSelectedItem();
            if (lap == null) return;
            int jumlahSlot = 0;
            for (JCheckBox cb : slotCheckboxes) {
                if (cb.isSelected()) jumlahSlot++;
            }
            double total = lap.getHargaPerJam() * jumlahSlot;
            lblTotalHarga.setText("Rp " + String.format("%,.0f", total) + " (" + jumlahSlot + " jam)");
        } catch (Exception ignored) {}
    }

    private void tambahReservasi() {
        if (cmbPelanggan.getSelectedItem() == null || cmbLapangan.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih pelanggan dan lapangan!"); return;
        }

        // Kumpulkan slot yang dipilih
        List<String> selectedSlots = new ArrayList<>();
        for (int i = 0; i < slotCheckboxes.length; i++) {
            if (slotCheckboxes[i].isSelected()) {
                selectedSlots.add(TIME_SLOTS[i]);
            }
        }

        if (selectedSlots.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih minimal 1 waktu booking!"); return;
        }

        Pelanggan pel = (Pelanggan) cmbPelanggan.getSelectedItem();
        Lapangan lap = (Lapangan) cmbLapangan.getSelectedItem();
        String tanggal = txtTanggal.getText().trim();

        // Validasi: cek apakah pelanggan sudah punya reservasi di slot yang sama
        Set<String> sudahDipesan = reservasiCtrl.getPendingSlotsByPelanggan(pel.getId(), lap.getId(), tanggal);
        List<String> konflik = new ArrayList<>();
        for (String slot : selectedSlots) {
            if (sudahDipesan.contains(slot)) konflik.add(slot);
        }
        if (!konflik.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Anda sudah memiliki reservasi di slot berikut:\n" + String.join(", ", konflik)
                + "\nSilakan pilih waktu yang berbeda.",
                "Slot Sudah Dipesan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int durasi = selectedSlots.size();
        double total = lap.getHargaPerJam() * durasi;
        String jamSlots = String.join(",", selectedSlots);

        Reservasi r = new Reservasi(pel.getId(), lap.getId(), tanggal,
            jamSlots, total, "Pending");
        if (reservasiCtrl.add(r)) {
            JOptionPane.showMessageDialog(this, "Reservasi berhasil ditambahkan!\nWaktu: " + jamSlots);
            clearForm(); loadData(); refreshSlots();
        }
    }

    private void hapusReservasi() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih reservasi!"); return; }
        int c = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus reservasi ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (activeTimers.containsKey(selectedId)) {
                activeTimers.get(selectedId).stopTimer();
                activeTimers.remove(selectedId);
            }
            if (timerCards.containsKey(selectedId)) {
                timerContainerPanel.remove(timerCards.get(selectedId));
                timerCards.remove(selectedId);
                timerContainerPanel.revalidate();
                timerContainerPanel.repaint();
            }
            if (reservasiCtrl.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Reservasi berhasil dihapus!");
                clearForm(); loadData(); loadComboBoxes(); refreshSlots();
            }
        }
    }

    /**
     * MULTITHREADING - Mulai timer booking.
     */
    private void mulaiBooking() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi dari tabel untuk memulai booking!");
            return;
        }
        if (activeTimers.containsKey(selectedId)) {
            JOptionPane.showMessageDialog(this, "Timer untuk reservasi ini sudah berjalan!");
            return;
        }

        Reservasi res = reservasiCtrl.getById(selectedId);
        if (res == null) return;

        if (!"Lunas".equals(res.getStatus())) {
            JOptionPane.showMessageDialog(this, "Hanya reservasi yang sudah LUNAS (sudah bayar) yang bisa dimulai!");
            return;
        }

        reservasiCtrl.updateStatus(selectedId, "Aktif");

        // Buat timer card
        JPanel timerCard = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 8));
        timerCard.setBackground(new Color(15, 52, 96));
        timerCard.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(ACCENT_GREEN, 1, true), new EmptyBorder(5, 10, 5, 10)));
        timerCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        JLabel lblInfo = new JLabel("\u26BD " + res.getNamaLapangan() + " - " + res.getNamaPelanggan()
            + " (" + res.getDurasiJam() + " jam)");
        lblInfo.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblInfo.setForeground(TEXT_WHITE);

        JLabel lblTimer = new JLabel("00:00:00");
        lblTimer.setFont(new Font("Consolas", Font.BOLD, 20));
        lblTimer.setForeground(ACCENT_GREEN);

        timerCard.add(lblInfo);
        timerCard.add(lblTimer);
        timerContainerPanel.add(timerCard);
        timerCards.put(selectedId, timerCard);
        timerContainerPanel.revalidate();
        timerContainerPanel.repaint();

        final int resId = selectedId;
        final int lapId = res.getIdLapangan();
        BookingTimer timer = new BookingTimer(resId, res.getDurasiJam(), lblTimer, () -> {
            reservasiCtrl.updateStatus(resId, "Selesai");
            lapanganCtrl.updateStatus(lapId, "Tersedia");
            activeTimers.remove(resId);
            JPanel card = timerCards.remove(resId);
            if (card != null) {
                timerContainerPanel.remove(card);
                timerContainerPanel.revalidate();
                timerContainerPanel.repaint();
            }
            loadData(); loadComboBoxes(); refreshSlots();
            JOptionPane.showMessageDialog(this,
                "Waktu booking Reservasi #" + resId + " sudah SELESAI!\nLapangan kembali tersedia.",
                "Booking Selesai", JOptionPane.INFORMATION_MESSAGE);
        });
        timer.start();
        activeTimers.put(selectedId, timer);
        loadData();
        System.out.println("[MULTITHREADING] Timer started: " + timer.getName());
    }

    private void stopBooking() {
        if (selectedId == -1) { JOptionPane.showMessageDialog(this, "Pilih reservasi!"); return; }
        BookingTimer timer = activeTimers.get(selectedId);
        if (timer == null) { JOptionPane.showMessageDialog(this, "Tidak ada timer aktif untuk reservasi ini!"); return; }

        Reservasi res = reservasiCtrl.getById(selectedId);
        timer.stopTimer();
        activeTimers.remove(selectedId);

        JPanel card = timerCards.remove(selectedId);
        if (card != null) {
            timerContainerPanel.remove(card);
            timerContainerPanel.revalidate();
            timerContainerPanel.repaint();
        }

        reservasiCtrl.updateStatus(selectedId, "Selesai");
        if (res != null) lapanganCtrl.updateStatus(res.getIdLapangan(), "Tersedia");
        loadData(); loadComboBoxes(); refreshSlots();
        JOptionPane.showMessageDialog(this, "Timer dihentikan. Lapangan kembali tersedia.");
    }

    private void clearForm() {
        txtTanggal.setText(LocalDate.now().toString());
        lblTotalHarga.setText("Rp 0");
        selectedId = -1;
        table.clearSelection();
        for (JCheckBox cb : slotCheckboxes) cb.setSelected(false);
        refreshSlots();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Reservasi r : reservasiCtrl.getAll()) {
            // Format jam_slots agar rapi di tabel
            String waktu = r.getJamSlots();
            if (waktu != null) waktu = waktu.replace(",", ", ");
            tableModel.addRow(new Object[]{r.getId(), r.getNamaPelanggan(), r.getNamaLapangan(),
                r.getTanggal(), waktu, r.getDurasiJam() + " jam",
                "Rp " + String.format("%,.0f", r.getTotalHarga()), r.getStatus()});
        }
    }

    // === UI Helpers ===
    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI", Font.BOLD, 12)); l.setForeground(TEXT_GRAY); return l;
    }
    private JTextField createTextField() {
        JTextField tf = new JTextField(12);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(BG_INPUT); tf.setForeground(TEXT_WHITE); tf.setCaretColor(TEXT_WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(255,255,255,40),1,true), new EmptyBorder(6,8,6,8)));
        return tf;
    }
    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setForeground(Color.WHITE); btn.setBackground(color);
        btn.setFocusPainted(false); btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(115, 33));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(color.brighter()); }
            public void mouseExited(java.awt.event.MouseEvent e) { btn.setBackground(color); }
        });
        return btn;
    }
    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setRowHeight(30); t.setBackground(BG_DARK); t.setForeground(TEXT_WHITE);
        t.setSelectionBackground(ACCENT_BLUE.darker()); t.setSelectionForeground(Color.WHITE);
        t.setGridColor(new Color(255,255,255,20));
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 12));
        h.setBackground(TABLE_HEADER_BG); h.setForeground(TEXT_WHITE);
        h.setPreferredSize(new Dimension(0, 34));
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                if (!sel) c.setBackground(row % 2 == 0 ? BG_DARK : new Color(22,33,62));
                setBorder(new EmptyBorder(0,8,0,8));
                return c;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++) t.getColumnModel().getColumn(i).setCellRenderer(r);
        t.getColumnModel().getColumn(0).setPreferredWidth(35);
        t.getColumnModel().getColumn(4).setPreferredWidth(200);
    }
}
