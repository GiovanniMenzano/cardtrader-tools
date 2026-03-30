package com.giovannimenzano.cardtradertools.exception;

import java.io.Serial;

public class CardTraderApiException extends RuntimeException {

	@Serial
	private static final long serialVersionUID = 1L;

	private final int httpStatus;

	public CardTraderApiException(String message, int httpStatus) {
		super(message);
		this.httpStatus = httpStatus;
	}

	public CardTraderApiException(String message, Throwable cause) {
		super(message, cause);
		this.httpStatus = 502;
	}

	public int getHttpStatus() {
		return httpStatus;
	}
}
