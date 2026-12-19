package org.example.karenhub.repos;

import org.example.karenhub.models.Project;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {
    Optional<Project> findByTitle(String title);
    Optional<Project> findByFilepath(String filepath);
}