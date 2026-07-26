package com.saurabh.githubaccessreport.service;

import com.saurabh.githubaccessreport.dto.github.GithubCollaboratorDto;
import com.saurabh.githubaccessreport.dto.github.GithubPermissionDto;
import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import com.saurabh.githubaccessreport.dto.response.UserAccessReportDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReportServiceTest {

    @Mock
    private GithubService githubService;

    @InjectMocks
    private ReportService reportService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGenerateAccessReport_Success() {
        // Arrange
        String org = "test-org";
        GithubRepositoryDto repo1 = new GithubRepositoryDto();
        repo1.setName("repo-1");
        GithubRepositoryDto repo2 = new GithubRepositoryDto();
        repo2.setName("repo-2");

        when(githubService.getRepositories(org)).thenReturn(List.of(repo1, repo2));

        GithubCollaboratorDto userA = new GithubCollaboratorDto();
        userA.setLogin("user-a");
        GithubPermissionDto permA = new GithubPermissionDto();
        permA.setAdmin(true);
        userA.setPermissions(permA);

        GithubCollaboratorDto userB = new GithubCollaboratorDto();
        userB.setLogin("user-b");
        GithubPermissionDto permB = new GithubPermissionDto();
        permB.setPush(true);
        userB.setPermissions(permB);

        when(githubService.getCollaborators(org, "repo-1")).thenReturn(List.of(userA));
        when(githubService.getCollaborators(org, "repo-2")).thenReturn(List.of(userA, userB));

        // Act
        List<UserAccessReportDto> result = reportService.generateAccessReport(org);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());

        // Assert user-a (has access to both repo-1 [ADMIN] and repo-2 [ADMIN])
        UserAccessReportDto reportA = result.stream()
                .filter(r -> r.getUsername().equals("user-a"))
                .findFirst().orElseThrow();
        assertEquals(2, reportA.getRepositories().size());
        assertEquals("ADMIN", reportA.getRepositories().get(0).getPermission());

        // Assert user-b (has access only to repo-2 [WRITE])
        UserAccessReportDto reportB = result.stream()
                .filter(r -> r.getUsername().equals("user-b"))
                .findFirst().orElseThrow();
        assertEquals(1, reportB.getRepositories().size());
        assertEquals("repo-2", reportB.getRepositories().get(0).getRepositoryName());
        assertEquals("WRITE", reportB.getRepositories().get(0).getPermission());
    }

    @Test
    void testGenerateAccessReport_SingleRepoFailureProceedsGracefully() {
        // Arrange
        String org = "test-org";
        GithubRepositoryDto repo1 = new GithubRepositoryDto();
        repo1.setName("repo-1");
        GithubRepositoryDto repo2 = new GithubRepositoryDto();
        repo2.setName("repo-2");

        when(githubService.getRepositories(org)).thenReturn(List.of(repo1, repo2));

        GithubCollaboratorDto userA = new GithubCollaboratorDto();
        userA.setLogin("user-a");
        GithubPermissionDto permA = new GithubPermissionDto();
        permA.setPull(true);
        userA.setPermissions(permA);

        when(githubService.getCollaborators(org, "repo-1")).thenReturn(List.of(userA));
        // repo-2 throws an exception
        when(githubService.getCollaborators(org, "repo-2"))
                .thenThrow(new RuntimeException("API Rate Limit or Network failure"));

        // Act
        List<UserAccessReportDto> result = reportService.generateAccessReport(org);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size()); // repo-2 failed but we compiled repo-1's info
        assertEquals("user-a", result.get(0).getUsername());
        assertEquals("READ", result.get(0).getRepositories().get(0).getPermission());
    }
}
