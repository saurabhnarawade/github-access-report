package com.saurabh.githubaccessreport.dto.github;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GithubCollaboratorDto {

    private String login;

    private GithubPermissionDto permissions;
}