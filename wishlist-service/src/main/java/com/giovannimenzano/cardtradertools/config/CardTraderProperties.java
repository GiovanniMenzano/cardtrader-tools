package com.giovannimenzano.cardtradertools.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cardtrader")
public record CardTraderProperties(
		@NotBlank String apiToken,
		@NotBlank String apiBaseUrl,
		@NotBlank String apiEndpointWishlists
) {}
