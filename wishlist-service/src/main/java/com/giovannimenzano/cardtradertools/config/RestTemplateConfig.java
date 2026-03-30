package com.giovannimenzano.cardtradertools.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import org.springframework.boot.web.client.RestTemplateBuilder;

@Configuration
public class RestTemplateConfig {

	private final CardTraderProperties properties;

	public RestTemplateConfig(CardTraderProperties properties) {
		this.properties = properties;
	}

	@Bean
	public RestTemplate cardTraderRestTemplate(RestTemplateBuilder builder) {
		return builder
			.rootUri(properties.apiBaseUrl())
			.additionalInterceptors((request, body, execution) -> {
				request.getHeaders().add("Authorization", "Bearer " + properties.apiToken());
				request.getHeaders().add("Accept", "application/json");
				request.getHeaders().add("Content-Type", "application/json");
				return execution.execute(request, body);
			})
			.build();
	}
}
