package com.nasky.dataclassification.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "FileUsage")
public class FileUsage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String fileName;
    @Column(nullable = false)
    private Long usageCount;
    private long fileSize;
    private int encryptionType;
    private long encryptionTime;
    private double encryptionCPULoad;
    private long encryptionMemoryUsed;
    private long decryptionTime;
    private double decryptionCPULoad;
    private long decryptionMemoryUsed;

    public long getRsaEncryptionTime() {
        return rsaEncryptionTime;
    }

    public void setRsaEncryptionTime(long rsaEncryptionTime) {
        this.rsaEncryptionTime = rsaEncryptionTime;
    }

    public double getRsaEncryptionCPULoad() {
        return rsaEncryptionCPULoad;
    }

    public void setRsaEncryptionCPULoad(double rsaEncryptionCPULoad) {
        this.rsaEncryptionCPULoad = rsaEncryptionCPULoad;
    }

    public long getRsaEncryptionMemoryUsed() {
        return rsaEncryptionMemoryUsed;
    }

    public void setRsaEncryptionMemoryUsed(long rsaEncryptionMemoryUsed) {
        this.rsaEncryptionMemoryUsed = rsaEncryptionMemoryUsed;
    }

    public long getRsaDecryptionTime() {
        return rsaDecryptionTime;
    }

    public void setRsaDecryptionTime(long rsaDecryptionTime) {
        this.rsaDecryptionTime = rsaDecryptionTime;
    }

    public double getRsaDecryptionCPULoad() {
        return rsaDecryptionCPULoad;
    }

    public void setRsaDecryptionCPULoad(double rsaDecryptionCPULoad) {
        this.rsaDecryptionCPULoad = rsaDecryptionCPULoad;
    }

    public long getRsaDecryptionMemoryUsed() {
        return rsaDecryptionMemoryUsed;
    }

    public void setRsaDecryptionMemoryUsed(long rsaDecryptionMemoryUsed) {
        this.rsaDecryptionMemoryUsed = rsaDecryptionMemoryUsed;
    }

    private long rsaEncryptionTime;
    private double rsaEncryptionCPULoad;
    private long rsaEncryptionMemoryUsed;
    private long rsaDecryptionTime;
    private double rsaDecryptionCPULoad;
    private long rsaDecryptionMemoryUsed;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Long usageCount) {
        this.usageCount = usageCount;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public int getEncryptionType() {
        return encryptionType;
    }

    public void setEncryptionType(int encryptionType) {
        this.encryptionType = encryptionType;
    }

    public long getEncryptionTime() {
        return encryptionTime;
    }

    public void setEncryptionTime(long encryptionTime) {
        this.encryptionTime = encryptionTime;
    }

    public double getEncryptionCPULoad() {
        return encryptionCPULoad;
    }

    public void setEncryptionCPULoad(double encryptionCPULoad) {
        this.encryptionCPULoad = encryptionCPULoad;
    }

    public long getEncryptionMemoryUsed() {
        return encryptionMemoryUsed;
    }

    public void setEncryptionMemoryUsed(long encryptionMemoryUsed) {
        this.encryptionMemoryUsed = encryptionMemoryUsed;
    }

    public long getDecryptionTime() {
        return decryptionTime;
    }

    public void setDecryptionTime(long decryptionTime) {
        this.decryptionTime = decryptionTime;
    }

    public double getDecryptionCPULoad() {
        return decryptionCPULoad;
    }

    public void setDecryptionCPULoad(double decryptionCPULoad) {
        this.decryptionCPULoad = decryptionCPULoad;
    }

    public long getDecryptionMemoryUsed() {
        return decryptionMemoryUsed;
    }

    public void setDecryptionMemoryUsed(long decryptionMemoryUsed) {
        this.decryptionMemoryUsed = decryptionMemoryUsed;
    }
}
