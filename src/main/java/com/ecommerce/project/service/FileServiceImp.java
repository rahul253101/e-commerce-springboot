package com.ecommerce.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;
@Service
public class FileServiceImp implements FileService{
    @Override
    public String uploadFile(String path, MultipartFile image) throws IOException {
        // getOriginalFileName
        String originalFileName = image.getOriginalFilename();
        // we have to avoid having duplicate name so generate unique value.
        String random = UUID.randomUUID().toString();

        // we take the extension from the file and pre-pend it with the random value
        assert originalFileName != null;
        String fileName = random .concat(originalFileName.substring(originalFileName.lastIndexOf(".")));
        String filePath = path + File.separator + fileName;

        // we create a folder variable where we store the files.
        File imageStoreFolder = new File(path);

        // this works if the folder doesn't exist.
        if(!imageStoreFolder.exists()){
            Boolean wasteValue = imageStoreFolder.mkdir();
        }
        // copy the image to the filepath --> images/fileName
        Files.copy(image.getInputStream(), Paths.get(filePath));

        return fileName;
    }
}
