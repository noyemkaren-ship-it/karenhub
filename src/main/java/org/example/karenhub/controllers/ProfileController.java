package org.example.karenhub.controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.example.karenhub.models.User;
import org.example.karenhub.services.JwtService;
import org.example.karenhub.services.MainService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ProfileController {

    private final MainService mainService;
    private final JwtService jwtService;

    public ProfileController(MainService mainService, JwtService jwtService) {
        this.mainService = mainService;
        this.jwtService = jwtService;
    }

    private Long currentUserId(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return null;
        for (Cookie c : cookies) {
            if ("token".equals(c.getName()) && jwtService.isTokenValid(c.getValue())) {
                return jwtService.extractUserId(c.getValue());
            }
        }
        return null;
    }

    @GetMapping("/profile")
    public String profile(HttpServletRequest request, Model model) {
        Long userId = currentUserId(request);
        if (userId == null) return "redirect:/login";

        User user = mainService.findUserById(userId);
        model.addAttribute("user", user);
        model.addAttribute("isAdmin", "admin".equalsIgnoreCase(user.getRole()));
        model.addAttribute("loggedIn", true);
        return "profile";
    }
}