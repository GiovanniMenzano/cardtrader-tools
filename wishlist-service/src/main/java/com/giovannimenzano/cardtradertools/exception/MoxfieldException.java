package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class MoxfieldException extends ParserException {

	@Serial
	private static final long serialVersionUID = 1L;

	public MoxfieldException(String message) {
		super(message, "Moxfield");
	}

	public MoxfieldException(String message, Throwable cause) {
		super(message, cause, "Moxfield");
	}
}
