package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.parser.ICardListParser;
import com.giovannimenzano.cardtradertools.exception.TextParserException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses card lists from plain text files in common formats:
 * <ul>
 *   <li>{@code 4 Lightning Bolt}</li>
 *   <li>{@code 4x Lightning Bolt}</li>
 *   <li>{@code 4 Lightning Bolt (M11)}</li>
 *   <li>{@code 4x Lightning Bolt (M11) 123} (with optional collector number)</li>
 * </ul>
 */
public class TextFileParser implements ICardListParser {

	// Matches: optional quantity (with optional 'x'), card name, optional set code in parens, optional collector number
	private static final Pattern CARD_LINE_PATTERN = Pattern.compile(
			"^\\s*(\\d+)\\s*x?\\s+(.+?)(?:\\s+\\(([A-Za-z0-9]+)\\))?(?:\\s+\\d+)?\\s*$"
	);

	@Override
	public ParseResult parse(String input) {
		Path filePath = Path.of(input);
		if (!Files.exists(filePath)) {
			throw new TextParserException("File non trovato: " + input);
		}

		List<String> lines;
		try {
			lines = Files.readAllLines(filePath);
		} catch (IOException e) {
			throw new TextParserException("Errore in lettura file: " + e.getMessage(), e);
		}
		
		List<CardEntry> cards = new ArrayList<>();

		for (String line : lines) {
			String trimmed = line.trim();

			// Skip empty lines, comments, and section headers (e.g., "Sideboard", "Commander")
			if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//")) {
				continue;
			}

			Matcher matcher = CARD_LINE_PATTERN.matcher(trimmed);
			if (matcher.matches()) {
				int quantity = Integer.parseInt(matcher.group(1));
				String name = matcher.group(2).trim();
				String setCode = matcher.group(3); // may be null

				cards.add(new CardEntry(quantity, name, setCode));
			}
			// Lines that don't match are silently skipped (same behavior as CardTrader API)
		}

		if (cards.isEmpty()) {
			throw new TextParserException("Nessuna carta trovata nel file: " + input);
		}

		return new ParseResult(null, cards);
	}
}
