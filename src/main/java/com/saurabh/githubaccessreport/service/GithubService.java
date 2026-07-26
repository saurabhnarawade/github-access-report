package com.saurabh.githubaccessreport.service;

import com.saurabh.githubaccessreport.client.GithubClient;
import com.saurabh.githubaccessreport.dto.github.GithubCollaboratorDto;
import com.saurabh.githubaccessreport.dto.github.GithubRepositoryDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GithubService {

    private final GithubClient githubClient;

    public GithubService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public List<GithubRepositoryDto> getRepositories(String org) {
        return githubClient.getRepositories(org);
    }

    public List<GithubCollaboratorDto> getCollaborators(String org, String repositoryName) {
        return githubClient.getCollaborators(org, repositoryName);
    }
}