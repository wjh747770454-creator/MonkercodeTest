package com.analysis.executor;

public class QueryProgress {
    private String queryId;
    private String status;
    private int progress;
    private String message;
    private long currentRow;
    private long totalRows;
    private long executionTime;

    public QueryProgress() {
    }

    public QueryProgress(String queryId) {
        this.queryId = queryId;
        this.status = "PENDING";
        this.progress = 0;
        this.currentRow = 0;
        this.totalRows = -1;
        this.executionTime = 0;
    }

    public String getQueryId() {
        return queryId;
    }

    public void setQueryId(String queryId) {
        this.queryId = queryId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public long getCurrentRow() {
        return currentRow;
    }

    public void setCurrentRow(long currentRow) {
        this.currentRow = currentRow;
    }

    public long getTotalRows() {
        return totalRows;
    }

    public void setTotalRows(long totalRows) {
        this.totalRows = totalRows;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
}
