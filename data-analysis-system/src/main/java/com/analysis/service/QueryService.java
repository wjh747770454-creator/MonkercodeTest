package com.analysis.service;

import com.analysis.dto.*;
import com.analysis.entity.QueryHistory;

import java.util.List;

public interface QueryService {
    boolean testConnection(DatabaseConnectionDTO config);
    String validateSQL(String sql, String dbType);
    QueryResponseDTO executeQuery(DatabaseConnectionDTO config, String sql, String queryId, String username);
    QueryProgress getQueryProgress(String queryId);
    void saveQueryHistory(QueryHistory history);
    List<QueryHistory> getQueryHistory(String username);
    String generateApiToken(Long queryHistoryId);
    QueryHistory getQueryByApiToken(String apiToken);
    QueryResponseDTO getQueryResultByApiToken(String apiToken, Integer page, Integer pageSize);
}
