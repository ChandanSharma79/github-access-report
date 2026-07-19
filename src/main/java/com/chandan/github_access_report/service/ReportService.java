package com.chandan.github_access_report.service;


import com.chandan.github_access_report.config.GitHubApiClient;
import com.chandan.github_access_report.config.GitHubProperties;
import com.chandan.github_access_report.dto.GitHubRepositoryDto;
import com.chandan.github_access_report.model.PermissionLevel;
import com.chandan.github_access_report.model.PermissionMapper;
import com.chandan.github_access_report.model.RepositoryAccess;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final GitHubApiClient gitHubApiClient;
    private final GitHubProperties properties;

    public Mono<Map<String, List<RepositoryAccess>>> generateAccessReport() {
        String organization = properties.organization();
        log.info("Generating access report for organization '{}'", organization);

        return gitHubApiClient.fetchOrganizationRepositories(organization)
                .doOnNext(repos -> log.info("Fetched {} repositories for org '{}'", repos.size(), organization))
                .flatMapMany(Flux::fromIterable)
                .flatMap(
                        repository -> fetchAccessEntriesForRepository(organization, repository),
                        properties.maxConcurrentRequests()
                )
                .collectList()
                .map(this::aggregateByUser)
                .doOnNext(report -> log.info(
                        "Access report generated: {} users across '{}'", report.size(), organization));
    }

    private Flux<UserRepositoryPermission> fetchAccessEntriesForRepository(
            String organization, GitHubRepositoryDto repository) {

        return gitHubApiClient.fetchRepositoryCollaborators(organization, repository.name())
                .doOnNext(collaborators -> log.debug(
                        "Repository '{}' has {} collaborators", repository.fullName(), collaborators.size()))
                .flatMapMany(Flux::fromIterable)
                .map(collaborator -> new UserRepositoryPermission(
                        collaborator.login(),
                        repository.name(),
                        PermissionMapper.toPermissionLevel(collaborator.permissions())
                ));
    }

    private Map<String, List<RepositoryAccess>> aggregateByUser(List<UserRepositoryPermission> entries) {
        Map<String, List<RepositoryAccess>> report = new TreeMap<>();

        for (UserRepositoryPermission entry : entries) {
            report
                    .computeIfAbsent(entry.login(), login -> new ArrayList<>())
                    .add(new RepositoryAccess(entry.repository(), entry.permission()));
        }

        report.values().forEach(repositoryAccesses ->
                repositoryAccesses.sort(Comparator.comparing(RepositoryAccess::repository)));

        return report;
    }

    private record UserRepositoryPermission(String login, String repository, PermissionLevel permission) {
    }
}
