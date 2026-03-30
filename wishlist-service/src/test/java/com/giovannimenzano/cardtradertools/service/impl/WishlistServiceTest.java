package com.giovannimenzano.cardtradertools.service.impl;

import com.giovannimenzano.cardtradertools.client.ICardTraderClient;
import com.giovannimenzano.cardtradertools.exception.ArchidektException;
import com.giovannimenzano.cardtradertools.exception.BusinessException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.parser.ICardListParser;
import com.giovannimenzano.cardtradertools.parser.impl.ArchidektParser;
import com.giovannimenzano.cardtradertools.parser.impl.CsvParser;
import com.giovannimenzano.cardtradertools.parser.impl.MoxfieldParser;
import com.giovannimenzano.cardtradertools.parser.impl.TextFileParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

	@Mock
	private ICardTraderClient cardTraderClient;

	@Mock
	private ArchidektParser archidektParser;

	@Mock
	private CsvParser csvParser;

	@Mock
	private MoxfieldParser moxfieldParser;

	@Mock
	private TextFileParser textFileParser;

	@InjectMocks
	private WishlistService wishlistService;

	@BeforeEach
	void setUp() {
		// Dobbiamo iniettare i mock nei field package-private non-final o final tramite Reflection 
		// Siccome WishlistService costruisce i parser a mano nel costruttore,
		// e meglio sostituirli tramite reflection per via dell'utilizzo con @InjectMocks 
		// (injectMocks prova a fare match col costruttore)
		ReflectionTestUtils.setField(wishlistService, "archidektParser", archidektParser);
		ReflectionTestUtils.setField(wishlistService, "csvParser", csvParser);
		ReflectionTestUtils.setField(wishlistService, "moxfieldParser", moxfieldParser);
		ReflectionTestUtils.setField(wishlistService, "textFileParser", textFileParser);
	}

	@Test
	@DisplayName("Dovrebbe lanciare eccezione se l'input manca")
	void shouldThrowExceptionIfInputMissing() {
		assertThatThrownBy(() -> wishlistService.importWishlist(null, "Name", "token", false))
				.isInstanceOf(BusinessException.class)
				.hasMessageContaining("Il campo 'cardList' non può essere vuoto");
	}

	@Test
	@DisplayName("Dovrebbe correttamente identificare Arcidekt e usare ArchidektParser")
	void shouldDetectArchidektAndCallClient() {
		String url = "https://archidekt.com/decks/123";
		List<CardEntry> mockCards = List.of(new CardEntry(1, "Lotus", null));
		ParseResult parseResult = new com.giovannimenzano.cardtradertools.model.ParseResult("Archidekt Deck Name", mockCards);
		WishlistResponse mockResponse = new WishlistResponse(true, "Ok", "123");

		when(archidektParser.parse(url)).thenReturn(parseResult);
		when(cardTraderClient.createWishlist(eq("Deck"), eq(mockCards), eq("my-token"), eq(false))).thenReturn(mockResponse);

		WishlistResponse response = wishlistService.importWishlist(url, "Deck", "my-token", false);

		assertThat(response).isNotNull();
		assertThat(response.success()).isTrue();
		verify(archidektParser).parse(url);
		verify(cardTraderClient).createWishlist("Deck", mockCards, "my-token", false);
		verifyNoInteractions(csvParser, textFileParser, moxfieldParser);
	}

	@Test
	@DisplayName("Dovrebbe rilevare Moxfield in base a detectSourceType")
	void shouldDetectMoxfield() {
		WishlistService.SourceType type = wishlistService.detectSourceType("https://moxfield.com/decks/xxxxx");
		assertThat(type).isEqualTo(WishlistService.SourceType.MOXFIELD);
	}

	@Test
	@DisplayName("Dovrebbe propagare le eccezioni dei parser al chiamante")
	void shouldPropagateParserExceptions() {
		String url = "https://archidekt.com/decks/error";

		when(archidektParser.parse(url)).thenThrow(new ArchidektException("Archidekt Down"));

		assertThatThrownBy(() -> wishlistService.importWishlist(url, "Deck", "token", false))
				.isInstanceOf(ArchidektException.class)
				.hasMessageContaining("Archidekt Down");

		verifyNoInteractions(cardTraderClient);
	}
}
