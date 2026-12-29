package com.rvr.hotel.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {

    // This grabs the "C:/hotel-images/" path we added to your application.properties
    @Value("${file.upload-dir}")
    private String uploadDir;

    public String saveFile(MultipartFile file) throws IOException {
        // 1. Check if the file is empty before trying to process it
        if (file == null || file.isEmpty()) {
            throw new IOException("Cannot save an empty file.");
        }

        // 2. Automatically create the "C:/hotel-images/" folder if it doesn't exist yet
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        // 3. Create a unique filename using timestamp so files with the same name don't overwrite each other
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename().replaceAll("\\s+", "_");
        
        // 4. Combine the folder path and the new filename
        Path targetLocation = Paths.get(uploadDir).resolve(fileName);

        // 5. Physically stream and copy the picture data onto your hard drive
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

        // 6. Return the local web link string that will be saved in your MySQL database
        return "http://localhost:1234/images/" + fileName;
    }
}