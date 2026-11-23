import java.util.Arrays;
import java.util.List;
//ده كلاس الرنينج خدته من جيمناي علشان ارن الكود واتاكد انه صح اللي ماسك البارت ده لو حابب يشيل الكود ده اتس اوكيه
public class Main {
    public static void main(String[] args) {
        List<Process> processes = Arrays.asList(
                new Process(1, 0, 7),
                new Process(2, 2, 3),
                new Process(3, 3, 1)
        );

        int contextSwitch = 1;
        SimulationResult result = SJF.schedule(processes, contextSwitch);

        SJF.printTimeline(result.timeline);

        System.out.println("\n=== Process Summary Table ===");
        System.out.printf("%-8s %-10s %-10s %-12s %-10s %-10s%n",
                "Process", "Arrival", "Finish", "Turnaround", "Waiting", "Response");

        double totalTAT = 0;
        double totalWT = 0;

        for (Process p : result.processes) {
            int tat = p.finishTime - p.arrivaltime;
            int wt = tat - p.bursttime;
            int rt = p.firststarttime - p.arrivaltime;

            totalTAT += tat;
            totalWT += wt;

            System.out.printf("%-8s %-10d %-10d %-12d %-10d %-10d%n",
                    "p"+p.id, p.arrivaltime, p.finishTime, tat, wt, rt);
        }

        System.out.printf("%nAverage Turnaround Time: %.2f%n", totalTAT / result.processes.size());
        System.out.printf("Average Waiting Time: %.2f%n", totalWT / result.processes.size());
        System.out.println("Context Switches: " + result.contextSwitchCount);
    }
}