package com.chandan.github_access_report.config;

import com.chandan.github_access_report.dto.GitHubCollaboratorDto;
import com.chandan.github_access_report.dto.GitHubRepositoryDto;
import com.chandan.github_access_report.exception.GitHubApiException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class GitHubApiClient {

    private final WebClient gitHubWebClient;
    private final GitHubProperties properties;

    public Mono<List<GitHubRepositoryDto>> fetchOrganizationRepositories(String organization) {
        return fetchRepositoryPage(organization, 1, new ArrayList<>());
    }

    private Mono<List<GitHubRepositoryDto>> fetchRepositoryPage(
            String organization, int page, List<GitHubRepositoryDto> accumulated) {

        log.debug("Fetching repositories for org='{}' page={}", organization, page);

        return gitHubWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/orgs/{org}/repos")
                        .queryParam("type", "all")
                        .queryParam("per_page", properties.perPage())
                        .queryParam("page", page)
                        .build(organization))
                .retrieve()
                .onStatus(
                        status -> status.is4xxClientError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(
                                        new GitHubApiException("GitHub Client Error: " + error)))
                )
                .onStatus(
                        status -> status.is5xxServerError(),
                        response -> response.bodyToMono(String.class)
                                .flatMap(error -> Mono.error(
                                        new GitHubApiException("GitHub Server Error: " + error)))
                )
                .bodyToMono(GitHubRepositoryDto[].class)
                .defaultIfEmpty(new GitHubRepositoryDto[0])
                .flatMap(pageItems -> {
                    List<GitHubRepositoryDto> combined = new ArrayList<>(accumulated);
                    combined.addAll(Arrays.asList(pageItems));

                    boolean isLastPage = pageItems.length < properties.perPage();
                    if (isLastPage) {
                        return Mono.just(combined);
                    }
                    return fetchRepositoryPage(organization, page + 1, combined);
                });
    }

    public Mono<List<GitHubCollaboratorDto>> fetchRepositoryCollaborators(String organization, String repositoryName) {
        return fetchCollaboratorPage(organization, repositoryName, 1, new ArrayList<>());
    }

    private Mono<List<GitHubCollaboratorDto>> fetchCollaboratorPage(
            String organization, String repositoryName, int page, List<GitHubCollaboratorDto> accumulated) {

        log.debug("Fetching collaborators for repo='{}/{}' page={}", organization, repositoryName, page);

        return gitHubWebClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/repos/{org}/{repo}/collaborators")
                        .queryParam("affiliation", "all")
                        .queryParam("per_page", properties.perPage())
                        .queryParam("page", page)
                        .build(organization, repositoryName))
                .retrieve()
                .bodyToMono(GitHubCollaboratorDto[].class)
                .defaultIfEmpty(new GitHubCollaboratorDto[0])
                .flatMap(pageItems -> {
                    List<GitHubCollaboratorDto> combined = new ArrayList<>(accumulated);
                    combined.addAll(Arrays.asList(pageItems));

                    boolean isLastPage = pageItems.length < properties.perPage();
                    if (isLastPage) {
                        return Mono.just(combined);
                    }
                    return fetchCollaboratorPage(organization, repositoryName, page + 1, combined);
                });
    }
}