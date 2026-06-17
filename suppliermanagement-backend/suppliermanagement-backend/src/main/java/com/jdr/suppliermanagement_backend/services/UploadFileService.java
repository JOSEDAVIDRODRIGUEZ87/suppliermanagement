package com.jdr.suppliermanagement_backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.jdr.suppliermanagement_backend.config.FileStorageConfig;
import com.jdr.suppliermanagement_backend.models.UploadFiles;
import com.jdr.suppliermanagement_backend.repositories.UploadFilesRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;

@Service
public class UploadFileService {

    @Autowired
    private UploadFilesRepository uploadFilesRepository;

    @Autowired
    private FileStorageConfig fileStorageConfig;

    @Transactional
    public UploadFiles saveFileAndRegister(MultipartFile file) throws Exception {
        // 1. Lógica de guardado físico
        Path rootLocation = fileStorageConfig.getRootLocation();
        if (!Files.exists(rootLocation)) Files.createDirectories(rootLocation);

        String cleanFileName = System.currentTimeMillis() + "_" + StringUtils.cleanPath(file.getOriginalFilename());
        Path destinationFile = rootLocation.resolve(cleanFileName).normalize().toAbsolutePath();
        
        Files.copy(file.getInputStream(), destinationFile, StandardCopyOption.REPLACE_EXISTING);
        
        // 2. Registro en base de datos
        return registerFile(file.getOriginalFilename(), destinationFile.toString());
    }

    @Transactional
    public UploadFiles registerFile(String fileName, String filePath) {
        UploadFiles file = new UploadFiles();
        file.setFileName(fileName);
        file.setFilePath(filePath);
        file.setFileState("LOADED"); 
        return uploadFilesRepository.save(file);
    }

    @Transactional
    public UploadFiles getAndLockNextFile() {
        // Buscamos el primero, lo marcamos como PROCESSING y guardamos
        UploadFiles file = uploadFilesRepository.findFirstByFileStateOrderByUploadDateAsc("LOADED")
                .orElse(null);
        
        if (file != null) {
            file.setFileState("PROCESSING");
            return uploadFilesRepository.save(file);
        }
        return null;
    }

    @Transactional
    public void markAsCompleted(Long id) {
        UploadFiles file = uploadFilesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Archivo no encontrado"));
        
        file.setFileState("COMPLETED");
        file.setProcessedAt(LocalDateTime.now());
        
        uploadFilesRepository.save(file);
    }
    
    public UploadFiles getPendingFile() {
        return uploadFilesRepository.findFirstByFileStateOrderByUploadDateAsc("LOADED")
                .orElse(null);
    }
}