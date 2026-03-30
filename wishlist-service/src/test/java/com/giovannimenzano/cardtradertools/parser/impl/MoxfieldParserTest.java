package com.giovannimenzano.cardtradertools.parser.impl;

import com.giovannimenzano.cardtradertools.exception.MoxfieldException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoxfieldParserTest {

	private final MoxfieldParser parser = new MoxfieldParser();

	@Test
	@DisplayName("Dovrebbe sempre lanciare MoxfieldException per limitazioni API")
	void shouldAlwaysThrowMoxfieldException() {
		String input = "https://moxfield.com/decks/test";

		assertThatThrownBy(() -> parser.parse(input))
				.isInstanceOf(MoxfieldException.class)
				.hasMessageContaining("Moxfield non consente l'accesso programmatico")
				.hasMessageContaining("Per importare un deck da Moxfield");
	}
}
