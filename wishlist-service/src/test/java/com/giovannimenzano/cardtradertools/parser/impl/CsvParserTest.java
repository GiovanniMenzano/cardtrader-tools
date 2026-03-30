package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.exception.CsvParserException;
import com.giovannimenzano.cardtradertools.model.CardEntry;
import com.giovannimenzano.cardtradertools.model.ParseResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CsvParserTest {

	private final CsvParser parser = new CsvParser();

	@Test
	@DisplayName("Dovrebbe parsare correttamente un file CSV separato da virgola")
	void shouldParseCommaSeparatedCsv(@TempDir Path tempDir) throws Exception {
		Path tempFile = tempDir.resolve("deck.csv");
		Files.writeString(tempFile, """
				Quantity,Name,Edition,Foil
				4,"Lightning Bolt","LEA",false
				1,Black Lotus,,true
				2,"Counterspell",7ED,
				""");

		ParseResult result = parser.parse(tempFile.toString());

		assertThat(result.cards()).hasSize(3);

		assertThat(result.cards().get(0).quantity()).isEqualTo(4);
		assertThat(result.cards().get(0).name()).isEqualTo("Lightning Bolt");
		assertThat(result.cards().get(0).setCode()).isEqualTo("LEA");

		assertThat(result.cards().get(1).quantity()).isEqualTo(1);
		assertThat(result.cards().get(1).name()).isEqualTo("Black Lotus");
		assertThat(result.cards().get(1).setCode()).isNull();

		assertThat(result.cards().get(2).quantity()).isEqualTo(2);
		assertThat(result.cards().get(2).name()).isEqualTo("Counterspell");
		assertThat(result.cards().get(2).setCode()).isEqualTo("7ED");

		assertThat(result.listName()).isNull();
	}

	@Test
	@DisplayName("Dovrebbe parsare un file CSV separato da punto e virgola e ignorare righe malformate")
	void shouldParseSemicolonSeparatedCsvAndSkipMalformedRows(@TempDir Path tempDir) throws Exception {
		Path tempFile = tempDir.resolve("deck_semicolon.csv");
		Files.writeString(tempFile, """
				Qty;CardName
				3;Brainstorm
				invalid_quantity;Ponder
				;
				4;Preordain
				""");

		ParseResult result = parser.parse(tempFile.toString());

		assertThat(result.cards()).hasSize(2);
		assertThat(result.cards().get(0).quantity()).isEqualTo(3);
		assertThat(result.cards().get(0).name()).isEqualTo("Brainstorm");

		assertThat(result.cards().get(1).quantity()).isEqualTo(4);
		assertThat(result.cards().get(1).name()).isEqualTo("Preordain");
	}

	@Test
	@DisplayName("Dovrebbe lanciare CsvParserException se le colonne obbligatorie mancano")
	void shouldThrowExceptionIfMissingMandatoryColumns(@TempDir Path tempDir) throws Exception {
		Path tempFile = tempDir.resolve("invalid_header.csv");
		Files.writeString(tempFile, """
				Price,Condition,Language
				1.50,NM,EN
				""");

		assertThatThrownBy(() -> parser.parse(tempFile.toString()))
				.isInstanceOf(CsvParserException.class)
				.hasMessageContaining("Colonne obbligatorie non trovate nel CSV");
	}

	@Test
	@DisplayName("Dovrebbe lanciare CsvParserException se il file non esiste o e vuoto")
	void shouldThrowExceptionForEmptyOrMissingFile(@TempDir Path tempDir) throws Exception {
		assertThatThrownBy(() -> parser.parse("non-esistente.csv"))
				.isInstanceOf(CsvParserException.class)
				.hasMessageContaining("File non trovato");

		Path emptyFile = tempDir.resolve("empty.csv");
		Files.createFile(emptyFile);

		assertThatThrownBy(() -> parser.parse(emptyFile.toString()))
				.isInstanceOf(CsvParserException.class)
				.hasMessageContaining("Il file CSV è vuoto");
	}
}
