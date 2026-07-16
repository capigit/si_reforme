package com.ctsprfp.backend.documents;

import com.ctsprfp.backend.common.BadRequestException;
import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class LocalFileStorageService implements FileStorageService {

    private final StorageProperties storageProperties;

    private Path root;

    @PostConstruct
    void init() {
        try {
            root = Path.of(storageProperties.getLocation()).toAbsolutePath().normalize();
            Files.createDirectories(root);
        } catch (IOException ex) {
            throw new IllegalStateException("Impossible d'initialiser le répertoire de stockage documentaire", ex);
        }
    }

    @Override
    public String store(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        if (file.getSize() > storageProperties.getMaxFileSizeBytes()) {
            throw new BadRequestException("Le fichier dépasse la taille maximale autorisée");
        }

        String originalName = Path.of(file.getOriginalFilename() != null ? file.getOriginalFilename() : "fichier")
                .getFileName().toString();
        String extension = extractExtension(originalName);
        List<String> allowed = storageProperties.getAllowedExtensions();
        if (allowed != null && !allowed.isEmpty() && !allowed.contains(extension.toLowerCase())) {
            throw new BadRequestException("Format de fichier non autorisé (formats acceptés : PDF, Excel, Word)");
        }

        String storageKey = UUID.randomUUID() + (extension.isEmpty() ? "" : "." + extension);
        Path target = root.resolve(storageKey).normalize();
        if (!target.getParent().equals(root)) {
            throw new BadRequestException("Chemin de fichier invalide");
        }

        try {
            Files.copy(file.getInputStream(), target);
        } catch (IOException ex) {
            throw new IllegalStateException("Échec du stockage du fichier", ex);
        }
        return storageKey;
    }

    @Override
    public Resource load(String storageKey) {
        try {
            Path file = root.resolve(storageKey).normalize();
            if (!file.getParent().equals(root)) {
                throw new BadRequestException("Chemin de fichier invalide");
            }
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new BadRequestException("Fichier introuvable");
            }
            return resource;
        } catch (java.net.MalformedURLException ex) {
            throw new BadRequestException("Fichier introuvable");
        }
    }

    @Override
    public void delete(String storageKey) {
        try {
            Path file = root.resolve(storageKey).normalize();
            Files.deleteIfExists(file);
        } catch (IOException ex) {
            throw new IllegalStateException("Échec de la suppression du fichier", ex);
        }
    }

    private String extractExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 && dot < filename.length() - 1 ? filename.substring(dot + 1) : "";
    }
}
