package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class TextParserException extends ParserException {

	@Serial
	private static final long serialVersionUID = 1L;

	public TextParserException(String message) {
		super(message, "Testo");
	}

	public TextParserException(String message, Throwable cause) {
		super(message, cause, "Testo");
	}
}
