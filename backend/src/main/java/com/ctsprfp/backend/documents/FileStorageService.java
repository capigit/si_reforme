package com.ctsprfp.backend.documents;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

    /** Stocke le fichier et retourne la clé de stockage (chemin relatif) à persister sur le Document. */
    String store(MultipartFile file);

    Resource load(String storageKey);

    void delete(String storageKey);
}
