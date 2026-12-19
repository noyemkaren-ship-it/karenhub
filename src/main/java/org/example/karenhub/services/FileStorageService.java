package org.example.karenhub.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    /** Сохраняет файл во внешний каталог, возвращает относительный путь (имя файла). */
    public String store(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Файл пуст");
        }
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf("."));
        }
        String uniqueName = UUID.randomUUID() + ext;

        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);
        Path target = dir.resolve(uniqueName);

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        return uniqueName;
    }

    /** Удаляет файл по относительному имени. */
    public boolean delete(String filename) {
        if (filename == null || filename.isBlank()) return false;
        try {
            Path target = Paths.get(uploadDir).toAbsolutePath().normalize().resolve(filename);
            return Files.deleteIfExists(target);
        } catch (IOException e) {
            return false;
        }
    }

    /** Полный путь к файлу (для скачивания). */
    public Path resolve(String filename) {
        return Paths.get(uploadDir).toAbsolutePath().normalize().resolve(filename);
    }

    public String getUploadDir() {
        return uploadDir;
    }
}