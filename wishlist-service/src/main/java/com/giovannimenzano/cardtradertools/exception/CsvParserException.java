package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class CsvParserException extends ParserException {

	@Serial
	private static final long serialVersionUID = 1L;

	public CsvParserException(String message) {
		super(message, "CSV");
	}

	public CsvParserException(String message, Throwable cause) {
		super(message, cause, "CSV");
	}
}
