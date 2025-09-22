package com.ecommerce.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface FileService
{
    String uploadFile(String path, MultipartFile image) throws IOException;
}
