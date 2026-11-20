import java.util.ArrayList;
import java.util.List;
public class SJF {
    public static Process getShortestJob(List<Process> processes, int currentTime) {  //بدايا بتشوف العملية الاحق بالمعالج و مش بتبص غير للعمليات اللي وصلت فعلا ولسة مخلصتش
        Process shortest = null;
        for (Process p : processes) {
            if (p.arrivaltime <= currentTime && p.remainingtime > 0) {
                if (shortest == null || p.remainingtime < shortest.remainingtime ||
                        (p.remainingtime == shortest.remainingtime &&                //طب لو في اكتر من عملية متاحة ؟ ناخ صاحبة اقل وقت متبقي
                                (p.arrivaltime < shortest.arrivaltime ||             //لو الوقت المتبقي متساوي نختار اللي كانت وصلت الاول
                                        (p.arrivaltime == shortest.arrivaltime &&    // طب لو تساووا برضوا كمان في وقت الوصول نختار وخلاص صاحبة الid الاصغر
                                                p.id < shortest.id)))) {
                    shortest = p;                                                                   //كان نفسي اكملكم بقيت الشرح بس فصلت عموما ممكن عادي اعمل pull بعدين لو احتاجنا تعديل او توضيح للباقي
                }
            }
        }
        return shortest;
    }
    public static void addSlice(List<ExecutionSlice> timeline, String name, int start, int end) {
        if (!timeline.isEmpty()) {
            ExecutionSlice last = timeline.get(timeline.size() - 1);
            if (last.processname.equals(name) && last.endtime == start) {
                last.endtime = end;
                return;
            }
        }
        timeline.add(new ExecutionSlice(name, start, end));
    }
    public static SimulationResult schedule(List<Process> inputProcesses, int cs) {
        if (inputProcesses == null || cs < 0) {
            throw new IllegalArgumentException("Invalid input processes or context switch time.");
        }
        List<Process> processes = new ArrayList<>();
        for (Process p : inputProcesses) {
            if (p == null || p.arrivaltime < 0 || p.bursttime <= 0) {
                throw new IllegalArgumentException("Invalid process parameters.");
            }
            Process cloned = p.copy();
            cloned.remainingtime = cloned.bursttime;
            cloned.firststarttime = -1;
            cloned.finishTime = -1;
            processes.add(cloned);
        }
        List<ExecutionSlice> timeline = new ArrayList<>();
        int currentTime = 0;
        int completed = 0;
        int contextSwitchCount = 0;
        int totalContextSwitchTime = 0;
        int totalIdleTime = 0;
        Process lastExecuted = null;
        while (completed < processes.size()) {
            Process selected = getShortestJob(processes, currentTime);
            if (selected == null) {
                addSlice(timeline, "IDLE", currentTime, currentTime + 1);
                currentTime++;
                totalIdleTime++;
                lastExecuted = null;
                continue;
            }
            if (lastExecuted != null && lastExecuted != selected && cs > 0) {
                addSlice(timeline, "CS", currentTime, currentTime + cs);
                currentTime += cs;
                contextSwitchCount++;
                totalContextSwitchTime += cs;
                selected = getShortestJob(processes, currentTime);
            }
            if (selected == null) {
                continue;
            }

            if (selected.firststarttime == -1) {
                selected.firststarttime = currentTime;
            }

            addSlice(timeline, "P" + selected.id, currentTime, currentTime + 1);
            selected.remainingtime--;
            currentTime++;

            if (selected.remainingtime == 0) {
                selected.finishTime = currentTime;
                completed++;
            }

            lastExecuted = selected;
        }

        return new SimulationResult( "Preemptive SJF (SRTF)", processes, timeline, currentTime,
                contextSwitchCount,totalContextSwitchTime,   totalIdleTime);
    }
    public static void printTimeline(List<ExecutionSlice> timeline) {
        System.out.println("=== ExecutionTimeline ===");
        for (ExecutionSlice slice : timeline) {
            System.out.println(slice.processname + " : " + slice.starttime + " - " + slice.endtime);
        }
        System.out.println("\n=== GanttChart ===");
        StringBuilder chart = new StringBuilder("|");
        for (ExecutionSlice slice : timeline) {
            chart.append(" ") .append(slice.processname) .append(" (").append(slice.starttime) .append("-") .append(slice.endtime)
                    .append(") |");
        }
        System.out.println(chart);
    }
}
