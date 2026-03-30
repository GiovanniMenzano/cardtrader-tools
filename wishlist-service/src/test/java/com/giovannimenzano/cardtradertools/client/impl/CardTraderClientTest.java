package com.giovannimenzano.cardtradertools.client.impl;

import com.giovannimenzano.cardtradertools.config.CardTraderProperties;
import com.giovannimenzano.cardtradertools.exception.CardTraderApiException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.client.RestClientTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

@RestClientTest(CardTraderClient.class)
@EnableConfigurationProperties(CardTraderProperties.class)
@org.springframework.test.context.TestPropertySource(properties = {
		"cardtrader.api-token=fake-token",
		"cardtrader.api-base-url=https://api.cardtrader.com",
		"cardtrader.api-endpoint-wishlists=https://api.cardtrader.com/api/v2/wishlists"
})
class CardTraderClientTest {

	@Autowired
	private CardTraderClient client;

	@Autowired
	private MockRestServiceServer mockServer;

	@Autowired
	private CardTraderProperties properties;

	@BeforeEach
	void setUp() {
		mockServer.reset();
	}

	@Test
	@DisplayName("Dovrebbe creare la wishlist correttamente")
	void shouldCreateWishlistSuccessfully() {
		String listName = "Test List";
		List<CardEntry> cards = List.of(new CardEntry(4, "Lightning Bolt", "LEA"));
		boolean isPublic = false;

		String expectedRequestJson = "{\"deck\":{\"name\":\"Test List\",\"public\":false,\"game_id\":1,\"deck_items_from_text_deck\":\"4 Lightning Bolt (LEA)\"}}";
		String mockResponseJson = "{\"id\": 123, \"name\": \"Test List\", \"url\": \"https://cardtrader.com/w/123\"}";

		mockServer.expect(requestTo("https://api.cardtrader.com/api/v2/wishlists"))
				.andExpect(method(HttpMethod.POST))
				.andExpect(header("Content-Type", "application/json"))
				.andExpect(header("Authorization", "Bearer fake-token"))
				.andExpect(content().json(expectedRequestJson))
				.andRespond(withStatus(HttpStatus.CREATED)
						.contentType(MediaType.APPLICATION_JSON)
						.body(mockResponseJson));

		WishlistResponse response = client.createWishlist(listName, cards, null, isPublic);

		assertThat(response.success()).isTrue();
		assertThat(response.wishlistId()).isEqualTo("123");
		assertThat(response.message()).contains("Wishlist 'Test List' creata con successo!");

		mockServer.verify();
	}

	@Test
	@DisplayName("Dovrebbe lanciare CardTraderApiException su errore HTTP 422")
	void shouldThrowExceptionOnHttp422() {
		String listName = "Test List";
		List<CardEntry> cards = List.of(new CardEntry(4, "Lightning Bolt", null));

		String errorJson = "{\"error\": \"Unprocessable Entity\", \"message\": \"Validation failed\"}";

		mockServer.expect(requestTo("https://api.cardtrader.com/api/v2/wishlists"))
				.andExpect(method(HttpMethod.POST))
				.andRespond(withStatus(HttpStatus.UNPROCESSABLE_ENTITY)
						.contentType(MediaType.APPLICATION_JSON)
						.body(errorJson));

		assertThatThrownBy(() -> client.createWishlist(listName, cards, null, false))
				.isInstanceOf(CardTraderApiException.class)
				.hasMessageContaining("Errore CardTrader API (HTTP 422)");

		mockServer.verify();
	}

	@TestConfiguration
	static class Config {
		@Bean
		public RestTemplate restTemplate(org.springframework.boot.web.client.RestTemplateBuilder builder) {
			return builder.build();
		}
	}
}
