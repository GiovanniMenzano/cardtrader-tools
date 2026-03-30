package com.giovannimenzano.cardtradertools.client.impl;

import com.giovannimenzano.cardtradertools.client.ICardTraderClient;

import com.giovannimenzano.cardtradertools.config.CardTraderProperties;
import com.giovannimenzano.cardtradertools.exception.BusinessException;
import com.giovannimenzano.cardtradertools.exception.CardTraderApiException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CardTraderClient implements ICardTraderClient {

	private static final int GAME_ID_MTG = 1;

	private final RestTemplate restTemplate;
	private final CardTraderProperties properties;
	private final Gson gson = new Gson();

	@Override
	public WishlistResponse createWishlist(String name, List<CardEntry> cards, String userToken, boolean isPublic) {
		String tokenToUse = userToken;
		if (tokenToUse == null || tokenToUse.isBlank()) {
			tokenToUse = properties.apiToken();
		}
		
		if (tokenToUse == null || tokenToUse.isBlank()) {
			throw new BusinessException("Nessun token CardTrader fornito. Inseriscilo o configuralo nel file .env");
		}

		String textDeck = cards.stream()
				.map(CardEntry::toMtgaFormat)
				.collect(Collectors.joining("\n"));

		JsonObject deck = new JsonObject();
		deck.addProperty("name", name);
		deck.addProperty("public", isPublic);
		deck.addProperty("game_id", GAME_ID_MTG);
		deck.addProperty("deck_items_from_text_deck", textDeck);

		JsonObject body = new JsonObject();
		body.add("deck", deck);

		String jsonPayload = gson.toJson(body);
		
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(tokenToUse);
		
		HttpEntity<String> requestEntity = new HttpEntity<>(jsonPayload, headers);

		log.debug("Calling CardTrader POST {} for '{}'", properties.apiEndpointWishlists(), name);

		try {
			ResponseEntity<String> response = restTemplate.postForEntity(
					properties.apiEndpointWishlists(),
					requestEntity,
					String.class);

			String responseBody = response.getBody();
			String wishlistId = null;
			try {
				if (responseBody != null) {
					JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
					if (json.has("id")) {
						wishlistId = json.get("id").getAsString();
					}
				}
			} catch (Exception ignored) {
				log.warn("Could not extract wishlist ID from response");
			}

			log.info("Wishlist '{}' created successfully, ID: {}", name, wishlistId);
			return new WishlistResponse(true, "Wishlist '" + name + "' creata con successo!", wishlistId);

		} catch (HttpStatusCodeException ex) {
			String detail = "Errore CardTrader API (HTTP " + ex.getStatusCode().value() + "): "
					+ ex.getResponseBodyAsString();
			log.error(detail);
			throw new CardTraderApiException(detail, ex.getStatusCode().value());
		} catch (Exception ex) {
			String detail = "Errore di connessione con CardTrader: " + ex.getMessage();
			log.error(detail, ex);
			throw new CardTraderApiException(detail, ex);
		}
	}
}
