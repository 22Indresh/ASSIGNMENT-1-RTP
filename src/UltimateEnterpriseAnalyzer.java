import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UltimateEnterpriseAnalyzer extends JFrame {

    // ===== COLORS =====
    private final Color bgApp = new Color(10, 20, 35);
    private final Color bgPanel = new Color(18, 32, 50);
    private final Color bgPanelLight = new Color(25, 42, 65);
    private final Color brandPrimary = new Color(100, 180, 255);
    private final Color brandSecondary = new Color(70, 150, 230);
    private final Color textPrimary = new Color(235, 240, 250);
    private final Color textSecondary = new Color(170, 180, 200);
    private final Color accentGreen = new Color(50, 220, 130);
    private final Color accentRed = new Color(255, 85, 85);
    private final Color accentYellow = new Color(255, 180, 50);
    private final Color borderDim = new Color(80, 110, 150);
    private final Color hoverColor = new Color(80, 160, 240);

    // ===== CONSTANTS =====
    private static final int WINDOW_WIDTH = 1400;
    private static final int WINDOW_HEIGHT = 900;
    private static final int SIDEBAR_WIDTH = 280;
    private static final int PADDING_LARGE = 25;
    private static final int PADDING_MEDIUM = 20;
    private static final int PADDING_SMALL = 15;
    private static final int BUTTON_HEIGHT = 38;
    private static final int BUTTON_WIDTH = 150;
    private static final int METRIC_CARD_HEIGHT = 140;
    private static final int TABLE_ROW_HEIGHT = 30;
    private static final int GAP_LARGE = 20;
    private static final int GAP_SMALL = 10;

    // ===== UI =====
    private final JPanel mainContentPanel;
    private final CardLayout cardLayout;

    private JTextField pathField;
    private DefaultTableModel tableModel;
    private DefaultTableModel errorTableModel;
    private JLabel statusLabel;
    private JLabel fileCountLabel;
    private JLabel errorCountLabel;
    private JLabel warningCountLabel;

    public UltimateEnterpriseAnalyzer() {
        setTitle("Nexus Codebase Analyzer");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        mainContentPanel.add(buildDashboardView(), "Dashboard");
        mainContentPanel.add(buildDragAndDropView(), "Explorer");
        mainContentPanel.add(buildPlaceholderView(), "Config");

        add(createSidebar(), BorderLayout.WEST);
        add(mainContentPanel, BorderLayout.CENTER);
    }

    // ================= SIDEBAR =================

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(280, 0));
        sidebar.setBackground(bgApp);
        sidebar.setBorder(new LineBorder(borderDim, 1, false));

        // Logo/Title Section
        JPanel logoPanel = new JPanel();
        logoPanel.setBackground(bgApp);
        logoPanel.setMaximumSize(new Dimension(280, 80));
        JLabel logo = new JLabel("NEXUS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logo.setForeground(brandPrimary);
        logoPanel.add(logo);
        sidebar.add(logoPanel);

        sidebar.add(Box.createVerticalStrut(20));

        // Navigation Buttons
        sidebar.add(createStyledNavButton("Dashboard", "Dashboard", true));
        sidebar.add(createStyledNavButton("Explorer", "Explorer", false));
        sidebar.add(createStyledNavButton("Config", "Config", false));


        // Footer
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(bgApp);
        footerPanel.setMaximumSize(new Dimension(280, 50));
        JLabel versionLabel = new JLabel("v2.1.0");
        versionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        versionLabel.setForeground(new Color(100, 120, 140));
        footerPanel.add(versionLabel);
        sidebar.add(footerPanel);

        return sidebar;
    }

    private JButton createStyledNavButton(String label, String panelName, boolean active) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(250, 50));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setForeground(textPrimary);
        btn.setBackground(active ? brandPrimary : bgPanel);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        btn.addActionListener(_ -> {
            cardLayout.show(mainContentPanel, panelName);
            // Update button styles
            for (Component comp : ((JPanel) getContentPane().getComponent(0)).getComponents()) {
                if (comp instanceof JButton navBtn) {
                    navBtn.setBackground(bgPanel);
                }
            }
            btn.setBackground(brandPrimary);
        });

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!btn.getBackground().equals(brandPrimary)) {
                    btn.setBackground(hoverColor);
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!btn.getBackground().equals(brandPrimary)) {
                    btn.setBackground(bgPanel);
                }
            }
        });

        return btn;
    }

    // ================= DASHBOARD =================

    private JPanel buildDashboardView() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bgApp);

        // Header with Title and Search
        JPanel headerPanel = createHeaderPanel();
        panel.add(headerPanel);

        // Metrics Cards
        JPanel metricsPanel = createMetricsPanel();
        panel.add(metricsPanel);

        // Main Content - Two Tables
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        contentPanel.setBackground(bgApp);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        contentPanel.add(createFilesSection());
        contentPanel.add(createErrorsSection());
        panel.add(contentPanel);

        // Status Bar
        JPanel statusPanel = createStatusPanel();
        panel.add(statusPanel);

        return panel;
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bgApp);
        panel.setBorder(BorderFactory.createEmptyBorder(PADDING_LARGE, PADDING_LARGE, PADDING_MEDIUM, PADDING_LARGE));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel titleLabel = new JLabel("Code Analysis Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(brandPrimary);
        panel.add(titleLabel);

        panel.add(Box.createVerticalStrut(10));

        JLabel subtitleLabel = new JLabel("Advanced Java Code Analysis & Error Detection");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(textSecondary);
        panel.add(subtitleLabel);

        panel.add(Box.createVerticalStrut(18));

        // Search Panel with better styling
        JPanel searchPanel = new JPanel();
        searchPanel.setLayout(new BoxLayout(searchPanel, BoxLayout.X_AXIS));
        searchPanel.setBackground(bgPanelLight);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(14, PADDING_MEDIUM, 14, PADDING_SMALL));
        searchPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

        pathField = new JTextField("Select folder...");
        pathField.setBackground(new Color(15, 28, 45));
        pathField.setForeground(textPrimary);
        pathField.setCaretColor(brandPrimary);
        pathField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        pathField.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        pathField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        pathField.setPreferredSize(new Dimension(100, 45));

        JButton browseBtn = createModernButton("Browse", brandSecondary);
        browseBtn.addActionListener(_ -> browseFolders());

        JButton analyzeBtn = createModernButton("Scan & Analyze", accentGreen);
        analyzeBtn.addActionListener(_ -> runAnalysis());

        searchPanel.add(pathField);
        searchPanel.add(Box.createHorizontalStrut(12));
        searchPanel.add(browseBtn);
        searchPanel.add(Box.createHorizontalStrut(12));
        searchPanel.add(analyzeBtn);

        panel.add(searchPanel);

        return panel;
    }

    private JButton createModernButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.setPreferredSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));
        btn.setMaximumSize(new Dimension(BUTTON_WIDTH, BUTTON_HEIGHT));

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
        return btn;
    }

    private JPanel createMetricsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setBackground(bgApp);
        panel.setBorder(BorderFactory.createEmptyBorder(15, PADDING_LARGE, 15, PADDING_LARGE));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        panel.add(createMetricCardAdvanced("Java Files", brandPrimary, "Java Files"));
        panel.add(createMetricCardAdvanced("Errors", accentRed, "Errors"));
        panel.add(createMetricCardAdvanced("Warnings", accentYellow, "Warnings"));

        return panel;
    }

    @SuppressWarnings("unused")
    private JPanel createMetricCardAdvanced(String title, Color color, String label) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Gradient background
                GradientPaint gradient = new GradientPaint(0, 0, bgPanelLight, 0, getHeight(), new Color(30, 50, 75));
                g2d.setPaint(gradient);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

                // Border with color
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 100));
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 16, 16);

                // Shadow effect
                g2d.setColor(new Color(0, 0, 0, 30));
                g2d.fillRoundRect(2, getHeight() - 3, getWidth() - 4, 2, 16, 16);
            }
        };

        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(bgPanel);
        card.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(0, 160));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(color);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 56));
        valueLabel.setForeground(color);
        valueLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel labelText = new JLabel(label);
        labelText.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        labelText.setForeground(textSecondary);
        labelText.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(labelText);

        if ("Errors".equals(label)) errorCountLabel = valueLabel;
        if ("Warnings".equals(label)) warningCountLabel = valueLabel;
        if ("Java Files".equals(label)) fileCountLabel = valueLabel;

        return card;
    }

    private JPanel createFilesSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgPanelLight);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Header with rounded corners
        JPanel headerPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(bgPanel);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JLabel fileLabel = new JLabel("Java Files");
        fileLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        fileLabel.setForeground(brandPrimary);
        headerPanel.add(fileLabel, BorderLayout.WEST);

        JLabel countLabel = new JLabel("(0 files)");
        countLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        countLabel.setForeground(textSecondary);
        headerPanel.add(countLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(
                new String[]{"File Name", "Type", "Size (KB)"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setBackground(bgPanelLight);
        table.setForeground(textPrimary);
        table.setGridColor(new Color(50, 75, 110));
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        table.setSelectionBackground(brandPrimary);
        table.setSelectionForeground(bgApp);
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(bgPanel);
        header.setForeground(brandPrimary);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(new LineBorder(new Color(50, 75, 110), 1));

        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? bgPanelLight : new Color(30, 50, 75));
                    c.setForeground(textPrimary);
                }
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return c;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBackground(bgPanelLight);
        scrollPane.getViewport().setBackground(bgPanelLight);
        scrollPane.setBorder(new LineBorder(borderDim, 1));
        scrollPane.getViewport().setOpaque(true);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createErrorsSection() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgPanelLight);

        // Header
        JPanel headerPanel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(bgPanel);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

        JLabel errorLabel = new JLabel("Issues & Errors");
        errorLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        errorLabel.setForeground(accentRed);
        headerPanel.add(errorLabel, BorderLayout.WEST);

        JLabel issueCountLabel = new JLabel("(0 issues)");
        issueCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        issueCountLabel.setForeground(textSecondary);
        headerPanel.add(issueCountLabel, BorderLayout.EAST);

        panel.add(headerPanel, BorderLayout.NORTH);

        // Table
        errorTableModel = new DefaultTableModel(
                new String[]{"File", "Type", "Details"}, 0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable errorTable = new JTable(errorTableModel);
        errorTable.setBackground(bgPanelLight);
        errorTable.setForeground(textPrimary);
        errorTable.setGridColor(new Color(50, 75, 110));
        errorTable.setRowHeight(30);
        errorTable.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        errorTable.setSelectionBackground(accentRed);
        errorTable.setSelectionForeground(Color.WHITE);
        errorTable.setShowGrid(true);

        JTableHeader header = errorTable.getTableHeader();
        header.setBackground(bgPanel);
        header.setForeground(accentRed);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBorder(new LineBorder(new Color(50, 75, 110), 1));

        DefaultTableCellRenderer errorRenderer = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground((row % 2 == 0) ? bgPanelLight : new Color(30, 50, 75));
                    c.setForeground(textPrimary);
                }
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return c;
            }
        };

        for (int i = 0; i < errorTable.getColumnCount(); i++) {
            errorTable.getColumnModel().getColumn(i).setCellRenderer(errorRenderer);
        }

        JScrollPane scrollPane = new JScrollPane(errorTable);
        scrollPane.setBackground(bgPanelLight);
        scrollPane.getViewport().setBackground(bgPanelLight);
        scrollPane.setBorder(new LineBorder(borderDim, 1));

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatusPanel() {
        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(bgPanel);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, PADDING_LARGE, 18, PADDING_LARGE));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        statusLabel = new JLabel("Ready to analyze");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(accentGreen);
        panel.add(statusLabel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 0));
        rightPanel.setOpaque(false);

        fileCountLabel = new JLabel("Files: 0");
        fileCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        fileCountLabel.setForeground(textSecondary);
        rightPanel.add(fileCountLabel);

        errorCountLabel = new JLabel("Errors: 0");
        errorCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        errorCountLabel.setForeground(textSecondary);
        rightPanel.add(errorCountLabel);

        warningCountLabel = new JLabel("Warnings: 0");
        warningCountLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        warningCountLabel.setForeground(textSecondary);
        rightPanel.add(warningCountLabel);

        panel.add(rightPanel, BorderLayout.EAST);

        return panel;
    }

    private void browseFolders() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            pathField.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    // ================= DRAG & DROP =================

    private JPanel buildDragAndDropView() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(bgApp);

        JPanel dropZone = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setStroke(new BasicStroke(2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2d.setColor(brandPrimary);
                g2d.drawRect(20, 20, getWidth() - 40, getHeight() - 40);
            }
        };
        dropZone.setPreferredSize(new Dimension(500, 300));
        dropZone.setBackground(bgPanel);
        dropZone.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JLabel iconLabel = new JLabel("📂");
        iconLabel.setFont(new Font("Arial", Font.PLAIN, 60));

        JLabel label = new JLabel("Drop Folder Here");
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(textPrimary);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.add(Box.createVerticalGlue());
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(label);
        contentPanel.add(Box.createVerticalGlue());

        dropZone.add(contentPanel);

        dropZone.setDropTarget(new DropTarget() {
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);

                    @SuppressWarnings("unchecked")
                    List<File> files = (List<File>) dtde.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    if (!files.isEmpty()) {
                        File f = files.getFirst();
                        File dir = f.isDirectory() ? f : f.getParentFile();
                        pathField.setText(dir.getAbsolutePath());
                        cardLayout.show(mainContentPanel, "Dashboard");
                        runAnalysis();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(dropZone, "Drop failed: " + e.getMessage());
                }
            }
        });

        panel.add(dropZone);
        return panel;
    }

    // ================= PLACEHOLDER =================

    private JPanel buildPlaceholderView() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(bgApp);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titleLabel = new JLabel("Configuration Settings");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(textPrimary);

        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(bgPanel);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new LineBorder(borderDim, 1));
        contentPanel.add(Box.createVerticalStrut(20));

        JLabel settingLabel = new JLabel("⚙ Analysis Settings");
        settingLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        settingLabel.setForeground(brandPrimary);
        contentPanel.add(settingLabel);

        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(new JLabel("Configuration options will appear here."));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(bgApp);
        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(Box.createVerticalStrut(20), BorderLayout.WEST);
        wrapper.add(contentPanel, BorderLayout.CENTER);

        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    // ================= TABLE =================
    // Removed - integrated into dashboard sections above

    // ================= SCAN =================

    private void runAnalysis() {
        if (pathField == null || pathField.getText().isEmpty() || pathField.getText().equals("Select folder...")) {
            JOptionPane.showMessageDialog(this, "Please select a folder first", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File dir = new File(pathField.getText().trim());
        if (!dir.exists()) {
            JOptionPane.showMessageDialog(this, "Invalid directory", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        errorTableModel.setRowCount(0);
        statusLabel.setText("Analyzing...");
        fileCountLabel.setText("Files: 0");
        errorCountLabel.setText("Errors: 0");
        warningCountLabel.setText("Warnings: 0");

        SwingWorker<Void, Object[]> worker = new SwingWorker<Void, Object[]>() {

            int fileCount = 0;
            int errorCount = 0;
            int warningCount = 0;
            final List<Object[]> errors = new ArrayList<>();

            protected Void doInBackground() {
                scan(dir);
                return null;
            }

            void scan(File f) {
                File[] list = f.listFiles();
                if (list == null) return;

                for (File file : list) {
                    if (file.isDirectory()) {
                        scan(file);
                    } else if (file.getName().endsWith(".java")) {
                        fileCount++;
                        publish(new Object[]{
                                file.getName(),
                                "Java Source",
                                file.length()
                        });

                        // Check for errors in the file
                        analyzeJavaFile(file);
                    }
                }
            }

            private void analyzeJavaFile(File file) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    String line;
                    int lineNumber = 0;
                    while ((line = reader.readLine()) != null) {
                        lineNumber++;
                        // Check for common Java errors
                        if (line.contains("public static void main") && !line.contains("String[]")) {
                            errorCount++;
                            errors.add(new Object[]{
                                    file.getName(),
                                    "ERROR",
                                    "Invalid main method signature at line " + lineNumber
                            });
                        }
                        if (line.contains("import") && line.contains(".*;")) {
                            warningCount++;
                        }
                    }
                } catch (IOException e) {
                    errorCount++;
                    errors.add(new Object[]{
                            file.getName(),
                            "ERROR",
                            "Cannot read file: " + e.getMessage()
                    });
                }
            }

            protected void process(List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    tableModel.addRow(row);
                }
                fileCountLabel.setText("Files: " + fileCount);
                errorCountLabel.setText("Errors: " + errorCount);
                warningCountLabel.setText("Warnings: " + warningCount);
            }

            protected void done() {
                // Add errors to error table
                for (Object[] error : errors) {
                    errorTableModel.addRow(error);
                }

                String errorMsg = errorCount > 0 ? " (" + errorCount + " issues found)" : " (No issues found)";
                statusLabel.setText("Analysis complete - " + fileCount + " Java files" + errorMsg);

                if (errorCount > 0 || fileCount > 0) {
                    JOptionPane.showMessageDialog(UltimateEnterpriseAnalyzer.this,
                        "Analysis Results:\n\n" +
                        "Java Files: " + fileCount + "\n" +
                        "Errors: " + errorCount + "\n" +
                        "Warnings: " + warningCount,
                        "Analysis Complete",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        };

        worker.execute();
    }

    // ================= MAIN =================

    @SuppressWarnings("unused")
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UltimateEnterpriseAnalyzer frame = new UltimateEnterpriseAnalyzer();
            frame.setVisible(true);
        });
    }
}