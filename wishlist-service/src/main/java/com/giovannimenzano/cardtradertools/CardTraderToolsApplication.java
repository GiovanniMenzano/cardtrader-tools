package com.giovannimenzano.cardtradertools;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CardTraderToolsApplication {

	public static void main(String[] args) {
		SpringApplication.run(CardTraderToolsApplication.class, args);
	}
}
