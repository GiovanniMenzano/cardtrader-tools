package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class ArchidektException extends ParserException {

	@Serial
	private static final long serialVersionUID = 1L;

	public ArchidektException(String message) {
		super(message, "Archidekt");
	}

	public ArchidektException(String message, Throwable cause) {
		super(message, cause, "Archidekt");
	}
}
