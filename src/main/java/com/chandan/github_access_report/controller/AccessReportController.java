package com.chandan.github_access_report.controller;

import com.chandan.github_access_report.model.RepositoryAccess;
import com.chandan.github_access_report.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class AccessReportController {

    private final ReportService reportService;

    @GetMapping("/access-report")
    public Mono<ResponseEntity<Map<String, List<RepositoryAccess>>>> getAccessReport() {
        log.info("Received request: GET /api/access-report");
        return reportService.generateAccessReport()
                .map(ResponseEntity::ok);
    }
}