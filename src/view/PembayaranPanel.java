package view;

import controller.PembayaranController;
import controller.ReservasiController;
import controller.LapanganController;
import model.Pembayaran;
import model.Reservasi;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class PembayaranPanel extends JPanel {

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

    private JComboBox<String> cmbReservasi;
    private JComboBox<String> cmbMetode;
    private JTextField txtJumlah;
    private JTable table;
    private DefaultTableModel tableModel;
    private PembayaranController pembayaranCtrl;
    private ReservasiController reservasiCtrl;
    private LapanganController lapanganCtrl;
    private List<Reservasi> unpaidList;
    private int selectedId = -1;

    public PembayaranPanel() {
        pembayaranCtrl = new PembayaranController();
        reservasiCtrl = new ReservasiController();
        lapanganCtrl = new LapanganController();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- PENAMBAHAN ICON PADA HEADER ---
        JLabel header = new JLabel(" Manajemen Pembayaran");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(TEXT_WHITE);
        
        try {
            // Memuat gambar dari folder src/gambar
            ImageIcon icon = new ImageIcon(getClass().getResource("/gambar/pembayaran.png"));
            // Memperkecil ukuran icon agar pas dengan ukuran font (28x28 pixel)
            Image scaled = icon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH); 
            header.setIcon(new ImageIcon(scaled));
            header.setIconTextGap(10); // Memberi jarak 10 pixel antara icon dan teks
        } catch (Exception e) {
            System.err.println("Gagal memuat ikon pembayaran.png");
        }

        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(BG_CARD);
        // Menghapus LineBorder kaku, cukup gunakan EmptyBorder untuk margin
        formWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0;
        formPanel.add(createLabel("Reservasi"), gbc);
        gbc.gridx = 1;
        gbc.gridwidth = 3;
        gbc.weightx = 1;
        cmbReservasi = new JComboBox<>();
        cmbReservasi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbReservasi.setBackground(BG_INPUT);
        cmbReservasi.setForeground(TEXT_WHITE);
        cmbReservasi.addActionListener(e -> fillJumlah());
        formPanel.add(cmbReservasi, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        formPanel.add(createLabel("Metode Bayar"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        cmbMetode = new JComboBox<>(new String[] { "Cash", "Transfer Bank", "E-Wallet (GoPay)", "E-Wallet (OVO)",
                "E-Wallet (Dana)", "QRIS" });
        cmbMetode.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbMetode.setBackground(BG_INPUT);
        cmbMetode.setForeground(TEXT_WHITE);
        formPanel.add(cmbMetode, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        formPanel.add(createLabel("Jumlah Bayar (Rp)"), gbc);
        gbc.gridx = 3;
        gbc.weightx = 1;
        txtJumlah = createTextField();
        formPanel.add(txtJumlah, gbc);

        formWrapper.add(formPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(BG_CARD);
        JButton btnBayar = createButton("Bayar", ACCENT_GREEN);
        JButton btnHapus = createButton("Hapus", ACCENT_RED);
        JButton btnClear = createButton("Clear", ACCENT_ORANGE);
        JButton btnRefresh = createButton("Refresh", new Color(155, 89, 182));
        
        btnBayar.addActionListener(e -> bayar());
        btnHapus.addActionListener(e -> hapus());
        btnClear.addActionListener(e -> clearForm());
        btnRefresh.addActionListener(e -> {
            loadData();
            loadReservasiCombo();
        });
        
        btnPanel.add(btnBayar);
        btnPanel.add(btnHapus);
        btnPanel.add(btnClear);
        btnPanel.add(btnRefresh);
        formWrapper.add(btnPanel, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(formWrapper, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        String[] cols = { "ID", "Reservasi", "Metode Pembayaran", "Jumlah Bayar", "Tanggal Bayar" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(tableModel);
        styleTable(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                selectedId = (int) tableModel.getValueAt(table.getSelectedRow(), 0);
            }
        });
        
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_DARK);
        sp.setBorder(null); // Menghilangkan border kaku pada scrollpane
        add(sp, BorderLayout.CENTER);

        loadReservasiCombo();
    }

    private void loadReservasiCombo() {
        cmbReservasi.removeAllItems();
        unpaidList = reservasiCtrl.getUnpaid();
        for (Reservasi r : unpaidList) {
            cmbReservasi.addItem("Reservasi #" + r.getId() + " - " + r.getNamaPelanggan()
                    + " - " + r.getNamaLapangan() + " (Rp " + String.format("%,.0f", r.getTotalHarga()) + ")");
        }
    }

    private void fillJumlah() {
        int idx = cmbReservasi.getSelectedIndex();
        if (idx >= 0 && idx < unpaidList.size()) {
            txtJumlah.setText(String.valueOf(unpaidList.get(idx).getTotalHarga()));
        }
    }

    private void bayar() {
        int idx = cmbReservasi.getSelectedIndex();
        if (idx < 0 || idx >= unpaidList.size()) {
            JOptionPane.showMessageDialog(this, "Pilih reservasi yang akan dibayar!");
            return;
        }
        try {
            double jumlah = Double.parseDouble(txtJumlah.getText().trim());
            Reservasi res = unpaidList.get(idx);
            Pembayaran pb = new Pembayaran(res.getId(), (String) cmbMetode.getSelectedItem(), jumlah);
            System.out.println("[POLYMORPHISM] " + pb.getInfo());
            if (pembayaranCtrl.add(pb)) {
                // Setelah bayar: status reservasi → Lunas, lapangan → Dipakai
                reservasiCtrl.updateStatus(res.getId(), "Lunas");
                lapanganCtrl.updateStatus(res.getIdLapangan(), "Dipakai");
                // Gagalkan semua reservasi Pending lainnya yang slot waktunya bertabrakan
                reservasiCtrl.gagalkanPendingLain(res.getIdLapangan(), res.getTanggal(), res.getJamSlots(),
                        res.getId());
                JOptionPane.showMessageDialog(this,
                        "Pembayaran berhasil dicatat!\nStatus reservasi: Lunas\nReservasi pending lainnya yang slotnya bertabrakan otomatis digagalkan.");
                clearForm();
                loadData();
                loadReservasiCombo();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!");
        }
    }

    private void hapus() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data pembayaran!");
            return;
        }
        int c = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (c == JOptionPane.YES_OPTION) {
            if (pembayaranCtrl.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
                clearForm();
                loadData();
                loadReservasiCombo();
            }
        }
    }

    private void clearForm() {
        txtJumlah.setText("");
        cmbMetode.setSelectedIndex(0);
        selectedId = -1;
        table.clearSelection();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Pembayaran pb : pembayaranCtrl.getAll()) {
            tableModel.addRow(new Object[] { pb.getId(), pb.getInfoReservasi(),
                    pb.getMetodePembayaran(), "Rp " + String.format("%,.0f", pb.getJumlahBayar()),
                    pb.getTanggalBayar() });
        }
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT_GRAY);
        return l;
    }

    // --- PENGATURAN UI YANG TELAH DIOPTIMALKAN ---
    private JTextField createTextField() {
        JTextField tf = new JTextField(15);
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_WHITE);
        tf.setCaretColor(TEXT_WHITE);
        // LineBorder manual dihapus agar lengkungan FlatLaf bekerja
        return tf;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(color);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(100, 35));
        
        // Memastikan tombol mengikuti gaya melengkung FlatLaf (animasi hover otomatis)
        btn.putClientProperty("JButton.buttonType", "roundRect");
        return btn;
    }

    private void styleTable(JTable t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setRowHeight(35);
        t.setBackground(BG_DARK);
        t.setForeground(TEXT_WHITE);
        t.setSelectionBackground(ACCENT_GREEN.darker());
        t.setSelectionForeground(Color.WHITE);
        t.setGridColor(new Color(255, 255, 255, 20));
        
        JTableHeader h = t.getTableHeader();
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setBackground(TABLE_HEADER_BG);
        h.setForeground(TEXT_WHITE);
        h.setPreferredSize(new Dimension(0, 40));
        
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row,
                    int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                // Zebra cross pada tabel
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? BG_DARK : new Color(22, 33, 62));
                }
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        for (int i = 0; i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setCellRenderer(r);
        }
        t.getColumnModel().getColumn(0).setPreferredWidth(50);
    }
}