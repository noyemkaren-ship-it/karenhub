package org.example.karenhub.controllers;

import org.example.karenhub.models.Project;
import org.example.karenhub.services.FileStorageService;
import org.example.karenhub.services.MainService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.MalformedURLException;
import java.nio.file.Path;

@RestController
@RequestMapping("/files")
public class FileController {

    private final MainService mainService;
    private final FileStorageService fileStorageService;

    public FileController(MainService mainService, FileStorageService fileStorageService) {
        this.mainService = mainService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/download/{projectId}")
    public ResponseEntity<Resource> download(@PathVariable Long projectId) throws MalformedURLException {
        Project project = mainService.findProjectById(projectId);
        Path path = fileStorageService.resolve(project.getFilepath());
        Resource resource = new UrlResource(path.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            return ResponseEntity.notFound().build();
        }

        // имя файла при скачивании — title + расширение
        String name = project.getTitle();
        String stored = project.getFilepath();
        if (stored.contains(".")) {
            name += stored.substring(stored.lastIndexOf("."));
        }

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + name + "\"")
                .body(resource);
    }
}