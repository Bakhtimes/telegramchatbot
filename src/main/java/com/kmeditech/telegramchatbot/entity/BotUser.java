package com.kmeditech.telegramchatbot.entity;

import java.util.Objects;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "bot_users")
public class BotUser {

    @Id
    private long chatId;

    @Enumerated(EnumType.ORDINAL)
    private OnboardingState state;

    private String name;
    private String phoneNumber;

    @Enumerated(EnumType.ORDINAL)
    private SupportedLanguage language;

    @Enumerated(EnumType.ORDINAL)
    private DataConsentStatus consentStatus;

    protected BotUser() {
    }

    public BotUser(long chatId, OnboardingState state) {
	this.chatId = chatId;
	this.state = state;
    }

    public BotUser(
	    long chatId,
	    OnboardingState state,
	    String name,
	    String phoneNumber,
	    SupportedLanguage language,
	    DataConsentStatus consentStatus) {
	this.chatId = chatId;
	this.state = state;
	this.name = name;
	this.phoneNumber = phoneNumber;
	this.language = language;
	this.consentStatus = consentStatus;
    }

    public long getChatId() {
	return chatId;
    }

    public void setChatId(long chatId) {
	this.chatId = chatId;
    }

    public OnboardingState getState() {
	return state;
    }

    public void setState(OnboardingState state) {
	this.state = state;
    }

    public String getName() {
	return name;
    }

    public void setName(String name) {
	this.name = name;
    }

    public String getPhoneNumber() {
	return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
	this.phoneNumber = phoneNumber;
    }

    public SupportedLanguage getLanguage() {
	return language;
    }

    public void setLanguage(SupportedLanguage language) {
	this.language = language;
    }

    public DataConsentStatus getConsentStatus() {
	return consentStatus;
    }

    public void setConsentStatus(DataConsentStatus consentStatus) {
	this.consentStatus = consentStatus;
    }

    @Override
    public int hashCode() {
	return Objects.hash(Long.valueOf(chatId), consentStatus, language, name, phoneNumber, state);
    }

    @Override
    public boolean equals(Object obj) {
	if (this == obj)
	    return true;
	if (obj == null)
	    return false;
	if (getClass() != obj.getClass())
	    return false;
	BotUser other = (BotUser) obj;
	return chatId == other.chatId && consentStatus == other.consentStatus && language == other.language
		&& Objects.equals(name, other.name) && Objects.equals(phoneNumber, other.phoneNumber)
		&& state == other.state;
    }

    @Override
    public String toString() {
	return "BotUser [chatId=" + chatId + ", state=" + state + ", name=" + name + ", phoneNumber=" + phoneNumber
		+ ", language=" + language + ", consentStatus=" + consentStatus + "]";
    }
}
