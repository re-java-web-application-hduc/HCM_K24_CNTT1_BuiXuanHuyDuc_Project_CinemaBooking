package com.cinema.booking.config;

import com.cinema.booking.entity.User;
import com.cinema.booking.repository.UserRepository;
import com.cinema.booking.support.PosterHelper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AppStartup implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PosterHelper posterHelper;

    public AppStartup(UserRepository userRepository, PasswordEncoder passwordEncoder, PosterHelper posterHelper) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.posterHelper = posterHelper;
    }

    @Override
    @Transactional
    public void run(String... args) {
        for (User user : userRepository.findAll()) {
            String pwd = user.getPassword();
            if (pwd != null && !pwd.startsWith("$2a$") && !pwd.startsWith("$2b$")) {
                user.setPassword(passwordEncoder.encode(pwd));
                userRepository.save(user);
            }
        }
        posterHelper.syncPostersInDatabase();
    }
}
