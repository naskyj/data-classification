package com.nasky.dataclassification.service;

import com.nasky.dataclassification.util.CustomLogger;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

@Service
public class FileService {

    private CustomLogger customLogger;

    public FileService() {
        customLogger = new CustomLogger(FileService.class);
    }

    public List<File> listFilesInDirectory(String directoryPath) {

        List<File> detectedFiles = new ArrayList<>();

        try {
            File directory = new File(directoryPath);

            if (directory.exists() && directory.isDirectory()) {
                File[] files = directory.listFiles();
                if (files != null) {

                    for (File file : files) {

                        if (file.isFile()) {

                            //System.out.println(file.getName());
                            detectedFiles.add(file);
                        }
                    }
                } else {
                    System.out.println("No files found in the directory.");
                    customLogger.logInfo("No files found in the directory.");
                }
            } else{
                System.err.println("Directory not found or is not a directory.");
            customLogger.logInfo("Directory not found or is not a directory.");
            }
        } catch (Exception e) {
            System.out.println(e.toString());
        }

        return detectedFiles;

    }
}
