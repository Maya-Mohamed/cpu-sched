import java.util.List;
public class SimulationResult {
    public String algorithmName;
    public List<Process> processes;
    public List<ExecutionSlice> timeline; //قايمة الاكسيكيوشن سلايس لطباعة او رسم الgantt chart
    public int totalTime;
    public int contextSwitchCount;//عدد مرات حدوث كونتكست سويتش
    public int totalContextSwitchTime;//اجمالي الوقت الضايع في كونتكست سويتش كلهم
    public int totalIdleTime;
    public SimulationResult(
            String algorithmName,
            List<Process> processes,
            List<ExecutionSlice> timeline,
            int totalTime,
            int contextSwitchCount,
            int totalContextSwitchTime,
            int totalIdleTime) {
        this.algorithmName = algorithmName;
        this.processes = processes;
        this.timeline = timeline;
        this.totalTime = totalTime;
        this.contextSwitchCount = contextSwitchCount;
        this.totalContextSwitchTime = totalContextSwitchTime;
        this.totalIdleTime = totalIdleTime;
    }
} // دي كلاس بتربط بين شغل رقم واحد ورقم خمسة