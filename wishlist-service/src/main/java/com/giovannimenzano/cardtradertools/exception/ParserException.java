package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class ParserException extends BusinessException {

	@Serial
	private static final long serialVersionUID = 1L;

	private final String sourceName;

	public ParserException(String message, String sourceName) {
		super(message);
		this.sourceName = sourceName;
	}

	public ParserException(String message, Throwable cause, String sourceName) {
		super(message, cause);
		this.sourceName = sourceName;
	}

	public String getSourceName() {
		return sourceName;
	}
}
