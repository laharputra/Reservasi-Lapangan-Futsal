package view;

import controller.PelangganController;
import model.Pelanggan;
import model.BaseEntity;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

public class PelangganPanel extends JPanel {

    // --- WARNA DIKEMBALIKAN LENGKAP ---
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

    private JTextField txtNama, txtNoTelp, txtAlamat;
    private JTable table;
    private DefaultTableModel tableModel;
    private PelangganController controller;
    private int selectedId = -1;

    public PelangganPanel() {
        controller = new PelangganController();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 15));
        setBackground(BG_DARK);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // --- PENAMBAHAN ICON PADA HEADER ---
        JLabel header = new JLabel(" Manajemen Data Pelanggan");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        header.setForeground(TEXT_WHITE);
        
        try {
            // Memuat gambar dari folder src/gambar
            ImageIcon icon = new ImageIcon(getClass().getResource("/gambar/pelanggan.png"));
            // Memperkecil ukuran icon agar pas dengan ukuran font (28x28 pixel)
            Image scaled = icon.getImage().getScaledInstance(28, 28, Image.SCALE_SMOOTH); 
            header.setIcon(new ImageIcon(scaled));
            header.setIconTextGap(10); // Memberi jarak 10 pixel antara icon dan teks
        } catch (Exception e) {
            System.err.println("Gagal memuat ikon pelanggan.png");
        }

        // Form
        JPanel formWrapper = new JPanel(new BorderLayout());
        formWrapper.setBackground(BG_CARD);
        // Menghapus LineBorder kaku, cukup gunakan EmptyBorder untuk margin
        formWrapper.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(BG_CARD);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(createLabel("Nama"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        txtNama = createTextField(); formPanel.add(txtNama, gbc);

        gbc.gridx = 2; gbc.weightx = 0;
        formPanel.add(createLabel("No. Telepon"), gbc);
        gbc.gridx = 3; gbc.weightx = 1;
        txtNoTelp = createTextField(); formPanel.add(txtNoTelp, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0; gbc.gridwidth = 1;
        formPanel.add(createLabel("Alamat"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; gbc.weightx = 1;
        txtAlamat = createTextField(); formPanel.add(txtAlamat, gbc);

        formWrapper.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        buttonPanel.setBackground(BG_CARD);
        JButton btnTambah = createButton("Tambah", ACCENT_GREEN);
        JButton btnEdit = createButton("Update", ACCENT_BLUE);
        JButton btnHapus = createButton("Hapus", ACCENT_RED);
        JButton btnClear = createButton("Clear", ACCENT_ORANGE);
        
        btnTambah.addActionListener(e -> tambahData());
        btnEdit.addActionListener(e -> updateData());
        btnHapus.addActionListener(e -> hapusData());
        btnClear.addActionListener(e -> clearForm());
        
        buttonPanel.add(btnTambah); buttonPanel.add(btnEdit);
        buttonPanel.add(btnHapus); buttonPanel.add(btnClear);
        formWrapper.add(buttonPanel, BorderLayout.SOUTH);

        JPanel topPanel = new JPanel(new BorderLayout(0, 10));
        topPanel.setBackground(BG_DARK);
        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(formWrapper, BorderLayout.CENTER);
        add(topPanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"ID", "Nama", "No. Telepon", "Alamat"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        styleTable(table);
        
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                selectedId = (int) tableModel.getValueAt(row, 0);
                txtNama.setText((String) tableModel.getValueAt(row, 1));
                txtNoTelp.setText((String) tableModel.getValueAt(row, 2));
                txtAlamat.setText((String) tableModel.getValueAt(row, 3));
            }
        });
        
        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(BG_DARK);
        sp.setBorder(null); // Menghilangkan border kaku pada scrollpane
        add(sp, BorderLayout.CENTER);
    }

    private void tambahData() {
        if (txtNama.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama tidak boleh kosong!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pelanggan p = new Pelanggan(txtNama.getText().trim(), txtNoTelp.getText().trim(), txtAlamat.getText().trim());
        // POLYMORPHISM demo
        BaseEntity entity = p;
        System.out.println("[POLYMORPHISM] " + entity.getInfo());
        if (controller.add(p)) {
            JOptionPane.showMessageDialog(this, "Data pelanggan berhasil ditambahkan!");
            clearForm(); loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Gagal menambahkan data!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin diupdate!", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Pelanggan p = new Pelanggan(selectedId, txtNama.getText().trim(), txtNoTelp.getText().trim(), txtAlamat.getText().trim());
        if (controller.update(p)) {
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate!"); clearForm(); loadData();
        }
    }

    private void hapusData() {
        if (selectedId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!"); return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Yakin ingin menghapus?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (controller.delete(selectedId)) {
                JOptionPane.showMessageDialog(this, "Data berhasil dihapus!"); clearForm(); loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus! Pelanggan mungkin memiliki reservasi.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void clearForm() {
        txtNama.setText(""); txtNoTelp.setText(""); txtAlamat.setText("");
        selectedId = -1; table.clearSelection();
    }

    public void loadData() {
        tableModel.setRowCount(0);
        for (Pelanggan p : controller.getAll()) {
            tableModel.addRow(new Object[]{p.getId(), p.getNama(), p.getNoTelp(), p.getAlamat()});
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
        // Menghapus LineBorder manual agar FlatLaf mengatur lengkungannya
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
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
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