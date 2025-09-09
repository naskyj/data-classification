package com.nasky.dataclassification.service;

import ai.nightfall.scan.NightfallClient;
import ai.nightfall.scan.model.Finding;
import ai.nightfall.scan.model.NightfallAPIException;
import ai.nightfall.scan.model.ScanTextResponse;
import com.nasky.dataclassification.entity.FileRules;
import com.nasky.dataclassification.entity.NightfallResponse;
import com.nasky.dataclassification.util.FileUtils;
import io.methvin.watcher.DirectoryWatcher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.nasky.dataclassification.service.NightfallService.buildScanTextRequest;

@Service
public class FileMonitoringService {

    private final FileService fileService;
    private final FileUsageService fileUsageService;
    private  final FileClassificationService fileClassificationService;

    @Value("${watch.directory.path}")
    private String testPath;

    private DirectoryWatcher watcher = null;

    @Autowired
    public FileMonitoringService(FileService fileService, FileUsageService fileUsageService,
                                 FileClassificationService fileClassificationService) {

        this.fileService = fileService;
        this.fileUsageService = fileUsageService;
        this.fileClassificationService = fileClassificationService;

//        try {
//            initWatcher();
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

    }

    private void initWatcher() throws IOException {
        Path directoryPath = Paths.get("/Users/naskypc/Downloads/test_directory");
        watcher = DirectoryWatcher.builder()
                .path(directoryPath) // or use paths(directoriesToWatch)
                .listener(event -> {
                    switch (event.eventType()) {
                        case CREATE: /* file created */; break;
                        case MODIFY:
                            System.out.println("File about to be opened");
                            break;
                        case DELETE: /* file deleted */; break;
                    }
                })
                // .fileHashing(false) // defaults to true
                // .logger(logger) // defaults to LoggerFactory.getLogger(DirectoryWatcher.class)
                // .watchService(watchService) // defaults based on OS to either JVM WatchService or the JNA macOS WatchService
                .build();
    }


//    @Scheduled(fixedRate = 5000)
    public void monitorFileCreation() {
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
            // Register the directory to monitor for creation events
            Path directoryPath = Paths.get(testPath);
            directoryPath.register(watchService, StandardWatchEventKinds.ENTRY_CREATE);

            WatchKey key;
            while ((key = watchService.take()) != null) {
                for (WatchEvent<?> event : key.pollEvents()) {
                    // Handle file creation event
                    if (event.kind() == StandardWatchEventKinds.ENTRY_CREATE) {
                        Path createdFile = (Path) event.context();
                        // Perform actions on the newly created file
                        System.out.println("New file created: " + createdFile);


                        String filepath = directoryPath.toString() + "/" + createdFile;
                        long fileSize = FileUtils.getFileSize(filepath);

                        fileUsageService.incrementUsage(filepath, fileSize);

                        boolean textFile = FileUtils.classifyFileType(filepath);

                        List<String> payload =  new ArrayList<>();

                        FileRules fileRules = new FileRules();

                        fileRules.setSize(fileSize);

                        long usageCount = fileUsageService.getUsageCount(filepath);
                        fileRules.setUsageCount((int) usageCount);

                        if (textFile){

                            fileRules.setDataType("Text");

                            payload = FileUtils.readFileIntoStringList(filepath);

                            try (NightfallClient c = NightfallClient.Builder.defaultClient()) {

                                try {
                                    ScanTextResponse scanTextResponse = c.scanText(buildScanTextRequest(payload));


                                    List<List<Finding>> jsonResponse = scanTextResponse.getFindings();
                                    System.out.println("response: " + jsonResponse);

                                    NightfallResponse nightfallResponse = new NightfallResponse();
                                    nightfallResponse.setResponse(jsonResponse);

                                    List<List<Finding>> findings = nightfallResponse.getResponse();

                                    List<String> detectorNames = new ArrayList<>();

                                    if (findings == null) {
                                        System.out.println("Response is null.");
                                    } else if (findings.isEmpty()) {

                                    } else {
                                        System.out.println("Response contains data.");

                                        for (List<Finding> findingList : findings) {

                                            for (Finding finding : findingList) {
                                                detectorNames.add(finding.getDetector().getName());
                                                System.out.println(finding.getDetector().getName());
                                            }

                                        }
                                    }

                                    fileRules.setConfidentialityLevel("TopSecret");


                                } catch (NightfallAPIException e) {

                                    System.out.println("got error: " + e);
                                }
                            }

                        }else{

                            fileRules.setDataType("Image");
                            fileRules.setConfidentialityLevel("Public");

                        }

                        String classificationResult = fileClassificationService.classifyFile(fileRules);

                        System.out.println("File classification is " + classificationResult);
                    }
                }
                key.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void monitorFileRead1() {
        try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
            // Register the directory to monitor for creation events
            Path directoryPath = Paths.get(testPath);
            directoryPath.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

            WatchKey key;
            while ((key = watchService.take()) != null) {
                for (WatchEvent<?> event : key.pollEvents()) {
                    // Handle file creation event
                    if (event.kind() == StandardWatchEventKinds.ENTRY_MODIFY) {
                        Path createdFile = (Path) event.context();
                        // Perform actions on the newly created file
                        System.out.println("File Opened");


                    }
                }
                key.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void monitorFileRead() {
        try {
            WatchService watchService = FileSystems.getDefault().newWatchService();
            Path directoryPath = Paths.get(testPath);
            directoryPath.register(watchService, StandardWatchEventKinds.ENTRY_MODIFY);

            while (true) {
                WatchKey key = watchService.take();
                for (WatchEvent<?> event : key.pollEvents()) {
                    if (event.kind() == StandardWatchEventKinds.ENTRY_MODIFY) {
                        WatchEvent<Path> ev = (WatchEvent<Path>) event;
                        String fileName = ev.context().toString();

                        //Do appropriate decryption
                        // CryptoUtil.
                        System.out.println("File about to be opened");


                    }
                }
                key.reset();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stopWatching() throws IOException {
        watcher.close();
    }

    public CompletableFuture<Void> watch() {
        // you can also use watcher.watch() to block the current thread
        return watcher.watchAsync();
    }
}
