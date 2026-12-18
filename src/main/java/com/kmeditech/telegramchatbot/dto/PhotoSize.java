package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PhotoSize(
	@JsonProperty("file_id") String fileId,
	@JsonProperty("file_unique_id") String fileUniqueId,
	Integer width,
	Integer height,
	@JsonProperty("file_size") Long fileSize) {
}