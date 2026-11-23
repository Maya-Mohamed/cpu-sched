public class ExecutionSlice {
    public String processname;   //اسم الحدث اللي شغل المعالج في الفترة دي و هو سترينج علشان ممكن يخزن ildle ,cs
    public int starttime;
    public int endtime;
    public ExecutionSlice(String processname, int starttime, int endtime) {
        this.processname = processname;
        this.starttime = starttime;
        this.endtime = endtime;
    }
    public int getDuration() {
        return endtime - starttime;
    }
} // الكلاس دي صغيرة ومقلقاني اللي يلمح حاجة ناقصة فاتتني لا يتردد ويبعتلي ياريت يعني قبل معاد التسليم بيوم