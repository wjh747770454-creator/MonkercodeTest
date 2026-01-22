package com.analysis.controller;

import com.analysis.dto.QueryResponseDTO;
import com.analysis.service.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/query")
public class ApiController {

    @Autowired
    private QueryService queryService;

    @GetMapping("/{apiToken}")
    public ResponseEntity<QueryResponseDTO> getQueryResult(
            @PathVariable String apiToken,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "50") Integer pageSize) {
        
        QueryResponseDTO response = queryService.getQueryResultByApiToken(apiToken, page, pageSize);
        
        if ("SUCCESS".equals(response.getStatus())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
