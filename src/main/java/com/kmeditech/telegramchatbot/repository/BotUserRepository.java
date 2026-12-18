package com.kmeditech.telegramchatbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kmeditech.telegramchatbot.entity.BotUser;

public interface BotUserRepository extends JpaRepository<BotUser, Long> {
}