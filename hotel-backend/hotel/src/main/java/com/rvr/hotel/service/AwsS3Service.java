package com.rvr.hotel.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AwsS3Service {

    public String saveImageToS3(MultipartFile photo) {

        // Temporary dummy response
        return "Image Upload Disabled";

    }
}