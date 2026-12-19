package org.example.karenhub.controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.example.karenhub.models.Project;
import org.example.karenhub.services.JwtService;
import org.example.karenhub.services.MainService;
import org.example.karenhub.services.ProjectQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    private final MainService mainService;
    private final JwtService jwtService;
    private final ProjectQueryService projectQueryService;

    public HomeController(MainService mainService,
                          JwtService jwtService,
                          ProjectQueryService projectQueryService) {
        this.mainService = mainService;
        this.jwtService = jwtService;
        this.projectQueryService = projectQueryService;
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

    @GetMapping("/")
    public String home(HttpServletRequest request, Model model) {
        Long userId = currentUserId(request);
        boolean admin = userId != null && mainService.isAdmin(userId);

        List<Project> all = projectQueryService.filter(null, null, null, "date");
        List<Project> featured = all.stream().limit(6).toList();
        List<Project> publicProjects = all.stream().filter(Project::isPub).toList();

        long publicCount = publicProjects.size();
        long privateCount = all.size() - publicCount;

        model.addAttribute("featured", featured);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("publicCount", publicCount);
        model.addAttribute("privateCount", privateCount);
        model.addAttribute("isAdmin", admin);
        model.addAttribute("loggedIn", userId != null);
        return "home";
    }
}