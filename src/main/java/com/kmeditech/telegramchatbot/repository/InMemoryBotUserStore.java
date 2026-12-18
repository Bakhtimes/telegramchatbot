package com.kmeditech.telegramchatbot.repository;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import com.kmeditech.telegramchatbot.entity.BotUser;

@Repository
@EnableAutoConfiguration(exclude = {
	DataSourceAutoConfiguration.class,
	HibernateJpaAutoConfiguration.class,
	DataJpaRepositoriesAutoConfiguration.class
})
@Profile("local-list")
public class InMemoryBotUserStore implements BotUserStore {

    private final List<BotUser> users = new CopyOnWriteArrayList<>();

    @Override
    public boolean existsById(Long id) {
	return users.stream().anyMatch(u -> u.getChatId() == id);
    }

    @Override
    public BotUser save(BotUser user) {
	users.removeIf(u -> u.getChatId() == user.getChatId());
	users.add(user);
	return user;
    }

    @Override
    public Optional<BotUser> findById(Long id) {
	return users.stream().filter(u -> u.getChatId() == id).findFirst();
    }

}
