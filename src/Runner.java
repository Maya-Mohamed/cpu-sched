import java.util.*;

public class Runner {

    static List<Process> tc1() {
        return Arrays.asList(
                new Process(1, 0, 4, 2),
                new Process(2, 1, 7, 3),
                new Process(3, 3, 2, 1));
    }

    static List<Process> tc2() {
        return Arrays.asList(
                new Process(1, 0, 5, 4),
                new Process(2, 1, 6, 2),
                new Process(3, 4, 4, 3));
    }

    public static void main(String[] args) {
        // Canonical matrices
        SimulationResult r1 = ACSScheduler.schedule(tc1(), 3, 0);
        System.out.println("##### TC1 ACS Q=3 CS=0 tier matrix #####");
        Metrics.tierMatrix(r1).forEach(System.out::println);
        Metrics.printSummary("TC1 ACS Q=3 CS=0", r1);

        SimulationResult r2 = ACSScheduler.schedule(tc2(), 3, 1);
        System.out.println("##### TC2 ACS Q=3 CS=1 tier matrix #####");
        Metrics.tierMatrix(r2).forEach(System.out::println);
        Metrics.printSummary("TC2 ACS Q=3 CS=1", r2);

        // Sweeps
        int[] qs = {1, 2, 3, 4, 5};
        int[] css = {0, 1, 2, 3};

        System.out.println("##### ACS SWEEP #####");
        System.out.println("case,Q,CS,avgWT,avgTAT,avgRT,totalTime,csCount,cpu%");
        for (String tc : new String[]{"TC1", "TC2"}) {
            for (int q : qs) {
                for (int cs : css) {
                    SimulationResult r = ACSScheduler.schedule(
                            tc.equals("TC1") ? tc1() : tc2(), q, cs);
                    Metrics.Summary s = Metrics.summarize(r);
                    System.out.printf("%s,%d,%d,%.2f,%.2f,%.2f,%d,%d,%.1f%n",
                            tc, q, cs, s.avgWT, s.avgTAT, s.avgRT,
                            s.totalTime, s.csCount, s.cpuUtilization);
                }
            }
        }

        System.out.println("##### SJF SWEEP #####");
        System.out.println("case,CS,avgWT,avgTAT,avgRT,totalTime,csCount,cpu%");
        for (String tc : new String[]{"TC1", "TC2"}) {
            for (int cs : css) {
                List<Process> procs = new ArrayList<>();
                for (Process p : (tc.equals("TC1") ? tc1() : tc2())) {
                    procs.add(new Process(p.id, p.arrivaltime, p.bursttime));
                }
                SimulationResult r = SJF.schedule(procs, cs);
                Metrics.Summary s = Metrics.summarize(r);
                System.out.printf("%s,%d,%.2f,%.2f,%.2f,%d,%d,%.1f%n",
                        tc, cs, s.avgWT, s.avgTAT, s.avgRT,
                        s.totalTime, s.csCount, s.cpuUtilization);
            }
        }
    }
}
