package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.parser.ICardListParser;
import com.giovannimenzano.cardtradertools.exception.CsvParserException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Parses card lists from CSV files.
 * <p>
 * Supports flexible column names (case-insensitive):
 * <ul>
 *   <li>Quantity columns: "quantity", "qty", "count", "amount"</li>
 *   <li>Name columns: "name", "card", "card_name", "cardname"</li>
 *   <li>Set columns (optional): "set", "edition", "set_code", "expansion"</li>
 * </ul>
 * Auto-detects separator: comma ({@code ,}) or semicolon ({@code ;}).
 */
public class CsvParser implements ICardListParser {

	@Override
	public ParseResult parse(String input) {
		Path filePath = Path.of(input);
		if (!Files.exists(filePath)) {
			throw new CsvParserException("File non trovato: " + input);
		}

		List<String> lines;
		try {
			lines = Files.readAllLines(filePath);
		} catch (IOException e) {
			throw new CsvParserException("Errore di lettura del file: " + e.getMessage(), e);
		}
		
		if (lines.isEmpty()) {
			throw new CsvParserException("Il file CSV è vuoto: " + input);
		}

		// Auto-detect separator from header line
		String header = lines.get(0);
		String separator = header.contains(";") ? ";" : ",";

		// Parse header to find column indices
		String[] columns = header.split(separator, -1);
		int quantityIdx = -1;
		int nameIdx = -1;
		int setIdx = -1;

		for (int i = 0; i < columns.length; i++) {
			String col = columns[i].trim().toLowerCase().replace("\"", "");
			if (quantityIdx == -1 && isQuantityColumn(col)) {
				quantityIdx = i;
			} else if (nameIdx == -1 && isNameColumn(col)) {
				nameIdx = i;
			} else if (setIdx == -1 && isSetColumn(col)) {
				setIdx = i;
			}
		}

		if (quantityIdx == -1 || nameIdx == -1) {
			throw new CsvParserException(
					"Colonne obbligatorie non trovate nel CSV. Servono almeno 'quantity' e 'name'. " +
					"Header trovato: " + header
			);
		}

		// Parse data rows
		List<CardEntry> cards = new ArrayList<>();
		for (int i = 1; i < lines.size(); i++) {
			String line = lines.get(i).trim();
			if (line.isEmpty()) continue;

			String[] fields = line.split(separator, -1);
			if (fields.length <= Math.max(quantityIdx, nameIdx)) {
				continue; // skip malformed rows
			}

			try {
				int quantity = Integer.parseInt(fields[quantityIdx].trim().replace("\"", ""));
				String name = fields[nameIdx].trim().replace("\"", "");
				String setCode = null;

				if (setIdx >= 0 && setIdx < fields.length) {
					String set = fields[setIdx].trim().replace("\"", "");
					if (!set.isEmpty()) {
						setCode = set;
					}
				}

				if (!name.isEmpty() && quantity > 0) {
					cards.add(new CardEntry(quantity, name, setCode));
				}
			} catch (NumberFormatException e) {
				// skip rows with invalid quantity
			}
		}

		if (cards.isEmpty()) {
			throw new CsvParserException("Nessuna carta valida trovata nel CSV: " + input);
		}

		return new ParseResult(null, cards);
	}

	private boolean isQuantityColumn(String col) {
		return col.equals("quantity") || col.equals("qty") || col.equals("count") || col.equals("amount");
	}

	private boolean isNameColumn(String col) {
		return col.equals("name") || col.equals("card") || col.equals("card_name") || col.equals("cardname");
	}

	private boolean isSetColumn(String col) {
		return col.equals("set") || col.equals("edition") || col.equals("set_code") ||
			   col.equals("setcode") || col.equals("expansion");
	}
}
