package com.kmeditech.telegramchatbot.repository;

import java.util.Optional;

import com.kmeditech.telegramchatbot.entity.BotUser;

public interface BotUserStore {
    public boolean existsById(Long id);

    public BotUser save(BotUser user);

    public Optional<BotUser> findById(Long id);
}
