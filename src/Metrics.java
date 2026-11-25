import java.util.*;

public class Metrics {

    public static class ProcMetrics {
        public int id, arrival, finish, tat, wt, rt;
    }

    public static class Summary {
        public List<ProcMetrics> rows = new ArrayList<>();
        public double avgTAT, avgWT, avgRT;
        public int totalTime, csCount, csTime, idleTime;
        public double cpuUtilization;
    }

    public static Summary summarize(SimulationResult r) {
        Summary s = new Summary();
        s.totalTime = r.totalTime;
        s.csCount = r.contextSwitchCount;
        s.csTime = r.totalContextSwitchTime;
        s.idleTime = r.totalIdleTime;
        double tat = 0, wt = 0, rt = 0;
        for (Process p : r.processes) {
            ProcMetrics m = new ProcMetrics();
            m.id = p.id;
            m.arrival = p.arrivaltime;
            m.finish = p.finishTime;
            m.tat = p.finishTime - p.arrivaltime;
            m.wt = m.tat - p.bursttime;
            m.rt = p.firststarttime - p.arrivaltime;
            s.rows.add(m);
            tat += m.tat;
            wt += m.wt;
            rt += m.rt;
        }
        int n = r.processes.size();
        s.avgTAT = tat / n;
        s.avgWT = wt / n;
        s.avgRT = rt / n;
        int busy = 0;
        for (ExecutionSlice sl : r.timeline) {
            if (sl.processname.startsWith("P")) busy += sl.getDuration();
        }
        s.cpuUtilization = r.totalTime == 0 ? 0 : 100.0 * busy / r.totalTime;
        return s;
    }

    // ---------- per-time-step tier matrix reconstruction ----------

    private static final int AGING_INTERVAL = 4;

    private static int effPriority(Process p, int t) {
        int waited = Math.max(0, t - p.tier2entrytime);
        return Math.max(1, p.initialpriority - waited / AGING_INTERVAL);
    }

    private static int executedBefore(Process p, List<ExecutionSlice> timeline, int t) {
        int name = p.id;
        int sum = 0;
        for (ExecutionSlice sl : timeline) {
            if (sl.endtime <= t) {
                if (sl.processname.equals("P" + name)) sum += sl.getDuration();
            } else {
                break;
            }
        }
        return sum;
    }

    private static String fmtProc(Process p, int t, List<ExecutionSlice> timeline) {
        int rem = p.bursttime - executedBefore(p, timeline, t);
        return "P" + p.id + "(rem:" + rem + ",pri:" + effPriority(p, t) + ")";
    }

    private static int cmpTier2(Process a, Process b, int t) {
        int ea = effPriority(a, t), eb = effPriority(b, t);
        if (ea != eb) return ea - eb;
        if (a.tier2entrytime != b.tier2entrytime) return a.tier2entrytime - b.tier2entrytime;
        return a.id - b.id;
    }

    public static List<String> tierMatrix(SimulationResult r) {
        List<Process> procs = r.processes;
        List<ExecutionSlice> tl = r.timeline;

        // first slice start/end per process (tier1 slice), and finish
        Map<Integer, int[]> sliceBounds = new HashMap<>();
        for (Process p : procs) {
            for (ExecutionSlice sl : tl) {
                if (sl.processname.equals("P" + p.id)) {
                    sliceBounds.putIfAbsent(p.id, new int[]{sl.starttime, sl.endtime});
                }
            }
        }

        List<String> rows = new ArrayList<>();
        rows.add("Time | Running      | Tier 1 (RR queue)              | Tier 2 (priority queue)");
        rows.add("-----+--------------+--------------------------------+--------------------------------");

        for (int t = 0; t < r.totalTime; t++) {
            // who is running during [t, t+1)
            String running = "-";
            for (ExecutionSlice sl : tl) {
                if (sl.starttime <= t && t < sl.endtime) {
                    running = sl.processname;
                    break;
                }
            }

            List<Process> tier1 = new ArrayList<>();
            List<Process> tier2 = new ArrayList<>();
            for (Process p : procs) {
                if (p.arrivaltime > t || p.finishTime <= t) continue;
                int[] b = sliceBounds.get(p.id);
                boolean started = b != null && b[0] <= t;
                if (!started) {
                    // arrived, not yet dispatched -> Tier 1 waiting
                    tier1.add(p);
                } else if (b[1] <= t && p.tier2entrytime >= 0 && p.tier2entrytime <= t
                        && p.finishTime > t) {
                    // demoted and not finished -> Tier 2 waiting (or about to run)
                    if (!(running.equals("P" + p.id))) tier2.add(p);
                }
                // if currently running its tier2 slice, exclude from queue display
            }
            // order tier1 by admission (arrival, then id)
            tier1.sort(Comparator.comparingInt((Process p) -> p.arrivaltime).thenComparingInt(p -> p.id));
            final int ft = t;
            tier2.sort((a, b) -> cmpTier2(a, b, ft));

            String t1 = tier1.isEmpty() ? "Empty" : joinProcs(tier1, t, tl);
            String t2 = tier2.isEmpty() ? "Empty" : joinProcs(tier2, t, tl);
            rows.add(String.format("%-4d | %-12s | %-30s | %s", t, running, t1, t2));
        }
        return rows;
    }

    private static String joinProcs(List<Process> list, int t, List<ExecutionSlice> tl) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(fmtProc(list.get(i), t, tl));
        }
        return sb.append("]").toString();
    }

    public static void printSummary(String label, SimulationResult r) {
        Summary s = summarize(r);
        System.out.println("=== " + label + " ===");
        System.out.printf("%-6s %-8s %-8s %-8s %-8s %-8s%n",
                "Proc", "Arr", "Fin", "TAT", "WT", "RT");
        for (ProcMetrics m : s.rows) {
            System.out.printf("%-6s %-8d %-8d %-8d %-8d %-8d%n",
                    "P" + m.id, m.arrival, m.finish, m.tat, m.wt, m.rt);
        }
        System.out.printf("AvgTAT=%.2f  AvgWT=%.2f  AvgRT=%.2f  TotalTime=%d  CS=%d (%d t)  Idle=%d  CPUutil=%.1f%%%n%n",
                s.avgTAT, s.avgWT, s.avgRT, s.totalTime, s.csCount, s.csTime, s.idleTime, s.cpuUtilization);
    }
}
