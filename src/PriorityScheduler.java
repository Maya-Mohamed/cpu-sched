import java.util.ArrayList;
import java.util.List;

public class PriorityScheduler {

    private List<Process> queue = new ArrayList<>();
    private AgingManager agingManager;

    public PriorityScheduler(AgingManager agingManager) {
        if (agingManager == null) {
            throw new IllegalArgumentException("AgingManager cannot be null");
        }
        this.agingManager = agingManager;
    }

    public void admit(Process p) {
        if (p == null) {
            throw new IllegalArgumentException("Process cannot be null");
        }
        p.tier = 2;
        queue.add(p);
    }

    public boolean isEmpty() {
        return queue.isEmpty();
    }

    public List<Process> snapshot() {
        return new ArrayList<>(queue);
    }

    public Process pollNext(int currentTime) {
        if (queue.isEmpty()) {
            return null;
        }
        agingManager.applyAging(queue, currentTime);
        return queue.remove(0);
    }

    public SliceResult executeToCompletion(Process p, int start) {
        if (p == null) {
            throw new IllegalArgumentException("Process cannot be null");
        }
        if (p.firststarttime == -1) { // مستحيل تحصل بس زيادة امان
            p.firststarttime = start;
        }

        int duration = p.remainingtime;
        int end = start + duration;

        p.remainingtime = 0;
        p.finishTime = end;

        return new SliceResult(p, start, end, false);
    }
}