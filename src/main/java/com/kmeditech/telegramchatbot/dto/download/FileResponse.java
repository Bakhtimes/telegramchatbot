package com.kmeditech.telegramchatbot.dto.download;

public record FileResponse(
	boolean ok,
	TelegramFile result) {
}
