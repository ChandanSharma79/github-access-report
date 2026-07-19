package com.chandan.github_access_report;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GithubAccessReportApplication {

	public static void main(String[] args) {
		SpringApplication.run(GithubAccessReportApplication.class, args);
	}

}
