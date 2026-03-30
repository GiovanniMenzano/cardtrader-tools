package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.parser.ICardListParser;

import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.giovannimenzano.cardtradertools.exception.ArchidektException;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses a card list from a public Archidekt deck URL.
 * <p>
 * Accepts URLs like:
 * <ul>
 *   <li>{@code https://archidekt.com/decks/XXXXXX}</li>
 *   <li>{@code https://www.archidekt.com/decks/XXXXXX/deck-name}</li>
 * </ul>
 * Uses Archidekt's public read-only API.
 */
public class ArchidektParser implements ICardListParser {

	private static final Pattern ARCHIDEKT_URL_PATTERN = Pattern.compile(
			"https?://(?:www\\.)?archidekt\\.com/decks/(\\d+)"
	);

	private static final String API_BASE = "https://archidekt.com/api/decks/";

	private final HttpClient httpClient;

	public ArchidektParser() {
		this.httpClient = HttpClient.newHttpClient();
	}

	public ArchidektParser(HttpClient httpClient) {
		this.httpClient = httpClient;
	}

	@Override
	public ParseResult parse(String input) {
		String deckId = extractDeckId(input);

		HttpRequest request = HttpRequest.newBuilder()
				.uri(URI.create(API_BASE + deckId + "/"))
				.header("Accept", "application/json")
				.header("User-Agent", "CardTraderTools/1.0")
				.GET()
				.build();

		HttpResponse<String> response;
		try {
			response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (Exception e) {
			throw new ArchidektException("Errore di rete o API durante la comunicazione con Archidekt", e);
		}

		if (response.statusCode() != 200) {
			throw new ArchidektException(
					"Errore nel recupero del deck da Archidekt (HTTP " + response.statusCode() + "). " +
					"Assicurati che il deck sia pubblico e l'URL sia corretto."
			);
		}

		return parseDeckJson(response.body());
	}

	private String extractDeckId(String url) {
		Matcher matcher = ARCHIDEKT_URL_PATTERN.matcher(url);
		if (!matcher.find()) {
			throw new ArchidektException(
					"URL Archidekt non valido: " + url +
					". Formato atteso: https://archidekt.com/decks/XXXXXX"
			);
		}
		return matcher.group(1);
	}

	private ParseResult parseDeckJson(String json) {
		JsonObject root = JsonParser.parseString(json).getAsJsonObject();
		List<CardEntry> cards = new ArrayList<>();
		
		String deckName = null;
		if (root.has("name") && !root.get("name").isJsonNull()) {
			deckName = root.get("name").getAsString();
		}

		// Archidekt stores cards in a "cards" array, each with "quantity" and "card" object
		if (root.has("cards")) {
			JsonArray cardsArray = root.getAsJsonArray("cards");
			for (JsonElement element : cardsArray) {
				JsonObject cardWrapper = element.getAsJsonObject();

				int quantity = cardWrapper.has("quantity") ? cardWrapper.get("quantity").getAsInt() : 1;

				if (cardWrapper.has("card")) {
					JsonObject card = cardWrapper.getAsJsonObject("card");

					String name = null;
					if (card.has("oracleCard") && card.getAsJsonObject("oracleCard").has("name")) {
						name = card.getAsJsonObject("oracleCard").get("name").getAsString();
					}

					String setCode = null;
					if (card.has("edition") && card.getAsJsonObject("edition").has("editioncode")) {
						setCode = card.getAsJsonObject("edition").get("editioncode").getAsString();
					}

					if (name != null && !name.isBlank()) {
						cards.add(new CardEntry(quantity, name, setCode));
					}
				}
			}
		}

		if (cards.isEmpty()) {
			throw new ArchidektException("Nessuna carta trovata nel deck Archidekt.");
		}

		return new ParseResult(deckName, cards);
	}
}
