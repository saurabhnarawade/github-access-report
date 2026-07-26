package com.saurabh.githubaccessreport.dto.github;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GithubPermissionDto {

    private boolean admin;

    private boolean push;

    private boolean pull;
}