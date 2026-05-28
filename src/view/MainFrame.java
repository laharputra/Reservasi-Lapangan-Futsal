package view;

// --- TAMBAHAN IMPORT FLATLAF ---
import com.formdev.flatlaf.FlatDarkLaf; 

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * MainFrame - Window utama aplikasi dengan sidebar navigation.
 * Dilengkapi dengan animasi Collapsible Menu dan Welcome Screen.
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

    // --- VARIABEL ANIMASI MENU ---
    private JScrollPane menuClipper;
    private Timer menuTimer;
    private boolean isMenuExpanded = false; 
    private int currentMenuHeight = 0;      
    private final int MAX_MENU_HEIGHT = 220; 
    private JButton btnToggleMenu; 

    public MainFrame() {
        setTitle("Sistem Reservasi Lapangan Futsal");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());

        // --- CUSTOM TITLE BAR FLATLAF ---
        getRootPane().putClientProperty("JRootPane.titleBarBackground", BG_DARK);
        getRootPane().putClientProperty("JRootPane.titleBarForeground", TEXT_WHITE);
        getRootPane().putClientProperty("JRootPane.titleBarShowBorder", false);

        initSidebar();
        initContent();

        setVisible(true);
    }

    private void initSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBorder(null); 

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
        sep.setMaximumSize(new Dimension(190, 2)); 
        sep.setForeground(new Color(255, 255, 255, 20));
        sidebar.add(sep);

        sidebar.add(Box.createVerticalStrut(20)); 

        // --- TOMBOL TOGGLE (DROPDOWN MENU) ---
        JPanel menuLabelWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        menuLabelWrapper.setBackground(SIDEBAR_BG);
        menuLabelWrapper.setMaximumSize(new Dimension(230, 35));
        
        btnToggleMenu = new JButton("\u25BC  MENU UTAMA"); 
        btnToggleMenu.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnToggleMenu.setForeground(TEXT_WHITE); 
        btnToggleMenu.setBackground(SIDEBAR_BG);
        btnToggleMenu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnToggleMenu.setFocusPainted(false);
        btnToggleMenu.setBorderPainted(false); 
        btnToggleMenu.setContentAreaFilled(false);
        
        btnToggleMenu.addActionListener(e -> toggleMenuAnimation());

        menuLabelWrapper.add(btnToggleMenu);
        sidebar.add(menuLabelWrapper);
        sidebar.add(Box.createVerticalStrut(5));

        // --- KOTAK DALAM UNTUK TOMBOL-TOMBOL MENU ---
        JPanel innerMenuPanel = new JPanel();
        innerMenuPanel.setLayout(new BoxLayout(innerMenuPanel, BoxLayout.Y_AXIS));
        innerMenuPanel.setBackground(SIDEBAR_BG);

        JButton btnPelanggan = createNavButton("Pelanggan", "/gambar/pelanggan.png", "pelanggan", "Manajemen Data Pelanggan");
        JButton btnLapangan  = createNavButton("Lapangan", "/gambar/lapangan.png", "lapangan", "Manajemen Data Lapangan");
        JButton btnReservasi = createNavButton("Reservasi", "/gambar/reservasi.png", "reservasi", "Manajemen Jadwal Reservasi");
        JButton btnPembayaran= createNavButton("Pembayaran", "/gambar/pembayaran.png", "pembayaran", "Manajemen Transaksi Pembayaran");

        innerMenuPanel.add(btnPelanggan);
        innerMenuPanel.add(Box.createVerticalStrut(5)); 
        innerMenuPanel.add(btnLapangan);
        innerMenuPanel.add(Box.createVerticalStrut(5));
        innerMenuPanel.add(btnReservasi);
        innerMenuPanel.add(Box.createVerticalStrut(5));
        innerMenuPanel.add(btnPembayaran);

        // --- KOTAK PEMOTONG (CLIPPER) UNTUK ANIMASI ---
        menuClipper = new JScrollPane(innerMenuPanel);
        menuClipper.setBorder(null);
        menuClipper.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        menuClipper.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        
        menuClipper.setPreferredSize(new Dimension(230, 0));
        menuClipper.setMaximumSize(new Dimension(230, 0));
        
        sidebar.add(menuClipper);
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

        // CATATAN: setActiveButton(btnPelanggan) dihapus agar saat pertama kali run, 
        // tidak ada tombol menu yang berwarna hijau (karena yang aktif adalah halaman Welcome).
    }

    private void initContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG_DARK);

        // --- MEMBUAT PANEL WELCOME SCREEN ---
        JPanel welcomePanel = new JPanel(new GridBagLayout()); // Gunakan GridBagLayout agar posisi pas di tengah
        welcomePanel.setBackground(BG_DARK);

        // Ikon bola besar
        JLabel lblWelcomeIcon = new JLabel("\u26BD"); 
        lblWelcomeIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 80));
        lblWelcomeIcon.setForeground(new Color(76, 175, 80));

        // Teks sambutan
        JLabel lblWelcomeText = new JLabel("<html><center><h1 style='color:#ECF0F1; margin-bottom:0;'>Selamat Datang!</h1><p style='color:#95A5A6; font-size:14px; margin-top:5px;'>Sistem Manajemen Reservasi Lapangan Futsal</p><p style='color:#95A5A6; font-size:12px; margin-top:30px;'><i>Silakan klik <b>▼ MENU UTAMA</b> di sebelah kiri untuk memulai</i></p></center></html>");
        lblWelcomeText.setHorizontalAlignment(SwingConstants.CENTER);

        // Menggabungkan ikon dan teks ke dalam kontainer yang tersusun vertikal
        JPanel centerContainer = new JPanel();
        centerContainer.setLayout(new BoxLayout(centerContainer, BoxLayout.Y_AXIS));
        centerContainer.setBackground(BG_DARK);
        
        lblWelcomeIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblWelcomeText.setAlignmentX(Component.CENTER_ALIGNMENT);

        centerContainer.add(lblWelcomeIcon);
        centerContainer.add(Box.createVerticalStrut(10));
        centerContainer.add(lblWelcomeText);

        welcomePanel.add(centerContainer); // Memasukkan ke tengah layar

        // --- INISIALISASI PANEL LAINNYA ---
        pelangganPanel = new PelangganPanel();
        lapanganPanel = new LapanganPanel();
        reservasiPanel = new ReservasiPanel();
        pembayaranPanel = new PembayaranPanel();

        // Mendaftarkan semua panel ke dalam CardLayout
        contentPanel.add(welcomePanel, "welcome"); // Tambahkan panel welcome
        contentPanel.add(pelangganPanel, "pelanggan");
        contentPanel.add(lapanganPanel, "lapangan");
        contentPanel.add(reservasiPanel, "reservasi");
        contentPanel.add(pembayaranPanel, "pembayaran");

        add(contentPanel, BorderLayout.CENTER);
        
        // SET DEFAULT VIEW KE WELCOME SCREEN
        cardLayout.show(contentPanel, "welcome"); 
    }

    private void toggleMenuAnimation() {
        if (menuTimer != null && menuTimer.isRunning()) return; 

        menuTimer = new Timer(10, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isMenuExpanded) {
                    currentMenuHeight -= 15; 
                    if (currentMenuHeight <= 0) {
                        currentMenuHeight = 0;
                        isMenuExpanded = false;
                        btnToggleMenu.setText("\u25BC  MENU UTAMA"); 
                        menuTimer.stop();
                    }
                } else {
                    currentMenuHeight += 15; 
                    if (currentMenuHeight >= MAX_MENU_HEIGHT) {
                        currentMenuHeight = MAX_MENU_HEIGHT;
                        isMenuExpanded = true;
                        btnToggleMenu.setText("\u25B2  MENU UTAMA"); 
                        menuTimer.stop();
                    }
                }
                
                menuClipper.setPreferredSize(new Dimension(230, currentMenuHeight));
                menuClipper.setMaximumSize(new Dimension(230, currentMenuHeight));
                
                if (menuClipper.getParent() != null) {
                    menuClipper.getParent().revalidate();
                    menuClipper.getParent().repaint();
                }
            }
        });
        menuTimer.start();
    }

    private JButton createNavButton(String text, String iconPath, String cardName, String tooltipText) {
        JButton btn = new JButton(text);
        
        try {
            ImageIcon originalIcon = new ImageIcon(getClass().getResource(iconPath));
            Image scaledImage = originalIcon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            btn.setIcon(new ImageIcon(scaledImage));
            btn.setIconTextGap(12);
        } catch (Exception e) {
            System.err.println("Gagal memuat ikon: " + iconPath);
        }

        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(TEXT_WHITE);
        btn.setBackground(SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false); 
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.setMaximumSize(new Dimension(190, 45)); 
        btn.setPreferredSize(new Dimension(190, 45));
        
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setBorder(new EmptyBorder(0, 15, 0, 0));

        btn.setToolTipText(tooltipText);
        btn.putClientProperty("JButton.buttonType", "roundRect"); 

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
            activeButton.setForeground(TEXT_WHITE);
        }
        
        activeButton = btn;
        activeButton.setBackground(SIDEBAR_ACTIVE);
        activeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        activeButton.setForeground(Color.WHITE); 
    }
}