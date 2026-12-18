package com.kmeditech.telegramchatbot.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record Contact(
	@JsonProperty("phone_number") String phoneNumber,

	@JsonProperty("first_name") String firstName,

	@JsonProperty("user_id") Long userId) {
}