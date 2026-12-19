package org.example.karenhub.services;

import org.example.karenhub.models.Project;
import org.example.karenhub.repos.ProjectRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProjectQueryService {

    private final ProjectRepository projectRepository;

    public ProjectQueryService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    /**
     * Фильтрация проектов.
     * @param q         поиск по title / readme (регистронезависимо)
     * @param publicOnly только публичные (null = все)
     * @param privateOnly только приватные (null = все)
     * @param sort      title | date (по умолчанию date — по id убыв.)
     */
    public List<Project> filter(String q, Boolean publicOnly, Boolean privateOnly, String sort) {
        List<Project> all = projectRepository.findAll();

        return all.stream()
                .filter(p -> {
                    if (q != null && !q.isBlank()) {
                        String needle = q.toLowerCase();
                        boolean inTitle = p.getTitle() != null && p.getTitle().toLowerCase().contains(needle);
                        boolean inReadme = p.getReadme() != null && p.getReadme().toLowerCase().contains(needle);
                        if (!inTitle && !inReadme) return false;
                    }
                    return true;
                })
                .filter(p -> {
                    if (Boolean.TRUE.equals(publicOnly) && !p.isPub()) return false;
                    if (Boolean.TRUE.equals(privateOnly) && p.isPub()) return false;
                    return true;
                })
                .sorted(sortBy(sort))
                .collect(Collectors.toList());
    }

    private Comparator<Project> sortBy(String sort) {
        if ("title".equalsIgnoreCase(sort)) {
            return Comparator.comparing(Project::getTitle, String.CASE_INSENSITIVE_ORDER);
        }
        if ("title_desc".equalsIgnoreCase(sort)) {
            return Comparator.comparing(Project::getTitle, String.CASE_INSENSITIVE_ORDER).reversed();
        }
        // по умолчанию — новые сверху
        return Comparator.comparingLong(Project::getId).reversed();
    }
}