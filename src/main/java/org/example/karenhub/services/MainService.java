package org.example.karenhub.services;

import org.example.karenhub.excs.IncorrectColumns;
import org.example.karenhub.excs.UserNotFound;
import org.example.karenhub.models.Project;
import org.example.karenhub.models.User;
import org.example.karenhub.repos.ProjectRepository;
import org.example.karenhub.repos.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class MainService {

    private final PasswordHashService passwordHashService;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final FileStorageService fileStorageService;

    public MainService(PasswordHashService passwordHashService,
                       JwtService jwtService,
                       UserRepository userRepository,
                       ProjectRepository projectRepository,
                       FileStorageService fileStorageService) {
        this.passwordHashService = passwordHashService;
        this.jwtService = jwtService;
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.fileStorageService = fileStorageService;
    }

    // ---------- Projects ----------

    /**
     * Создаёт проект. Только для админов (проверка роли по токену — см. контроллер).
     */
    public Project createProject(MultipartFile file, String title, String readme, boolean pub) {
        if (title == null || title.isBlank() || title.length() < 3) {
            throw new IncorrectColumns("Некорректное название проекта");
        }
        if (readme == null || readme.isBlank()) {
            throw new IncorrectColumns("README не может быть пустым");
        }
        if (file == null || file.isEmpty()) {
            throw new IncorrectColumns("Файл проекта не передан");
        }

        if (projectRepository.findByTitle(title).isPresent()) {
            throw new IncorrectColumns("Проект с таким названием уже существует");
        }

        String storedName;
        try {
            storedName = fileStorageService.store(file);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить файл", e);
        }

        Project project = Project.builder()
                .title(title)
                .readme(readme)
                .pub(pub)
                .filepath(storedName)
                .build();

        return projectRepository.save(project);
    }

    /** Удаляет проект и его файл. */
    public void deleteProject(Long id) {
        Project project = projectRepository.findById(id)
                .orElseThrow(() -> new IncorrectColumns("Проект не найден"));
        // сначала файл, потом запись — если файл не удалится, запись не пропадёт
        fileStorageService.delete(project.getFilepath());
        projectRepository.delete(project);
    }

    public List<Project> findAllProjects() {
        return projectRepository.findAll();
    }

    public List<Project> findPublicProjects() {
        return projectRepository.findAll().stream()
                .filter(Project::isPub)
                .toList();
    }

    public Project findProjectById(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new IncorrectColumns("Проект не найден"));
    }

    public Project findProjectByTitle(String title) {
        return projectRepository.findByTitle(title)
                .orElseThrow(() -> new IncorrectColumns("Проект не найден"));
    }

    // ---------- Auth ----------

    public String login(String email, String password) {
        if (!email.contains("@") || !email.contains(".") || password.length() < 8) {
            throw new IncorrectColumns("Incorrect columns");
        }
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFound("User not be found"));
        if (passwordHashService.matches(password, user.getPassword())) {
            return jwtService.generateToken(String.valueOf(user.getId()));
        }
        throw new UserNotFound("User not be found");
    }

    public String register(String name, String email, String password) {
        if (name.length() < 3 || !email.contains("@") || !email.contains(".") || password.length() < 8) {
            throw new IncorrectColumns("Incorrect columns");
        }
        try {
            User newUser = User.builder()
                    .name(name)
                    .email(email)
                    .password(passwordHashService.hash(password))
                    .build();
            if (newUser.getName().equals("karen")) {
                newUser
                        .setRole("admin");
            } else {
                newUser
                        .setRole("user");
            }
            userRepository.save(newUser);
            return jwtService.generateToken(String.valueOf(newUser.getId()));
        } catch (org.hibernate.exception.ConstraintViolationException o) {
            throw new IncorrectColumns("name or email in use");
        }
    }

    /** Проверка, админ ли (по id из токена). */
    public boolean isAdmin(Long userId) {
        return userRepository.findById(userId)
                .map(u -> "admin".equalsIgnoreCase(u.getRole()))
                .orElse(false);
    }

    public User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFound("User not be found"));
    }
}