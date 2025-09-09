package com.nasky.dataclassification.metric;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import com.sun.management.OperatingSystemMXBean;

public class SystemMonitor {

    private final OperatingSystemMXBean operatingSystemMXBean;
    private final MemoryMXBean memoryMXBean;

    public SystemMonitor() {
        this.operatingSystemMXBean = ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
        this.memoryMXBean = ManagementFactory.getMemoryMXBean();
    }

    public double getProcessCpuLoad() {
        return operatingSystemMXBean.getProcessCpuLoad() * 100; // Returns as a percentage
    }

    public double getSystemCpuLoad() {
        return operatingSystemMXBean.getSystemCpuLoad() * 100; // Returns as a percentage
    }

    public long getUsedMemory() {
        MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
        return heapMemoryUsage.getUsed(); // Returns in bytes
    }

    public long getTotalMemory() {
        MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
        return heapMemoryUsage.getCommitted(); // Returns in bytes
    }

    public long getFreeMemory() {
        MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
        return heapMemoryUsage.getCommitted() - heapMemoryUsage.getUsed(); // Returns in bytes
    }

    // Additional utility method to convert bytes to megabytes
    public long convertBytesToMegabytes(long bytes) {
        return bytes / 1024 / 1024;
    }
}

