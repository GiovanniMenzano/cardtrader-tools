package com.giovannimenzano.cardtradertools.exception;

import org.springframework.http.HttpStatus;

public enum ErrorClassEnum {

	VALIDATION(
			HttpStatus.BAD_REQUEST,
			"/errors/validation",
			"Richiesta non valida",
			"I dati forniti non sono validi o violano le regole di business."
	),

	PARSER_ERROR(
			HttpStatus.UNPROCESSABLE_ENTITY,
			"/errors/parser",
			"Errore di parsing",
			"Formato o contenuto della lista carte non valido per questa sorgente."
	),

	NOT_FOUND(
			HttpStatus.NOT_FOUND,
			"/errors/not-found",
			"Risorsa non trovata",
			"La risorsa richiesta non è stata trovata."
	),

	UNAUTHORIZED(
			HttpStatus.UNAUTHORIZED,
			"/errors/unauthorized",
			"Non autenticato",
			"Autenticazione richiesta per accedere a questa risorsa."
	),

	EXTERNAL_SERVICE(
			HttpStatus.BAD_GATEWAY,
			"/errors/external-service",
			"Errore servizio esterno",
			"Si è verificato un errore durante la comunicazione con un servizio esterno."
	),

	DATASOURCE_UNAVAILABLE(
			HttpStatus.SERVICE_UNAVAILABLE,
			"/errors/datasource-unavailable",
			"Sorgente dati non disponibile",
			"La sorgente dati indicata non è raggiungibile o ha negato l'accesso."
	),

	GENERIC(
			HttpStatus.INTERNAL_SERVER_ERROR,
			"/errors/internal",
			"Errore interno",
			"Si è verificato un errore interno non previsto."
	);

	private final HttpStatus status;
	private final String type;
	private final String title;
	private final String defaultDetail;

	ErrorClassEnum(HttpStatus status, String type, String title, String defaultDetail) {
		this.status = status;
		this.type = type;
		this.title = title;
		this.defaultDetail = defaultDetail;
	}

	public HttpStatus getStatus() { return status; }
	public String getType()	   { return type; }
	public String getTitle()	  { return title; }
	public String getDefaultDetail() { return defaultDetail; }
}
