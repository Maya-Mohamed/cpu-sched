import java.util.List;

public class AgingManager {
    private int agingInterval = 4;

    private boolean shouldComeFirst(Process a, Process b) {
        if (a.effectivepriority < b.effectivepriority) {
            return true;
        } else if (a.effectivepriority > b.effectivepriority) {
            return false;
        } else if (a.tier2entrytime < b.tier2entrytime) {
            return true;
        } else if (a.tier2entrytime > b.tier2entrytime) {
            return false;
        } else {
            return a.id < b.id;
        }
    }

    public void applyAging(List<Process> tier2, int currentTime) {
        for (int i = 0; i < tier2.size(); i++) {
            Process p = tier2.get(i);

            if (p.tier == 2 && p.tier2entrytime != -1) {
                int waitTime = currentTime - p.tier2entrytime;
                if (waitTime < 0) {
                    waitTime = 0;
                }
                p.tier2waittime = waitTime;

                int newPriority = p.initialpriority - (waitTime / agingInterval);
                if (newPriority < 1) {
                    newPriority = 1;
                }
                p.effectivepriority = newPriority;
            }
        }
        for (int i = 0; i < tier2.size(); i++) {
            for (int j = i + 1; j < tier2.size(); j++) {
                Process p1 = tier2.get(i);
                Process p2 = tier2.get(j);

                if (shouldComeFirst(p2, p1)) {
                    tier2.set(i, p2);
                    tier2.set(j, p1);
                }
            }
        }
    }
}