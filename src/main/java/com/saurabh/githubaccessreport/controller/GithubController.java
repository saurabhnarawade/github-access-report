package com.saurabh.githubaccessreport.controller;

import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import com.saurabh.githubaccessreport.dto.response.UserAccessReportDto;
import com.saurabh.githubaccessreport.service.GithubService;
import com.saurabh.githubaccessreport.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@Tag(name = "GitHub Access Report API", description = "Endpoints for retrieving GitHub repositories and mapping user access reports.")
public class GithubController {

    private final ReportService reportService;
    private final GithubService githubService;

    public GithubController(ReportService reportService, GithubService githubService) {
        this.reportService = reportService;
        this.githubService = githubService;
    }

    @Operation(summary = "List Repositories", description = "Retrieves all repositories associated with the configured GitHub organization.")
    @GetMapping("/api/repos")
    public ResponseEntity<List<GithubRepositoryDto>> getRepositories(
            @Parameter(description = "Optional GitHub organization name. If omitted, uses default configured org.") @RequestParam(value = "org", required = false) String org) {
        log.info("API request received: GET /api/v1/repos for org: {}", org);
        List<GithubRepositoryDto> repos = githubService.getRepositories(org);
        return ResponseEntity.ok(repos);
    }

    @Operation(summary = "Generate Organization Access Report", description = "Fetches all repositories and collaborators under the organization to build an aggregated permission report mapped by user.")
    @GetMapping("/api/report")
    public ResponseEntity<List<UserAccessReportDto>> getAccessReport(
            @Parameter(description = "Optional GitHub organization name. If omitted, uses default configured org.") @RequestParam(value = "org", required = false) String org) {
        log.info("API request received: GET /api/v1/report for org: {}", org);
        List<UserAccessReportDto> report = reportService.generateAccessReport(org);
        return ResponseEntity.ok(report);
    }

}