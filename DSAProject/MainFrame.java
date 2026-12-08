package com.example.DSAProject;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * RescueRoute Main GUI Frame
 * Clean, user-friendly presentation layer powered silently by custom data structures
 * (MinHeap, CustomHashTable, PickupQueue, ActionStack, MergeSort, LinearSearch)
 * with automatic background cloud synchronization and startup restore.
 *
 * @author MUHAMMAD RAYYAN
 */
public class MainFrame extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(MainFrame.class.getName());

    // Cooldown after an organization receives food (90 seconds for live demo)
    private static final long ORG_COOLDOWN_SECONDS = 90;

    // Firebase Realtime Database endpoint for automatic background persistence
    private static final String FIREBASE_DB_URL = "https://rescueroute-e5bed-default-rtdb.firebaseio.com";

    // =========================================================================
    // BACKEND DATA STRUCTURES & COLLECTIONS (Invisible to End-User UI)
    // =========================================================================
    private final MinHeap expiryMinHeap = new MinHeap(MinHeap.MAX_STORAGE_CAPACITY);
    private final CustomHashTable organizationHashTable = new CustomHashTable(31);
    private final CustomHashTable idRegistryHashTable = new CustomHashTable(67);
    private final PickupQueue pickupEmployeeQueue = new PickupQueue();
    private final ActionStack allocationUndoStack = new ActionStack(100);
    private final MergeSort mergeSorter = new MergeSort();
    private final LinearSearch linearSearcher = new LinearSearch();

    private final List<Donation> allDonations = new ArrayList<>();
    private final List<Organization> allOrganizations = new ArrayList<>();
    private final List<FoodRequest> allRequests = new ArrayList<>();
    private final List<Allocation> allAllocations = new ArrayList<>();

    private boolean sortDonationsByQuantity = false;
    private String activeNavKey = "pnlDashboard";

    // Extra UI Controls (Clean User-Friendly Labels)
    private JButton btnAddOrg;
    private JButton btnVerifyOrg;
    private JButton btnRemoveOrg;
    private JButton btnConfirmPickup;
    private JButton btnSortDonations;
    private JButton btnUndoAllocation;
    private JButton btnQuickAddDash;
    private JTextField txtGlobalSearch;
    private JLabel lblRiderQueueStatus;
    private FulfillmentGaugePanel gaugePanel;

    // Donezo-Inspired Modern Palette
    private static final Color SIDEBAR_DARK = new Color(21, 56, 47);
    private static final Color SIDEBAR_ACTIVE = new Color(32, 82, 69);
    private static final Color EMERALD = new Color(26, 118, 82);
    private static final Color EMERALD_LIGHT = new Color(46, 152, 108);
    private static final Color EMERALD_HOVER = new Color(20, 96, 66);
    private static final Color CANVAS_BG = new Color(245, 247, 246);
    private static final Color CARD_BORDER = new Color(230, 235, 232);
    private static final Color TEXT_DARK = new Color(28, 43, 38);
    private static final Color TEXT_MUTED = new Color(115, 128, 123);
    private static final Color CORAL = new Color(205, 82, 74);
    private static final Color AMBER = new Color(217, 130, 43);

    public MainFrame() {
        initComponents();
        upgradeVisualTheme();
        applyModernBentoLayouts();
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);

        showPanel("pnlDashboard");

        styleTable(tblDonations, 36, 8);
        styleTable(tblOrganizations, 36, 4);
        styleTable(tblRecentDonations, 34, 6);
        styleTable(tblRequests, 36, 4);
        styleTable(tblAllocationRecords, 36, 4);
        styleTable(tblReports, 36, -1);

        FirebaseService.setDatabaseUrl(FIREBASE_DB_URL);
        if (FirebaseService.loadAllData(allDonations, allOrganizations, allRequests, allAllocations)) {
            rebuildDataStructuresFromLoadedLists();
        } else {
            seedInitialData();
        }

        // Preserve original logo rendering cleanly
        if (lblLogo.getIcon() instanceof ImageIcon original && original.getIconHeight() > 0) {
            int h = 40;
            int w = original.getIconWidth() * h / original.getIconHeight();
            Image scaled = original.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
            lblLogo.setIcon(new ImageIcon(scaled));
            lblLogo.setText("");
        } else {
            lblLogo.setText("  RescueRoute");
            lblLogo.setForeground(Color.WHITE);
            lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        }

        refreshAllViews();
    }

    private ImageIcon safeIcon(String path) {
        URL url = getClass().getResource(path);
        return url != null ? new ImageIcon(url) : new ImageIcon();
    }

    // =========================================================================
    // CUSTOM UI COMPONENTS (Bento Cards, Hero Gradient Card, Gauge, Pill Badges)
    // =========================================================================
    private static class BentoCard extends JPanel {
        private final int radius;
        private final boolean heroGradient;

        public BentoCard(int radius, boolean heroGradient) {
            this.radius = radius;
            this.heroGradient = heroGradient;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (heroGradient) {
                GradientPaint gp = new GradientPaint(0, 0, new Color(22, 74, 58), getWidth(), getHeight(), new Color(39, 138, 96));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            } else {
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.setColor(CARD_BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RoundedButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final Color borderColor;
        private final int radius;

        public RoundedButton(String text, Color baseColor, Color hoverColor, Color textColor, Color borderColor, int radius) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = hoverColor;
            this.borderColor = borderColor;
            this.radius = radius;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (getModel().isPressed()) {
                g2.setColor(hoverColor.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(hoverColor);
            } else {
                g2.setColor(baseColor);
            }
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class FulfillmentGaugePanel extends JPanel {
        private int percentage = 0;
        private int storageUsed = 0;
        private int storageMax = 20;
        private int ridersReady = 5;
        private int ridersMax = 5;

        public FulfillmentGaugePanel() {
            setOpaque(false);
        }

        public void updateMetrics(int pct, int stUsed, int stMax, int rReady, int rMax) {
            this.percentage = Math.max(0, Math.min(100, pct));
            this.storageUsed = stUsed;
            this.storageMax = stMax;
            this.ridersReady = rReady;
            this.ridersMax = rMax;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int arcSize = Math.min(w - 50, 175);
            int x = (w - arcSize) / 2;
            int y = 16;

            // Background track arc
            g2.setStroke(new BasicStroke(18f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(new Color(232, 238, 235));
            g2.draw(new Arc2D.Double(x, y, arcSize, arcSize, 0, 180, Arc2D.OPEN));

            // Active emerald progress arc
            int sweep = (int) Math.round(180.0 * percentage / 100.0);
            g2.setColor(EMERALD);
            g2.draw(new Arc2D.Double(x, y, arcSize, arcSize, 180 - sweep, sweep, Arc2D.OPEN));

            // Center Percentage Text
            g2.setColor(TEXT_DARK);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 28));
            String pctText = percentage + "%";
            int textW = g2.getFontMetrics().stringWidth(pctText);
            g2.drawString(pctText, (w - textW) / 2, y + arcSize / 2 + 8);

            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            String sub = "Delivery Completion";
            int subW = g2.getFontMetrics().stringWidth(sub);
            g2.drawString(sub, (w - subW) / 2, y + arcSize / 2 + 28);

            // Bottom mini capacity bars
            int barY = y + arcSize / 2 + 54;
            int barW = w - 36;
            drawMiniBar(g2, 18, barY, barW, "Cold Storage Capacity", storageUsed + " / " + storageMax + " batches",
                    storageMax == 0 ? 0 : (double) storageUsed / storageMax, EMERALD);
            drawMiniBar(g2, 18, barY + 46, barW, "Pickup Riders Available", ridersReady + " / " + ridersMax + " ready",
                    ridersMax == 0 ? 0 : (double) ridersReady / ridersMax, EMERALD_LIGHT);

            g2.dispose();
        }

        private void drawMiniBar(Graphics2D g2, int x, int y, int w, String label, String rightVal, double ratio, Color fill) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
            g2.setColor(TEXT_DARK);
            g2.drawString(label, x, y);

            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.setColor(TEXT_MUTED);
            int rw = g2.getFontMetrics().stringWidth(rightVal);
            g2.drawString(rightVal, x + w - rw, y);

            g2.setColor(new Color(234, 239, 236));
            g2.fillRoundRect(x, y + 7, w, 8, 8, 8);
            g2.setColor(fill);
            g2.fillRoundRect(x, y + 7, (int) Math.round(w * Math.max(0, Math.min(1, ratio))), 8, 8, 8);
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            String text = value == null ? "" : value.toString();
            lbl.setHorizontalAlignment(SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (!isSelected) {
                if (text.equalsIgnoreCase("Available") || text.equalsIgnoreCase("Verified") || text.equalsIgnoreCase("Completed")) {
                    lbl.setBackground(new Color(222, 244, 231));
                    lbl.setForeground(new Color(21, 102, 54));
                } else if (text.equalsIgnoreCase("Pending Pickup") || text.equalsIgnoreCase("Pending")
                        || text.equalsIgnoreCase("Dispatched") || text.startsWith("Cooldown")) {
                    lbl.setBackground(new Color(254, 243, 199));
                    lbl.setForeground(new Color(146, 64, 14));
                } else if (text.equalsIgnoreCase("Expired") || text.equalsIgnoreCase("Unverified") || text.equalsIgnoreCase("Rejected")) {
                    lbl.setBackground(new Color(254, 226, 226));
                    lbl.setForeground(new Color(153, 27, 27));
                } else {
                    lbl.setBackground(new Color(230, 236, 233));
                    lbl.setForeground(TEXT_DARK);
                }
            }
            return lbl;
        }
    }

    private void upgradeVisualTheme() {
        pnlSidebar.setBackground(SIDEBAR_DARK);
        JButton[] navButtons = {btnDashboard, btnDonations, btnOrganizations, btnRequests, btnAllocations, btnReports};
        for (JButton b : navButtons) {
            b.setFont(new Font("Segoe UI", Font.BOLD, 15));
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.setIconTextGap(12);
            b.setFocusPainted(false);
            b.setBorderPainted(false);
            b.setContentAreaFilled(true);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        updateSidebarHighlight("pnlDashboard");

        btnQuickAddDash = new RoundedButton("+ Add Donation", EMERALD, EMERALD_HOVER, Color.WHITE, null, 20);
        btnQuickAddDash.addActionListener(e -> openAddDonationDialog());

        btnRefreshDonations = new RoundedButton("Refresh", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);
        btnAddDonation = new RoundedButton("+ Add Donation", EMERALD, EMERALD_HOVER, Color.WHITE, null, 18);
        btnConfirmPickup = new RoundedButton("Confirm Pickup", new Color(26, 104, 128), new Color(20, 84, 104), Color.WHITE, null, 18);
        btnConfirmPickup.addActionListener(e -> confirmSelectedDonationPickup());

        btnSortDonations = new RoundedButton("Sort: Earliest Expiry", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);
        btnSortDonations.addActionListener(e -> {
            sortDonationsByQuantity = !sortDonationsByQuantity;
            btnSortDonations.setText(sortDonationsByQuantity ? "Sort: Highest Quantity" : "Sort: Earliest Expiry");
            refreshDonationsTable();
        });

        btnViewOrgDetails1 = new RoundedButton("Search", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);
        btnAddOrg = new RoundedButton("+ Register Organization", EMERALD, EMERALD_HOVER, Color.WHITE, null, 18);
        btnAddOrg.addActionListener(e -> openAddOrganizationDialog());

        btnVerifyOrg = new RoundedButton("Verify Credentials", new Color(26, 104, 128), new Color(20, 84, 104), Color.WHITE, null, 18);
        btnVerifyOrg.addActionListener(e -> verifySelectedOrganization());

        btnRemoveOrg = new RoundedButton("Remove", CORAL, new Color(178, 66, 58), Color.WHITE, null, 18);
        btnRemoveOrg.addActionListener(e -> removeSelectedOrganization());

        btnRefreshRequests = new RoundedButton("Refresh", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);
        btnNewRequest = new RoundedButton("+ New Food Request", EMERALD, EMERALD_HOVER, Color.WHITE, null, 18);

        btnRefreshAllocations = new RoundedButton("Refresh", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);
        btnNewAllocation = new RoundedButton("+ Allocate Food", EMERALD, EMERALD_HOVER, Color.WHITE, null, 18);
        btnMarkDispatched = new RoundedButton("Mark Dispatched", SIDEBAR_DARK, SIDEBAR_ACTIVE, Color.WHITE, null, 18);
        btnConfirmReceipt = new RoundedButton("Confirm Delivery", EMERALD, EMERALD_HOVER, Color.WHITE, null, 18);
        btnUndoAllocation = new RoundedButton("Undo Last Allocation", Color.WHITE, new Color(254, 243, 199), AMBER, new Color(245, 208, 155), 18);
        btnUndoAllocation.addActionListener(e -> undoLastAllocationFromStack());

        btnGenerateReport = new RoundedButton("Refresh Summary", Color.WHITE, new Color(238, 242, 240), TEXT_DARK, CARD_BORDER, 18);

        lblRiderQueueStatus = new JLabel("5 of 5 Pickup Riders Ready");
        lblRiderQueueStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRiderQueueStatus.setForeground(EMERALD);

        btnRefreshDonations.addActionListener(this::btnRefreshDonationsActionPerformed);
        btnAddDonation.addActionListener(this::btnAddDonationActionPerformed);
        btnViewOrgDetails1.addActionListener(this::btnViewOrgDetails1ActionPerformed);
        btnRefreshRequests.addActionListener(this::btnRefreshRequestsActionPerformed);
        btnNewRequest.addActionListener(this::btnNewRequestActionPerformed);
        btnRefreshAllocations.addActionListener(this::btnRefreshAllocationsActionPerformed);
        btnNewAllocation.addActionListener(this::btnNewAllocationActionPerformed);
        btnMarkDispatched.addActionListener(this::btnMarkDispatchedActionPerformed);
        btnConfirmReceipt.addActionListener(this::btnConfirmReceiptActionPerformed);
        btnGenerateReport.addActionListener(this::btnGenerateReportActionPerformed);
    }

    private void updateSidebarHighlight(String cardName) {
        this.activeNavKey = cardName;
        JButton[] buttons = {btnDashboard, btnDonations, btnOrganizations, btnRequests, btnAllocations, btnReports};
        String[] keys = {"pnlDashboard", "pnlDonations", "pnlOrganizations", "pnlRequests", "pnlAllocations", "pnlReports"};

        for (int i = 0; i < buttons.length; i++) {
            boolean active = keys[i].equals(cardName);
            buttons[i].setBackground(active ? SIDEBAR_ACTIVE : SIDEBAR_DARK);
            buttons[i].setForeground(active ? Color.WHITE : new Color(205, 220, 214));
            buttons[i].setBorder(active
                    ? BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 0, 0, new Color(94, 214, 158)),
                    new EmptyBorder(8, 14, 8, 12))
                    : new EmptyBorder(8, 18, 8, 12));
        }
    }

    // =========================================================================
    // DONEZO-INSPIRED BENTO LAYOUTS
    // =========================================================================
    private void applyModernBentoLayouts() {
        pnlMain.removeAll();
        pnlMain.setBackground(CANVAS_BG);
        pnlMain.setLayout(new CardLayout());
        pnlMain.add(pnlDashboard, "pnlDashboard");
        pnlMain.add(pnlDonations, "pnlDonations");
        pnlMain.add(pnlOrganizations, "pnlOrganizations");
        pnlMain.add(pnlRequests, "pnlRequests");
        pnlMain.add(pnlAllocations, "pnlAllocations");
        pnlMain.add(pnlReports, "pnlReports");

        BentoCard heroDonationsCard = buildHeroDashCard(lblDonationTitle, "Total Donations", lblDonationCount, lblDonationDescription, "Food batches logged");
        BentoCard orgDashCard = buildWhiteDashCard(lblOrganizationsTitle, "Partner Organizations", lblOrganizationCount, lblOrganizationDescription, "Verified & registered charities", EMERALD);
        BentoCard reqDashCard = buildWhiteDashCard(lblRequestTitle, "Pending Requests", lblRequestCount, lblRequestDescription, "Awaiting food allocation", AMBER);
        BentoCard allocDashCard = buildWhiteDashCard(lblAllocationTitle, "Completed Deliveries", lblAllocationCount, lblAllocationDescription, "Successfully distributed", EMERALD);

        JPanel dashCardsRow = new JPanel(new GridLayout(1, 4, 18, 0));
        dashCardsRow.setOpaque(false);
        dashCardsRow.add(heroDonationsCard);
        dashCardsRow.add(orgDashCard);
        dashCardsRow.add(reqDashCard);
        dashCardsRow.add(allocDashCard);

        pnlStatistics.removeAll();
        pnlStatistics.setOpaque(false);
        pnlStatistics.setLayout(new BorderLayout());
        pnlStatistics.add(dashCardsRow, BorderLayout.CENTER);

        makeEqualFourCardRow(jPanel1, pnlTotalDonations, pnlAvailableDonations, pnlAllocatedDonations, pnlExpiredDonations);
        makeEqualFourCardRow(pnlRequestStatistics, pnlTotalRequests, pnlPendingRequests, pnlApprovedRequests, pnlRejectedRequests);
        makeEqualFourCardRow(pnlAllocationStatistics, pnlTotalAllocations, pnlPendingAllocations, pnlCompletedAllocations, pnlFoodDistributed);
        makeEqualFourCardRow(pnlReportStatistics, pnlRepTotalDonations, pnlRepDistributed, pnlRepPendingAlloc, pnlRepFulfillmentRate);

        tblDonations.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Donation ID", "Food Name", "Category", "Remaining Qty", "Unit", "Expiry Date", "Donor", "Assigned Rider", "Status"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        tblOrganizations.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Organization ID", "Organization Name", "Registration No", "Address & Contact", "Eligibility Status"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });

        rebuildDonationsFilterBar();
        rebuildOrganizationsFilterBar();
        rebuildRequestsFilterBar();
        rebuildAllocationsFilterBar();
        rebuildReportsFilterBar();

        makeBentoTableCard(pnlRecentDonations, lblRecentDonations, jScrollPane1);
        makeBentoTableCard(pnlDonationRecords, lblDonationRecords, JDonationRecords);
        makeBentoTableCard(pnlRequestRecords, lblRequestRecords, jScrollPane2);
        makeBentoTableCard(pnlAllocationRecords, lblAllocationRecords, JAllocationRecords);
        makeBentoTableCard(pnlReportRecords, lblReportRecords, jScrollPaneReports);

        JPanel orgHeader = new JPanel(new GridLayout(2, 1, 0, 2));
        orgHeader.setOpaque(false);
        orgHeader.add(lblOrgSearchTitle1);
        orgHeader.add(lblOrgTableDescription);

        pnlOrgTable.removeAll();
        pnlOrgTable.setBackground(Color.WHITE);
        pnlOrgTable.setLayout(new BorderLayout(0, 10));
        pnlOrgTable.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        pnlOrgTable.add(orgHeader, BorderLayout.NORTH);
        pnlOrgTable.add(scrlOrganizations, BorderLayout.CENTER);

        buildDonezoDashboardLayout();
        buildStandardModuleLayout(pnlDonations, lblDonationsTitle, lblDonationsSubtitle, jPanel1, pnlDonationFilters, pnlDonationRecords);
        buildOrganizationsPageLayout();
        buildStandardModuleLayout(pnlRequests, lblRequestsTitle, lblRequestsSubtitle, pnlRequestStatistics, pnlRequestFilters, pnlRequestRecords);
        buildStandardModuleLayout(pnlAllocations, lblAllocation, lblAllocationSubtitle, pnlAllocationStatistics, pnlAllocationFilters, pnlAllocationRecords);
        buildStandardModuleLayout(pnlReports, lblReportsTitle, lblReportsSubtitle, pnlReportStatistics, pnlReportFilters, pnlReportRecords);
    }

    private BentoCard buildHeroDashCard(JLabel titleLbl, String titleText, JLabel countLbl, JLabel descLbl, String descText) {
        BentoCard card = new BentoCard(20, true);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        titleLbl.setText(titleText);
        titleLbl.setForeground(new Color(220, 242, 232));
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel badge = new JLabel("↗", SwingConstants.CENTER);
        badge.setPreferredSize(new Dimension(28, 28));
        badge.setOpaque(true);
        badge.setBackground(Color.WHITE);
        badge.setForeground(SIDEBAR_DARK);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 14));

        top.add(titleLbl, BorderLayout.WEST);
        top.add(badge, BorderLayout.EAST);

        countLbl.setText("0");
        countLbl.setForeground(Color.WHITE);
        countLbl.setFont(new Font("Segoe UI", Font.BOLD, 34));

        descLbl.setText("▲ " + descText);
        descLbl.setForeground(new Color(187, 235, 213));
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        card.add(top, BorderLayout.NORTH);
        card.add(countLbl, BorderLayout.CENTER);
        card.add(descLbl, BorderLayout.SOUTH);
        return card;
    }

    private BentoCard buildWhiteDashCard(JLabel titleLbl, String titleText, JLabel countLbl, JLabel descLbl, String descText, Color accentColor) {
        BentoCard card = new BentoCard(20, false);
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        titleLbl.setText(titleText);
        titleLbl.setForeground(TEXT_DARK);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel dot = new JLabel("●", SwingConstants.CENTER);
        dot.setForeground(accentColor);
        dot.setFont(new Font("Segoe UI", Font.BOLD, 14));

        top.add(titleLbl, BorderLayout.WEST);
        top.add(dot, BorderLayout.EAST);

        countLbl.setText("0");
        countLbl.setForeground(TEXT_DARK);
        countLbl.setFont(new Font("Segoe UI", Font.BOLD, 34));

        descLbl.setText(descText);
        descLbl.setForeground(TEXT_MUTED);
        descLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        card.add(top, BorderLayout.NORTH);
        card.add(countLbl, BorderLayout.CENTER);
        card.add(descLbl, BorderLayout.SOUTH);
        return card;
    }

    private void buildDonezoDashboardLayout() {
        pnlDashboard.removeAll();
        pnlDashboard.setBackground(CANVAS_BG);
        pnlDashboard.setLayout(new BorderLayout(0, 18));
        pnlDashboard.setBorder(new EmptyBorder(18, 24, 22, 24));

        BentoCard topUtilityBar = new BentoCard(18, false);
        topUtilityBar.setLayout(new BorderLayout(16, 0));
        topUtilityBar.setBorder(new EmptyBorder(10, 16, 10, 16));

        txtGlobalSearch = new JTextField();
        txtGlobalSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        txtGlobalSearch.setBackground(CANVAS_BG);
        txtGlobalSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtGlobalSearch.setToolTipText("Quick search food items or donors...");
        txtGlobalSearch.addActionListener(e -> {
            txtSearchDonation.setText(txtGlobalSearch.getText());
            refreshDonationsTable();
            showPanel("pnlDonations");
        });

        JPanel searchLeft = new JPanel(new BorderLayout(8, 0));
        searchLeft.setOpaque(false);
        JLabel lblSearchHint = new JLabel("Quick Find:");
        lblSearchHint.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSearchHint.setForeground(TEXT_MUTED);
        txtGlobalSearch.setPreferredSize(new Dimension(280, 34));
        searchLeft.add(lblSearchHint, BorderLayout.WEST);
        searchLeft.add(txtGlobalSearch, BorderLayout.CENTER);

        JPanel profileRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        profileRight.setOpaque(false);
        profileRight.add(lblRiderQueueStatus);

        JPanel adminChip = new JPanel(new GridLayout(2, 1));
        adminChip.setOpaque(false);
        lblAdmin.setText("Muhammad Rayyan");
        lblAdmin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblAdmin.setForeground(TEXT_DARK);
        JLabel lblRole = new JLabel("Operations Administrator");
        lblRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblRole.setForeground(TEXT_MUTED);
        adminChip.add(lblAdmin);
        adminChip.add(lblRole);
        profileRight.add(adminChip);

        topUtilityBar.add(searchLeft, BorderLayout.WEST);
        topUtilityBar.add(profileRight, BorderLayout.EAST);

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JPanel titleTexts = new JPanel(new GridLayout(2, 1, 0, 2));
        titleTexts.setOpaque(false);
        lblPageTitle.setText("Dashboard");
        lblPageTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblPageTitle.setForeground(TEXT_DARK);
        lblWelcome.setText("Plan, prioritize, and track surplus food rescue operations in real time.");
        lblWelcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblWelcome.setForeground(TEXT_MUTED);
        titleTexts.add(lblPageTitle);
        titleTexts.add(lblWelcome);

        JPanel titleActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        titleActions.setOpaque(false);
        btnQuickAddDash.setPreferredSize(new Dimension(145, 38));
        titleActions.add(btnQuickAddDash);

        titleRow.add(titleTexts, BorderLayout.WEST);
        titleRow.add(titleActions, BorderLayout.EAST);

        JPanel upperStack = new JPanel(new BorderLayout(0, 16));
        upperStack.setOpaque(false);
        upperStack.add(topUtilityBar, BorderLayout.NORTH);
        upperStack.add(titleRow, BorderLayout.CENTER);
        pnlStatistics.setPreferredSize(new Dimension(100, 145));
        upperStack.add(pnlStatistics, BorderLayout.SOUTH);

        JPanel lowerSplit = new JPanel(new BorderLayout(18, 0));
        lowerSplit.setOpaque(false);

        BentoCard gaugeCard = new BentoCard(20, false);
        gaugeCard.setLayout(new BorderLayout(0, 8));
        gaugeCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        gaugeCard.setPreferredSize(new Dimension(320, 260));
        JLabel lblGaugeTitle = new JLabel("Operations & Capacity");
        lblGaugeTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGaugeTitle.setForeground(TEXT_DARK);
        gaugePanel = new FulfillmentGaugePanel();
        gaugeCard.add(lblGaugeTitle, BorderLayout.NORTH);
        gaugeCard.add(gaugePanel, BorderLayout.CENTER);

        lowerSplit.add(pnlRecentDonations, BorderLayout.CENTER);
        lowerSplit.add(gaugeCard, BorderLayout.EAST);

        pnlDashboard.add(upperStack, BorderLayout.NORTH);
        pnlDashboard.add(lowerSplit, BorderLayout.CENTER);
    }

    private void rebuildDonationsFilterBar() {
        pnlDonationFilters.removeAll();
        pnlDonationFilters.setBackground(Color.WHITE);
        pnlDonationFilters.setLayout(new BorderLayout(12, 0));
        pnlDonationFilters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        cmbDonationStatus.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"All Statuses", "Pending Pickup", "Available", "Allocated", "Expired"}));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        cmbDonationStatus.setPreferredSize(new Dimension(140, 36));
        btnSortDonations.setPreferredSize(new Dimension(160, 36));
        btnRefreshDonations.setPreferredSize(new Dimension(90, 36));
        btnConfirmPickup.setPreferredSize(new Dimension(135, 36));
        btnAddDonation.setPreferredSize(new Dimension(140, 36));

        rightBtns.add(cmbDonationStatus);
        rightBtns.add(btnSortDonations);
        rightBtns.add(btnRefreshDonations);
        rightBtns.add(btnConfirmPickup);
        rightBtns.add(btnAddDonation);

        pnlDonationFilters.add(txtSearchDonation, BorderLayout.CENTER);
        pnlDonationFilters.add(rightBtns, BorderLayout.EAST);
    }

    private void rebuildOrganizationsFilterBar() {
        pnlOrgSearch.removeAll();
        pnlOrgSearch.setBackground(Color.WHITE);
        pnlOrgSearch.setLayout(new BorderLayout(12, 8));
        pnlOrgSearch.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        btnViewOrgDetails1.setPreferredSize(new Dimension(95, 36));
        btnAddOrg.setPreferredSize(new Dimension(175, 36));
        btnVerifyOrg.setPreferredSize(new Dimension(150, 36));
        btnRemoveOrg.setPreferredSize(new Dimension(95, 36));

        rightBtns.add(btnViewOrgDetails1);
        rightBtns.add(btnAddOrg);
        rightBtns.add(btnVerifyOrg);
        rightBtns.add(btnRemoveOrg);

        pnlOrgSearch.add(lblOrgSearchTitle, BorderLayout.NORTH);
        pnlOrgSearch.add(txtSearchOrganization, BorderLayout.CENTER);
        pnlOrgSearch.add(rightBtns, BorderLayout.EAST);
    }

    private void rebuildRequestsFilterBar() {
        pnlRequestFilters.removeAll();
        pnlRequestFilters.setBackground(Color.WHITE);
        pnlRequestFilters.setLayout(new BorderLayout(12, 0));
        pnlRequestFilters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        cmbRequestStatus.setPreferredSize(new Dimension(140, 36));
        btnRefreshRequests.setPreferredSize(new Dimension(95, 36));
        btnNewRequest.setPreferredSize(new Dimension(165, 36));

        rightBtns.add(cmbRequestStatus);
        rightBtns.add(btnRefreshRequests);
        rightBtns.add(btnNewRequest);

        pnlRequestFilters.add(txtSearchRequest, BorderLayout.CENTER);
        pnlRequestFilters.add(rightBtns, BorderLayout.EAST);
    }

    private void rebuildAllocationsFilterBar() {
        pnlAllocationFilters.removeAll();
        pnlAllocationFilters.setBackground(Color.WHITE);
        pnlAllocationFilters.setLayout(new BorderLayout(12, 0));
        pnlAllocationFilters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel rightBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightBtns.setOpaque(false);
        cmbAllocationStatus.setPreferredSize(new Dimension(125, 36));
        btnRefreshAllocations.setPreferredSize(new Dimension(85, 36));
        btnUndoAllocation.setPreferredSize(new Dimension(155, 36));
        btnNewAllocation.setPreferredSize(new Dimension(130, 36));
        btnMarkDispatched.setPreferredSize(new Dimension(135, 36));
        btnConfirmReceipt.setPreferredSize(new Dimension(135, 36));

        rightBtns.add(cmbAllocationStatus);
        rightBtns.add(btnRefreshAllocations);
        rightBtns.add(btnUndoAllocation);
        rightBtns.add(btnNewAllocation);
        rightBtns.add(btnMarkDispatched);
        rightBtns.add(btnConfirmReceipt);

        pnlAllocationFilters.add(txtSearchAllocation, BorderLayout.CENTER);
        pnlAllocationFilters.add(rightBtns, BorderLayout.EAST);
    }

    private void rebuildReportsFilterBar() {
        pnlReportFilters.removeAll();
        pnlReportFilters.setBackground(Color.WHITE);
        pnlReportFilters.setLayout(new BorderLayout(12, 0));
        pnlReportFilters.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftPanel.setOpaque(false);
        cmbReportType.setPreferredSize(new Dimension(250, 36));
        btnGenerateReport.setPreferredSize(new Dimension(150, 36));
        leftPanel.add(cmbReportType);
        leftPanel.add(btnGenerateReport);

        pnlReportFilters.add(leftPanel, BorderLayout.WEST);
    }

    private void makeEqualFourCardRow(JPanel container, JPanel c1, JPanel c2, JPanel c3, JPanel c4) {
        container.removeAll();
        container.setOpaque(false);
        container.setLayout(new GridLayout(1, 4, 18, 0));
        container.add(c1);
        container.add(c2);
        container.add(c3);
        container.add(c4);
    }

    private void makeBentoTableCard(JPanel card, JLabel titleLabel, JScrollPane scrollPane) {
        card.removeAll();
        card.setBackground(Color.WHITE);
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(16, 18, 16, 18)));
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_DARK);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(scrollPane, BorderLayout.CENTER);
    }

    private void buildOrganizationsPageLayout() {
        pnlOrganizations.removeAll();
        pnlOrganizations.setBackground(CANVAS_BG);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(pnlOrganizations);
        pnlOrganizations.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(lblOrganizations)
                                        .addComponent(lblSubheadingOrganizations)
                                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pnlOrgSearch, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(pnlOrgTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(lblOrganizations)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblSubheadingOrganizations)
                                .addGap(16, 16, 16)
                                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(pnlOrgSearch, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(pnlOrgTable, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(22, 22, 22))
        );
    }

    private void buildStandardModuleLayout(JPanel page, JLabel title, JLabel subtitle,
                                           JPanel statsRow, JPanel filterBar, JPanel recordsCard) {
        page.removeAll();
        page.setBackground(CANVAS_BG);
        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(page);
        page.setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(24, 24, 24)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(title)
                                        .addComponent(subtitle)
                                        .addComponent(statsRow, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(filterBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(recordsCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addComponent(title)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(subtitle)
                                .addGap(16, 16, 16)
                                .addComponent(statsRow, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(filterBar, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(16, 16, 16)
                                .addComponent(recordsCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(22, 22, 22))
        );
    }

    // =========================================================================
    // SEED INITIAL DATA & REBUILD DATA STRUCTURES FROM CLOUD
    // =========================================================================
    private void seedInitialData() {
        allOrganizations.clear();
        allDonations.clear();
        allRequests.clear();
        allAllocations.clear();

        Organization[] initialOrgs = {
                new Organization("ORG-01", "Al-Khidmat Foundation", "SWD-ISB-1042", "Sector G-7, Islamabad", "051-2255441", true),
                new Organization("ORG-02", "Edhi Welfare Center", "SWD-ISB-1089", "Sector H-8, Islamabad", "051-4862100", true),
                new Organization("ORG-03", "Saylani Welfare Trust", "PCP-ISB-2041", "Blue Area, Islamabad", "051-2804123", true),
                new Organization("ORG-04", "Chhipa Welfare Association", "SWD-ISB-3012", "F-10 Markaz, Islamabad", "051-2299812", true),
                new Organization("ORG-05", "Rizq Food Bank", "SECP-0098412", "I-9 Industrial Area, Islamabad", "051-4431902", true),
                new Organization("ORG-06", "Akhuwat Community Kitchen", "PCP-RWP-1187", "Satellite Town, Rawalpindi", "051-4841120", true),
                new Organization("ORG-07", "Hope Shelter Rawalpindi", "SWD-RWP-4410", "Saddar, Rawalpindi", "051-5567890", false)
        };

        for (Organization org : initialOrgs) {
            allOrganizations.add(org);
            organizationHashTable.insert(org.getOrganizationID(), org);
            idRegistryHashTable.insert(org.getOrganizationID(), org);
        }

        Donation d1 = new Donation("DON-101", "Basmati Rice Bags", "Grains & Staples", 50.0, "kg",
                LocalDate.now().plusDays(12).toString(), "Savour Foods Blue Area", "Available");
        d1.setAssignedEmployee("EMP-01 (Completed)");
        registerDonationInStorage(d1);

        Donation d2 = new Donation("DON-102", "Fresh Chicken Biryani Boxes", "Cooked Meals", 35.0, "boxes",
                LocalDate.now().plusDays(1).toString(), "Marriott Catering", "Available");
        d2.setAssignedEmployee("EMP-02 (Completed)");
        registerDonationInStorage(d2);

        Donation d3 = new Donation("DON-103", "Assorted Bakery Breads", "Bakery", 25.0, "packets",
                LocalDate.now().plusDays(3).toString(), "Tehzeeb Bakers F-7", "Pending Pickup");
        String rider = pickupEmployeeQueue.dequeue();
        if (rider != null) {
            d3.setAssignedEmployee(rider);
        }
        allDonations.add(d3);
        idRegistryHashTable.insert(d3.getDonationID(), d3);

        FoodRequest r1 = new FoodRequest("REQ-101", "ORG-01", "Al-Khidmat Foundation",
                "Cooked Meals", 25.0, LocalDate.now().toString(), 1);
        allRequests.add(r1);
        idRegistryHashTable.insert(r1.getRequestID(), r1);
    }

    private void rebuildDataStructuresFromLoadedLists() {
        for (Organization org : allOrganizations) {
            organizationHashTable.insert(org.getOrganizationID(), org);
            idRegistryHashTable.insert(org.getOrganizationID(), org);
        }
        for (Donation d : allDonations) {
            idRegistryHashTable.insert(d.getDonationID(), d);
            if ("Available".equalsIgnoreCase(d.getStatus())) {
                expiryMinHeap.insert(d);
            } else if ("Pending Pickup".equalsIgnoreCase(d.getStatus())) {
                pickupEmployeeQueue.dequeue();
            }
        }
        for (FoodRequest r : allRequests) {
            idRegistryHashTable.insert(r.getRequestID(), r);
        }
        for (Allocation a : allAllocations) {
            if (!"Completed".equalsIgnoreCase(a.getStatus())) {
                allocationUndoStack.push(a);
            }
        }
    }

    private void registerDonationInStorage(Donation d) {
        allDonations.add(d);
        idRegistryHashTable.insert(d.getDonationID(), d);
        if ("Available".equalsIgnoreCase(d.getStatus())) {
            expiryMinHeap.insert(d);
        }
    }

    private void styleTable(JTable table, int rowHeight, int statusColumnIndex) {
        table.setRowHeight(rowHeight);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(new Color(224, 240, 232));
        table.setSelectionForeground(SIDEBAR_DARK);
        table.setGridColor(new Color(236, 240, 238));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setBackground(new Color(246, 248, 247));
        table.getTableHeader().setForeground(TEXT_MUTED);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setReorderingAllowed(false);

        if (statusColumnIndex >= 0 && statusColumnIndex < table.getColumnCount()) {
            table.getColumnModel().getColumn(statusColumnIndex).setCellRenderer(new StatusBadgeRenderer());
        }
    }

    private void showPanel(String cardName) {
        updateSidebarHighlight(cardName);
        CardLayout cl = (CardLayout) pnlMain.getLayout();
        cl.show(pnlMain, cardName);
        pnlMain.revalidate();
        pnlMain.repaint();
    }

    private void refreshAllViews() {
        refreshOrganizationsTable();
        refreshDonationsTable();
        refreshRequestsTable();
        refreshAllocationsTable();
        refreshDashboard();
        refreshReports();
        lblRiderQueueStatus.setText("Riders Ready: " + pickupEmployeeQueue.getAvailableCount() + "/" + PickupQueue.MAX_EMPLOYEES
                + "   •   Storage Used: " + expiryMinHeap.getSize() + "/" + MinHeap.MAX_STORAGE_CAPACITY);
        autoSaveToCloud();
    }

    private void autoSaveToCloud() {
        List<Donation> donSnapshot = new ArrayList<>(allDonations);
        List<Organization> orgSnapshot = new ArrayList<>(allOrganizations);
        List<FoodRequest> reqSnapshot = new ArrayList<>(allRequests);
        List<Allocation> allocSnapshot = new ArrayList<>(allAllocations);

        Thread syncThread = new Thread(() -> {
            try {
                FirebaseService.syncAllData(donSnapshot, orgSnapshot, reqSnapshot, allocSnapshot);
            } catch (Exception ex) {
                logger.warning("Background cloud save skipped: " + ex.getMessage());
            }
        });
        syncThread.setDaemon(true);
        syncThread.start();
    }

    // =========================================================================
    // REFRESH TABLES
    // =========================================================================
    private void refreshOrganizationsTable() {
        DefaultTableModel model = (DefaultTableModel) tblOrganizations.getModel();
        model.setRowCount(0);

        String query = txtSearchOrganization.getText().trim().toLowerCase();
        int verifiedCount = 0;

        for (Organization org : allOrganizations) {
            if (org.isVerified()) verifiedCount++;

            boolean matches = query.isEmpty()
                    || org.getOrganizationID().toLowerCase().contains(query)
                    || org.getOrganizationName().toLowerCase().contains(query)
                    || org.getRegistrationNumber().toLowerCase().contains(query)
                    || org.getAddress().toLowerCase().contains(query);

            if (matches) {
                model.addRow(new Object[]{
                        org.getOrganizationID(),
                        org.getOrganizationName(),
                        org.getRegistrationNumber(),
                        org.getAddress() + " (" + org.getContactNumber() + ")",
                        org.getEligibilitySummary(ORG_COOLDOWN_SECONDS)
                });
            }
        }
        lblOrgStatCount.setText(String.format("%02d", allOrganizations.size()));
        lblOrgStatDescription.setText(verifiedCount + " verified partners  •  " + (allOrganizations.size() - verifiedCount) + " awaiting verification");
    }

    private void refreshDonationsTable() {
        DefaultTableModel model = (DefaultTableModel) tblDonations.getModel();
        model.setRowCount(0);

        LocalDate today = LocalDate.now();
        int total = allDonations.size();
        int available = 0;
        int allocated = 0;
        int expired = 0;

        for (Donation d : allDonations) {
            LocalDate exp = LocalDate.parse(d.getExpiryDate());
            if (exp.isBefore(today) && !"Allocated".equalsIgnoreCase(d.getStatus()) && !"Expired".equalsIgnoreCase(d.getStatus())) {
                d.setStatus("Expired");
                expiryMinHeap.removeById(d.getDonationID());
            }
            if ("Available".equalsIgnoreCase(d.getStatus())) available++;
            else if ("Allocated".equalsIgnoreCase(d.getStatus())) allocated++;
            else if ("Expired".equalsIgnoreCase(d.getStatus())) expired++;
        }

        Donation[] donationArr = allDonations.toArray(new Donation[0]);
        List<Donation> filtered = linearSearcher.searchDonationsByKeyword(donationArr, txtSearchDonation.getText());

        if (sortDonationsByQuantity) {
            Donation[] toSort = filtered.toArray(new Donation[0]);
            mergeSorter.sortByQuantityDesc(toSort);
            filtered = List.of(toSort);
        }

        String statusFilter = cmbDonationStatus.getSelectedItem() != null
                ? cmbDonationStatus.getSelectedItem().toString() : "All Statuses";

        for (Donation d : filtered) {
            if ("All Statuses".equalsIgnoreCase(statusFilter) || d.getStatus().equalsIgnoreCase(statusFilter)) {
                model.addRow(new Object[]{
                        d.getDonationID(),
                        d.getFoodName(),
                        d.getCategory(),
                        d.getQuantity(),
                        d.getUnit(),
                        d.getExpiryDate(),
                        d.getDonorName(),
                        d.getAssignedEmployee(),
                        d.getStatus()
                });
            }
        }

        lblTotalDonationsValue.setText(String.valueOf(total));
        lblAvailableDonationsValue.setText(String.valueOf(available));
        lblAllocatedDonationsValue.setText(String.valueOf(allocated));
        lblExpiredDonationsValue.setText(String.valueOf(expired));
    }

    private void refreshRequestsTable() {
        DefaultTableModel model = (DefaultTableModel) tblRequests.getModel();
        model.setRowCount(0);

        String rawQuery = txtSearchRequest.getText().trim();
        String query = rawQuery.equalsIgnoreCase("Search by request ID or organization...") ? "" : rawQuery.toLowerCase();
        String statusFilter = cmbRequestStatus.getSelectedItem() != null
                ? cmbRequestStatus.getSelectedItem().toString() : "All Statuses";

        int total = allRequests.size();
        int pending = 0;
        int approved = 0;
        int rejected = 0;

        for (FoodRequest r : allRequests) {
            String st = r.getStatus();
            if ("Pending".equalsIgnoreCase(st)) pending++;
            else if ("Approved".equalsIgnoreCase(st) || "Completed".equalsIgnoreCase(st)) approved++;
            else if ("Rejected".equalsIgnoreCase(st)) rejected++;

            boolean matchesQuery = query.isEmpty()
                    || r.getRequestID().toLowerCase().contains(query)
                    || r.getOrganizationName().toLowerCase().contains(query)
                    || r.getFoodCategory().toLowerCase().contains(query);

            boolean matchesStatus = "All Statuses".equalsIgnoreCase(statusFilter)
                    || st.equalsIgnoreCase(statusFilter);

            if (matchesQuery && matchesStatus) {
                model.addRow(new Object[]{
                        r.getRequestID(),
                        r.getOrganizationName(),
                        r.getFoodCategory(),
                        r.getRemainingQuantity() + " / " + r.getRequestedQuantity(),
                        r.getStatus(),
                        r.getRequestDate()
                });
            }
        }

        lblTotalRequestsValue.setText(String.valueOf(total));
        lblPendingRequestsValue.setText(String.valueOf(pending));
        lblApprovedRequestsValue.setText(String.valueOf(approved));
        lblRejectedRequestsValue.setText(String.valueOf(rejected));
    }

    private void refreshAllocationsTable() {
        DefaultTableModel model = (DefaultTableModel) tblAllocationRecords.getModel();
        model.setRowCount(0);

        String rawQuery = txtSearchAllocation.getText().trim();
        String query = rawQuery.equalsIgnoreCase("Search by organization or ID...") ? "" : rawQuery.toLowerCase();
        String statusFilter = cmbAllocationStatus.getSelectedItem() != null
                ? cmbAllocationStatus.getSelectedItem().toString() : "All Statuses";

        int total = allAllocations.size();
        int pending = 0;
        int completed = 0;
        double distributedQty = 0;

        for (Allocation a : allAllocations) {
            if ("Pending".equalsIgnoreCase(a.getStatus()) || "Dispatched".equalsIgnoreCase(a.getStatus())) {
                pending++;
            } else if ("Completed".equalsIgnoreCase(a.getStatus())) {
                completed++;
                distributedQty += a.getQuantity();
            }

            boolean matchesQuery = query.isEmpty()
                    || a.getAllocationID().toLowerCase().contains(query)
                    || a.getDonationID().toLowerCase().contains(query)
                    || a.getOrganizationName().toLowerCase().contains(query);

            boolean matchesStatus = "All Statuses".equalsIgnoreCase(statusFilter)
                    || a.getStatus().equalsIgnoreCase(statusFilter);

            if (matchesQuery && matchesStatus) {
                model.addRow(new Object[]{
                        a.getAllocationID(),
                        a.getDonationID(),
                        a.getOrganizationName(),
                        a.getQuantity(),
                        a.getStatus(),
                        a.getAllocationDate()
                });
            }
        }

        lblTotalValue.setText(String.valueOf(total));
        lblPendingValue.setText(String.valueOf(pending));
        lblCompletedValue.setText(String.valueOf(completed));
        lblDistributedValue.setText(String.format("%.1f", distributedQty));
    }

    private void refreshDashboard() {
        int pendingReqs = 0;
        for (FoodRequest r : allRequests) {
            if ("Pending".equalsIgnoreCase(r.getStatus())) pendingReqs++;
        }

        int completedAllocs = 0;
        for (Allocation a : allAllocations) {
            if ("Completed".equalsIgnoreCase(a.getStatus())) completedAllocs++;
        }

        lblDonationCount.setText(String.valueOf(allDonations.size()));
        lblOrganizationCount.setText(String.valueOf(allOrganizations.size()));
        lblRequestCount.setText(String.valueOf(pendingReqs));
        lblAllocationCount.setText(String.valueOf(completedAllocs));

        int rate = allAllocations.isEmpty() ? 0 : (completedAllocs * 100) / allAllocations.size();
        if (gaugePanel != null) {
            gaugePanel.updateMetrics(rate, expiryMinHeap.getSize(), MinHeap.MAX_STORAGE_CAPACITY,
                    pickupEmployeeQueue.getAvailableCount(), PickupQueue.MAX_EMPLOYEES);
        }

        DefaultTableModel recentModel = (DefaultTableModel) tblRecentDonations.getModel();
        recentModel.setRowCount(0);
        for (int i = allDonations.size() - 1; i >= 0 && recentModel.getRowCount() < 10; i--) {
            Donation d = allDonations.get(i);
            recentModel.addRow(new Object[]{
                    d.getDonationID(), d.getFoodName(), d.getCategory(),
                    d.getQuantity() + " " + d.getUnit(), d.getDonorName(), d.getExpiryDate(), d.getStatus()
            });
        }
    }

    private void refreshReports() {
        double totalDonatedQty = 0;
        double availableQty = 0;
        int expiredCount = 0;
        for (Donation d : allDonations) {
            totalDonatedQty += d.getInitialQuantity();
            if ("Available".equalsIgnoreCase(d.getStatus())) {
                availableQty += d.getQuantity();
            } else if ("Expired".equalsIgnoreCase(d.getStatus())) {
                expiredCount++;
            }
        }

        double totalRequestedQty = 0;
        int completedReqCount = 0;
        for (FoodRequest r : allRequests) {
            totalRequestedQty += r.getRequestedQuantity();
            if ("Completed".equalsIgnoreCase(r.getStatus())) completedReqCount++;
        }

        double distributedQty = 0;
        int inTransitCount = 0;
        int completedAllocCount = 0;
        for (Allocation a : allAllocations) {
            if ("Completed".equalsIgnoreCase(a.getStatus())) {
                completedAllocCount++;
                distributedQty += a.getQuantity();
            } else {
                inTransitCount++;
            }
        }

        int rate = allAllocations.isEmpty() ? 0 : (completedAllocCount * 100) / allAllocations.size();

        lblRepTotalDonationsValue.setText(String.format("%.1f", totalDonatedQty));
        lblRepDistributedValue.setText(String.format("%.1f", distributedQty));
        lblRepPendingAllocValue.setText(String.valueOf(inTransitCount));
        lblRepFulfillmentRateValue.setText(rate + "%");

        DefaultTableModel repModel = (DefaultTableModel) tblReports.getModel();
        repModel.setRowCount(0);

        String reportFilter = cmbReportType.getSelectedItem() != null
                ? cmbReportType.getSelectedItem().toString() : "All Activity Summary";

        if ("All Activity Summary".equals(reportFilter) || "Donations Breakdown".equals(reportFilter)) {
            repModel.addRow(new Object[]{
                    "Food Donations (" + expiryMinHeap.getSize() + "/" + MinHeap.MAX_STORAGE_CAPACITY + " Storage Slots)",
                    allDonations.size(),
                    String.format("%.1f units", totalDonatedQty),
                    String.format("%.1f available", availableQty),
                    expiredCount + " expired record(s)"
            });
        }
        if ("All Activity Summary".equals(reportFilter) || "Requests Breakdown".equals(reportFilter)) {
            repModel.addRow(new Object[]{
                    "Organization Requests",
                    allRequests.size(),
                    String.format("%.1f units", totalRequestedQty),
                    completedReqCount + " fulfilled",
                    (allRequests.size() - completedReqCount) + " open request(s)"
            });
        }
        if ("All Activity Summary".equals(reportFilter) || "Allocations Breakdown".equals(reportFilter)) {
            repModel.addRow(new Object[]{
                    "Food Deliveries",
                    allAllocations.size(),
                    String.format("%.1f units", distributedQty),
                    completedAllocCount + " delivered",
                    inTransitCount + " in transit / pending"
            });
        }
    }

    // =========================================================================
    // DONATION INTAKE & PICKUP CONFIRMATION
    // =========================================================================
    private void openAddDonationDialog() {
        if (expiryMinHeap.isFull()) {
            JOptionPane.showMessageDialog(this,
                    "Warehouse storage is currently full (" + MinHeap.MAX_STORAGE_CAPACITY + " active batches).\n"
                            + "Please allocate existing donations before logging new stock.",
                    "Storage Capacity Full", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (pickupEmployeeQueue.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All 5 pickup riders are currently out on active collections.\n"
                            + "Select a 'Pending Pickup' donation and click 'Confirm Pickup' once a rider returns.",
                    "All Riders Busy", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String suggestedId = "DON-" + (101 + allDonations.size());
        JTextField txtId = new JTextField(suggestedId);
        JTextField txtFoodName = new JTextField();
        JComboBox<String> cmbCategory = new JComboBox<>(new String[]{
                "Grains & Staples", "Cooked Meals", "Fresh Produce", "Dairy & Eggs", "Bakery", "Canned Goods", "Beverages"
        });
        JTextField txtQty = new JTextField();
        JComboBox<String> cmbUnit = new JComboBox<>(new String[]{"kg", "liters", "boxes", "packets", "meals"});
        JTextField txtExpiry = new JTextField(LocalDate.now().plusDays(4).toString());
        JTextField txtDonor = new JTextField();
        JLabel lblNextRider = new JLabel(pickupEmployeeQueue.peekNextAvailable());
        lblNextRider.setForeground(EMERALD);
        lblNextRider.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Donation ID:"));
        form.add(txtId);
        form.add(new JLabel("Food Name:"));
        form.add(txtFoodName);
        form.add(new JLabel("Category:"));
        form.add(cmbCategory);
        form.add(new JLabel("Quantity:"));
        form.add(txtQty);
        form.add(new JLabel("Unit:"));
        form.add(cmbUnit);
        form.add(new JLabel("Expiry Date (yyyy-MM-dd):"));
        form.add(txtExpiry);
        form.add(new JLabel("Donor Name:"));
        form.add(txtDonor);
        form.add(new JLabel("Assigned Pickup Rider:"));
        form.add(lblNextRider);

        int result = JOptionPane.showConfirmDialog(this, form, "Log New Food Donation",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String id = txtId.getText().trim();
        String food = txtFoodName.getText().trim();
        String category = cmbCategory.getSelectedItem().toString();
        String qtyText = txtQty.getText().trim();
        String unit = cmbUnit.getSelectedItem().toString();
        String expiryText = txtExpiry.getText().trim();
        String donor = txtDonor.getText().trim();

        if (id.isEmpty() || food.isEmpty() || qtyText.isEmpty() || expiryText.isEmpty() || donor.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Missing Information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (idRegistryHashTable.containsKey(id)) {
            JOptionPane.showMessageDialog(this, "This Donation ID is already in use.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double qty;
        try {
            qty = Double.parseDouble(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Quantity must be a positive number.", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate expiryDate;
        try {
            expiryDate = LocalDate.parse(expiryText);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Please enter the expiry date as yyyy-MM-dd.", "Invalid Date", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (expiryDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Cannot log food that has already expired.", "Expired Item", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String assignedRider = pickupEmployeeQueue.dequeue();
        Donation newDonation = new Donation(id, food, category, qty, unit, expiryDate.toString(), donor, "Pending Pickup");
        newDonation.setAssignedEmployee(assignedRider);

        allDonations.add(newDonation);
        idRegistryHashTable.insert(id, newDonation);

        refreshAllViews();
        JOptionPane.showMessageDialog(this,
                "Donation " + id + " logged!\nDispatched " + assignedRider + " to collect the food.");
    }

    private void confirmSelectedDonationPickup() {
        int row = tblDonations.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a 'Pending Pickup' donation row first.", "No Row Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String donId = tblDonations.getValueAt(row, 0).toString();
        Donation target = linearSearcher.searchDonationById(allDonations.toArray(new Donation[0]), donId);

        if (target == null || !"Pending Pickup".equalsIgnoreCase(target.getStatus())) {
            JOptionPane.showMessageDialog(this, "Only donations with 'Pending Pickup' status can be confirmed.");
            return;
        }

        if (expiryMinHeap.isFull()) {
            JOptionPane.showMessageDialog(this, "Warehouse storage is full (" + MinHeap.MAX_STORAGE_CAPACITY + " items)!");
            return;
        }

        String rider = target.getAssignedEmployee();
        pickupEmployeeQueue.enqueue(rider);
        target.setAssignedEmployee(rider.split(" ")[0] + " (Delivered to Hub)");
        target.setStatus("Available");
        expiryMinHeap.insert(target);

        refreshAllViews();
        JOptionPane.showMessageDialog(this,
                "Pickup confirmed for " + donId + "!\n"
                        + "• Item checked into cold storage and prioritized by expiry date\n"
                        + "• " + rider + " is now available for the next pickup.");
    }

    // =========================================================================
    // ORGANIZATION REGISTRATION, VERIFICATION & REMOVAL
    // =========================================================================
    private void openAddOrganizationDialog() {
        String suggestedId = String.format("ORG-%02d", allOrganizations.size() + 1);
        JTextField txtOrgId = new JTextField(suggestedId);
        JTextField txtName = new JTextField();
        JTextField txtRegNo = new JTextField("SWD-ISB-");
        JTextField txtAddress = new JTextField();
        JTextField txtContact = new JTextField("051-");
        JCheckBox chkVerifiedNow = new JCheckBox("Mark registration documents as verified");

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Organization ID:"));
        form.add(txtOrgId);
        form.add(new JLabel("Organization Name:"));
        form.add(txtName);
        form.add(new JLabel("Registration License No:"));
        form.add(txtRegNo);
        form.add(new JLabel("Address:"));
        form.add(txtAddress);
        form.add(new JLabel("Contact Phone:"));
        form.add(txtContact);
        form.add(new JLabel("Verification:"));
        form.add(chkVerifiedNow);

        int res = JOptionPane.showConfirmDialog(this, form, "Register New Partner Organization",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        String id = txtOrgId.getText().trim();
        String name = txtName.getText().trim();
        String regNo = txtRegNo.getText().trim();
        String addr = txtAddress.getText().trim();
        String phone = txtContact.getText().trim();

        if (id.isEmpty() || name.isEmpty() || regNo.length() < 6 || addr.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields are required and the Registration License No must be at least 6 characters.",
                    "Missing Information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (organizationHashTable.containsKey(id)) {
            JOptionPane.showMessageDialog(this, "An organization with this ID already exists.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Organization org = new Organization(id, name, regNo, addr, phone, chkVerifiedNow.isSelected());
        allOrganizations.add(org);
        organizationHashTable.insert(id, org);
        idRegistryHashTable.insert(id, org);

        refreshAllViews();
        JOptionPane.showMessageDialog(this, "Organization '" + name + "' registered (" + (org.isVerified() ? "Verified" : "Unverified") + ").");
    }

    private void verifySelectedOrganization() {
        int row = tblOrganizations.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an organization in the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String orgId = tblOrganizations.getValueAt(row, 0).toString();
        Organization org = (Organization) organizationHashTable.search(orgId);
        if (org == null) return;

        if (org.isVerified()) {
            JOptionPane.showMessageDialog(this, org.getOrganizationName() + " is already verified.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm Charity Verification:\n\n"
                        + "Organization: " + org.getOrganizationName() + "\n"
                        + "License Number: " + org.getRegistrationNumber() + "\n"
                        + "Address: " + org.getAddress() + "\n"
                        + "Contact: " + org.getContactNumber() + "\n\n"
                        + "Approve this organization to receive food donations?",
                "Verify Organization Credentials", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            org.setVerified(true);
            refreshAllViews();
            JOptionPane.showMessageDialog(this, org.getOrganizationName() + " is now verified and eligible to request food.");
        }
    }

    private void removeSelectedOrganization() {
        int row = tblOrganizations.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an organization to remove.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String orgId = tblOrganizations.getValueAt(row, 0).toString();
        Organization org = (Organization) organizationHashTable.search(orgId);
        if (org == null) return;

        for (Allocation a : allAllocations) {
            if (a.getOrganizationID().equalsIgnoreCase(orgId) && !"Completed".equalsIgnoreCase(a.getStatus())) {
                JOptionPane.showMessageDialog(this,
                        "Cannot remove " + org.getOrganizationName() + " while they have an active delivery in transit.",
                        "Removal Blocked", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Remove '" + org.getOrganizationName() + "' (" + orgId + ") from the directory?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            allOrganizations.remove(org);
            organizationHashTable.delete(orgId);
            idRegistryHashTable.delete(orgId);
            refreshAllViews();
            JOptionPane.showMessageDialog(this, "Organization removed.");
        }
    }

    // =========================================================================
    // FOOD REQUESTS
    // =========================================================================
    private void openNewRequestDialog() {
        List<Organization> eligibleOrgs = new ArrayList<>();
        for (Organization org : allOrganizations) {
            if (org.isVerified() && !org.isOnCooldown(ORG_COOLDOWN_SECONDS)) {
                eligibleOrgs.add(org);
            }
        }

        if (eligibleOrgs.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No verified organizations are currently eligible.\n"
                            + "Please verify pending charities in the Organizations tab or wait for active cooldowns to finish.",
                    "No Eligible Organizations", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String[] orgLabels = new String[eligibleOrgs.size()];
        for (int i = 0; i < eligibleOrgs.size(); i++) {
            Organization o = eligibleOrgs.get(i);
            orgLabels[i] = o.getOrganizationID() + " - " + o.getOrganizationName();
        }

        String suggestedId = "REQ-" + (101 + allRequests.size());
        JTextField txtReqId = new JTextField(suggestedId);
        JComboBox<String> cmbOrg = new JComboBox<>(orgLabels);
        JComboBox<String> cmbCategory = new JComboBox<>(new String[]{
                "Grains & Staples", "Cooked Meals", "Fresh Produce", "Dairy & Eggs", "Bakery", "Canned Goods", "Beverages"
        });
        JTextField txtQty = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Request ID:"));
        form.add(txtReqId);
        form.add(new JLabel("Partner Organization:"));
        form.add(cmbOrg);
        form.add(new JLabel("Food Category:"));
        form.add(cmbCategory);
        form.add(new JLabel("Requested Quantity:"));
        form.add(txtQty);

        int result = JOptionPane.showConfirmDialog(this, form, "Submit Food Request",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        String reqId = txtReqId.getText().trim();
        Organization selectedOrg = eligibleOrgs.get(cmbOrg.getSelectedIndex());
        String category = cmbCategory.getSelectedItem().toString();
        String qtyText = txtQty.getText().trim();

        if (reqId.isEmpty() || qtyText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Request ID and Quantity are required.", "Missing Information", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (idRegistryHashTable.containsKey(reqId)) {
            JOptionPane.showMessageDialog(this, "This Request ID already exists.", "Duplicate ID", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Organization lookedUp = (Organization) organizationHashTable.search(selectedOrg.getOrganizationID());
        if (lookedUp == null || !lookedUp.isVerified()) {
            JOptionPane.showMessageDialog(this, "Organization must be verified before requesting food.", "Verification Required", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (lookedUp.isOnCooldown(ORG_COOLDOWN_SECONDS)) {
            JOptionPane.showMessageDialog(this,
                    lookedUp.getOrganizationName() + " can submit a new request in " + lookedUp.getRemainingCooldownSeconds(ORG_COOLDOWN_SECONDS) + " seconds.",
                    "Cooldown Period Active", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double qty;
        try {
            qty = Double.parseDouble(qtyText);
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Requested quantity must be positive.", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
            return;
        }

        FoodRequest req = new FoodRequest(reqId, lookedUp.getOrganizationID(), lookedUp.getOrganizationName(),
                category, qty, LocalDate.now().toString(), 1);
        allRequests.add(req);
        idRegistryHashTable.insert(reqId, req);

        refreshAllViews();
        JOptionPane.showMessageDialog(this, "Food request " + reqId + " submitted.");
    }

    // =========================================================================
    // ALLOCATIONS & UNDO
    // =========================================================================
    private void openAllocateDialog() {
        List<FoodRequest> openRequests = new ArrayList<>();
        for (FoodRequest r : allRequests) {
            if (r.getRemainingQuantity() > 0 && !"Completed".equalsIgnoreCase(r.getStatus()) && !"Rejected".equalsIgnoreCase(r.getStatus())) {
                openRequests.add(r);
            }
        }
        if (openRequests.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no pending food requests to fulfill.", "No Open Requests", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        List<Donation> heapOrderedDonations = expiryMinHeap.getOrderedDonations();
        if (heapOrderedDonations.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No picked-up donations are currently available in storage.\n"
                            + "Please confirm a donation pickup first.",
                    "No Available Inventory", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] reqLabels = new String[openRequests.size()];
        for (int i = 0; i < openRequests.size(); i++) {
            FoodRequest r = openRequests.get(i);
            reqLabels[i] = r.getRequestID() + " | " + r.getOrganizationName() + " | Needs " + r.getRemainingQuantity() + " (" + r.getFoodCategory() + ")";
        }

        String[] donLabels = new String[heapOrderedDonations.size()];
        for (int i = 0; i < heapOrderedDonations.size(); i++) {
            Donation d = heapOrderedDonations.get(i);
            String badge = (i == 0) ? " [EXPIRES SOONEST]" : "";
            donLabels[i] = d.getDonationID() + " | " + d.getFoodName() + " | Rem: " + d.getQuantity() + " " + d.getUnit() + " | Exp: " + d.getExpiryDate() + badge;
        }

        JComboBox<String> cmbReq = new JComboBox<>(reqLabels);
        JComboBox<String> cmbDon = new JComboBox<>(donLabels);
        JTextField txtAllocQty = new JTextField();

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Select Food Request:"));
        form.add(cmbReq);
        form.add(new JLabel("Select Available Donation:"));
        form.add(cmbDon);
        form.add(new JLabel("Quantity to Allocate:"));
        form.add(txtAllocQty);

        int result = JOptionPane.showConfirmDialog(this, form, "Allocate Food to Organization",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        FoodRequest selectedReq = openRequests.get(cmbReq.getSelectedIndex());
        Donation selectedDon = heapOrderedDonations.get(cmbDon.getSelectedIndex());

        if (!selectedReq.getFoodCategory().equalsIgnoreCase(selectedDon.getCategory())) {
            int proceed = JOptionPane.showConfirmDialog(this,
                    "The donation category (" + selectedDon.getCategory() + ") differs from the requested category (" + selectedReq.getFoodCategory() + "). Proceed anyway?",
                    "Category Mismatch", JOptionPane.YES_NO_OPTION);
            if (proceed != JOptionPane.YES_OPTION) return;
        }

        double allocQty;
        try {
            allocQty = Double.parseDouble(txtAllocQty.getText().trim());
            if (allocQty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity.", "Invalid Quantity", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double donRem = selectedDon.getQuantity();
        double reqRem = selectedReq.getRemainingQuantity();

        if (allocQty > donRem || allocQty > reqRem) {
            JOptionPane.showMessageDialog(this,
                    "Maximum allowed quantity for this match is " + Math.min(donRem, reqRem) + ".",
                    "Quantity Exceeded", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double newDonRem = donRem - allocQty;
        selectedDon.setQuantity(newDonRem);
        if (newDonRem == 0) {
            selectedDon.setStatus("Allocated");
            expiryMinHeap.removeById(selectedDon.getDonationID());
        }

        selectedReq.setAllocatedQuantity(selectedReq.getAllocatedQuantity() + allocQty);
        if (selectedReq.getRemainingQuantity() == 0) {
            selectedReq.setStatus("Approved");
        }

        String allocId = "ALC-" + (101 + allAllocations.size());
        Allocation alloc = new Allocation(allocId, selectedDon.getDonationID(), selectedReq.getRequestID(),
                selectedReq.getOrganizationID(), selectedReq.getOrganizationName(), selectedDon.getFoodName(),
                allocQty, "Pending", LocalDate.now().toString());

        allAllocations.add(alloc);
        allocationUndoStack.push(alloc);

        refreshAllViews();
        JOptionPane.showMessageDialog(this, "Allocation " + allocId + " created successfully.");
    }

    private void undoLastAllocationFromStack() {
        if (allocationUndoStack.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is no recent allocation to undo.", "Nothing to Undo", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Allocation last = allocationUndoStack.peek();
        if ("Completed".equalsIgnoreCase(last.getStatus())) {
            JOptionPane.showMessageDialog(this,
                    "Cannot undo " + last.getAllocationID() + " because delivery has already been confirmed.",
                    "Undo Not Allowed", JOptionPane.WARNING_MESSAGE);
            return;
        }

        allocationUndoStack.pop();
        allAllocations.remove(last);

        Donation don = linearSearcher.searchDonationById(allDonations.toArray(new Donation[0]), last.getDonationID());
        if (don != null) {
            boolean wasDepleted = "Allocated".equalsIgnoreCase(don.getStatus());
            don.setQuantity(don.getQuantity() + last.getQuantity());
            don.setStatus("Available");
            if (wasDepleted) {
                expiryMinHeap.insert(don);
            }
        }

        for (FoodRequest r : allRequests) {
            if (r.getRequestID().equalsIgnoreCase(last.getRequestID())) {
                r.setAllocatedQuantity(Math.max(0, r.getAllocatedQuantity() - last.getQuantity()));
                r.setStatus("Pending");
                break;
            }
        }

        refreshAllViews();
        JOptionPane.showMessageDialog(this, "Reverted allocation " + last.getAllocationID() + " and restored inventory.");
    }

    private void updateSelectedAllocationStatus(String targetStatus) {
        int selectedRow = tblAllocationRecords.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an allocation row in the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String allocId = tblAllocationRecords.getValueAt(selectedRow, 0).toString();
        for (Allocation a : allAllocations) {
            if (a.getAllocationID().equalsIgnoreCase(allocId)) {
                String current = a.getStatus();
                if ("Completed".equalsIgnoreCase(current)) {
                    JOptionPane.showMessageDialog(this, "This delivery has already been completed.");
                    return;
                }
                if ("Dispatched".equalsIgnoreCase(targetStatus) && !"Pending".equalsIgnoreCase(current)) {
                    JOptionPane.showMessageDialog(this, "Only Pending allocations can be marked Dispatched.");
                    return;
                }
                a.setStatus(targetStatus);

                if ("Completed".equalsIgnoreCase(targetStatus)) {
                    for (FoodRequest r : allRequests) {
                        if (r.getRequestID().equalsIgnoreCase(a.getRequestID()) && r.getRemainingQuantity() == 0) {
                            r.setStatus("Completed");
                        }
                    }
                    Organization org = (Organization) organizationHashTable.search(a.getOrganizationID());
                    if (org != null) {
                        org.markServedNow();
                    }
                }
                refreshAllViews();
                String extra = "Completed".equalsIgnoreCase(targetStatus)
                        ? "\nA " + ORG_COOLDOWN_SECONDS + "-second fair-distribution cooldown has started for " + a.getOrganizationName() + "."
                        : "";
                JOptionPane.showMessageDialog(this, "Allocation " + allocId + " updated to " + targetStatus + "." + extra);
                return;
            }
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">
    private void initComponents() {

        jMenuBar1 = new javax.swing.JMenuBar();
        jMenu1 = new javax.swing.JMenu();
        jMenu2 = new javax.swing.JMenu();
        pnlSidebar = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblFoodRedistribution = new javax.swing.JLabel();
        btnDashboard = new javax.swing.JButton();
        btnDonations = new javax.swing.JButton();
        btnOrganizations = new javax.swing.JButton();
        btnRequests = new javax.swing.JButton();
        btnAllocations = new javax.swing.JButton();
        btnReports = new javax.swing.JButton();
        lblLineBorder = new javax.swing.JLabel();
        pnlMain = new javax.swing.JPanel();
        pnlDashboard = new javax.swing.JPanel();
        pnlStatistics = new javax.swing.JPanel();
        pnlcardOrganizations = new javax.swing.JPanel();
        pnlOrganizationAccent = new javax.swing.JPanel();
        lblOrganizationsTitle = new javax.swing.JLabel();
        lblOrganizationCount = new javax.swing.JLabel();
        lblOrganizationDescription = new javax.swing.JLabel();
        lblStatistics = new javax.swing.JLabel();
        pnlcardDonations1 = new javax.swing.JPanel();
        pnlDonationAccent1 = new javax.swing.JPanel();
        lblDonationTitle = new javax.swing.JLabel();
        lblDonationCount = new javax.swing.JLabel();
        lblDonationDescription = new javax.swing.JLabel();
        pnlcardDonations2 = new javax.swing.JPanel();
        pnlAllocationAccent = new javax.swing.JPanel();
        lblAllocationTitle = new javax.swing.JLabel();
        lblAllocationCount = new javax.swing.JLabel();
        lblAllocationDescription = new javax.swing.JLabel();
        pnlcardDonations3 = new javax.swing.JPanel();
        pnlRequestAccent = new javax.swing.JPanel();
        lblRequestTitle = new javax.swing.JLabel();
        lblRequestCount = new javax.swing.JLabel();
        lblRequestDescription = new javax.swing.JLabel();
        lblPageTitle = new javax.swing.JLabel();
        lblAdmin = new javax.swing.JLabel();
        lblWelcome = new javax.swing.JLabel();
        pnlRecentDonations = new javax.swing.JPanel();
        lblRecentDonations = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRecentDonations = new javax.swing.JTable();
        pnlDonations = new javax.swing.JPanel();
        lblDonationsTitle = new javax.swing.JLabel();
        lblDonationsSubtitle = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        pnlTotalDonations = new javax.swing.JPanel();
        lblTotalDonationsTitle = new javax.swing.JLabel();
        lblTotalDonationsValue = new javax.swing.JLabel();
        pnlExpiredDonations = new javax.swing.JPanel();
        lblExpiredDonationsTitle = new javax.swing.JLabel();
        lblExpiredDonationsValue = new javax.swing.JLabel();
        pnlAvailableDonations = new javax.swing.JPanel();
        lblAvailableDonationsTitle = new javax.swing.JLabel();
        lblAvailableDonationsValue = new javax.swing.JLabel();
        pnlAllocatedDonations = new javax.swing.JPanel();
        lblAllocatedDonationsTitle = new javax.swing.JLabel();
        lblAllocatedDonationsValue = new javax.swing.JLabel();
        pnlDonationFilters = new javax.swing.JPanel();
        txtSearchDonation = new javax.swing.JTextField();
        cmbDonationStatus = new javax.swing.JComboBox<>();
        btnRefreshDonations = new javax.swing.JButton();
        btnAddDonation = new javax.swing.JButton();
        pnlDonationRecords = new javax.swing.JPanel();
        lblDonationRecords = new javax.swing.JLabel();
        JDonationRecords = new javax.swing.JScrollPane();
        tblDonations = new javax.swing.JTable();
        pnlOrganizations = new javax.swing.JPanel();
        lblOrganizations = new javax.swing.JLabel();
        lblSubheadingOrganizations = new javax.swing.JLabel();
        pnlOrgSearch = new javax.swing.JPanel();
        lblOrgSearchTitle = new javax.swing.JLabel();
        txtSearchOrganization = new javax.swing.JTextField();
        btnViewOrgDetails1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        lblOrgStatTitle = new javax.swing.JLabel();
        lblOrgStatCount = new javax.swing.JLabel();
        lblOrgStatDescription = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        pnlOrgTable = new javax.swing.JPanel();
        scrlOrganizations = new javax.swing.JScrollPane();
        tblOrganizations = new javax.swing.JTable();
        lblOrgSearchTitle1 = new javax.swing.JLabel();
        lblOrgTableDescription = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        pnlRequests = new javax.swing.JPanel();
        lblRequestsTitle = new javax.swing.JLabel();
        lblRequestsSubtitle = new javax.swing.JLabel();
        pnlRequestStatistics = new javax.swing.JPanel();
        pnlTotalRequests = new javax.swing.JPanel();
        lblTotalRequestsTitle = new javax.swing.JLabel();
        lblTotalRequestsValue = new javax.swing.JLabel();
        pnlPendingRequests = new javax.swing.JPanel();
        lblPendingRequestsTitle = new javax.swing.JLabel();
        lblPendingRequestsValue = new javax.swing.JLabel();
        pnlApprovedRequests = new javax.swing.JPanel();
        lblApprovedRequestsTitle = new javax.swing.JLabel();
        lblApprovedRequestsValue = new javax.swing.JLabel();
        pnlRejectedRequests = new javax.swing.JPanel();
        lblRejectedRequestsTitle = new javax.swing.JLabel();
        lblRejectedRequestsValue = new javax.swing.JLabel();
        pnlRequestFilters = new javax.swing.JPanel();
        txtSearchRequest = new javax.swing.JTextField();
        cmbRequestStatus = new javax.swing.JComboBox<>();
        btnRefreshRequests = new javax.swing.JButton();
        btnNewRequest = new javax.swing.JButton();
        pnlRequestRecords = new javax.swing.JPanel();
        lblRequestRecords = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblRequests = new javax.swing.JTable();
        pnlAllocations = new javax.swing.JPanel();
        lblAllocation = new javax.swing.JLabel();
        lblAllocationSubtitle = new javax.swing.JLabel();
        pnlAllocationStatistics = new javax.swing.JPanel();
        pnlTotalAllocations = new javax.swing.JPanel();
        lblTotalTitle = new javax.swing.JLabel();
        lblTotalValue = new javax.swing.JLabel();
        pnlPendingAllocations = new javax.swing.JPanel();
        lblPendingTitle = new javax.swing.JLabel();
        lblPendingValue = new javax.swing.JLabel();
        pnlCompletedAllocations = new javax.swing.JPanel();
        lblCompletedTitle = new javax.swing.JLabel();
        lblCompletedValue = new javax.swing.JLabel();
        pnlFoodDistributed = new javax.swing.JPanel();
        lblDistributedTitle = new javax.swing.JLabel();
        lblDistributedValue = new javax.swing.JLabel();
        pnlAllocationFilters = new javax.swing.JPanel();
        txtSearchAllocation = new javax.swing.JTextField();
        cmbAllocationStatus = new javax.swing.JComboBox<>();
        btnRefreshAllocations = new javax.swing.JButton();
        btnNewAllocation = new javax.swing.JButton();
        btnMarkDispatched = new javax.swing.JButton();
        btnConfirmReceipt = new javax.swing.JButton();
        pnlAllocationRecords = new javax.swing.JPanel();
        lblAllocationRecords = new javax.swing.JLabel();
        JAllocationRecords = new javax.swing.JScrollPane();
        tblAllocationRecords = new javax.swing.JTable();
        pnlReports = new javax.swing.JPanel();
        lblReportsTitle = new javax.swing.JLabel();
        lblReportsSubtitle = new javax.swing.JLabel();
        pnlReportStatistics = new javax.swing.JPanel();
        pnlRepTotalDonations = new javax.swing.JPanel();
        lblRepTotalDonationsTitle = new javax.swing.JLabel();
        lblRepTotalDonationsValue = new javax.swing.JLabel();
        pnlRepDistributed = new javax.swing.JPanel();
        lblRepDistributedTitle = new javax.swing.JLabel();
        lblRepDistributedValue = new javax.swing.JLabel();
        pnlRepPendingAlloc = new javax.swing.JPanel();
        lblRepPendingAllocTitle = new javax.swing.JLabel();
        lblRepPendingAllocValue = new javax.swing.JLabel();
        pnlRepFulfillmentRate = new javax.swing.JPanel();
        lblRepFulfillmentRateTitle = new javax.swing.JLabel();
        lblRepFulfillmentRateValue = new javax.swing.JLabel();
        pnlReportFilters = new javax.swing.JPanel();
        cmbReportType = new javax.swing.JComboBox<>();
        btnGenerateReport = new javax.swing.JButton();
        pnlReportRecords = new javax.swing.JPanel();
        lblReportRecords = new javax.swing.JLabel();
        jScrollPaneReports = new javax.swing.JScrollPane();
        tblReports = new javax.swing.JTable();

        jMenu1.setText("File");
        jMenuBar1.add(jMenu1);

        jMenu2.setText("Edit");
        jMenuBar1.add(jMenu2);

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("RescueRoute — Surplus Food Redistribution");
        setBackground(CANVAS_BG);
        setMinimumSize(new Dimension(1250, 800));
        setSize(new Dimension(1250, 800));

        pnlSidebar.setBackground(SIDEBAR_DARK);
        pnlSidebar.setBorder(BorderFactory.createEmptyBorder(1, 1, 1, 1));
        pnlSidebar.setPreferredSize(new Dimension(246, 600));

        lblLogo.setIcon(safeIcon("/rescueroute_logo_230x46.png"));
        lblFoodRedistribution.setIcon(safeIcon("/food_redistribution_230x28.png"));

        btnDashboard.setBackground(SIDEBAR_DARK);
        btnDashboard.setForeground(Color.WHITE);
        btnDashboard.setIcon(safeIcon("/layout-dashboard.png"));
        btnDashboard.setText("Dashboard");
        btnDashboard.addActionListener(this::btnDashboardActionPerformed);

        btnDonations.setBackground(SIDEBAR_DARK);
        btnDonations.setForeground(Color.WHITE);
        btnDonations.setIcon(safeIcon("/box.png"));
        btnDonations.setText("Donations");
        btnDonations.addActionListener(this::btnDonationsActionPerformed);

        btnOrganizations.setBackground(SIDEBAR_DARK);
        btnOrganizations.setForeground(Color.WHITE);
        btnOrganizations.setIcon(safeIcon("/building-complex.png"));
        btnOrganizations.setText("Organizations");
        btnOrganizations.addActionListener(this::btnOrganizationsActionPerformed);

        btnRequests.setBackground(SIDEBAR_DARK);
        btnRequests.setForeground(Color.WHITE);
        btnRequests.setIcon(safeIcon("/clipboard-list.png"));
        btnRequests.setText("Requests");
        btnRequests.addActionListener(this::btnRequestsActionPerformed);

        btnAllocations.setBackground(SIDEBAR_DARK);
        btnAllocations.setForeground(Color.WHITE);
        btnAllocations.setIcon(safeIcon("/truck.png"));
        btnAllocations.setText("Allocations");
        btnAllocations.addActionListener(this::btnAllocationsActionPerformed);

        btnReports.setBackground(SIDEBAR_DARK);
        btnReports.setForeground(Color.WHITE);
        btnReports.setIcon(safeIcon("/chart-no-axes-combined.png"));
        btnReports.setText("Reports");
        btnReports.addActionListener(this::btnReportsActionPerformed);

        lblLineBorder.setIcon(safeIcon("/divider_230x9_full.png"));

        javax.swing.GroupLayout pnlSidebarLayout = new javax.swing.GroupLayout(pnlSidebar);
        pnlSidebar.setLayout(pnlSidebarLayout);
        pnlSidebarLayout.setHorizontalGroup(
                pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlSidebarLayout.createSequentialGroup()
                                .addComponent(lblLogo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGap(699, 699, 699))
                        .addGroup(pnlSidebarLayout.createSequentialGroup()
                                .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                                .addComponent(btnOrganizations, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(btnRequests, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(btnAllocations, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addComponent(btnReports, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                .addGroup(pnlSidebarLayout.createSequentialGroup()
                                                        .addContainerGap()
                                                        .addGroup(pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                                                .addComponent(lblLineBorder, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                .addComponent(btnDashboard, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                                                .addComponent(btnDonations, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                        .addComponent(lblFoodRedistribution, javax.swing.GroupLayout.PREFERRED_SIZE, 216, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlSidebarLayout.setVerticalGroup(
                pnlSidebarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(pnlSidebarLayout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(lblLogo)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblFoodRedistribution)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lblLineBorder, javax.swing.GroupLayout.PREFERRED_SIZE, 15, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(20, 20, 20)
                                .addComponent(btnDashboard, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnDonations, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnOrganizations, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnRequests, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnAllocations, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(12, 12, 12)
                                .addComponent(btnReports, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlMain.setBackground(CANVAS_BG);
        pnlDashboard.setBackground(CANVAS_BG);
        pnlStatistics.setBackground(CANVAS_BG);

        lblStatistics.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblStatistics.setForeground(TEXT_DARK);
        lblStatistics.setText("Statistics");

        pnlRecentDonations.setBackground(Color.WHITE);
        lblRecentDonations.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRecentDonations.setForeground(TEXT_DARK);
        lblRecentDonations.setText("Recent Donations");

        tblRecentDonations.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Donation ID", "Food Item", "Category", "Quantity", "Donor", "Expiry Date", "Status"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane1.setViewportView(tblRecentDonations);

        // Donations Panel
        pnlDonations.setBackground(CANVAS_BG);
        lblDonationsTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblDonationsTitle.setForeground(TEXT_DARK);
        lblDonationsTitle.setText("Donations");
        lblDonationsSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblDonationsSubtitle.setForeground(TEXT_MUTED);
        lblDonationsSubtitle.setText("Manage incoming food pickups, storage inventory, and expiry schedules");

        setupKpiCard(pnlTotalDonations, lblTotalDonationsTitle, "TOTAL DONATIONS", lblTotalDonationsValue, TEXT_DARK);
        setupKpiCard(pnlAvailableDonations, lblAvailableDonationsTitle, "AVAILABLE IN STORAGE", lblAvailableDonationsValue, EMERALD);
        setupKpiCard(pnlAllocatedDonations, lblAllocatedDonationsTitle, "FULLY ALLOCATED", lblAllocatedDonationsValue, TEXT_DARK);
        setupKpiCard(pnlExpiredDonations, lblExpiredDonationsTitle, "EXPIRED ITEMS", lblExpiredDonationsValue, CORAL);

        pnlDonationFilters.setBackground(Color.WHITE);
        pnlDonationRecords.setBackground(Color.WHITE);
        lblDonationRecords.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblDonationRecords.setForeground(TEXT_DARK);
        lblDonationRecords.setText("Donation Records");
        JDonationRecords.setViewportView(tblDonations);

        // Organizations Panel
        pnlOrganizations.setBackground(CANVAS_BG);
        lblOrganizations.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblOrganizations.setForeground(TEXT_DARK);
        lblOrganizations.setText("Organizations");
        lblSubheadingOrganizations.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubheadingOrganizations.setForeground(TEXT_MUTED);
        lblSubheadingOrganizations.setText("Register, verify charity credentials, and monitor delivery eligibility");

        pnlOrgSearch.setBackground(Color.WHITE);
        lblOrgSearchTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblOrgSearchTitle.setForeground(TEXT_MUTED);
        lblOrgSearchTitle.setText("Find, Register, or Verify a Partner Organization");

        jPanel2.setBackground(Color.WHITE);
        jPanel2.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1, true));
        jPanel2.setLayout(new BorderLayout());
        lblOrgStatTitle.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblOrgStatTitle.setForeground(TEXT_MUTED);
        lblOrgStatTitle.setText("REGISTERED PARTNER ORGANIZATIONS");
        lblOrgStatCount.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblOrgStatCount.setForeground(TEXT_DARK);
        lblOrgStatCount.setText("07");
        lblOrgStatDescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblOrgStatDescription.setForeground(TEXT_MUTED);
        lblOrgStatDescription.setText("Verified & active partners");
        jPanel3.setBackground(EMERALD);
        jPanel3.setPreferredSize(new Dimension(115, 4));
        JPanel orgStatInner = new JPanel(new GridLayout(3, 1, 0, 4));
        orgStatInner.setBackground(Color.WHITE);
        orgStatInner.setBorder(new EmptyBorder(10, 16, 10, 16));
        orgStatInner.add(lblOrgStatTitle);
        orgStatInner.add(lblOrgStatCount);
        orgStatInner.add(lblOrgStatDescription);
        jPanel2.add(orgStatInner, BorderLayout.CENTER);
        jPanel2.add(jPanel3, BorderLayout.SOUTH);

        pnlOrgTable.setBackground(Color.WHITE);
        scrlOrganizations.setViewportView(tblOrganizations);
        lblOrgSearchTitle1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblOrgSearchTitle1.setForeground(TEXT_DARK);
        lblOrgSearchTitle1.setText("Partner Organizations Directory");
        lblOrgTableDescription.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblOrgTableDescription.setForeground(TEXT_MUTED);
        lblOrgTableDescription.setText("Only verified organizations outside their cooldown period can request food");

        // Requests Panel
        pnlRequests.setBackground(CANVAS_BG);
        lblRequestsTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblRequestsTitle.setForeground(TEXT_DARK);
        lblRequestsTitle.setText("Food Requests");
        lblRequestsSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblRequestsSubtitle.setForeground(TEXT_MUTED);
        lblRequestsSubtitle.setText("Submit and monitor requests from verified partner organizations");

        setupKpiCard(pnlTotalRequests, lblTotalRequestsTitle, "TOTAL REQUESTS", lblTotalRequestsValue, TEXT_DARK);
        setupKpiCard(pnlPendingRequests, lblPendingRequestsTitle, "PENDING", lblPendingRequestsValue, AMBER);
        setupKpiCard(pnlApprovedRequests, lblApprovedRequestsTitle, "APPROVED / COMPLETED", lblApprovedRequestsValue, EMERALD);
        setupKpiCard(pnlRejectedRequests, lblRejectedRequestsTitle, "REJECTED", lblRejectedRequestsValue, CORAL);

        pnlRequestFilters.setBackground(Color.WHITE);
        txtSearchRequest.setText("");
        cmbRequestStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Statuses", "Pending", "Approved", "Completed", "Rejected"}));
        pnlRequestRecords.setBackground(Color.WHITE);
        lblRequestRecords.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblRequestRecords.setForeground(TEXT_DARK);
        lblRequestRecords.setText("Request Records");
        tblRequests.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Request ID", "Organization", "Requested Category", "Remaining / Total Qty", "Status", "Request Date"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPane2.setViewportView(tblRequests);

        // Allocations Panel
        pnlAllocations.setBackground(CANVAS_BG);
        lblAllocation.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblAllocation.setForeground(TEXT_DARK);
        lblAllocation.setText("Allocations & Dispatch");
        lblAllocationSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAllocationSubtitle.setForeground(TEXT_MUTED);
        lblAllocationSubtitle.setText("Match earliest-expiring donations to requests and track final delivery");

        setupKpiCard(pnlTotalAllocations, lblTotalTitle, "TOTAL ALLOCATIONS", lblTotalValue, TEXT_DARK);
        setupKpiCard(pnlPendingAllocations, lblPendingTitle, "IN TRANSIT / PENDING", lblPendingValue, AMBER);
        setupKpiCard(pnlCompletedAllocations, lblCompletedTitle, "COMPLETED DELIVERIES", lblCompletedValue, TEXT_DARK);
        setupKpiCard(pnlFoodDistributed, lblDistributedTitle, "FOOD DISTRIBUTED", lblDistributedValue, EMERALD);

        pnlAllocationFilters.setBackground(Color.WHITE);
        txtSearchAllocation.setText("");
        cmbAllocationStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Statuses", "Pending", "Dispatched", "Completed"}));
        pnlAllocationRecords.setBackground(Color.WHITE);
        lblAllocationRecords.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblAllocationRecords.setForeground(TEXT_DARK);
        lblAllocationRecords.setText("Allocation Records");
        tblAllocationRecords.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Allocation ID", "Donation ID", "Organization", "Quantity", "Status", "Allocation Date"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        JAllocationRecords.setViewportView(tblAllocationRecords);

        // Reports Panel
        pnlReports.setBackground(CANVAS_BG);
        lblReportsTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblReportsTitle.setForeground(TEXT_DARK);
        lblReportsTitle.setText("Operational Reports");
        lblReportsSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblReportsSubtitle.setForeground(TEXT_MUTED);
        lblReportsSubtitle.setText("Real-time activity breakdown and distribution performance metrics");

        setupKpiCard(pnlRepTotalDonations, lblRepTotalDonationsTitle, "TOTAL DONATED VOLUME", lblRepTotalDonationsValue, TEXT_DARK);
        setupKpiCard(pnlRepDistributed, lblRepDistributedTitle, "DISTRIBUTED VOLUME", lblRepDistributedValue, EMERALD);
        setupKpiCard(pnlRepPendingAlloc, lblRepPendingAllocTitle, "ACTIVE DELIVERIES", lblRepPendingAllocValue, AMBER);
        setupKpiCard(pnlRepFulfillmentRate, lblRepFulfillmentRateTitle, "COMPLETION RATE", lblRepFulfillmentRateValue, TEXT_DARK);

        pnlReportFilters.setBackground(Color.WHITE);
        cmbReportType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[]{"All Activity Summary", "Donations Breakdown", "Requests Breakdown", "Allocations Breakdown"}));
        pnlReportRecords.setBackground(Color.WHITE);
        lblReportRecords.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblReportRecords.setForeground(TEXT_DARK);
        lblReportRecords.setText("Activity Summary");
        tblReports.setModel(new DefaultTableModel(
                new Object[][]{},
                new String[]{"Category", "Total Records", "Total Volume", "Completed / Available", "Pending / Expired"}
        ) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        });
        jScrollPaneReports.setViewportView(tblReports);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(pnlSidebar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, 0)
                                .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, 1154, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(pnlSidebar, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
                        .addComponent(pnlMain, javax.swing.GroupLayout.DEFAULT_SIZE, 800, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>

    private void setupKpiCard(JPanel card, JLabel titleLbl, String titleText, JLabel valLbl, Color valColor) {
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(CARD_BORDER, 1, true),
                new EmptyBorder(14, 18, 14, 18)));
        card.setLayout(new GridLayout(2, 1, 0, 6));
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        titleLbl.setForeground(TEXT_MUTED);
        titleLbl.setText(titleText);
        valLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        valLbl.setForeground(valColor);
        valLbl.setText("0");
        card.add(titleLbl);
        card.add(valLbl);
    }

    private void btnDashboardActionPerformed(java.awt.event.ActionEvent evt) {
        refreshDashboard();
        showPanel("pnlDashboard");
    }

    private void btnDonationsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshDonationsTable();
        showPanel("pnlDonations");
    }

    private void btnOrganizationsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshOrganizationsTable();
        showPanel("pnlOrganizations");
    }

    private void btnRequestsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshRequestsTable();
        showPanel("pnlRequests");
    }

    private void btnAllocationsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshAllocationsTable();
        showPanel("pnlAllocations");
    }

    private void btnReportsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshReports();
        showPanel("pnlReports");
    }

    private void btnRefreshDonationsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshDonationsTable();
    }

    private void btnAddDonationActionPerformed(java.awt.event.ActionEvent evt) {
        openAddDonationDialog();
    }

    private void btnViewOrgDetails1ActionPerformed(java.awt.event.ActionEvent evt) {
        refreshOrganizationsTable();
    }

    private void btnRefreshRequestsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshRequestsTable();
    }

    private void btnNewRequestActionPerformed(java.awt.event.ActionEvent evt) {
        openNewRequestDialog();
    }

    private void btnRefreshAllocationsActionPerformed(java.awt.event.ActionEvent evt) {
        refreshAllocationsTable();
    }

    private void btnNewAllocationActionPerformed(java.awt.event.ActionEvent evt) {
        openAllocateDialog();
    }

    private void btnMarkDispatchedActionPerformed(java.awt.event.ActionEvent evt) {
        updateSelectedAllocationStatus("Dispatched");
    }

    private void btnConfirmReceiptActionPerformed(java.awt.event.ActionEvent evt) {
        updateSelectedAllocationStatus("Completed");
    }

    private void btnGenerateReportActionPerformed(java.awt.event.ActionEvent evt) {
        refreshReports();
    }

    public static void main(String args[]) {
        App.main(args);
    }

    // Variables declaration - do not modify
    private javax.swing.JScrollPane JAllocationRecords;
    private javax.swing.JScrollPane JDonationRecords;
    private javax.swing.JButton btnAddDonation;
    private javax.swing.JButton btnAllocations;
    private javax.swing.JButton btnConfirmReceipt;
    private javax.swing.JButton btnDashboard;
    private javax.swing.JButton btnDonations;
    private javax.swing.JButton btnGenerateReport;
    private javax.swing.JButton btnMarkDispatched;
    private javax.swing.JButton btnNewAllocation;
    private javax.swing.JButton btnNewRequest;
    private javax.swing.JButton btnOrganizations;
    private javax.swing.JButton btnRefreshAllocations;
    private javax.swing.JButton btnRefreshDonations;
    private javax.swing.JButton btnRefreshRequests;
    private javax.swing.JButton btnReports;
    private javax.swing.JButton btnRequests;
    private javax.swing.JButton btnViewOrgDetails1;
    private javax.swing.JComboBox<String> cmbAllocationStatus;
    private javax.swing.JComboBox<String> cmbDonationStatus;
    private javax.swing.JComboBox<String> cmbReportType;
    private javax.swing.JComboBox<String> cmbRequestStatus;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenu jMenu2;
    private javax.swing.JMenuBar jMenuBar1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPaneReports;
    private javax.swing.JLabel lblAdmin;
    private javax.swing.JLabel lblAllocatedDonationsTitle;
    private javax.swing.JLabel lblAllocatedDonationsValue;
    private javax.swing.JLabel lblAllocation;
    private javax.swing.JLabel lblAllocationCount;
    private javax.swing.JLabel lblAllocationDescription;
    private javax.swing.JLabel lblAllocationRecords;
    private javax.swing.JLabel lblAllocationSubtitle;
    private javax.swing.JLabel lblAllocationTitle;
    private javax.swing.JLabel lblApprovedRequestsTitle;
    private javax.swing.JLabel lblApprovedRequestsValue;
    private javax.swing.JLabel lblAvailableDonationsTitle;
    private javax.swing.JLabel lblAvailableDonationsValue;
    private javax.swing.JLabel lblCompletedTitle;
    private javax.swing.JLabel lblCompletedValue;
    private javax.swing.JLabel lblDistributedTitle;
    private javax.swing.JLabel lblDistributedValue;
    private javax.swing.JLabel lblDonationCount;
    private javax.swing.JLabel lblDonationDescription;
    private javax.swing.JLabel lblDonationRecords;
    private javax.swing.JLabel lblDonationTitle;
    private javax.swing.JLabel lblDonationsSubtitle;
    private javax.swing.JLabel lblDonationsTitle;
    private javax.swing.JLabel lblExpiredDonationsTitle;
    private javax.swing.JLabel lblExpiredDonationsValue;
    private javax.swing.JLabel lblFoodRedistribution;
    private javax.swing.JLabel lblLineBorder;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblOrgSearchTitle;
    private javax.swing.JLabel lblOrgSearchTitle1;
    private javax.swing.JLabel lblOrgStatCount;
    private javax.swing.JLabel lblOrgStatDescription;
    private javax.swing.JLabel lblOrgStatTitle;
    private javax.swing.JLabel lblOrgTableDescription;
    private javax.swing.JLabel lblOrganizationCount;
    private javax.swing.JLabel lblOrganizationDescription;
    private javax.swing.JLabel lblOrganizations;
    private javax.swing.JLabel lblOrganizationsTitle;
    private javax.swing.JLabel lblPageTitle;
    private javax.swing.JLabel lblPendingRequestsTitle;
    private javax.swing.JLabel lblPendingRequestsValue;
    private javax.swing.JLabel lblPendingTitle;
    private javax.swing.JLabel lblPendingValue;
    private javax.swing.JLabel lblRecentDonations;
    private javax.swing.JLabel lblRejectedRequestsTitle;
    private javax.swing.JLabel lblRejectedRequestsValue;
    private javax.swing.JLabel lblRepDistributedTitle;
    private javax.swing.JLabel lblRepDistributedValue;
    private javax.swing.JLabel lblRepFulfillmentRateTitle;
    private javax.swing.JLabel lblRepFulfillmentRateValue;
    private javax.swing.JLabel lblRepPendingAllocTitle;
    private javax.swing.JLabel lblRepPendingAllocValue;
    private javax.swing.JLabel lblRepTotalDonationsTitle;
    private javax.swing.JLabel lblRepTotalDonationsValue;
    private javax.swing.JLabel lblReportRecords;
    private javax.swing.JLabel lblReportsSubtitle;
    private javax.swing.JLabel lblReportsTitle;
    private javax.swing.JLabel lblRequestCount;
    private javax.swing.JLabel lblRequestDescription;
    private javax.swing.JLabel lblRequestRecords;
    private javax.swing.JLabel lblRequestTitle;
    private javax.swing.JLabel lblRequestsSubtitle;
    private javax.swing.JLabel lblRequestsTitle;
    private javax.swing.JLabel lblStatistics;
    private javax.swing.JLabel lblSubheadingOrganizations;
    private javax.swing.JLabel lblTotalDonationsTitle;
    private javax.swing.JLabel lblTotalDonationsValue;
    private javax.swing.JLabel lblTotalRequestsTitle;
    private javax.swing.JLabel lblTotalRequestsValue;
    private javax.swing.JLabel lblTotalTitle;
    private javax.swing.JLabel lblTotalValue;
    private javax.swing.JLabel lblWelcome;
    private javax.swing.JPanel pnlAllocatedDonations;
    private javax.swing.JPanel pnlAllocationAccent;
    private javax.swing.JPanel pnlAllocationFilters;
    private javax.swing.JPanel pnlAllocationRecords;
    private javax.swing.JPanel pnlAllocationStatistics;
    private javax.swing.JPanel pnlAllocations;
    private javax.swing.JPanel pnlApprovedRequests;
    private javax.swing.JPanel pnlAvailableDonations;
    private javax.swing.JPanel pnlCompletedAllocations;
    private javax.swing.JPanel pnlDashboard;
    private javax.swing.JPanel pnlDonationAccent1;
    private javax.swing.JPanel pnlDonationFilters;
    private javax.swing.JPanel pnlDonationRecords;
    private javax.swing.JPanel pnlDonations;
    private javax.swing.JPanel pnlExpiredDonations;
    private javax.swing.JPanel pnlFoodDistributed;
    private javax.swing.JPanel pnlMain;
    private javax.swing.JPanel pnlOrgSearch;
    private javax.swing.JPanel pnlOrgTable;
    private javax.swing.JPanel pnlOrganizationAccent;
    private javax.swing.JPanel pnlOrganizations;
    private javax.swing.JPanel pnlPendingAllocations;
    private javax.swing.JPanel pnlPendingRequests;
    private javax.swing.JPanel pnlRecentDonations;
    private javax.swing.JPanel pnlRejectedRequests;
    private javax.swing.JPanel pnlRepDistributed;
    private javax.swing.JPanel pnlRepFulfillmentRate;
    private javax.swing.JPanel pnlRepPendingAlloc;
    private javax.swing.JPanel pnlRepTotalDonations;
    private javax.swing.JPanel pnlReportFilters;
    private javax.swing.JPanel pnlReportRecords;
    private javax.swing.JPanel pnlReportStatistics;
    private javax.swing.JPanel pnlReports;
    private javax.swing.JPanel pnlRequestAccent;
    private javax.swing.JPanel pnlRequestFilters;
    private javax.swing.JPanel pnlRequestRecords;
    private javax.swing.JPanel pnlRequestStatistics;
    private javax.swing.JPanel pnlRequests;
    private javax.swing.JPanel pnlSidebar;
    private javax.swing.JPanel pnlStatistics;
    private javax.swing.JPanel pnlTotalAllocations;
    private javax.swing.JPanel pnlTotalDonations;
    private javax.swing.JPanel pnlTotalRequests;
    private javax.swing.JPanel pnlcardDonations1;
    private javax.swing.JPanel pnlcardDonations2;
    private javax.swing.JPanel pnlcardDonations3;
    private javax.swing.JPanel pnlcardOrganizations;
    private javax.swing.JScrollPane scrlOrganizations;
    private javax.swing.JTable tblAllocationRecords;
    private javax.swing.JTable tblDonations;
    private javax.swing.JTable tblOrganizations;
    private javax.swing.JTable tblRecentDonations;
    private javax.swing.JTable tblReports;
    private javax.swing.JTable tblRequests;
    private javax.swing.JTextField txtSearchAllocation;
    private javax.swing.JTextField txtSearchDonation;
    private javax.swing.JTextField txtSearchOrganization;
    private javax.swing.JTextField txtSearchRequest;
    // End of variables declaration
}