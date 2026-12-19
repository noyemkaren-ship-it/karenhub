package org.example.karenhub.controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.example.karenhub.models.Project;
import org.example.karenhub.models.User;
import org.example.karenhub.services.JwtService;
import org.example.karenhub.services.MainService;
import org.example.karenhub.services.ProjectQueryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/projects")
public class ProjectController {

    private final MainService mainService;
    private final JwtService jwtService;
    private final ProjectQueryService projectQueryService;

    public ProjectController(MainService mainService,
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

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false) Boolean pub,
                       @RequestParam(required = false) Boolean priv,
                       @RequestParam(required = false, defaultValue = "date") String sort,
                       HttpServletRequest request,
                       Model model) {
        Long userId = currentUserId(request);
        boolean admin = userId != null && mainService.isAdmin(userId);

        // не-админ видит только публичные
        Boolean publicOnly = admin ? pub : Boolean.TRUE;
        Boolean privateOnly = admin ? priv : null;

        List<Project> projects = projectQueryService.filter(q, publicOnly, privateOnly, sort);

        model.addAttribute("projects", projects);
        model.addAttribute("isAdmin", admin);
        model.addAttribute("loggedIn", userId != null);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("pub", pub);
        model.addAttribute("priv", priv);
        model.addAttribute("sort", sort);
        return "projects";
    }

    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, HttpServletRequest request) {
        Project project = mainService.findProjectById(id);
        Long userId = currentUserId(request);
        boolean admin = userId != null && mainService.isAdmin(userId);
        if (!project.isPub() && !admin) {
            return "redirect:/projects";
        }
        model.addAttribute("project", project);
        model.addAttribute("isAdmin", admin);
        model.addAttribute("loggedIn", userId != null);
        return "project";
    }

    @GetMapping("/new")
    public String newProjectPage(HttpServletRequest request) {
        Long userId = currentUserId(request);
        if (userId == null || !mainService.isAdmin(userId)) return "redirect:/projects";
        return "project_form";
    }

    @PostMapping("/new")
    public String createProject(@RequestParam("file") MultipartFile file,
                                @RequestParam String title,
                                @RequestParam String readme,
                                @RequestParam(defaultValue = "false") boolean pub,
                                HttpServletRequest request,
                                RedirectAttributes ra) {
        Long userId = currentUserId(request);
        if (userId == null || !mainService.isAdmin(userId)) {
            ra.addFlashAttribute("error", "Только администратор может создавать проекты");
            return "redirect:/projects";
        }
        try {
            mainService.createProject(file, title, readme, pub);
            ra.addFlashAttribute("success", "Проект создан");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/projects/new";
        }
        return "redirect:/projects";
    }

    @PostMapping("/{id}/delete")
    public String deleteProject(@PathVariable Long id,
                                HttpServletRequest request,
                                RedirectAttributes ra) {
        Long userId = currentUserId(request);
        if (userId == null || !mainService.isAdmin(userId)) {
            ra.addFlashAttribute("error", "Только администратор может удалять проекты");
            return "redirect:/projects";
        }
        try {
            mainService.deleteProject(id);
            ra.addFlashAttribute("success", "Проект удалён");
        } catch (RuntimeException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects";
    }
}