package com.nasky.dataclassification.repo;

import com.nasky.dataclassification.entity.FileUsage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileUsageRepository extends JpaRepository<FileUsage, Long> {
    FileUsage findByFileName(String fileName);
}

