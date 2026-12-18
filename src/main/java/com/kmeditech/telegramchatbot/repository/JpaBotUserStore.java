package com.kmeditech.telegramchatbot.repository;

import java.util.Optional;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.kmeditech.telegramchatbot.entity.BotUser;

@Repository
@Profile("!local-list")
public class JpaBotUserStore implements BotUserStore {

    private final BotUserRepository userRepository;

    public JpaBotUserStore(BotUserRepository userRepository) {
	this.userRepository = userRepository;
    }

    @Override
    public boolean existsById(Long id) {
	return userRepository.existsById(id);
    }

    @Override
    public BotUser save(BotUser user) {
	return userRepository.save(user);
    }

    @Override
    public Optional<BotUser> findById(Long id) {
	return userRepository.findById(id);
    }

}
