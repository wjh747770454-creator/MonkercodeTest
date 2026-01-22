package com.analysis.controller;

import com.analysis.entity.QueryHistory;
import com.analysis.service.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/history")
public class HistoryController {

    @Autowired
    private QueryService queryService;

    @GetMapping
    public String historyPage(HttpSession session, Model model) {
        if (session.getAttribute("username") == null) {
            return "redirect:/login";
        }
        String username = (String) session.getAttribute("username");
        List<QueryHistory> historyList = queryService.getQueryHistory(username);
        model.addAttribute("username", username);
        model.addAttribute("historyList", historyList);
        return "history";
    }

    @PostMapping("/api/list")
    @ResponseBody
    public Map<String, Object> getHistory(HttpSession session) {
        Map<String, Object> result = new java.util.HashMap<>();
        String username = (String) session.getAttribute("username");
        if (username == null) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        
        List<QueryHistory> historyList = queryService.getQueryHistory(username);
        result.put("success", true);
        result.put("data", historyList);
        return result;
    }

    @PostMapping("/api/generate-api")
    @ResponseBody
    public Map<String, Object> generateApi(@RequestBody Map<String, Long> request, HttpSession session) {
        Map<String, Object> result = new java.util.HashMap<>();
        
        String username = (String) session.getAttribute("username");
        if (username == null) {
            result.put("success", false);
            result.put("message", "未登录");
            return result;
        }
        
        Long queryHistoryId = request.get("queryHistoryId");
        try {
            String apiToken = queryService.generateApiToken(queryHistoryId);
            result.put("success", true);
            result.put("apiToken", apiToken);
            result.put("apiUrl", "/api/query/" + apiToken);
            result.put("message", "API接口生成成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "API生成失败: " + e.getMessage());
        }
        return result;
    }
}
