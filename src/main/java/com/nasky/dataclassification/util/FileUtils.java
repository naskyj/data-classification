package com.nasky.dataclassification.util;

import com.nasky.dataclassification.entity.FileUsage;
import com.nasky.dataclassification.metric.SystemMonitor;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileUtils {

    public static List<String> readFileIntoStringList(String filepath) {

        try {

            List<String> lines = Files.readAllLines(Paths.get(filepath));

            return lines;

        } catch (IOException ex) {

            return new ArrayList<>();
        }
    }

    public static boolean classifyFileType(String filepath) {

        File file = new File(filepath);
        String fileName = file.getName();
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();

        if (isTextFile(extension)) {
            return true;
        } else {
            return false;
        }
    }

    public static long getFileSize(String filepath) {


        File file = new File(filepath);

        if (file.exists()) {
            long fileSize = file.length();

            // Convert file size to human-readable format
            //String fileSizeString = formatFileSize(fileSize);

            return fileSize;
        } else {
            System.out.println("File not found.");
        }

        return 0;
    }

    private static String formatFileSize(long sizeInBytes) {
        if (sizeInBytes < 1024) {
            return sizeInBytes + " bytes";
        } else if (sizeInBytes < 1024 * 1024) {
            return String.format("%.2f KB", (double) sizeInBytes / 1024);
        } else if (sizeInBytes < 1024 * 1024 * 1024) {
            return String.format("%.2f MB", (double) sizeInBytes / (1024 * 1024));
        } else {
            return String.format("%.2f GB", (double) sizeInBytes / (1024 * 1024 * 1024));
        }
    }

    private static boolean isTextFile(String extension) {
        return extension.equals("txt") || extension.equals("rtf") || extension.equals("doc") || extension.equals("xls");
    }

    // Check if the file extension belongs to a group of image files
    private static boolean isImageFile(String extension) {
        return extension.equals("jpg") || extension.equals("jpeg") || extension.equals("png") || extension.equals("gif");
    }

    public static double[] encryptFile(String classificationRule, String filepath, List<byte[]> keys) throws Exception {

        ClassificationChecker classificationChecker = new ClassificationChecker(classificationRule);

        SystemMonitor systemMonitor = new SystemMonitor();

        double[] metricValues = new double[4];

        long startTime = getCurrentTime();
        double initialProcessCpuLoad = getCurrentThreadCpuTime(); //systemMonitor.getSystemCpuLoad();
        long initialUsedMemory = getUsedMemory(); //systemMonitor.getUsedMemory();

        int encryptionType = 0;

        if (classificationChecker.contains("Image")) {

            CryptoUtil.xorImage(filepath);
            encryptionType = 1;

        } else {
            if (classificationChecker.contains("Top Secret")) {

                CryptoUtil.encryptRSAWithAES(keys.get(0), filepath);
                encryptionType = 4;

            } else if (classificationChecker.contains("Confidential")) {

                CryptoUtil.encryptFileAES(keys.get(1), filepath);
                encryptionType = 2;

            } else {

                if (classificationChecker.containsAny("Small size", "Low Usage")) {

                    CryptoUtil.xorImage(filepath);
                    encryptionType = 1;

                } else {

                    CryptoUtil.encryptFileAES(keys.get(1), filepath);
                    encryptionType = 2;
                }
            }

        }

        long endTime = getCurrentTime();
        double finalProcessCpuLoad = getCurrentThreadCpuTime();
        long finalUsedMemory = getUsedMemory();

        long timeTaken = getDuration(startTime, endTime);
        double cpuLoadDuringEncryption = finalProcessCpuLoad - initialProcessCpuLoad;
        long memoryUsedDuringEncryption = finalUsedMemory - initialUsedMemory;

        metricValues[0] = (double) timeTaken;
        metricValues[1] = cpuLoadDuringEncryption;
        metricValues[2] = (double) memoryUsedDuringEncryption;
        metricValues[3] = encryptionType;

        return metricValues;

    }

    public static double[] decryptFile(FileUsage record, List<byte[]> keys) throws Exception {

        double[] metricValues = new double[3];

        SystemMonitor systemMonitor = new SystemMonitor();

        long startTime = getCurrentTime();
        double initialProcessCpuLoad = getCurrentThreadCpuTime();
        long initialUsedMemory = systemMonitor.getUsedMemory();

        if (record.getEncryptionType() == 1) {
            CryptoUtil.xorImage(record.getFileName());
        } else if (record.getEncryptionType() == 2) {
            CryptoUtil.decryptFileAES(keys.get(1), record.getFileName());
        } else if (record.getEncryptionType() == 3) {
            CryptoUtil.decryptRSA(keys.get(0), record.getFileName());
        } else if (record.getEncryptionType() == 4) {
            CryptoUtil.decryptRSAWithAES(keys.get(0), record.getFileName());
        }

        long endTime = getCurrentTime();
        double finalProcessCpuLoad = getCurrentThreadCpuTime();
        long finalUsedMemory = getUsedMemory();

        long timeTaken = getDuration(startTime, endTime);
        double cpuLoadDuringDecryption = finalProcessCpuLoad - initialProcessCpuLoad;
        long memoryUsedDuringDecryption = finalUsedMemory - initialUsedMemory;

        metricValues[0] = (double) timeTaken;
        metricValues[1] = cpuLoadDuringDecryption;
        metricValues[2] = (double) memoryUsedDuringDecryption;


        return metricValues;
    }

    public static long[] encryptFileWithRSA(String filepath, byte[] key) throws Exception {

        long[] metricValues = new long[3];

        long startTime = getCurrentTime();
        long initialProcessCpuLoad = getCurrentThreadCpuTime(); //systemMonitor.getSystemCpuLoad();
        long initialUsedMemory = getUsedMemory(); //systemMonitor.getUsedMemory();

        CryptoUtil.encryptRSAWithAES(key, filepath);

        long endTime = getCurrentTime();
        long finalProcessCpuLoad = getCurrentThreadCpuTime();
        long finalUsedMemory = getUsedMemory();

        long timeTaken = getDuration(startTime, endTime);
        long cpuLoadDuringEncryption = finalProcessCpuLoad - initialProcessCpuLoad;
        long memoryUsedDuringEncryption = finalUsedMemory - initialUsedMemory;

        metricValues[0] = timeTaken;
        metricValues[1] = cpuLoadDuringEncryption;
        metricValues[2] = memoryUsedDuringEncryption;

        return metricValues;

    }

    public static long[] decryptFileWithRSA(String filepath, byte[] key) throws Exception {

        long[] metricValues = new long[3];

        long startTime = getCurrentTime();
        long initialProcessCpuLoad = getCurrentThreadCpuTime(); //systemMonitor.getSystemCpuLoad();
        long initialUsedMemory = getUsedMemory(); //systemMonitor.getUsedMemory();

        CryptoUtil.decryptRSAWithAES(key, filepath);

        long endTime = getCurrentTime();
        long finalProcessCpuLoad = getCurrentThreadCpuTime();
        long finalUsedMemory = getUsedMemory();

        long timeTaken = getDuration(startTime, endTime);
        long cpuLoadDuringEncryption = finalProcessCpuLoad - initialProcessCpuLoad;
        long memoryUsedDuringEncryption = finalUsedMemory - initialUsedMemory;

        metricValues[0] = timeTaken;
        metricValues[1] = cpuLoadDuringEncryption;
        metricValues[2] = memoryUsedDuringEncryption;

        return metricValues;

    }

    private static long getCurrentTime() {
        return System.currentTimeMillis();
    }

    private static long getDuration(long startTime, long endTime) {
        return endTime - startTime;
    }

    private static final ThreadMXBean threadMXBean = ManagementFactory.getThreadMXBean();

    static {
        threadMXBean.setThreadCpuTimeEnabled(true);
    }

    public static long getCurrentThreadCpuTime() {
        return threadMXBean.getCurrentThreadCpuTime();
    }

    public static long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory(); // Returns used memory in bytes
    }

}
