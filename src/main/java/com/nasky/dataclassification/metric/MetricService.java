package com.nasky.dataclassification.metric;

import com.nasky.dataclassification.entity.FileUsage;
import com.nasky.dataclassification.service.FileUsageService;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Configuration
public class MetricService {

    private final FileUsageService fileUsageService;

    @Autowired
    public MetricService(FileUsageService fileUsageService) {
        this.fileUsageService = fileUsageService;
    }

    @Bean
    public  String generateEncryptionTimeChart() throws Exception {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        List<FileUsage> data = fileUsageService.getAllFileEncryptionRecords();

        for (FileUsage record : data) {
            dataset.addValue(record.getEncryptionTime(), "Encryption Time", record.getFileName());
            //System.out.println(record.getFileName());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Encryption Time per File",
                "File Name",
                "Time (ms)",
                dataset
        );

        ChartUtils.saveChartAsJPEG(new File("/Users/naskypc/Downloads/encryption-times.jpg"), chart, 800, 600);

        DefaultCategoryDataset dataset1 = new DefaultCategoryDataset();

        for (FileUsage record : data) {

            dataset1.addValue(record.getDecryptionCPULoad(), "CPU Load", record.getFileName());
            dataset1.addValue(record.getDecryptionMemoryUsed(), "Memory Usage", record.getFileName());
          
        }

        JFreeChart lineChart = ChartFactory.createLineChart(
                "System Metrics Over Time",
                "Time",
                "Value",
                dataset1,
                PlotOrientation.VERTICAL,
                true, true, false);

        int width = 1024;   // Width of the image
        int height = 768;  // Height of the image
        File lineChartFile = new File("/Users/naskypc/Downloads/SystemMetrics.jpg");
        ChartUtils.saveChartAsJPEG(lineChartFile, lineChart, width, height);

        return  "";
    }
}
