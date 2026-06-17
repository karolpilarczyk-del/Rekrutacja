package com.example.githubproxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import java.util.List;

@SpringBootApplication
public class GithubProxyApplication {

    public static void main(String[] args) {
        SpringApplication.run(GithubProxyApplication.class, args);
    }

    @Bean
    RestClient restClient() {
        return RestClient.builder()
                .baseUrl("https://api.github.com")
                .build();
    }
}

record RepositoryResponse(String repositoryName, String ownerLogin, List<BranchResponse> branches) {}
record BranchResponse(String name, String sha) {}
record ErrorResponse(int status, String message) {}

record GitHubRepo(String name, GitHubOwner owner, boolean fork) {}
record GitHubOwner(String login) {}
record GitHubBranch(String name, GitHubCommit commit) {}
record GitHubCommit(String sha) {}

@RestController
@RequestMapping("/api/v1/github")
class RepositoryController {

    private final GitHubService gitHubService;

    RepositoryController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/users/{username}/repos")
    ResponseEntity<List<RepositoryResponse>> getRepositories(@PathVariable String username) {
        List<RepositoryResponse> response = gitHubService.getUserRepositories(username);
        return ResponseEntity.ok(response);
    }
}

@org.springframework.stereotype.Service
class GitHubService {

    private final RestClient restClient;

    GitHubService(RestClient restClient) {
        this.restClient = restClient;
    }

    public List<RepositoryResponse> getUserRepositories(String username) {
        List<GitHubRepo> repos = restClient.get()
                .uri("/users/{username}/repos", username)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<List<GitHubRepo>>() {});

        if (repos == null) return List.of();

        return repos.stream()
                .filter(repo -> !repo.fork())
                .map(repo -> {
                    List<BranchResponse> branches = fetchBranches(username, repo.name());
                    return new RepositoryResponse(repo.name(), repo.owner().login(), branches);
                })
                .toList();
    }

    private List<BranchResponse> fetchBranches(String owner, String repo) {
        List<GitHubBranch> branches = restClient.get()
                .uri("/repos/{owner}/{repo}/branches", owner, repo)
                .retrieve()
                .body(new org.springframework.core.ParameterizedTypeReference<List<GitHubBranch>>() {});

        if (branches == null) return List.of();

        return branches.stream()
                .map(b -> new BranchResponse(b.name(), b.commit().sha()))
                .toList();
    }
}

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    ResponseEntity<ErrorResponse> handleNotFound(HttpClientErrorException.NotFound ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "The requested GitHub user does not exist."
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}