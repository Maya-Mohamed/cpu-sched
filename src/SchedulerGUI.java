import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.*;

public class SchedulerGUI extends JFrame {

    private final JComboBox<String> algoBox = new JComboBox<>(new String[]{"ACS", "SJF"});
    private final JSpinner quantumSpin = new JSpinner(new SpinnerNumberModel(3, 1, 100, 1));
    private final JSpinner csSpin = new JSpinner(new SpinnerNumberModel(0, 0, 20, 1));
    private final DefaultTableModel procModel = new DefaultTableModel(
            new Object[]{"ID", "Arrival", "Burst", "Priority"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return true; }
    };
    private final JTable procTable = new JTable(procModel);
    private final GanttPanel gantt = new GanttPanel();
    private final JTable metricsTable;
    private final JTextArea tierArea = new JTextArea();
    private final JTextArea timelineArea = new JTextArea();
    private final JLabel summaryLabel = new JLabel("Run a simulation to see results.");
    private SimulationResult lastResult;

    private static final Color[] PROC_COLORS = {
            new Color(66, 133, 244), new Color(234, 67, 53), new Color(251, 188, 5),
            new Color(52, 168, 83), new Color(171, 71, 188), new Color(255, 112, 67),
            new Color(0, 172, 193), new Color(124, 179, 66)
    };

    public SchedulerGUI() {
        super("CPU Scheduler Simulator — ACS / SJF");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);

        // ---------- top control panel ----------
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Scheduler:"));
        controls.add(algoBox);
        controls.add(new JLabel("Quantum Q:"));
        controls.add(quantumSpin);
        controls.add(new JLabel("Context Switch CS:"));
        controls.add(csSpin);
        controls.add(new JLabel("  Processes:"));
        JButton addBtn = new JButton("Add");
        JButton delBtn = new JButton("Remove");
        JButton tc1Btn = new JButton("Load TC1");
        JButton tc2Btn = new JButton("Load TC2");
        JButton runBtn = new JButton("Run");
        runBtn.setFont(runBtn.getFont().deriveFont(Font.BOLD));
        controls.add(addBtn); controls.add(delBtn);
        controls.add(tc1Btn); controls.add(tc2Btn); controls.add(runBtn);

        addBtn.addActionListener(e -> procModel.addRow(new Object[]{procModel.getRowCount() + 1, 0, 5, 3}));
        delBtn.addActionListener(e -> {
            int r = procTable.getSelectedRow();
            if (r >= 0) procModel.removeRow(r);
        });
        tc1Btn.addActionListener(e -> loadPreset(
                new int[][]{{1, 0, 4, 2}, {2, 1, 7, 3}, {3, 3, 2, 1}}, 3, 0));
        tc2Btn.addActionListener(e -> loadPreset(
                new int[][]{{1, 0, 5, 4}, {2, 1, 6, 2}, {3, 4, 4, 3}}, 3, 1));
        runBtn.addActionListener(e -> runSimulation());

        // ---------- process table ----------
        JPanel procPanel = new JPanel(new BorderLayout());
        procPanel.setBorder(BorderFactory.createTitledBorder("Processes (ID, Arrival, Burst, Priority)"));
        procPanel.add(new JScrollPane(procTable), BorderLayout.CENTER);
        procTable.setPreferredScrollableViewportSize(new Dimension(500, 140));

        // ---------- results tabs ----------
        JTabbedPane tabs = new JTabbedPane();

        JPanel ganttWrap = new JPanel(new BorderLayout());
        ganttWrap.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));
        ganttWrap.add(gantt, BorderLayout.CENTER);
        tabs.addTab("Gantt Chart", ganttWrap);

        String[] mcols = {"Proc", "Arr", "Fin", "TAT", "WT", "RT"};
        metricsTable = new JTable(new DefaultTableModel(mcols, 0));
        metricsTable.setEnabled(false);
        JPanel metPanel = new JPanel(new BorderLayout());
        metPanel.setBorder(BorderFactory.createTitledBorder("Metrics"));
        metPanel.add(new JScrollPane(metricsTable), BorderLayout.CENTER);
        tabs.addTab("Metrics", metPanel);

        tierArea.setEditable(false);
        tierArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel tierPanel = new JPanel(new BorderLayout());
        tierPanel.setBorder(BorderFactory.createTitledBorder("Tier Matrix (ACS only)"));
        tierPanel.add(new JScrollPane(tierArea), BorderLayout.CENTER);
        tabs.addTab("Tier Matrix", tierPanel);

        timelineArea.setEditable(false);
        timelineArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel tlPanel = new JPanel(new BorderLayout());
        tlPanel.setBorder(BorderFactory.createTitledBorder("Execution Timeline"));
        tlPanel.add(new JScrollPane(timelineArea), BorderLayout.CENTER);
        tabs.addTab("Timeline", tlPanel);

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summary.setBorder(BorderFactory.createTitledBorder("Summary"));
        summary.add(summaryLabel);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(procPanel, BorderLayout.NORTH);
        bottom.add(tabs, BorderLayout.CENTER);
        bottom.add(summary, BorderLayout.SOUTH);

        JPanel left = new JPanel(new BorderLayout());
        left.add(controls, BorderLayout.NORTH);
        left.add(bottom, BorderLayout.CENTER);

        setContentPane(left);
        loadPreset(new int[][]{{1, 0, 4, 2}, {2, 1, 7, 3}, {3, 3, 2, 1}}, 3, 0);
        algoBox.addActionListener(e -> {
            boolean acs = algoBox.getSelectedIndex() == 0;
            quantumSpin.setEnabled(acs);
        });
    }

    private void loadPreset(int[][] rows, int q, int cs) {
        procModel.setRowCount(0);
        for (int[] r : rows) procModel.addRow(new Object[]{r[0], r[1], r[2], r[3]});
        quantumSpin.setValue(q);
        csSpin.setValue(cs);
        clearResults();
    }

    private void clearResults() {
        metricsTable.setModel(new DefaultTableModel(new String[]{"Proc","Arr","Fin","TAT","WT","RT"}, 0));
        tierArea.setText("");
        timelineArea.setText("");
        gantt.setResult(null);
        gantt.repaint();
        summaryLabel.setText("Run a simulation to see results.");
    }

    private void runSimulation() {
        try {
            List<Process> procs = new ArrayList<>();
            for (int i = 0; i < procModel.getRowCount(); i++) {
                int id = Integer.parseInt(procModel.getValueAt(i, 0).toString().trim());
                int arr = Integer.parseInt(procModel.getValueAt(i, 1).toString().trim());
                int burst = Integer.parseInt(procModel.getValueAt(i, 2).toString().trim());
                int pri = Integer.parseInt(procModel.getValueAt(i, 3).toString().trim());
                if (burst <= 0) throw new NumberFormatException("burst must be > 0");
                procs.add(new Process(id, arr, burst, pri));
            }
            if (procs.isEmpty()) throw new IllegalArgumentException("Add at least one process.");

            int q = (Integer) quantumSpin.getValue();
            int cs = (Integer) csSpin.getValue();
            boolean acs = algoBox.getSelectedIndex() == 0;

            SimulationResult r = acs
                    ? ACSScheduler.schedule(procs, q, cs)
                    : SJF.schedule(procs.stream()
                            .map(p -> new Process(p.id, p.arrivaltime, p.bursttime)).toList(), cs);

            lastResult = r;
            gantt.setResult(r);
            gantt.repaint();

            Metrics.Summary s = Metrics.summarize(r);
            DefaultTableModel mm = (DefaultTableModel) metricsTable.getModel();
            mm.setRowCount(0);
            for (Metrics.ProcMetrics m : s.rows) {
                mm.addRow(new Object[]{"P" + m.id, m.arrival, m.finish, m.tat, m.wt, m.rt});
            }
            summaryLabel.setText(String.format(
                    "%s | AvgTAT=%.2f  AvgWT=%.2f  AvgRT=%.2f  TotalTime=%d  CS=%d (%d t)  Idle=%d  CPU=%.1f%%",
                    r.algorithmName, s.avgTAT, s.avgWT, s.avgRT, s.totalTime,
                    s.csCount, s.csTime, s.idleTime, s.cpuUtilization));

            if (acs) {
                StringBuilder sb = new StringBuilder();
                for (String line : Metrics.tierMatrix(r)) sb.append(line).append('\n');
                tierArea.setText(sb.toString());
                tierArea.setCaretPosition(0);
            } else {
                tierArea.setText("(Tier matrix is only applicable to ACS)");
            }

            StringBuilder tb = new StringBuilder();
            for (ExecutionSlice sl : r.timeline) {
                tb.append(String.format("%-4s : %3d - %3d%n", sl.processname, sl.starttime, sl.endtime));
            }
            timelineArea.setText(tb.toString());
            timelineArea.setCaretPosition(0);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Input error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Gantt chart panel ----------------
    static class GanttPanel extends JPanel {
        private SimulationResult result;

        void setResult(SimulationResult r) { this.result = r; }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);
            if (result == null || result.timeline.isEmpty() || result.totalTime <= 0) {
                g2.setColor(Color.GRAY);
                g2.drawString("No data — run a simulation", 20, 30);
                return;
            }

            int left = 40, right = 20, top = 30, bottom = 40;
            int chartW = w - left - right;
            int chartH = h - top - bottom;
            double unit = (double) chartW / result.totalTime;

            // time axis
            g2.setColor(Color.BLACK);
            g2.drawLine(left, top + chartH, left + chartW, top + chartH);
            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 10));
            for (int t = 0; t <= result.totalTime; t++) {
                int x = left + (int) Math.round(t * unit);
                g2.drawLine(x, top + chartH, x, top + chartH + 5);
                g2.drawString(String.valueOf(t), x - 4, top + chartH + 18);
            }

            int rowH = Math.min(34, chartH / 3);
            int midY = top + chartH / 2;

            for (ExecutionSlice sl : result.timeline) {
                int x1 = left + (int) Math.round(sl.starttime * unit);
                int x2 = left + (int) Math.round(sl.endtime * unit);
                if (x2 <= x1) x2 = x1 + 1;
                String name = sl.processname;
                Color c;
                if (name.equals("CS")) {
                    c = new Color(180, 180, 180);
                } else if (name.equals("IDLE")) {
                    c = new Color(235, 235, 235);
                } else {
                    int id = Integer.parseInt(name.substring(1));
                    c = PROC_COLORS[Math.floorMod(id - 1, PROC_COLORS.length)];
                }
                g2.setColor(c);
                g2.fillRect(x1, midY - rowH / 2, x2 - x1, rowH);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRect(x1, midY - rowH / 2, x2 - x1, rowH);
                if (x2 - x1 > 24) {
                    g2.setColor(Color.WHITE);
                    g2.drawString(name, x1 + 4, midY + 4);
                }
            }

            // legend
            int lx = left;
            int ly = top - 12;
            for (int i = 0; i < Math.min(result.processes.size(), PROC_COLORS.length); i++) {
                Process p = result.processes.get(i);
                g2.setColor(PROC_COLORS[Math.floorMod(p.id - 1, PROC_COLORS.length)]);
                g2.fillRect(lx, ly - 10, 12, 12);
                g2.setColor(Color.BLACK);
                g2.drawString("P" + p.id, lx + 16, ly);
                lx += 45;
            }
            g2.setColor(new Color(180, 180, 180));
            g2.fillRect(lx, ly - 10, 12, 12);
            g2.setColor(Color.BLACK);
            g2.drawString("CS", lx + 16, ly);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SchedulerGUI().setVisible(true));
    }
}
