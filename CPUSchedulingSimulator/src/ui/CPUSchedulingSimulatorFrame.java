package ui;

import algorithms.FCFS;
import algorithms.MLFQ;
import algorithms.RoundRobin;
import algorithms.SJF;
import algorithms.SRTF;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ItemEvent;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.GroupLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.LayoutStyle;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.GanttEntry;
import model.Process;
import utils.MetricsCalculator;

public class CPUSchedulingSimulatorFrame extends JFrame {

    private static final Color APP_BACKGROUND = new Color(245, 247, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(217, 217, 217);
    private static final Color TITLE_BLUE = new Color(22, 49, 114);
    private static final Color BUTTON_BLUE = new Color(30, 115, 232);
    private static final Color BUTTON_RED = new Color(239, 68, 68);
    private static final Color BUTTON_GREEN = new Color(34, 166, 90);
    private static final Color BUTTON_ORANGE = new Color(253, 186, 75);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 15);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private JTextField txtPid;
    private JTextField txtArrivalTime;
    private JTextField txtBurstTime;
    private JTextField txtTimeQuantum;
    private JTextField txtQ0;
    private JTextField txtQ1;
    private JTextField txtQ2;
    private JTextField txtQ3;
    private JTextField txtAllotment;
    private JTextField txtCpuStatus;

    private JComboBox<String> cmbAlgorithm;
    private JTable tblProcessList;
    private JTable tblResults;
    private DefaultTableModel processTableModel;
    private DefaultTableModel resultTableModel;

    private JLabel lblAvgWaitingValue;
    private JLabel lblAvgTurnaroundValue;
    private JLabel lblAvgResponseValue;
    private JLabel lblTotalProcessesValue;
    private JLabel lblNextQueueValue;
    private JLabel lblRemainingTimeValue;
    private JLabel lblSpeedValue;
    private JLabel lblStatus;
    private JLabel lblTotalTime;

    private JSlider sldSimulationSpeed;
    private JTextArea txtActionLog;
    private GanttTimelinePanel pnlGanttCanvas;
    private JPanel pnlQueueLegend;

    public CPUSchedulingSimulatorFrame() {
        initializeWindow();
        buildInterface();
        updateAlgorithmFields();
        clearResults();
        pack();
        setLocationRelativeTo(null);
    }

    private void initializeWindow() {
        setTitle("Del Rosario_CPU Scheduling Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
    }

    private void buildInterface() {
        JPanel root = new JPanel(null);
        root.setBackground(APP_BACKGROUND);
        root.setPreferredSize(new Dimension(1200, 600));
        setContentPane(root);

        buildInputProcessPanel(root);
        buildProcessListPanel(root);
        buildAlgorithmPanel(root);
        buildRunButtonPanel(root);
        buildResultsPanel(root);
        buildGanttPanel(root);
        buildSystemStatusPanel(root);
        buildActionLogPanel(root);
        buildStatusBar(root);
    }

    private void buildInputProcessPanel(JPanel root) {
        JPanel panel = createCard(root, "INPUT PROCESS", 12, 10, 390, 145);

        addLabel(panel, "PID:", 14, 42, 64, 24);
        txtPid = addTextField(panel, 56, 38, 96, 29);

        addLabel(panel, "Arrival Time (AT):", 190, 42, 112, 24);
        txtArrivalTime = addTextField(panel, 304, 38, 72, 29);

        addLabel(panel, "Burst Time (BT):", 14, 78, 112, 24);
        txtBurstTime = addTextField(panel, 124, 74, 96, 29);

        RoundedButton btnAdd = addButton(panel, "+ Add", BUTTON_BLUE, Color.WHITE, 14, 112, 86, 28);
        RoundedButton btnRemove = addButton(panel, "Remove", BUTTON_RED, Color.WHITE, 106, 112, 86, 28);
        RoundedButton btnRandom = addButton(panel, "Random", BUTTON_GREEN, Color.WHITE, 198, 112, 86, 28);
        RoundedButton btnClear = addButton(panel, "Clear", BUTTON_ORANGE, Color.BLACK, 290, 112, 86, 28);

        btnAdd.addActionListener(e -> btnAddActionPerformed());
        btnRemove.addActionListener(e -> btnRemoveActionPerformed());
        btnRandom.addActionListener(e -> btnRandomActionPerformed());
        btnClear.addActionListener(e -> btnClearActionPerformed());
    }

    private void buildProcessListPanel(JPanel root) {
        JPanel panel = createCard(root, "PROCESS LIST", 12, 165, 390, 145);

        processTableModel = new DefaultTableModel(
                new Object[]{"PID", "Arrival Time", "Burst Time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblProcessList = createTable(processTableModel);
        JScrollPane scrollPane = new JScrollPane(tblProcessList);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBounds(14, 40, 362, 92);
        panel.add(scrollPane);
    }

    private void buildAlgorithmPanel(JPanel root) {
        JPanel panel = createPlainCard(root, 12, 320, 390, 190);

        JLabel sectionTitle = createTitleLabel("SIMULATION SETTINGS");
        JLabel lblAlgorithm = createLabel("Algorithm:");
        JLabel lblTimeQuantum = createLabel("Time Quantum (RR):");
        JLabel lblMlfqTitle = new JLabel("MLFQ SETTINGS", SwingConstants.CENTER);
        lblMlfqTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblMlfqTitle.setForeground(BUTTON_BLUE);
        JLabel lblQ0 = createSmallCenteredLabel("Q0");
        JLabel lblQ1 = createSmallCenteredLabel("Q1");
        JLabel lblQ2 = createSmallCenteredLabel("Q2");
        JLabel lblQ3 = createSmallCenteredLabel("Q3");
        JLabel lblAllotment = createLabel("Allotment (ms):");

        cmbAlgorithm = new JComboBox<>(new String[]{
            "FCFS", "SJF", "SRTF", "Round Robin", "MLFQ"
        });
        cmbAlgorithm.setFont(NORMAL_FONT);
        cmbAlgorithm.setSelectedIndex(-1);
        cmbAlgorithm.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                updateAlgorithmFields();
            }
        });

        txtTimeQuantum = createTextField();
        txtQ0 = createTextField();
        txtQ1 = createTextField();
        txtQ2 = createTextField();
        txtQ3 = createTextField();
        txtAllotment = createTextField();

        GroupLayout layout = new GroupLayout(panel);
        panel.setLayout(layout);
        layout.setAutoCreateGaps(false);
        layout.setAutoCreateContainerGaps(false);

        GroupLayout.SequentialGroup qColumns = layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(lblQ0)
                        .addComponent(txtQ0, GroupLayout.PREFERRED_SIZE, 78, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED, 14, 14)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(lblQ1)
                        .addComponent(txtQ1, GroupLayout.PREFERRED_SIZE, 78, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED, 14, 14)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(lblQ2)
                        .addComponent(txtQ2, GroupLayout.PREFERRED_SIZE, 78, GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED, 14, 14)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.CENTER)
                        .addComponent(lblQ3)
                        .addComponent(txtQ3, GroupLayout.PREFERRED_SIZE, 78, GroupLayout.PREFERRED_SIZE));

        layout.setHorizontalGroup(layout.createSequentialGroup()
                .addGap(14)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                        .addComponent(sectionTitle, GroupLayout.PREFERRED_SIZE, 362, GroupLayout.PREFERRED_SIZE)
                        .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(lblAlgorithm, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE)
                                        .addComponent(lblTimeQuantum, GroupLayout.PREFERRED_SIZE, 150, GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING)
                                        .addComponent(cmbAlgorithm, GroupLayout.PREFERRED_SIZE, 206, GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtTimeQuantum, GroupLayout.PREFERRED_SIZE, 206, GroupLayout.PREFERRED_SIZE)))
                        .addComponent(lblMlfqTitle, GroupLayout.PREFERRED_SIZE, 362, GroupLayout.PREFERRED_SIZE)
                        .addGroup(qColumns)
                        .addGroup(layout.createSequentialGroup()
                                .addComponent(lblAllotment, GroupLayout.PREFERRED_SIZE, 120, GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtAllotment, GroupLayout.PREFERRED_SIZE, 236, GroupLayout.PREFERRED_SIZE)))
                .addGap(14));

        layout.setVerticalGroup(layout.createSequentialGroup()
                .addGap(10)
                .addComponent(sectionTitle, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                .addGap(4)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(lblAlgorithm, GroupLayout.PREFERRED_SIZE, 26, GroupLayout.PREFERRED_SIZE)
                        .addComponent(cmbAlgorithm, GroupLayout.PREFERRED_SIZE, 26, GroupLayout.PREFERRED_SIZE))
                .addGap(4)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(lblTimeQuantum, GroupLayout.PREFERRED_SIZE, 26, GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtTimeQuantum, GroupLayout.PREFERRED_SIZE, 26, GroupLayout.PREFERRED_SIZE))
                .addGap(4)
                .addComponent(lblMlfqTitle, GroupLayout.PREFERRED_SIZE, 16, GroupLayout.PREFERRED_SIZE)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(lblQ0, GroupLayout.PREFERRED_SIZE, 14, GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblQ1, GroupLayout.PREFERRED_SIZE, 14, GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblQ2, GroupLayout.PREFERRED_SIZE, 14, GroupLayout.PREFERRED_SIZE)
                        .addComponent(lblQ3, GroupLayout.PREFERRED_SIZE, 14, GroupLayout.PREFERRED_SIZE))
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(txtQ0, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtQ1, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtQ2, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtQ3, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE))
                .addGap(5)
                .addGroup(layout.createParallelGroup(GroupLayout.Alignment.BASELINE)
                        .addComponent(lblAllotment, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtAllotment, GroupLayout.PREFERRED_SIZE, 24, GroupLayout.PREFERRED_SIZE))
                .addGap(6));
    }

    private void buildRunButtonPanel(JPanel root) {
        JPanel panel = createPlainCard(root, 12, 514, 390, 44);
        RoundedButton btnRun = addButton(panel, "Run Simulation",
                BUTTON_BLUE, Color.WHITE, 14, 6, 362, 32);
        btnRun.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnRun.addActionListener(e -> btnRunSimulationActionPerformed());
    }

    private void buildResultsPanel(JPanel root) {
        JPanel panel = createCard(root, "RESULTS", 412, 10, 760, 210);

        RoundedButton btnExport = addButton(panel, "Export Results",
                BUTTON_GREEN, Color.WHITE, 618, 7, 128, 24);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.addActionListener(e -> btnExportResultsActionPerformed());

        resultTableModel = new DefaultTableModel(
                new Object[]{"PID", "AT", "BT", "CT", "TAT", "WT", "RT"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblResults = createTable(resultTableModel);
        JScrollPane scrollPane = new JScrollPane(tblResults);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBounds(14, 38, 732, 104);
        panel.add(scrollPane);

        lblAvgWaitingValue = addMetricCard(panel, "WT", new Color(150, 80, 190),
                "Average Waiting Time", 14, 150, 174, 48);
        lblAvgTurnaroundValue = addMetricCard(panel, "TA", new Color(65, 190, 80),
                "Average Turnaround Time", 196, 150, 174, 48);
        lblAvgResponseValue = addMetricCard(panel, "RT", new Color(255, 145, 25),
                "Average Response Time", 378, 150, 174, 48);
        lblTotalProcessesValue = addMetricCard(panel, "Σ", BUTTON_BLUE,
                "Total Processes", 560, 150, 174, 48);
    }

    private void buildGanttPanel(JPanel root) {
        JPanel panel = createCard(root,
                "GANTT CHART  (Each box represents 1 second)",
                412, 230, 760, 165);

        addLegend(panel, "P1", new Color(46, 120, 220), 560, 13);
        addLegend(panel, "P2", new Color(75, 195, 88), 610, 13);
        addLegend(panel, "P3", new Color(255, 135, 18), 660, 13);
        addLegend(panel, "Idle", new Color(205, 211, 220), 710, 13);

        pnlGanttCanvas = new GanttTimelinePanel();
        JScrollPane scrollPane = new JScrollPane(pnlGanttCanvas);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBounds(14, 46, 732, 58);
        panel.add(scrollPane);

        addQueueLegendPanel(panel);
    }

    private void addQueueLegendPanel(JPanel parent) {
        pnlQueueLegend = new JPanel(null);
        pnlQueueLegend.setBackground(Color.WHITE);
        pnlQueueLegend.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        pnlQueueLegend.setBounds(14, 110, 732, 42);
        parent.add(pnlQueueLegend);

        JLabel title = new JLabel("Queue Legend (MLFQ Levels)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 12));
        title.setForeground(TITLE_BLUE);
        title.setBounds(14, 5, 260, 18);
        pnlQueueLegend.add(title);

        addLegend(pnlQueueLegend, "Q0 (Highest)", new Color(46, 120, 220), 14, 22);
        addLegend(pnlQueueLegend, "Q1", new Color(75, 195, 88), 145, 22);
        addLegend(pnlQueueLegend, "Q2", new Color(255, 135, 18), 225, 22);
        addLegend(pnlQueueLegend, "Q3 (Lowest)", BUTTON_RED, 305, 22);
        addLegend(pnlQueueLegend, "Idle", new Color(205, 211, 220), 435, 22);

        JLabel note = new JLabel("Lower number = Higher Level");
        note.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        note.setBounds(540, 22, 180, 18);
        pnlQueueLegend.add(note);
    }

    private void buildSystemStatusPanel(JPanel root) {
        JPanel panel = createCard(root, "SYSTEM STATUS", 412, 405, 327, 150);

        addLabel(panel, "CPU:", 14, 39, 140, 22);
        txtCpuStatus = addTextField(panel, 145, 36, 120, 26);
        txtCpuStatus.setEditable(false);
        txtCpuStatus.setText("Idle");

        addLabel(panel, "Next Queue (MLFQ):", 14, 70, 140, 22);
        lblNextQueueValue = addValueLabel(panel, "-", 145, 70, 120, 22);

        addLabel(panel, "Remaining Time:", 14, 101, 140, 22);
        lblRemainingTimeValue = addValueLabel(panel, "-", 145, 101, 120, 22);

        addLabel(panel, "Simulation Speed:", 14, 124, 140, 22);
        sldSimulationSpeed = new JSlider(1, 20, 10);
        sldSimulationSpeed.setBackground(CARD_BACKGROUND);
        sldSimulationSpeed.setBounds(145, 122, 120, 24);
        sldSimulationSpeed.addChangeListener(e -> sldSimulationSpeedStateChanged());
        panel.add(sldSimulationSpeed);

        lblSpeedValue = addValueLabel(panel, "x1.0", 275, 124, 45, 22);
    }

    private void buildActionLogPanel(JPanel root) {
        JPanel panel = createCard(root, "ACTION LOG", 747, 405, 425, 150);

        txtActionLog = new JTextArea();
        txtActionLog.setEditable(false);
        txtActionLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtActionLog.setBackground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(txtActionLog);
        scrollPane.setBorder(new LineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBounds(14, 38, 397, 98);
        panel.add(scrollPane);
    }

    private void buildStatusBar(JPanel root) {
        JPanel panel = createPlainCard(root, 12, 566, 1160, 24);
        panel.setLayout(new BorderLayout());

        lblStatus = new JLabel("Ready");
        lblStatus.setFont(NORMAL_FONT);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 0));
        panel.add(lblStatus, BorderLayout.WEST);

        lblTotalTime = new JLabel("Total Time: 0");
        lblTotalTime.setFont(NORMAL_FONT);
        lblTotalTime.setHorizontalAlignment(SwingConstants.RIGHT);
        lblTotalTime.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        panel.add(lblTotalTime, BorderLayout.EAST);
    }

    private JPanel createCard(
            JPanel root,
            String title,
            int x,
            int y,
            int width,
            int height) {

        JPanel panel = createPlainCard(root, x, y, width, height);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(TITLE_BLUE);
        titleLabel.setBounds(12, 7, width - 24, 24);
        panel.add(titleLabel);

        return panel;
    }

    private JPanel createPlainCard(
            JPanel root,
            int x,
            int y,
            int width,
            int height) {

        JPanel panel = new JPanel(null);
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        panel.setBounds(x, y, width, height);
        root.add(panel);
        return panel;
    }

    private JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(TITLE_FONT);
        label.setForeground(TITLE_BLUE);
        return label;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(Color.BLACK);
        return label;
    }

    private JLabel createSmallCenteredLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Color.BLACK);
        return label;
    }

    private JTextField createTextField() {
        JTextField textField = new JTextField();
        textField.setFont(NORMAL_FONT);
        textField.setBorder(new LineBorder(new Color(198, 207, 218), 1, true));
        return textField;
    }

    private JLabel addLabel(
            JPanel parent,
            String text,
            int x,
            int y,
            int width,
            int height) {

        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(Color.BLACK);
        label.setBounds(x, y, width, height);
        parent.add(label);
        return label;
    }

    private JLabel addSmallLabel(
            JPanel parent,
            String text,
            int x,
            int y,
            int width,
            int height) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 11));
        label.setForeground(Color.BLACK);
        label.setBounds(x, y, width, height);
        parent.add(label);
        return label;
    }

    private JLabel addValueLabel(
            JPanel parent,
            String text,
            int x,
            int y,
            int width,
            int height) {

        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        label.setForeground(Color.BLACK);
        label.setBounds(x, y, width, height);
        parent.add(label);
        return label;
    }

    private JTextField addTextField(
            JPanel parent,
            int x,
            int y,
            int width,
            int height) {

        JTextField textField = new JTextField();
        textField.setFont(NORMAL_FONT);
        textField.setBorder(new LineBorder(new Color(198, 207, 218), 1, true));
        textField.setBounds(x, y, width, height);
        parent.add(textField);
        return textField;
    }

    private RoundedButton addButton(
            JPanel parent,
            String text,
            Color background,
            Color foreground,
            int x,
            int y,
            int width,
            int height) {

        RoundedButton button = new RoundedButton(text, background);
        button.setFont(BUTTON_FONT);
        button.setForeground(foreground);
        button.setMargin(new java.awt.Insets(0, 4, 0, 4));
        button.setBounds(x, y, width, height);
        parent.add(button);
        return button;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(NORMAL_FONT);
        table.setRowHeight(24);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);
        table.setGridColor(BORDER_COLOR);
        table.setShowGrid(true);
        table.setSelectionBackground(new Color(220, 235, 255));
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(new Color(248, 249, 252));
        table.getTableHeader().setForeground(Color.BLACK);
        ((DefaultTableCellRenderer) table.getTableHeader()
                .getDefaultRenderer()).setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, new CenterTableRenderer());
        return table;
    }

    private JLabel addMetricCard(
            JPanel parent,
            String icon,
            Color iconColor,
            String title,
            int x,
            int y,
            int width,
            int height) {

        if (!icon.matches("[A-Za-z0-9]+")) {
            icon = "TP";
        }

        JPanel card = new JPanel(null);
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        card.setBounds(x, y, width, height);
        parent.add(card);

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        iconLabel.setForeground(iconColor);
        iconLabel.setBounds(10, 12, 36, 30);
        card.add(iconLabel);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        titleLabel.setBounds(42, 8, width - 46, 18);
        card.add(titleLabel);

        JLabel valueLabel = new JLabel("0.00", SwingConstants.CENTER);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLabel.setBounds(48, 27, width - 56, 22);
        card.add(valueLabel);

        return valueLabel;
    }

    private void addLegend(
            JPanel parent,
            String text,
            Color color,
            int x,
            int y) {

        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setBorder(new LineBorder(BORDER_COLOR));
        swatch.setBounds(x, y + 4, 10, 10);
        parent.add(swatch);

        JLabel label = new JLabel(text);
        label.setFont(NORMAL_FONT);
        int labelWidth = Math.max(34, text.length() * 7 + 10);
        label.setBounds(x + 16, y, labelWidth, 18);
        parent.add(label);
    }

    private void btnAddActionPerformed() {
        try {
            String pid = txtPid.getText().trim();
            int arrival = parseNonNegative(txtArrivalTime, "Arrival Time");
            int burst = parsePositive(txtBurstTime, "Burst Time");

            if (pid.isEmpty()) {
                pid = "P" + (processTableModel.getRowCount() + 1);
            }

            if (isDuplicatePid(pid)) {
                showError("PID already exists in the process list.");
                return;
            }

            processTableModel.addRow(new Object[]{pid, arrival, burst});
            clearInputFields();
            lblStatus.setText("Process added.");

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void btnRemoveActionPerformed() {
        int selectedRow = tblProcessList.getSelectedRow();

        if (selectedRow == -1) {
            showError("Please select a process to remove.");
            return;
        }

        int modelRow = tblProcessList.convertRowIndexToModel(selectedRow);
        processTableModel.removeRow(modelRow);
        lblStatus.setText("Process removed.");
    }

    private void btnRandomActionPerformed() {
        String value = JOptionPane.showInputDialog(
                this,
                "Number of random processes:",
                "3");

        if (value == null) {
            return;
        }

        int count;

        try {
            count = Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            showError("Number of processes must be a whole number.");
            return;
        }

        if (count <= 0) {
            showError("Number of processes must be greater than zero.");
            return;
        }

        Random random = new Random();
        processTableModel.setRowCount(0);

        for (int i = 1; i <= count; i++) {
            int arrival = random.nextInt(10);
            int burst = random.nextInt(9) + 1;
            processTableModel.addRow(new Object[]{"P" + i, arrival, burst});
        }

        lblStatus.setText("Random processes generated.");
    }

    private void btnClearActionPerformed() {
        clearInputFields();
        clearSettingsFields();
        processTableModel.setRowCount(0);
        resultTableModel.setRowCount(0);
        clearResults();
        lblStatus.setText("Cleared.");
    }

    private void btnRunSimulationActionPerformed() {
        try {
            ArrayList<Process> processes = readProcessesFromTable();

            if (processes.isEmpty()) {
                showError("Please add at least one process.");
                return;
            }

            Object selectedAlgorithm = cmbAlgorithm.getSelectedItem();

            if (selectedAlgorithm == null) {
                showError("Please choose a scheduling algorithm.");
                return;
            }

            String algorithm = selectedAlgorithm.toString();
            ArrayList<GanttEntry> gantt;

            if (algorithm.equals("FCFS")) {
                gantt = FCFS.schedule(processes);
            } else if (algorithm.equals("SJF")) {
                gantt = SJF.schedule(processes);
            } else if (algorithm.equals("SRTF")) {
                gantt = SRTF.schedule(processes);
            } else if (algorithm.equals("Round Robin")) {
                requireField(
                        txtTimeQuantum,
                        "Please enter the Round Robin time quantum.");
                int quantum = parsePositive(txtTimeQuantum, "Time Quantum");
                gantt = RoundRobin.schedule(processes, quantum);
            } else {
                requireField(txtQ0, "Please enter the MLFQ Q0 time quantum.");
                requireField(txtQ1, "Please enter the MLFQ Q1 time quantum.");
                requireField(txtQ2, "Please enter the MLFQ Q2 time quantum.");
                requireField(txtQ3, "Please enter the MLFQ Q3 time quantum.");
                requireField(
                        txtAllotment,
                        "Please enter the MLFQ allotment time.");

                int q0 = parsePositive(txtQ0, "Q0 Quantum");
                int q1 = parsePositive(txtQ1, "Q1 Quantum");
                int q2 = parsePositive(txtQ2, "Q2 Quantum");
                int q3 = parsePositive(txtQ3, "Q3 Quantum");
                int allotment = parsePositive(txtAllotment, "Allotment");
                gantt = MLFQ.schedule(processes, q0, q1, q2, q3, allotment);
            }

            displayResults(processes, gantt);
            displayActionLog(gantt);
            txtCpuStatus.setText("Idle");
            lblNextQueueValue.setText("-");
            lblRemainingTimeValue.setText("-");
            lblStatus.setText(algorithm + " simulation finished.");

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void btnExportResultsActionPerformed() {
        if (!hasSimulationResults()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please run a simulation first.",
                    "Export Results",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Results");
        fileChooser.setSelectedFile(new File("simulation_results.txt"));
        fileChooser.setFileFilter(
                new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        int userChoice = fileChooser.showSaveDialog(this);

        if (userChoice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = addTxtExtensionIfNeeded(
                fileChooser.getSelectedFile());

        if (selectedFile.exists()) {
            int overwriteChoice = JOptionPane.showConfirmDialog(
                    this,
                    "File already exists. Overwrite it?",
                    "Confirm Export",
                    JOptionPane.YES_NO_OPTION);

            if (overwriteChoice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try (PrintWriter writer = new PrintWriter(selectedFile)) {
            writeExportFile(writer);
            lblStatus.setText("Results exported.");

            JOptionPane.showMessageDialog(
                    this,
                    "Results exported successfully.",
                    "Export Results",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Unable to export results: " + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sldSimulationSpeedStateChanged() {
        double speed = sldSimulationSpeed.getValue() / 10.0;
        lblSpeedValue.setText(String.format("x%.1f", speed));
    }

    private void updateAlgorithmFields() {
        Object selectedAlgorithm = cmbAlgorithm.getSelectedItem();
        boolean roundRobin = "Round Robin".equals(selectedAlgorithm);
        boolean mlfq = isMlfqSelected();

        txtTimeQuantum.setEditable(roundRobin);
        txtQ0.setEditable(mlfq);
        txtQ1.setEditable(mlfq);
        txtQ2.setEditable(mlfq);
        txtQ3.setEditable(mlfq);
        txtAllotment.setEditable(mlfq);

        txtTimeQuantum.setBackground(Color.WHITE);
        txtQ0.setBackground(Color.WHITE);
        txtQ1.setBackground(Color.WHITE);
        txtQ2.setBackground(Color.WHITE);
        txtQ3.setBackground(Color.WHITE);
        txtAllotment.setBackground(Color.WHITE);

        if (pnlQueueLegend != null) {
            pnlQueueLegend.setVisible(mlfq);
        }

        if (pnlGanttCanvas != null) {
            pnlGanttCanvas.setShowQueueLabels(mlfq);
        }

        if (lblStatus != null) {
            if (roundRobin) {
                lblStatus.setText("Enter Round Robin time quantum.");
                SwingUtilities.invokeLater(() -> txtTimeQuantum.requestFocusInWindow());
            } else if (mlfq) {
                lblStatus.setText("Enter MLFQ Q0-Q3 time quantum and allotment.");
                SwingUtilities.invokeLater(() -> txtQ0.requestFocusInWindow());
            } else if (selectedAlgorithm != null) {
                lblStatus.setText("Ready");
            }
        }
    }

    private boolean isMlfqSelected() {
        return "MLFQ".equals(cmbAlgorithm.getSelectedItem());
    }

    private void displayResults(
            ArrayList<Process> processes,
            ArrayList<GanttEntry> gantt) {

        resultTableModel.setRowCount(0);

        for (Process process : processes) {
            resultTableModel.addRow(new Object[]{
                process.getId(),
                process.getArrivalTime(),
                process.getBurstTime(),
                process.getCompletionTime(),
                process.getTurnaroundTime(),
                process.getWaitingTime(),
                process.getResponseTime()
            });
        }

        lblAvgWaitingValue.setText(String.format("%.2f",
                MetricsCalculator.getAverageWaitingTime(processes)));
        lblAvgTurnaroundValue.setText(String.format("%.2f",
                MetricsCalculator.getAverageTurnaroundTime(processes)));
        lblAvgResponseValue.setText(String.format("%.2f",
                MetricsCalculator.getAverageResponseTime(processes)));
        lblTotalProcessesValue.setText(String.valueOf(processes.size()));

        pnlGanttCanvas.setShowQueueLabels(isMlfqSelected());
        pnlGanttCanvas.setEntries(gantt);

        int totalTime = 0;

        if (!gantt.isEmpty()) {
            totalTime = gantt.get(gantt.size() - 1).getEndTime();
        }

        lblTotalTime.setText("Total Time: " + totalTime);
    }

    private void displayActionLog(ArrayList<GanttEntry> gantt) {
        StringBuilder log = new StringBuilder();
        log.append("[00:00] Simulation started...\n");

        int lastEnd = 0;

        for (GanttEntry entry : gantt) {
            if (entry.getStartTime() > lastEnd) {
                log.append(String.format("[%02d:%02d] CPU idle.\n",
                        0,
                        lastEnd));
            }

            log.append(String.format("[%02d:%02d] %s started executing%s.\n",
                    0,
                    entry.getStartTime(),
                    entry.getProcessId(),
                    getQueueLogText(entry)));

            lastEnd = entry.getEndTime();
        }

        Map<String, Integer> completionTimes = new HashMap<>();

        for (GanttEntry entry : gantt) {
            completionTimes.put(entry.getProcessId(), entry.getEndTime());
        }

        for (Map.Entry<String, Integer> entry : completionTimes.entrySet()) {
            log.append(String.format("[%02d:%02d] %s completed.\n",
                    0,
                    entry.getValue(),
                    entry.getKey()));
        }

        log.append(String.format("[%02d:%02d] Simulation finished.",
                0,
                lastEnd));

        txtActionLog.setText(log.toString());
        txtActionLog.setCaretPosition(0);
    }

    private boolean hasSimulationResults() {
        return resultTableModel.getRowCount() > 0 && pnlGanttCanvas.hasEntries();
    }

    private File addTxtExtensionIfNeeded(File file) {
        String path = file.getAbsolutePath();

        if (!path.toLowerCase().endsWith(".txt")) {
            return new File(path + ".txt");
        }

        return file;
    }

    private void writeExportFile(PrintWriter writer) {
        writer.println("CPU SCHEDULING SIMULATION RESULTS");
        writer.println();
        writer.println("Selected scheduling algorithm: "
                + getSelectedAlgorithmText());
        writer.println();

        writer.println("Gantt Chart execution order:");

        for (GanttEntry entry : pnlGanttCanvas.getEntries()) {
            writer.printf("%d - %d\t%s%n",
                    entry.getStartTime(),
                    entry.getEndTime(),
                    getExportGanttLabel(entry));
        }

        writer.println();
        writer.println("Process Results:");
        writer.printf("%-12s %-12s %-12s %-12s %-12s %-12s %-12s%n",
                "Process ID",
                "Arrival",
                "Burst",
                "Completion",
                "Turnaround",
                "Waiting",
                "Response");

        for (int row = 0; row < resultTableModel.getRowCount(); row++) {
            writer.printf("%-12s %-12s %-12s %-12s %-12s %-12s %-12s%n",
                    resultTableModel.getValueAt(row, 0),
                    resultTableModel.getValueAt(row, 1),
                    resultTableModel.getValueAt(row, 2),
                    resultTableModel.getValueAt(row, 3),
                    resultTableModel.getValueAt(row, 4),
                    resultTableModel.getValueAt(row, 5),
                    resultTableModel.getValueAt(row, 6));
        }

        writer.println();
        writer.println("Average Turnaround Time: "
                + lblAvgTurnaroundValue.getText());
        writer.println("Average Waiting Time: "
                + lblAvgWaitingValue.getText());
        writer.println("Average Response Time: "
                + lblAvgResponseValue.getText());
        writer.println("Total number of processes: "
                + lblTotalProcessesValue.getText());
    }

    private String getSelectedAlgorithmText() {
        Object selectedAlgorithm = cmbAlgorithm.getSelectedItem();

        if (selectedAlgorithm == null) {
            return "Not selected";
        }

        return selectedAlgorithm.toString();
    }

    private String getExportGanttLabel(GanttEntry entry) {
        if ("Idle".equalsIgnoreCase(entry.getProcessId())) {
            return "Idle";
        }

        if (isMlfqSelected()
                && entry.getQueue() != null
                && entry.getQueue().trim().startsWith("Q")) {
            return entry.getProcessId() + " (" + entry.getQueue().trim() + ")";
        }

        return entry.getProcessId();
    }

    private ArrayList<Process> readProcessesFromTable() {
        ArrayList<Process> processes = new ArrayList<>();

        for (int i = 0; i < processTableModel.getRowCount(); i++) {
            String pid = processTableModel.getValueAt(i, 0).toString();
            int arrival = Integer.parseInt(processTableModel.getValueAt(i, 1).toString());
            int burst = Integer.parseInt(processTableModel.getValueAt(i, 2).toString());
            processes.add(new Process(pid, arrival, burst));
        }

        return processes;
    }

    private String getQueueLogText(GanttEntry entry) {
        if (!isMlfqSelected()
                || entry.getQueue() == null
                || entry.getQueue().trim().isEmpty()
                || "Idle".equals(entry.getQueue())) {
            return "";
        }

        return " at " + entry.getQueue();
    }

    private int parseNonNegative(JTextField field, String fieldName) {
        int value = parseWholeNumber(field, fieldName);

        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cannot be negative.");
        }

        return value;
    }

    private void requireField(JTextField field, String message) {
        if (field.getText().trim().isEmpty()) {
            field.requestFocusInWindow();
            throw new IllegalArgumentException(message);
        }
    }

    private int parsePositive(JTextField field, String fieldName) {
        int value = parseWholeNumber(field, fieldName);

        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero.");
        }

        return value;
    }

    private int parseWholeNumber(JTextField field, String fieldName) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(fieldName + " must be a whole number.");
        }
    }

    private boolean isDuplicatePid(String pid) {
        for (int i = 0; i < processTableModel.getRowCount(); i++) {
            String existingPid = processTableModel.getValueAt(i, 0).toString();
            if (pid.equalsIgnoreCase(existingPid)) {
                return true;
            }
        }

        return false;
    }

    private void clearInputFields() {
        txtPid.setText("");
        txtArrivalTime.setText("");
        txtBurstTime.setText("");
        txtPid.requestFocus();
    }

    private void clearSettingsFields() {
        cmbAlgorithm.setSelectedIndex(-1);
        txtTimeQuantum.setText("");
        txtQ0.setText("");
        txtQ1.setText("");
        txtQ2.setText("");
        txtQ3.setText("");
        txtAllotment.setText("");
        updateAlgorithmFields();
    }

    private void clearResults() {
        lblAvgWaitingValue.setText("0.00");
        lblAvgTurnaroundValue.setText("0.00");
        lblAvgResponseValue.setText("0.00");
        lblTotalProcessesValue.setText("0");
        lblTotalTime.setText("Total Time: 0");
        txtActionLog.setText("");
        txtCpuStatus.setText("");
        lblNextQueueValue.setText("");
        lblRemainingTimeValue.setText("");
        pnlGanttCanvas.setEntries(new ArrayList<GanttEntry>());
    }

    private void addSampleProcesses() {
        processTableModel.addRow(new Object[]{"P1", 5, 8});
        processTableModel.addRow(new Object[]{"P2", 4, 9});
        processTableModel.addRow(new Object[]{"P3", 5, 9});
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ex) {
            // Use the default Swing look and feel if the system one is unavailable.
        }

        SwingUtilities.invokeLater(() -> {
            CPUSchedulingSimulatorFrame frame = new CPUSchedulingSimulatorFrame();
            frame.setVisible(true);
        });
    }

    private static class CenterTableRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean isSelected,
                boolean hasFocus,
                int row,
                int column) {

            Component component = super.getTableCellRendererComponent(
                    table,
                    value,
                    isSelected,
                    hasFocus,
                    row,
                    column);

            setHorizontalAlignment(SwingConstants.CENTER);
            return component;
        }
    }

    private static class RoundedButton extends javax.swing.JButton {

        private final Color buttonColor;

        public RoundedButton(String text, Color buttonColor) {
            super(text);
            this.buttonColor = buttonColor;
            setBorderPainted(false);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (getModel().isPressed()) {
                g.setColor(buttonColor.darker());
            } else if (getModel().isRollover()) {
                g.setColor(buttonColor.brighter());
            } else {
                g.setColor(buttonColor);
            }

            g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    private static class GanttTimelinePanel extends JPanel {

        private final ArrayList<GanttEntry> entries;
        private boolean showQueueLabels;

        public GanttTimelinePanel() {
            entries = new ArrayList<>();
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(720, 62));
        }

        public void setShowQueueLabels(boolean showQueueLabels) {
            this.showQueueLabels = showQueueLabels;
            repaint();
        }

        public void setEntries(ArrayList<GanttEntry> newEntries) {
            entries.clear();
            entries.addAll(createDisplayEntries(newEntries));

            int totalTime = 0;

            if (!entries.isEmpty()) {
                totalTime = entries.get(entries.size() - 1).getEndTime();
            }

            int width = Math.max(720, totalTime * 18 + 40);
            setPreferredSize(new Dimension(width, 62));
            revalidate();
            repaint();
        }

        public boolean hasEntries() {
            return !entries.isEmpty();
        }

        public ArrayList<GanttEntry> getEntries() {
            return new ArrayList<>(entries);
        }

        private ArrayList<GanttEntry> createDisplayEntries(
                ArrayList<GanttEntry> source) {

            ArrayList<GanttEntry> displayEntries = new ArrayList<>();
            int lastEnd = 0;

            for (GanttEntry entry : source) {
                if (entry.getStartTime() > lastEnd) {
                    displayEntries.add(new GanttEntry(
                            "Idle",
                            lastEnd,
                            entry.getStartTime(),
                            "Idle"));
                }

                displayEntries.add(entry);
                lastEnd = entry.getEndTime();
            }

            return displayEntries;
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (entries.isEmpty()) {
                g.dispose();
                return;
            }

            int x = 0;
            int y = 8;
            int blockHeight = 28;
            int unitWidth = 18;

            g.setFont(new Font("Segoe UI", Font.BOLD, 11));

            for (GanttEntry entry : entries) {
                int duration = entry.getEndTime() - entry.getStartTime();
                int width = Math.max(30, duration * unitWidth);
                String label = getDisplayLabel(entry);
                String processId = getBaseProcessId(entry.getProcessId());

                g.setColor(getProcessColor(processId));
                g.fillRect(x, y, width, blockHeight);

                g.setColor(new Color(180, 180, 180));
                g.setStroke(new BasicStroke(1));
                g.drawRect(x, y, width, blockHeight);

                g.setColor(Color.WHITE);

                if ("Idle".equalsIgnoreCase(processId)) {
                    g.setColor(Color.BLACK);
                }

                FontMetrics metrics = g.getFontMetrics();
                int textX = x + (width - metrics.stringWidth(label)) / 2;
                int textY = y + ((blockHeight - metrics.getHeight()) / 2)
                        + metrics.getAscent();
                g.drawString(label, textX, textY);

                g.setColor(Color.BLACK);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g.drawString(String.valueOf(entry.getStartTime()), x, y + 46);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));

                x += width;
            }

            GanttEntry lastEntry = entries.get(entries.size() - 1);
            g.setColor(Color.BLACK);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.drawString(String.valueOf(lastEntry.getEndTime()), x - 5, y + 46);

            g.dispose();
        }

        private String getDisplayLabel(GanttEntry entry) {
            String processId = getBaseProcessId(entry.getProcessId());

            if ("Idle".equalsIgnoreCase(processId)) {
                return "Idle";
            }

            if (showQueueLabels
                    && entry.getQueue() != null
                    && entry.getQueue().trim().startsWith("Q")) {
                return processId + " (" + entry.getQueue().trim() + ")";
            }

            return processId;
        }

        private String getBaseProcessId(String processId) {
            if (processId == null) {
                return "";
            }

            String cleanedId = processId.trim();
            int queueLabelStart = cleanedId.indexOf(" (Q");

            if (queueLabelStart > 0) {
                return cleanedId.substring(0, queueLabelStart).trim();
            }

            return cleanedId;
        }

        private Color getProcessColor(String processId) {
            if ("P1".equalsIgnoreCase(processId)) {
                return new Color(46, 120, 220);
            } else if ("P2".equalsIgnoreCase(processId)) {
                return new Color(75, 195, 88);
            } else if ("P3".equalsIgnoreCase(processId)) {
                return new Color(255, 135, 18);
            } else if ("Idle".equalsIgnoreCase(processId)) {
                return new Color(205, 211, 220);
            }

            return new Color(130, 155, 210);
        }
    }
}
