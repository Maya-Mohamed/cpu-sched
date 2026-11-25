import java.util.*;
import java.util.function.Consumer;
public class RoundRobin {
     private int quantum;
     private Deque<Process> queue=new ArrayDeque<>();
     private Consumer<Process> demotionHook;

     public RoundRobin(int Q, Consumer<Process> demHk){
         if(Q<=0){
             throw new IllegalArgumentException("quantum can't be less than 0");
         }
         this.demotionHook=demHk;
         this.quantum=Q;
     }
     public void admit(Process p){
         p.tier=1;
         queue.addLast(p);
     }
     public boolean isEmpty()        {
         return queue.isEmpty();
     }

     public Process pollNext()       {
         return queue.pollFirst();
     }

     public List<Process> snapshot() {
         return new ArrayList<>(queue);
     }

     public SliceResult executeSlice(Process p, int start) {
        int slice = Math.min(quantum, p.remainingtime);

        if (p.firststarttime == -1) p.firststarttime = start;  // only the first time
        p.remainingtime -= slice;
        int end = start + slice;

        if (p.remainingtime == 0) {                 // burst == Q still lands here
            p.finishTime = end;
            return new SliceResult(p, start, end, false);
        }

        p.tier = 2;                                 // demotion
        p.tier2entrytime = end;
        demotionHook.accept(p);
        return new SliceResult(p, start, end, true);
    }
}


