package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SendMessageError(
	boolean ok,
	@JsonProperty("error_code") int errorCode,
	String description) {
    public String toJson() {
	return """
		{
		          "ok": %s,
		          "error_code": %s,
		          "description": "%s"
		}
		""".formatted(ok, errorCode, description);
    }

}