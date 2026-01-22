package com.analysis.dao;

import com.analysis.entity.QueryHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueryHistoryRepository extends JpaRepository<QueryHistory, Long> {
    
    List<QueryHistory> findByUsernameOrderByCreatedAtDesc(String username);
    
    Page<QueryHistory> findByUsernameOrderByCreatedAtDesc(String username, Pageable pageable);
    
    List<QueryHistory> findByUsernameAndStatusOrderByCreatedAtDesc(String username, String status);
    
    @Query("SELECT q FROM QueryHistory q WHERE q.username = :username AND q.apiToken IS NOT NULL")
    List<QueryHistory> findByUsernameWithApiToken(@Param("username") String username);
    
    QueryHistory findByApiToken(String apiToken);
    
    boolean existsByApiToken(String apiToken);
}
