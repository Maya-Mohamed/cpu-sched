public record SliceResult(Process process, int start, int end, boolean demoted) {
    public ExecutionSlice toExecutionSlice() {
        return new ExecutionSlice("P" + process.id, start, end);
    }
}