package com.cinema.booking.config;

import com.cinema.booking.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalModelAdvice {

    private final UserRepository userRepository;

    public GlobalModelAdvice(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @ModelAttribute
    public void addAuthAttributes(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean loggedIn = auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal());
        model.addAttribute("isLoggedIn", loggedIn);

        if (!loggedIn) {
            model.addAttribute("isAdmin", false);
            model.addAttribute("isStaff", false);
            model.addAttribute("isCustomer", false);
            return;
        }

        String role = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .orElse("CUSTOMER");

        model.addAttribute("currentRole", role);
        model.addAttribute("currentUsername", auth.getName());
        model.addAttribute("isAdmin", "ADMIN".equals(role));
        model.addAttribute("isStaff", "STAFF".equals(role));
        model.addAttribute("isCustomer", "CUSTOMER".equals(role));

        userRepository.findByUsername(auth.getName())
                .ifPresent(user -> model.addAttribute("currentUserId", user.getId()));
    }
}
