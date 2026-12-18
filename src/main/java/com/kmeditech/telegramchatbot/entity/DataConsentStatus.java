package com.kmeditech.telegramchatbot.entity;

public enum DataConsentStatus {
    GRANTED(true),
    DENIED(false);

    private final boolean allowedToProcess;

    DataConsentStatus(boolean allowedToProcess) {
	this.allowedToProcess = allowedToProcess;
    }

    public boolean canProcessData() {
	return allowedToProcess;
    }
}
