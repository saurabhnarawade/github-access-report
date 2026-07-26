package com.saurabh.githubaccessreport.controller;

import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import com.saurabh.githubaccessreport.dto.response.RepositoryAccessDto;
import com.saurabh.githubaccessreport.dto.response.UserAccessReportDto;
import com.saurabh.githubaccessreport.service.GithubService;
import com.saurabh.githubaccessreport.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GithubControllerTest {

    @Mock
    private ReportService reportService;

    @Mock
    private GithubService githubService;

    @InjectMocks
    private GithubController githubController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetAccessReport_DefaultOrg() {
        UserAccessReportDto report = new UserAccessReportDto("user-a",
                List.of(new RepositoryAccessDto("repo-1", "ADMIN")));

        when(reportService.generateAccessReport(null)).thenReturn(List.of(report));

        ResponseEntity<List<UserAccessReportDto>> response = githubController.getAccessReport(null);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("user-a", response.getBody().get(0).getUsername());
        verify(reportService, times(1)).generateAccessReport(null);
    }

    @Test
    void testGetAccessReport_CustomOrg() {
        UserAccessReportDto report = new UserAccessReportDto("user-b",
                List.of(new RepositoryAccessDto("repo-2", "WRITE")));

        when(reportService.generateAccessReport("custom-org")).thenReturn(List.of(report));

        ResponseEntity<List<UserAccessReportDto>> response = githubController.getAccessReport("custom-org");

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("user-b", response.getBody().get(0).getUsername());
        verify(reportService, times(1)).generateAccessReport("custom-org");
    }

    @Test
    void testGetRepositories_Success() {
        GithubRepositoryDto repo = new GithubRepositoryDto();
        repo.setName("repo-1");

        when(githubService.getRepositories("custom-org")).thenReturn(List.of(repo));

        ResponseEntity<List<GithubRepositoryDto>> response = githubController.getRepositories("custom-org");

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals("repo-1", response.getBody().get(0).getName());
        verify(githubService, times(1)).getRepositories("custom-org");
    }
}
