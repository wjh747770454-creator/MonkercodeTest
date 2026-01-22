package com.analysis.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.analysis.dao.QueryHistoryRepository;
import com.analysis.dao.QueryResultRepository;
import com.analysis.dto.DatabaseConnectionDTO;
import com.analysis.dto.QueryRequestDTO;
import com.analysis.dto.QueryResponseDTO;
import com.analysis.entity.QueryHistory;
import com.analysis.entity.QueryResult;
import com.analysis.executor.QueryProgress;
import com.analysis.executor.QueryProgressManager;
import com.analysis.service.QueryService;
import com.analysis.util.DatabaseConnectionManager;
import com.analysis.validator.SQLValidator;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class QueryServiceImpl implements QueryService {

    private static final Logger logger = LoggerFactory.getLogger(QueryServiceImpl.class);
    private static final ExecutorService executorService = Executors.newFixedThreadPool(10);

    @Autowired
    private DatabaseConnectionManager connectionManager;

    @Autowired
    private SQLValidator sqlValidator;

    @Autowired
    private QueryHistoryRepository queryHistoryRepository;

    @Autowired
    private QueryResultRepository queryResultRepository;

    @Autowired
    private QueryProgressManager progressManager;

    @Override
    public boolean testConnection(DatabaseConnectionDTO config) {
        return connectionManager.testConnection(config);
    }

    @Override
    public String validateSQL(String sql, String dbType) {
        SQLValidator.ValidationResult result = sqlValidator.validateSQL(sql, dbType);
        if (result.isValid()) {
            return "Valid";
        } else {
            return result.getMessage();
        }
    }

    @Override
    public QueryResponseDTO executeQuery(DatabaseConnectionDTO config, String sql, String queryId, String username) {
        QueryResponseDTO response = new QueryResponseDTO();
        
        SQLValidator.ValidationResult validationResult = sqlValidator.validateSQL(sql, config.getDbType());
        if (!validationResult.isValid()) {
            response.setStatus("ERROR");
            response.setMessage(validationResult.getMessage());
            return response;
        }

        progressManager.initProgress(queryId);
        progressManager.updateProgress(queryId, "EXECUTING", 10, "Connecting to database...");

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        long startTime = System.currentTimeMillis();
        QueryHistory history = new QueryHistory();
        
        try {
            conn = connectionManager.getConnection(config);
            progressManager.updateProgress(queryId, "EXECUTING", 30, "Executing query...");
            
            stmt = conn.prepareStatement(sql, ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            rs = stmt.executeQuery();
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            List<String> columns = new ArrayList<>();
            for (int i = 1; i <= columnCount; i++) {
                columns.add(metaData.getColumnName(i));
            }
            response.setColumns(columns);
            
            progressManager.updateProgress(queryId, "FETCHING", 50, "Fetching data...");
            
            List<List<Object>> data = new ArrayList<>();
            int rowCount = 0;
            
            while (rs.next()) {
                List<Object> row = new ArrayList<>();
                for (int i = 1; i <= columnCount; i++) {
                    Object value = rs.getObject(i);
                    if (rs.wasNull()) {
                        row.add(null);
                    } else {
                        row.add(value);
                    }
                }
                data.add(row);
                rowCount++;
                
                if (rowCount % 100 == 0) {
                    int progress = Math.min(50 + (rowCount / 10), 90);
                    progressManager.updateProgress(queryId, "FETCHING", progress, 
                        String.format("Fetched %d rows...", rowCount), rowCount, -1, 
                        System.currentTimeMillis() - startTime);
                }
            }
            
            response.setData(data);
            response.setTotalCount(rowCount);
            
            long executionTime = System.currentTimeMillis() - startTime;
            response.setExecutionTime(executionTime);
            
            progressManager.updateProgress(queryId, "COMPLETED", 100, 
                String.format("Query completed. %d rows fetched in %d ms", rowCount, executionTime),
                rowCount, rowCount, executionTime);
            
            response.setStatus("SUCCESS");
            response.setMessage("Query executed successfully");
            
            history.setSql(sql);
            history.setDbType(config.getDbType());
            history.setDbHost(config.getHost());
            history.setDbPort(config.getPort());
            history.setDbName(config.getDatabase());
            history.setResultCount(rowCount);
            history.setExecutionTime(executionTime);
            history.setStatus("SUCCESS");
            history.setCreatedAt(LocalDateTime.now());
            history.setUsername(username);
            
            saveQueryHistory(history);
            
            if (rowCount > 0 && rowCount <= 50000) {
                QueryResult queryResult = new QueryResult();
                queryResult.setQueryHistoryId(history.getId());
                queryResult.setColumnNames(String.join(",", columns));
                queryResult.setCreatedAt(LocalDateTime.now());
                
                JSONObject jsonData = new JSONObject();
                jsonData.put("columns", columns);
                jsonData.put("data", data);
                queryResult.setResultData(jsonData.toJSONString());
                
                queryResultRepository.save(queryResult);
            }
            
        } catch (SQLException e) {
            logger.error("Query execution failed", e);
            response.setStatus("ERROR");
            response.setMessage("Query failed: " + e.getMessage());
            
            progressManager.updateProgress(queryId, "FAILED", 0, "Query failed: " + e.getMessage());
            
            history.setSql(sql);
            history.setDbType(config.getDbType());
            history.setDbHost(config.getHost());
            history.setDbPort(config.getPort());
            history.setDbName(config.getDatabase());
            history.setResultCount(0);
            history.setStatus("FAILED");
            history.setCreatedAt(LocalDateTime.now());
            history.setUsername(username);
            saveQueryHistory(history);
            
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                logger.error("Error closing resources", e);
            }
        }
        
        return response;
    }

    @Override
    public QueryProgress getQueryProgress(String queryId) {
        return progressManager.getProgress(queryId);
    }

    @Override
    public void saveQueryHistory(QueryHistory history) {
        queryHistoryRepository.save(history);
    }

    @Override
    public List<QueryHistory> getQueryHistory(String username) {
        return queryHistoryRepository.findByUsernameOrderByCreatedAtDesc(username);
    }

    @Override
    public String generateApiToken(Long queryHistoryId) {
        QueryHistory history = queryHistoryRepository.findById(queryHistoryId).orElse(null);
        if (history == null) {
            throw new RuntimeException("Query history not found");
        }
        
        String token;
        do {
            token = "api_" + RandomStringUtils.randomAlphanumeric(32);
        } while (queryHistoryRepository.existsByApiToken(token));
        
        history.setApiToken(token);
        queryHistoryRepository.save(history);
        
        return token;
    }

    @Override
    public QueryHistory getQueryByApiToken(String apiToken) {
        return queryHistoryRepository.findByApiToken(apiToken);
    }

    @Override
    public QueryResponseDTO getQueryResultByApiToken(String apiToken, Integer page, Integer pageSize) {
        QueryResponseDTO response = new QueryResponseDTO();
        
        QueryHistory history = getQueryByApiToken(apiToken);
        if (history == null) {
            response.setStatus("ERROR");
            response.setMessage("Invalid API token");
            return response;
        }
        
        QueryResult result = queryResultRepository.findFirstByQueryHistoryIdOrderByCreatedAtDesc(history.getId());
        if (result == null) {
            response.setStatus("ERROR");
            response.setMessage("Query result not found");
            return response;
        }
        
        try {
            JSONObject jsonData = JSON.parseObject(result.getResultData());
            List<String> columns = JSON.parseArray(jsonData.getString("columns"), String.class);
            JSONArray dataArray = jsonData.getJSONArray("data");
            
            List<List<Object>> allData = new ArrayList<>();
            for (int i = 0; i < dataArray.size(); i++) {
                JSONArray rowArray = dataArray.getJSONArray(i);
                List<Object> row = new ArrayList<>();
                for (int j = 0; j < rowArray.size(); j++) {
                    row.add(rowArray.get(j));
                }
                allData.add(row);
            }
            
            int totalCount = allData.size();
            int startIdx = (page - 1) * pageSize;
            int endIdx = Math.min(startIdx + pageSize, totalCount);
            
            List<List<Object>> pageData = allData.subList(startIdx, endIdx);
            
            response.setColumns(columns);
            response.setData(pageData);
            response.setTotalCount(totalCount);
            response.setCurrentPage(page);
            response.setTotalPages((int) Math.ceil((double) totalCount / pageSize));
            response.setStatus("SUCCESS");
            
        } catch (Exception e) {
            logger.error("Error parsing query result", e);
            response.setStatus("ERROR");
            response.setMessage("Error parsing query result: " + e.getMessage());
        }
        
        return response;
    }
}
