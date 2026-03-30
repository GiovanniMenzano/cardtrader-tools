package com.giovannimenzano.cardtradertools.exception;

import com.giovannimenzano.cardtradertools.model.response.BaseResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(ParserException.class)
	protected ResponseEntity<BaseResponse> handleParserException(ParserException ex, WebRequest request) {
		log.warn("Parser error [{}]: {}", ex.getSourceName(), ex.getMessage());
		return buildErrorResponse(ErrorClassEnum.PARSER_ERROR, ex.getMessage());
	}

	@ExceptionHandler(BusinessException.class)
	protected ResponseEntity<BaseResponse> handleBusinessException(BusinessException ex, WebRequest request) {
		log.warn("Business rule violation: {}", ex.getMessage());
		return buildErrorResponse(ErrorClassEnum.VALIDATION, ex.getMessage());
	}

	@ExceptionHandler(CardTraderApiException.class)
	protected ResponseEntity<BaseResponse> handleCardTraderApiException(CardTraderApiException ex, WebRequest request) {
		log.error("CardTrader API error (HTTP {}): {}", ex.getHttpStatus(), ex.getMessage());
		return buildErrorResponse(ErrorClassEnum.EXTERNAL_SERVICE, ex.getMessage());
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, 
																  org.springframework.http.HttpHeaders headers, 
																  org.springframework.http.HttpStatusCode status, 
																  WebRequest request) {
		String detail = ex.getBindingResult().getFieldErrors().stream()
				.map(e -> e.getField() + ": " + e.getDefaultMessage())
				.collect(Collectors.joining(", "));
		log.warn("Validation failed: {}", detail);
		
		BaseResponse response = new BaseResponse();
		response.setStatusCode(ErrorClassEnum.VALIDATION.getStatus().value());
		response.setType(ErrorClassEnum.VALIDATION.getType());
		response.setTitle(ErrorClassEnum.VALIDATION.getTitle());
		response.setDetail(detail);

		return new ResponseEntity<>(response, ErrorClassEnum.VALIDATION.getStatus());
	}

	@ExceptionHandler(Exception.class)
	protected ResponseEntity<BaseResponse> handleGenericException(Exception ex, WebRequest request) {
		log.error("Unexpected error", ex);
		return buildErrorResponse(ErrorClassEnum.GENERIC, ex.getMessage());
	}

	private ResponseEntity<BaseResponse> buildErrorResponse(ErrorClassEnum errorEnum, String detail) {
		BaseResponse response = new BaseResponse();
		response.setStatusCode(errorEnum.getStatus().value());
		response.setType(errorEnum.getType());
		response.setTitle(errorEnum.getTitle());
		response.setDetail(detail != null && !detail.isBlank() ? detail : errorEnum.getDefaultDetail());

		return new ResponseEntity<>(response, errorEnum.getStatus());
	}
}
