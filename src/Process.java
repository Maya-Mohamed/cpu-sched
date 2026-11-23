public class Process {
    public int id;
    public int arrivaltime;
    public int bursttime;
    public int remainingtime;
    public int initialpriority;
    public int effectivepriority;
    public int tier2waittime = 0;
    public int tier2entrytime=-1;
    public int firststarttime = -1; //    القيمة هنا سالبة مش زيرو علشان زيو يعتبر قيمة حقيقىة يعني نقدر نقول عملية وصلت عند لحظة زمنية0 ودخلت فورا
    public int finishTime = -1;
    public int tier=1;

    //ده يخواتي كونستراكتور لخوارزمية sjf
    public Process(int id, int arrivalTime, int burstTime) {
        this(id, arrivalTime, burstTime, 0);
    }
    //ده لخوارزمية Acs
    public Process(int id, int arrivalTime, int burstTime, int priority) {
        this.id = id;
        this.arrivaltime = arrivalTime;
        this.bursttime = burstTime;
        this.remainingtime = burstTime;
        this.initialpriority = priority;
        this.effectivepriority = priority;
    }
    public Process copy() {//الغالية دي بتعمل نسخة مستقلة علشان تحمي البيانات الاصلية
        Process p = new Process(this.id, this.arrivaltime, this.bursttime, this.initialpriority);
        p.remainingtime = this.remainingtime;
        p.effectivepriority = this.effectivepriority;
        p.tier2waittime = this.tier2waittime;
        p.firststarttime = this.firststarttime;
        p.finishTime = this.finishTime;
        p.tier=tier;
        p.tier2entrytime=tier2entrytime;
        return p;
    }
}