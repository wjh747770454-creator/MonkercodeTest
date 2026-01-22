package com.analysis.controller;

import com.analysis.dto.DatabaseConnectionDTO;
import com.analysis.dto.QueryRequestDTO;
import com.analysis.dto.QueryResponseDTO;
import com.analysis.executor.QueryProgress;
import com.analysis.service.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Map;

@Controller
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private QueryService queryService;

    @GetMapping
    public String analysisPage(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        model.addAttribute("username", session.getAttribute("username"));
        return "analysis";
    }

    @PostMapping("/api/test-connection")
    @ResponseBody
    public Map<String, Object> testConnection(@RequestBody DatabaseConnectionDTO config) {
        Map<String, Object> result = new java.util.HashMap<>();
        try {
            boolean connected = queryService.testConnection(config);
            result.put("success", connected);
            result.put("message", connected ? "连接成功" : "连接失败");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "连接失败: " + e.getMessage());
        }
        return result;
    }

    @PostMapping("/api/validate-sql")
    @ResponseBody
    public Map<String, Object> validateSQL(@RequestBody Map<String, String> request) {
        Map<String, Object> result = new java.util.HashMap<>();
        String sql = request.get("sql");
        String dbType = request.get("dbType");
        
        String validationResult = queryService.validateSQL(sql, dbType);
        boolean isValid = "Valid".equals(validationResult);
        
        result.put("valid", isValid);
        result.put("message", isValid ? "SQL语法正确" : validationResult);
        return result;
    }

    @PostMapping("/api/execute-query")
    @ResponseBody
    public QueryResponseDTO executeQuery(@RequestBody Map<String, Object> request, HttpSession session) {
        DatabaseConnectionDTO config = new DatabaseConnectionDTO();
        config.setDbType((String) request.get("dbType"));
        config.setHost((String) request.get("host"));
        config.setPort((String) request.get("port"));
        config.setDatabase((String) request.get("database"));
        config.setUsername((String) request.get("username"));
        config.setPassword((String) request.get("password"));
        
        String sql = (String) request.get("sql");
        String username = (String) session.getAttribute("username");
        String queryId = java.util.UUID.randomUUID().toString();
        
        return queryService.executeQuery(config, sql, queryId, username);
    }

    @GetMapping("/api/query-progress/{queryId}")
    @ResponseBody
    public QueryProgress getQueryProgress(@PathVariable String queryId) {
        return queryService.getQueryProgress(queryId);
    }
}
