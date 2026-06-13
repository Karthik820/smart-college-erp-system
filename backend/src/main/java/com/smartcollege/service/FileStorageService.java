package com.smartcollege.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path rootDir = Paths.get("uploads");

    public FileStorageService() {
        try {
            Files.createDirectories(rootDir.resolve("assignments"));
            Files.createDirectories(rootDir.resolve("submissions"));
            Files.createDirectories(rootDir.resolve("resumes"));
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage folders", e);
        }
    }

    public String storeFile(MultipartFile file, String subDir) {
        try {
            if (file.isEmpty()) {
                throw new RuntimeException("Failed to store empty file.");
            }
            String originalFileName = file.getOriginalFilename();
            String cleanFileName = originalFileName != null ? originalFileName.replaceAll("[^a-zA-Z0-9.-]", "_") : "file";
            String uniqueName = UUID.randomUUID().toString() + "_" + cleanFileName;
            
            Path targetLocation = rootDir.resolve(subDir).resolve(uniqueName);
            Files.copy(file.getInputStream(), targetLocation);
            
            return uniqueName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file", e);
        }
    }

    public Resource loadFileAsResource(String filename, String subDir) {
        try {
            Path filePath = rootDir.resolve(subDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("File not found", e);
        }
    }
}
