package com.giovannimenzano.cardtradertools.model.response;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class BaseResponse {

	private int statusCode;
	private String type;
	private String title;
	private String detail;
	private String instance;
	private String traceId;
	private String spanId;
}
