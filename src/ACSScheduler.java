import java.util.*;

public class ACSScheduler {

    public static SimulationResult schedule(List<Process> inputProcesses, int quantum, int cs) {
        if (inputProcesses == null || quantum <= 0 || cs < 0) {
            throw new IllegalArgumentException("Invalid inputs for ACS Scheduler.");
        }

        List<Process> processes = new ArrayList<>();
        for (Process p : inputProcesses) {
            Process cloned = p.copy();
            processes.add(cloned);
        }

        List<Process> arrivalList = new ArrayList<>(processes);
        arrivalList.sort(Comparator.comparingInt((Process p) -> p.arrivaltime)
                .thenComparingInt(p -> p.id));

        AgingManager agingManager = new AgingManager();
        PriorityScheduler tier2 = new PriorityScheduler(agingManager);
        RoundRobin tier1 = new RoundRobin(quantum, tier2::admit);

        List<ExecutionSlice> timeline = new ArrayList<>();
        int currentTime = 0;
        int completed = 0;
        int nextArrivalIndex = 0;
        int contextSwitchCount = 0;
        int totalContextSwitchTime = 0;
        int totalIdleTime = 0;
        Process lastExecuted = null;

        while (completed < processes.size()) {

            while (nextArrivalIndex < arrivalList.size() &&
                    arrivalList.get(nextArrivalIndex).arrivaltime <= currentTime) {
                tier1.admit(arrivalList.get(nextArrivalIndex));
                nextArrivalIndex++;
            }

            if (tier1.isEmpty() && tier2.isEmpty()) {
                SJF.addSlice(timeline, "IDLE", currentTime, currentTime + 1);
                currentTime++;
                totalIdleTime++;
                lastExecuted = null;
                continue;
            }

            Process selected;
            boolean fromTier1;

            if (!tier1.isEmpty()) {
                selected = tier1.pollNext();
                fromTier1 = true;
            } else {
                selected = tier2.pollNext(currentTime);
                fromTier1 = false;
            }

            if (lastExecuted != null && lastExecuted != selected && cs > 0) {
                timeline.add(new ExecutionSlice("CS", currentTime, currentTime + cs));
                currentTime += cs;
                contextSwitchCount++;
                totalContextSwitchTime += cs;

                while (nextArrivalIndex < arrivalList.size() &&
                        arrivalList.get(nextArrivalIndex).arrivaltime <= currentTime) {
                    tier1.admit(arrivalList.get(nextArrivalIndex));
                    nextArrivalIndex++;
                }
            }

            SliceResult slice;
            if (fromTier1) {
                slice = tier1.executeSlice(selected, currentTime);
            } else {
                slice = tier2.executeToCompletion(selected, currentTime);
            }

            timeline.add(slice.toExecutionSlice());
            currentTime = slice.end();

            if (!slice.demoted()) {
                completed++;
            }

            lastExecuted = selected;
        }

        return new SimulationResult(
                "Adaptive Container Scheduler (ACS)",
                processes,
                timeline,
                currentTime,
                contextSwitchCount,
                totalContextSwitchTime,
                totalIdleTime
        );
    }
}