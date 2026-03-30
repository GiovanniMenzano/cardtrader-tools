package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.exception.TextParserException;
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

class TextFileParserTest {

	private final TextFileParser parser = new TextFileParser();

	@Test
	@DisplayName("Dovrebbe parsare correttamente varie tipologie di formato testo")
	void shouldParseVariousTextFormats(@TempDir Path tempDir) throws Exception {
		Path tempFile = tempDir.resolve("deck.txt");
		Files.writeString(tempFile, """
				// Commander
				1 Atraxa, Praetors' Voice (C16)
				
				# Main Deck
				4 Lightning Bolt
				4x Black Lotus (LEA)
				1 Sol Ring
				1x Dark Ritual (LEB) 123
				
				Riga invalida che verrà ignorata
				""");

		ParseResult result = parser.parse(tempFile.toString());

		assertThat(result.cards()).hasSize(5);

		assertThat(result.cards().get(0).quantity()).isEqualTo(1);
		assertThat(result.cards().get(0).name()).isEqualTo("Atraxa, Praetors' Voice");
		assertThat(result.cards().get(0).setCode()).isEqualTo("C16");

		assertThat(result.cards().get(1).quantity()).isEqualTo(4);
		assertThat(result.cards().get(1).name()).isEqualTo("Lightning Bolt");
		assertThat(result.cards().get(1).setCode()).isNull();

		assertThat(result.cards().get(2).quantity()).isEqualTo(4);
		assertThat(result.cards().get(2).name()).isEqualTo("Black Lotus");
		assertThat(result.cards().get(2).setCode()).isEqualTo("LEA");

		assertThat(result.cards().get(3).quantity()).isEqualTo(1);
		assertThat(result.cards().get(3).name()).isEqualTo("Sol Ring");
		
		assertThat(result.cards().get(4).quantity()).isEqualTo(1);
		assertThat(result.cards().get(4).name()).isEqualTo("Dark Ritual");
		assertThat(result.cards().get(4).setCode()).isEqualTo("LEB");

		assertThat(result.listName()).isNull();
	}

	@Test
	@DisplayName("Dovrebbe lanciare TextParserException se il file non esiste")
	void shouldThrowExceptionIfFileNotFound() {
		assertThatThrownBy(() -> parser.parse("non-esistente.txt"))
				.isInstanceOf(TextParserException.class)
				.hasMessageContaining("File non trovato");
	}

	@Test
	@DisplayName("Dovrebbe lanciare TextParserException se non c'è nessuna carta valida")
	void shouldThrowExceptionIfNoValidCardsFound(@TempDir Path tempDir) throws Exception {
		Path tempFile = tempDir.resolve("empty_deck.txt");
		Files.writeString(tempFile, """
				Il mio bellissimo mazzo
				// bla bla bla
				Niente carte qui
				""");

		assertThatThrownBy(() -> parser.parse(tempFile.toString()))
				.isInstanceOf(TextParserException.class)
				.hasMessageContaining("Nessuna carta trovata nel file");
	}
}
