package com.analysis.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "query_results")
public class QueryResult {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "query_history_id")
    private Long queryHistoryId;
    
    @Column(name = "result_data", columnDefinition = "TEXT")
    private String resultData;
    
    @Column(name = "column_names")
    private String columnNames;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    public QueryResult() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getQueryHistoryId() {
        return queryHistoryId;
    }

    public void setQueryHistoryId(Long queryHistoryId) {
        this.queryHistoryId = queryHistoryId;
    }

    public String getResultData() {
        return resultData;
    }

    public void setResultData(String resultData) {
        this.resultData = resultData;
    }

    public String getColumnNames() {
        return columnNames;
    }

    public void setColumnNames(String columnNames) {
        this.columnNames = columnNames;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
