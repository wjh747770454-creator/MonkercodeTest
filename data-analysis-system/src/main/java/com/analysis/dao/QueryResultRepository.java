package com.analysis.dao;

import com.analysis.entity.QueryResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueryResultRepository extends JpaRepository<QueryResult, Long> {
    
    List<QueryResult> findByQueryHistoryId(Long queryHistoryId);
    
    QueryResult findFirstByQueryHistoryIdOrderByCreatedAtDesc(Long queryHistoryId);
}
