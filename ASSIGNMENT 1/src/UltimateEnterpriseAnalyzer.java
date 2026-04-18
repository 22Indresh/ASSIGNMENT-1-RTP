import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class UltimateEnterpriseAnalyzer extends JFrame {

    // ===== COLORS =====
    private final Color bgApp = new Color(248, 250, 252);
    private final Color bgPanel = new Color(241, 245, 249);
    private final Color brandPrimary = new Color(99, 102, 241);
    private final Color textPrimary = new Color(15, 23, 42);
    private final Color borderDim = new Color(203, 213, 225);

    // ===== UI =====
    private final JPanel mainContentPanel;
    private final CardLayout cardLayout;
    private final List<NavButton> navButtons = new ArrayList<>();

    private JTextField pathField;
    private DefaultTableModel tableModel;
    private JTable dataTable;
    private JLabel statusLabel;
    private JButton analyzeBtn;

    public UltimateEnterpriseAnalyzer() {
        setTitle("Nexus Codebase Analyzer");
        setSize(1200, 800);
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
        sidebar.setPreferredSize(new Dimension(250, 0));
        sidebar.setBackground(bgApp);

        sidebar.add(createNavButton("Dashboard", true));
        sidebar.add(createNavButton("Explorer", false));
        sidebar.add(createNavButton("Config", false));

        return sidebar;
    }

    private JButton createNavButton(String title, boolean active) {
        JButton btn = new JButton(title);

        btn.addActionListener(e -> {
            cardLayout.show(mainContentPanel, title);
        });

        return btn;
    }

    // ================= DASHBOARD =================

    private JPanel buildDashboardView() {
        JPanel panel = new JPanel(new BorderLayout());

        pathField = new JTextField("Select folder...");

        analyzeBtn = new JButton("Scan");
        analyzeBtn.addActionListener(e -> runAnalysis());

        JPanel top = new JPanel(new BorderLayout());
        top.add(pathField, BorderLayout.CENTER);
        top.add(analyzeBtn, BorderLayout.EAST);

        panel.add(top, BorderLayout.NORTH);
        panel.add(createTable(), BorderLayout.CENTER);

        statusLabel = new JLabel("Ready");
        panel.add(statusLabel, BorderLayout.SOUTH);

        return panel;
    }

    // ================= DRAG & DROP =================

    private JPanel buildDragAndDropView() {
        JPanel panel = new JPanel(new GridBagLayout());

        JPanel dropZone = new JPanel();
        dropZone.setPreferredSize(new Dimension(500, 300));
        dropZone.setBackground(bgPanel);

        JLabel label = new JLabel("Drop Folder Here");
        dropZone.add(label);

        dropZone.setDropTarget(new DropTarget() {
            public void drop(DropTargetDropEvent dtde) {
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);

                    List<File> files = (List<File>) dtde.getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);

                    if (!files.isEmpty()) {
                        File f = files.get(0);

                        File dir = f.isDirectory() ? f : f.getParentFile();

                        pathField.setText(dir.getAbsolutePath());

                        cardLayout.show(mainContentPanel, "Dashboard");

                        runAnalysis();
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(this.getComponent(), "Drop failed");
                }
            }
        });

        panel.add(dropZone);
        return panel;
    }

    // ================= PLACEHOLDER =================

    private JPanel buildPlaceholderView() {
        JPanel panel = new JPanel();
        panel.add(new JLabel("Configuration Page"));
        return panel;
    }

    // ================= TABLE =================

    private JPanel createTable() {
        tableModel = new DefaultTableModel(
                new String[]{"File", "Type", "Size"}, 0
        );

        dataTable = new JTable(tableModel);

        return new JPanel(new BorderLayout()) {{
            add(new JScrollPane(dataTable), BorderLayout.CENTER);
        }};
    }

    // ================= SCAN =================

    private void runAnalysis() {
        if (pathField == null || pathField.getText().isEmpty()) return;

        File dir = new File(pathField.getText().trim());
        if (!dir.exists()) {
            JOptionPane.showMessageDialog(this, "Invalid directory");
            return;
        }

        tableModel.setRowCount(0);

        SwingWorker<Void, Object[]> worker = new SwingWorker<Void, Object[]>() {

            protected Void doInBackground() {
                scan(dir);
                return null;
            }

            void scan(File f) {
                File[] list = f.listFiles();
                if (list == null) return;

                for (File file : list) {
                    if (file.isDirectory()) scan(file);
                    else if (file.getName().endsWith(".java")) {

                        publish(new Object[]{
                                file.getName(),
                                "Java",
                                file.length()
                        });
                    }
                }
            }

            protected void process(List<Object[]> chunks) {
                for (Object[] row : chunks) {
                    tableModel.addRow(row);
                }
            }

            protected void done() {
                statusLabel.setText("Scan Complete");
            }
        };

        worker.execute();
    }

    // ================= MAIN =================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new UltimateEnterpriseAnalyzer().setVisible(true));
    }

    // ================= NAV BUTTON =================

    class NavButton extends JButton {
        NavButton(String t, boolean a) {
            super(t);
        }
    }
}