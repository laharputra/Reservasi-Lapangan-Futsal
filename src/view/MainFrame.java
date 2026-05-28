package view;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * MainFrame - Window utama aplikasi dengan sidebar navigation.
 * Menggunakan CardLayout untuk switching antar panel.
 */
public class MainFrame extends JFrame {

    private static final Color BG_DARK = new Color(26, 26, 46);
    private static final Color SIDEBAR_BG = new Color(15, 15, 35);
    private static final Color SIDEBAR_HOVER = new Color(30, 39, 73);
    private static final Color SIDEBAR_ACTIVE = new Color(76, 175, 80);
    private static final Color TEXT_WHITE = new Color(236, 240, 241);
    private static final Color TEXT_GRAY = new Color(149, 165, 166);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton activeButton;

    private PelangganPanel pelangganPanel;
    private LapanganPanel lapanganPanel;
    private ReservasiPanel reservasiPanel;
    private PembayaranPanel pembayaranPanel;

    public MainFrame() {
        setTitle("Sistem Reservasi Lapangan Futsal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        initSidebar();
        initContent();

        setVisible(true);
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(new MatteBorder(0, 0, 0, 1, new Color(255, 255, 255, 20)));

        // Logo / Title
        JPanel logoPanel = new JPanel(new BorderLayout());
        logoPanel.setBackground(SIDEBAR_BG);
        logoPanel.setBorder(new EmptyBorder(25, 20, 25, 20));
        logoPanel.setMaximumSize(new Dimension(230, 100));

        JLabel lblLogo = new JLabel("\u26BD", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 36));
        lblLogo.setForeground(new Color(76, 175, 80));

        JLabel lblTitle = new JLabel("<html><center>FUTSAL<br>RESERVATION</center></html>", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(TEXT_WHITE);

        JPanel logoContent = new JPanel(new BorderLayout(0, 5));
        logoContent.setBackground(SIDEBAR_BG);
        logoContent.add(lblLogo, BorderLayout.NORTH);
        logoContent.add(lblTitle, BorderLayout.CENTER);
        logoPanel.add(logoContent, BorderLayout.CENTER);
        sidebar.add(logoPanel);

        // Separator
        JSeparator sep = new JSeparator();
        sep.setMaximumSize(new Dimension(230, 2));
        sep.setForeground(new Color(255, 255, 255, 30));
        sidebar.add(sep);

        sidebar.add(Box.createVerticalStrut(15));

        // Menu label
        JLabel lblMenu = new JLabel("   MENU UTAMA");
        lblMenu.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenu.setForeground(TEXT_GRAY);
        lblMenu.setMaximumSize(new Dimension(230, 25));
        sidebar.add(lblMenu);
        sidebar.add(Box.createVerticalStrut(5));

        // Nav buttons
        JButton btnPelanggan = createNavButton("\uD83D\uDC65  Pelanggan", "pelanggan");
        JButton btnLapangan = createNavButton("\u26BD  Lapangan", "lapangan");
        JButton btnReservasi = createNavButton("\uD83D\uDCC5  Reservasi", "reservasi");
        JButton btnPembayaran = createNavButton("\uD83D\uDCB0  Pembayaran", "pembayaran");

        sidebar.add(btnPelanggan);
        sidebar.add(btnLapangan);
        sidebar.add(btnReservasi);
        sidebar.add(btnPembayaran);

        sidebar.add(Box.createVerticalGlue());

        // Footer info
        JLabel lblFooter = new JLabel("<html><center>Proyek Akhir PBO<br>Sistem Reservasi Futsal</center></html>");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        lblFooter.setForeground(TEXT_GRAY);
        lblFooter.setHorizontalAlignment(SwingConstants.CENTER);
        lblFooter.setBorder(new EmptyBorder(10, 10, 20, 10));
        lblFooter.setMaximumSize(new Dimension(230, 60));
        sidebar.add(lblFooter);

        add(sidebar, BorderLayout.WEST);

        // Set default active
        setActiveButton(btnPelanggan);
    }

    private void initContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        pelangganPanel = new PelangganPanel();
        lapanganPanel = new LapanganPanel();
        reservasiPanel = new ReservasiPanel();
        pembayaranPanel = new PembayaranPanel();

        contentPanel.add(pelangganPanel, "pelanggan");
        contentPanel.add(lapanganPanel, "lapangan");
        contentPanel.add(reservasiPanel, "reservasi");
        contentPanel.add(pembayaranPanel, "pembayaran");

        add(contentPanel, BorderLayout.CENTER);

        cardLayout.show(contentPanel, "pelanggan");
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(230, 45));
        btn.setPreferredSize(new Dimension(230, 45));
        btn.setBorder(new EmptyBorder(0, 20, 0, 0));

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(SIDEBAR_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn != activeButton) {
                    btn.setBackground(SIDEBAR_BG);
                }
            }
        });

        btn.addActionListener(e -> {
            cardLayout.show(contentPanel, cardName);
            setActiveButton(btn);
            // Refresh data when switching tabs
            switch (cardName) {
                case "pelanggan": pelangganPanel.loadData(); break;
                case "lapangan": lapanganPanel.loadData(); break;
                case "reservasi": reservasiPanel.loadData(); break;
                case "pembayaran": pembayaranPanel.loadData(); break;
            }
        });

        return btn;
    }

    private void setActiveButton(JButton btn) {
        if (activeButton != null) {
            activeButton.setBackground(SIDEBAR_BG);
            activeButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        }
        activeButton = btn;
        activeButton.setBackground(SIDEBAR_ACTIVE);
        activeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }
}
