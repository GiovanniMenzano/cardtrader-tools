package com.giovannimenzano.cardtradertools.service.impl;

import com.giovannimenzano.cardtradertools.service.IWishlistService;
import com.giovannimenzano.cardtradertools.client.ICardTraderClient;
import com.giovannimenzano.cardtradertools.model.response.WishlistResponse;
import com.giovannimenzano.cardtradertools.exception.BusinessException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import com.giovannimenzano.cardtradertools.parser.ICardListParser;
import com.giovannimenzano.cardtradertools.parser.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class WishlistService implements IWishlistService {

	private final ICardTraderClient cardTraderClient;
	private final TextFileParser textFileParser;
	private final CsvParser csvParser;
	private final MoxfieldParser moxfieldParser;
	private final ArchidektParser archidektParser;

	public WishlistService(ICardTraderClient cardTraderClient) {
		this.cardTraderClient = cardTraderClient;
		this.textFileParser = new TextFileParser();
		this.csvParser = new CsvParser();
		this.moxfieldParser = new MoxfieldParser();
		this.archidektParser = new ArchidektParser();
	}

	@Override
	public WishlistResponse importWishlist(String input, String name, String userToken, boolean isPublic) {
		if (input == null || input.isBlank()) {
			throw new BusinessException("Il campo 'cardList' non può essere vuoto.");
		}

		SourceType sourceType = detectSourceType(input);
		ICardListParser parser = getParser(sourceType);

		log.info("Sorgente rilevata: {}", sourceType.displayName());
		log.info("Parsing della lista carte...");

		ParseResult parseResult = parser.parse(input);
		List<CardEntry> cards = parseResult.cards();

		if (cards.isEmpty()) {
			throw new BusinessException("Nessuna carta trovata nell'input fornito.");
		}

		String finalName = name;
		if (finalName == null || finalName.isBlank()) {
			if (parseResult.listName() != null && !parseResult.listName().isBlank()) {
				finalName = parseResult.listName();
			} else {
				java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm");
				finalName = "wishlist_" + java.time.LocalDateTime.now().format(formatter);
			}
		}

		log.info("Trovate {} carte, creazione wishlist '{}'...", cards.size(), finalName);
		return cardTraderClient.createWishlist(finalName, cards, userToken, isPublic);
	}

	SourceType detectSourceType(String input) {
		String lower = input.toLowerCase();
		if (lower.contains("moxfield.com/decks/")) return SourceType.MOXFIELD;
		if (lower.contains("archidekt.com/decks/")) return SourceType.ARCHIDEKT;
		if (lower.endsWith(".csv")) return SourceType.CSV;
		return SourceType.TEXT_FILE;
	}

	private ICardListParser getParser(SourceType sourceType) {
		return switch (sourceType) {
			case MOXFIELD -> moxfieldParser;
			case ARCHIDEKT -> archidektParser;
			case CSV -> csvParser;
			case TEXT_FILE -> textFileParser;
		};
	}

	public enum SourceType {
		MOXFIELD("Moxfield URL"),
		ARCHIDEKT("Archidekt URL"),
		CSV("File CSV"),
		TEXT_FILE("File di testo");

		private final String displayName;
		SourceType(String displayName) { this.displayName = displayName; }
		public String displayName() { return displayName; }
	}
}
