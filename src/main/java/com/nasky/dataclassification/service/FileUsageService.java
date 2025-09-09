package com.nasky.dataclassification.service;

import com.nasky.dataclassification.entity.FileUsage;
import com.nasky.dataclassification.repo.FileUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FileUsageService {

    private final FileUsageRepository fileUsageRepository;

    @Autowired
    public FileUsageService(FileUsageRepository fileUsageRepository) {
        this.fileUsageRepository = fileUsageRepository;
    }

    public void incrementUsage(String fileName, long fileSize) {
        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);
        if (fileUsage == null) {

            fileUsage = new FileUsage();
            fileUsage.setFileName(fileName);
            fileUsage.setUsageCount(1L);
            fileUsage.setFileSize(fileSize);

        } else {
            // Increment the usage count if the file exists
            fileUsage.setUsageCount(fileUsage.getUsageCount() + 1);
        }
        fileUsageRepository.save(fileUsage);
    }

    public long getUsageCount(String fileName) {
        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);
        return (fileUsage != null) ? fileUsage.getUsageCount() : 0;
    }

    public void updateEncryptionMetrics(String fileName, double[] metricValues){

        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);

        metricValues = replaceNaNWithZero(metricValues);

        fileUsage.setEncryptionTime((long)metricValues[0]);
        fileUsage.setEncryptionCPULoad(metricValues[1]);
        fileUsage.setEncryptionMemoryUsed((long)metricValues[2]);
        fileUsage.setEncryptionType((int)metricValues[3]);

        fileUsageRepository.save(fileUsage);
    }

    public void updateDecryptionMetrics(String fileName, double[] metricValues){

        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);

        metricValues = replaceNaNWithZero(metricValues);

        fileUsage.setDecryptionTime((long)metricValues[0]);
        fileUsage.setDecryptionCPULoad(metricValues[1]);
        fileUsage.setDecryptionMemoryUsed((long)metricValues[2]);

        fileUsageRepository.save(fileUsage);
    }

    public void updateRSAEncryptionMetrics(String fileName, long[] metricValues){

        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);

        //metricValues = replaceNaNWithZero(metricValues);

        fileUsage.setRsaEncryptionTime(metricValues[0]);
        fileUsage.setRsaEncryptionCPULoad(metricValues[1]);
        fileUsage.setRsaEncryptionMemoryUsed(metricValues[2]);


        fileUsageRepository.save(fileUsage);
    }

    public void updateRSADecryptionMetrics(String fileName, long[] metricValues){

        FileUsage fileUsage = fileUsageRepository.findByFileName(fileName);

        //metricValues = replaceNaNWithZero(metricValues);

        fileUsage.setRsaDecryptionTime(metricValues[0]);
        fileUsage.setRsaDecryptionCPULoad(metricValues[1]);
        fileUsage.setRsaDecryptionMemoryUsed(metricValues[2]);


        fileUsageRepository.save(fileUsage);
    }

    public List<FileUsage> getAllFileEncryptionRecords() {
        return fileUsageRepository.findAll();
    }

    private double[] replaceNaNWithZero(double[] array) {
        for (int i = 0; i < array.length; i++) {
            if (Double.isNaN(array[i])) {
                array[i] = 0.0;
            }
        }

        return array;
    }
}
