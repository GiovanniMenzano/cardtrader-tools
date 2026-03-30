package com.giovannimenzano.cardtradertools.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI wishlistServiceOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("CardTrader Wishlist Service")
						.description("Microservice for importing card lists and creating wishlists on CardTrader.")
						.version("1.0.0")
						.contact(new Contact()
								.name("Giovanni Menzano")
								.url("https://github.com/giovannimenzano")));
	}
}
