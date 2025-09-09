package com.nasky.dataclassification.config;

import com.nasky.dataclassification.entity.FileUsage;
import com.nasky.dataclassification.util.*;
import com.nasky.dataclassification.entity.FileRules;
import com.nasky.dataclassification.service.FileClassificationService;
import com.nasky.dataclassification.service.FileMonitoringService;
import com.nasky.dataclassification.service.FileService;
import com.nasky.dataclassification.service.FileUsageService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

@Order(2)
@Component
public class AppConfig implements CommandLineRunner {

    private final FileService fileService;
    private final FileUsageService fileUsageService;
    private final FileClassificationService fileClassificationService;
    private final FileMonitoringService fileMonitoringService;

    private byte[] privateRSAKey = new byte[0];
    private byte[] publicRSAKey = new byte[0];
    private byte[] AESKey = new byte[0];

    @Value("${watch.directory.path}")
    private String testPath;

    @Value("${key.path}")
    private String keyPath;


    @Autowired
    public AppConfig(FileService fileService, FileUsageService fileUsageService,
                     FileClassificationService fileClassificationService, FileMonitoringService fileMonitoringService) {

        this.fileService = fileService;
        this.fileUsageService = fileUsageService;
        this.fileClassificationService = fileClassificationService;
        this.fileMonitoringService = fileMonitoringService;
    }

    @PostConstruct
    public void generateKeys() {

        System.out.println("Generate and Save Keys");

        try {

            File keyFile = new File(keyPath + "RSA.pub");
            if (!keyFile.exists()) {

                CryptoUtil.generateKeyRSA(keyPath);
                CryptoUtil.generateKeyAES("CloudData", keyPath);

            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run(String... args) throws Exception {

        System.out.println("Application has started to run in background " + List.of(args));

//        ExecutorService executorService = Executors.newSingleThreadExecutor();
//        executorService.execute(() -> fileMonitoringService.monitorFileRead1());
        //fileMonitoringService.watch();


        CustomLogger customLogger = new CustomLogger(AppConfig.class);

        List<File> detectedFiles = fileService.listFilesInDirectory(testPath);

        getKeys();

//        processEncryptFiles(detectedFiles);
//        processDecryptFiles();

//        encryptAllFilesRSA(detectedFiles);
        decryptALLFilesRSA();

    }

    private void processEncryptFiles(List<File> detectedFiles) throws Exception {

        for (File file : detectedFiles) {

            System.out.println("File :::::::::::::::" + file.getName());

            //delete file if format is wrong
            List<String> fileFormatText = FileUtils.readFileIntoStringList(file.getAbsolutePath());

            if (fileFormatText.isEmpty() || fileFormatText == null) {

                System.err.println("An error occurred while reading the file");

                if (file.delete()) {
                    System.out.println("File deleted successfully due to read error.");
                } else {
                    System.err.println("Failed to delete the file.");
                }

                continue;
            }

            String filepath = file.getAbsolutePath();

            FileRules fileRules = new FileRules();

            long fileSize = FileUtils.getFileSize(filepath);
            fileRules.setSize(fileSize);

            fileUsageService.incrementUsage(filepath, fileSize);
            long usageCount = fileUsageService.getUsageCount(filepath);
            fileRules.setUsageCount((int) usageCount);

            boolean textFile = FileUtils.classifyFileType(filepath);
            if (textFile) {

                fileRules.setDataType("Text");

                List<String> detectorNames = NightfallUtils.checkFile(filepath);
                String level = ConfidentialityComparator.getConfidentialityLevel(detectorNames);
                fileRules.setConfidentialityLevel(level);

            } else {

                fileRules.setDataType("Image");
                fileRules.setConfidentialityLevel("Public");

            }

            String classificationResult = fileClassificationService.classifyFile(fileRules);
            System.out.println("File classification is " + classificationResult);

            List<byte[]> keys = new ArrayList<>();

            keys.add(privateRSAKey);
            keys.add(AESKey);

            //encrypt based on class
            double[] metricValues = FileUtils.encryptFile(classificationResult, filepath, keys); // return list array that contains metric and save to db

            fileUsageService.updateEncryptionMetrics(filepath, metricValues);
            System.out.println("------------------------");

        }
    }

    private void processDecryptFiles() throws Exception {

        List<FileUsage> data = fileUsageService.getAllFileEncryptionRecords();

        List<byte[]> keys = new ArrayList<>();

        keys.add(publicRSAKey);
        keys.add(AESKey);

        for (FileUsage record : data) {

            double[] metricValues = FileUtils.decryptFile(record, keys);
            fileUsageService.updateDecryptionMetrics(record.getFileName(), metricValues);
        }

    }

    private void encryptAllFilesRSA(List<File> detectedFiles) throws Exception {

        for (File file : detectedFiles) {

            String filepath = file.getAbsolutePath();

            long[] metricValues = FileUtils.encryptFileWithRSA(filepath, privateRSAKey); // return list array that contains metric and save to db

            fileUsageService.updateRSAEncryptionMetrics(filepath, metricValues);

            System.out.println("------------------------");
        }

    }

    private void decryptALLFilesRSA() throws Exception {

        List<FileUsage> data = fileUsageService.getAllFileEncryptionRecords();

        for (FileUsage record : data) {

            long[] metricValues = FileUtils.decryptFileWithRSA(record.getFileName(), publicRSAKey);

            fileUsageService.updateRSADecryptionMetrics(record.getFileName(), metricValues);
        }

    }

    private void getKeys() throws IOException {

        File file = new File(keyPath + "RSA.key");
        privateRSAKey = Files.readAllBytes(file.toPath());

        file = new File(keyPath + "RSA.pub");
        publicRSAKey = Files.readAllBytes(file.toPath());

        file = new File(keyPath + "AES.key");
        AESKey = Files.readAllBytes(file.toPath());

    }

}
