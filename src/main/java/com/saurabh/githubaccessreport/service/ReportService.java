package com.saurabh.githubaccessreport.service;

import com.saurabh.githubaccessreport.dto.github.GithubCollaboratorDto;
import com.saurabh.githubaccessreport.dto.github.GithubPermissionDto;
import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import com.saurabh.githubaccessreport.dto.response.RepositoryAccessDto;
import com.saurabh.githubaccessreport.dto.response.UserAccessReportDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Service
public class ReportService {

    private final GithubService githubService;

    public ReportService(GithubService githubService) {
        this.githubService = githubService;
    }

    public List<UserAccessReportDto> generateAccessReport(String org) {
        log.info("Initiating GitHub access report generation for organization: {}", org);
        List<GithubRepositoryDto> repositories = githubService.getRepositories(org);
        log.info("Successfully fetched {} repositories. Fetching collaborators in parallel...", repositories.size());

        // Concurrently query collaborator endpoints using Java 21 Virtual Threads.
        // Virtual threads are lightweight and yield execution during network blockages
        // (blocking I/O),
        // preventing exhaust of OS platform thread pools and optimizing throughput.
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<RepositoryCollaborators>> futures = repositories.stream()
                    .map(repo -> CompletableFuture.supplyAsync(() -> {
                        log.debug("Submitting background task to fetch collaborators for: {}", repo.getName());
                        try {
                            List<GithubCollaboratorDto> collaborators = githubService.getCollaborators(org,
                                    repo.getName());
                            return new RepositoryCollaborators(repo.getName(), collaborators);
                        } catch (Exception e) {
                            // Fault Isolation: If fetching details fails for a single repository,
                            // log the warning/error and continue compilation for the rest of the repos.
                            log.error("Failed to fetch collaborators for repository: {}. Proceeding with empty list.",
                                    repo.getName(), e);
                            return new RepositoryCollaborators(repo.getName(), Collections.emptyList());
                        }
                    }, executor))
                    .toList();

            // Wait until all parallel threads finish collecting data
            List<RepositoryCollaborators> results = futures.stream()
                    .map(CompletableFuture::join)
                    .toList();

            log.info("All collaborator details fetched. Aggregating repository permissions by user...");
            Map<String, List<RepositoryAccessDto>> userMap = new LinkedHashMap<>();

            // Aggregate user permissions across all fetched repositories
            for (RepositoryCollaborators result : results) {
                String repoName = result.repositoryName();
                for (GithubCollaboratorDto collaborator : result.collaborators()) {
                    String username = collaborator.getLogin();
                    String permission = getPermission(collaborator.getPermissions());

                    userMap.computeIfAbsent(username, k -> new ArrayList<>())
                            .add(new RepositoryAccessDto(repoName, permission));
                }
            }

            // Map user permissions to response DTO objects, sorting alphabetically by
            // username
            List<UserAccessReportDto> report = userMap.entrySet().stream()
                    .map(entry -> new UserAccessReportDto(entry.getKey(), entry.getValue()))
                    .sorted(Comparator.comparing(UserAccessReportDto::getUsername))
                    .toList();

            log.info("Report generation completed successfully. Total users mapped: {}", report.size());
            return report;
        }
    }

    /**
     * Maps collaborator permissions to the highest applicable authorization level.
     * Hierarchy priority: ADMIN > WRITE (push) > READ (pull/default)
     */
    private String getPermission(GithubPermissionDto permissions) {
        if (permissions == null) {
            return "READ";
        }
        if (permissions.isAdmin()) {
            return "ADMIN";
        }
        if (permissions.isPush()) {
            return "WRITE";
        }
        return "READ";
    }

    private record RepositoryCollaborators(String repositoryName, List<GithubCollaboratorDto> collaborators) {
    }
}