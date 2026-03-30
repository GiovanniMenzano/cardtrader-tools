package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.exception.ArchidektException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchidektParserTest {

	@Mock
	private HttpClient httpClient;

	@Mock
	private HttpResponse<String> httpResponse;

	private ArchidektParser parser;

	@BeforeEach
	void setUp() {
		parser = new ArchidektParser(httpClient);
	}

	@Test
	@DisplayName("Dovrebbe lanciare eccezione se URL e invalido")
	void shouldThrowExceptionForInvalidUrl() {
		String invalidUrl = "https://archidekt.com/user/123";

		assertThatThrownBy(() -> parser.parse(invalidUrl))
				.isInstanceOf(ArchidektException.class)
				.hasMessageContaining("URL Archidekt non valido");
	}

	@Test
	@DisplayName("Dovrebbe parsare correttamente il payload JSON dell API")
	void shouldParseValidDeck() throws Exception {
		String validUrl = "https://archidekt.com/decks/123456";
		String jsonResponse = """
				{
				  "cards": [
				    {
				      "quantity": 4,
				      "card": {
				        "oracleCard": {
				          "name": "Lightning Bolt"
				        },
				        "edition": {
				          "editioncode": "LEA"
				        }
				      }
				    },
				    {
				      "quantity": 1,
				      "card": {
				        "oracleCard": {
				          "name": "Black Lotus"
				        }
				      }
				    }
				  ]
				}
				""";

		when(httpResponse.statusCode()).thenReturn(200);
		when(httpResponse.body()).thenReturn(jsonResponse);

		when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(httpResponse);

		ParseResult result = parser.parse(validUrl);

		assertThat(result.cards()).hasSize(2);
		assertThat(result.cards().get(0).quantity()).isEqualTo(4);
		assertThat(result.cards().get(0).name()).isEqualTo("Lightning Bolt");
		assertThat(result.cards().get(0).setCode()).isEqualTo("LEA");

		assertThat(result.cards().get(1).quantity()).isEqualTo(1);
		assertThat(result.cards().get(1).name()).isEqualTo("Black Lotus");
		assertThat(result.cards().get(1).setCode()).isNull();

		assertThat(result.listName()).isNull();
	}

	@Test
	@DisplayName("Dovrebbe lanciare eccezione se l'API ritorna errore HTTP")
	void shouldThrowExceptionForHttpError() throws Exception {
		String validUrl = "https://archidekt.com/decks/123456";

		when(httpResponse.statusCode()).thenReturn(404);
		when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(httpResponse);

		assertThatThrownBy(() -> parser.parse(validUrl))
				.isInstanceOf(ArchidektException.class)
				.hasMessageContaining("Errore nel recupero del deck da Archidekt (HTTP 404)");
	}

	@Test
	@DisplayName("Dovrebbe lanciare eccezione se non ci sono carte nel deck")
	void shouldThrowExceptionForEmptyDeck() throws Exception {
		String validUrl = "https://archidekt.com/decks/123456";
		String jsonResponse = "{\"cards\": []}";

		when(httpResponse.statusCode()).thenReturn(200);
		when(httpResponse.body()).thenReturn(jsonResponse);

		when(httpClient.send(any(HttpRequest.class), ArgumentMatchers.<HttpResponse.BodyHandler<String>>any()))
				.thenReturn(httpResponse);

		assertThatThrownBy(() -> parser.parse(validUrl))
				.isInstanceOf(ArchidektException.class)
				.hasMessageContaining("Nessuna carta trovata nel deck");
	}
}
