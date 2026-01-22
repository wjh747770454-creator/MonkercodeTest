package com.analysis.executor;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class QueryProgressManager {
    
    private final Map<String, QueryProgress> progressMap = new ConcurrentHashMap<>();
    
    public String createQueryId() {
        return UUID.randomUUID().toString();
    }
    
    public void initProgress(String queryId) {
        progressMap.put(queryId, new QueryProgress(queryId));
    }
    
    public void updateProgress(String queryId, String status, int progress, String message) {
        QueryProgress qp = progressMap.get(queryId);
        if (qp != null) {
            qp.setStatus(status);
            qp.setProgress(progress);
            qp.setMessage(message);
        }
    }
    
    public void updateProgress(String queryId, String status, int progress, 
                              String message, long currentRow, long totalRows, long executionTime) {
        QueryProgress qp = progressMap.get(queryId);
        if (qp != null) {
            qp.setStatus(status);
            qp.setProgress(progress);
            qp.setMessage(message);
            qp.setCurrentRow(currentRow);
            qp.setTotalRows(totalRows);
            qp.setExecutionTime(executionTime);
        }
    }
    
    public QueryProgress getProgress(String queryId) {
        return progressMap.get(queryId);
    }
    
    public void removeProgress(String queryId) {
        progressMap.remove(queryId);
    }
}
