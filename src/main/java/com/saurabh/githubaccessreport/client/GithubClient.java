package com.saurabh.githubaccessreport.client;

import com.saurabh.githubaccessreport.config.GithubProperties;
import com.saurabh.githubaccessreport.dto.github.GithubCollaboratorDto;
import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import com.saurabh.githubaccessreport.exception.GithubApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.client.ResourceAccessException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class GithubClient {

    private final RestClient restClient;
    private final GithubProperties githubProperties;

    public GithubClient(RestClient restClient,
            GithubProperties githubProperties) {
        this.restClient = restClient;
        this.githubProperties = githubProperties;
    }

    public List<GithubRepositoryDto> getRepositories(String org) {
        // Fallback to the default organization configured in application.properties if
        // dynamic input is absent
        if (org == null || org.isBlank()) {
            org = githubProperties.getOrg();
        }
        log.info("Fetching repositories from GitHub API for organization: {}", org);
        List<GithubRepositoryDto> allRepos = new ArrayList<>();
        int page = 1;
        int perPage = 100; // GitHub API maximum page limit to minimize total request counts

        try {
            // Paginate through all repositories until no more elements are returned
            while (true) {
                log.debug("Fetching page {} of repositories for org: {}", page, org);
                GithubRepositoryDto[] repositories = restClient.get()
                        .uri("/orgs/{org}/repos?per_page={perPage}&page={page}", org, perPage, page)
                        .retrieve()
                        .body(GithubRepositoryDto[].class);

                if (repositories == null || repositories.length == 0) {
                    break;
                }
                allRepos.addAll(Arrays.asList(repositories));

                // If page response has fewer items than requested page limit, we reached the
                // end of the collection
                if (repositories.length < perPage) {
                    break;
                }
                page++;
            }
            log.info("Successfully fetched {} repositories in total for org: {}", allRepos.size(), org);
            return allRepos;
        } catch (RestClientResponseException e) {
            int statusCode = e.getStatusCode().value();
            if (statusCode == 403 || statusCode == 429) {
                log.warn(
                        "GitHub API rate limit exceeded or access forbidden (HTTP {}). Review PAT credentials/rate limits.",
                        statusCode);
            }
            log.error("GitHub API response error while fetching repositories for org {}: Status = {}, Body = {}",
                    org, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new GithubApiException(statusCode,
                    "Failed to retrieve organization repositories from GitHub: " + e.getMessage(), e);
        } catch (ResourceAccessException e) {
            log.error("Timeout or connection failure while fetching repositories for org: {}", org, e);
            throw new GithubApiException(504, "Connection to GitHub API timed out", e);
        } catch (Exception e) {
            log.error("Unexpected error fetching repositories for org: {}", org, e);
            throw new GithubApiException(500, "Unexpected error communicating with GitHub API", e);
        }
    }

    public List<GithubCollaboratorDto> getCollaborators(String org, String repositoryName) {
        // Fallback to the default organization configured in application.properties if
        // dynamic input is absent
        if (org == null || org.isBlank()) {
            org = githubProperties.getOrg();
        }
        log.info("Fetching collaborators from GitHub API for repository: {}/{}", org, repositoryName);
        List<GithubCollaboratorDto> allCollaborators = new ArrayList<>();
        int page = 1;
        int perPage = 100; // GitHub API maximum page limit to minimize total request counts

        try {
            // Paginate through all collaborators until no more elements are returned
            while (true) {
                log.debug("Fetching page {} of collaborators for repository: {}/{}", page, org, repositoryName);
                GithubCollaboratorDto[] collaborators = restClient.get()
                        .uri("/repos/{owner}/{repo}/collaborators?per_page={perPage}&page={page}", org, repositoryName,
                                perPage, page)
                        .retrieve()
                        .body(GithubCollaboratorDto[].class);

                if (collaborators == null || collaborators.length == 0) {
                    break;
                }
                allCollaborators.addAll(Arrays.asList(collaborators));

                // If page response has fewer items than requested page limit, we reached the
                // end of the collection
                if (collaborators.length < perPage) {
                    break;
                }
                page++;
            }
            log.info("Successfully fetched {} collaborators in total for repository: {}/{}", allCollaborators.size(),
                    org, repositoryName);
            return allCollaborators;
        } catch (RestClientResponseException e) {
            int statusCode = e.getStatusCode().value();
            if (statusCode == 403 || statusCode == 429) {
                log.warn(
                        "GitHub API rate limit exceeded or access forbidden (HTTP {}). Review PAT credentials/rate limits.",
                        statusCode);
            }
            log.error(
                    "GitHub API response error while fetching collaborators for repository {}/{}: Status = {}, Body = {}",
                    org, repositoryName, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new GithubApiException(statusCode,
                    "Failed to retrieve collaborators for repository " + repositoryName + ": " + e.getMessage(), e);
        } catch (ResourceAccessException e) {
            log.error("Timeout or connection failure while fetching collaborators for repository: {}/{}", org,
                    repositoryName, e);
            throw new GithubApiException(504, "Connection to GitHub API timed out", e);
        } catch (Exception e) {
            log.error("Unexpected error fetching collaborators for repository: {}/{}", org, repositoryName, e);
            throw new GithubApiException(500, "Unexpected error communicating with GitHub API", e);
        }
    }
}