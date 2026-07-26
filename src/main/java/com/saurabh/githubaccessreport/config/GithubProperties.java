package com.saurabh.githubaccessreport.config;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "github")
public class GithubProperties {

    private String baseUrl = "https://api.github.com";

    @NotBlank(message = "GitHub organization name must not be blank")
    private String org;

    @NotBlank(message = "GitHub Personal Access Token (PAT) must not be blank")
    private String token;
}