package com.saurabh.githubaccessreport;

import com.saurabh.githubaccessreport.config.GithubProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(GithubProperties.class)
public class GithubaccessreportApplication {

    public static void main(String[] args) {
        SpringApplication.run(GithubaccessreportApplication.class, args);
    }
}