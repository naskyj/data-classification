package com.nasky.dataclassification.service;

import com.nasky.dataclassification.entity.FileRules;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FileClassificationService {

    @Autowired
    private KieContainer kieContainer;

    public String classifyFile(FileRules fileRules) {
        KieSession kieSession = kieContainer.newKieSession();
        kieSession.insert(fileRules);
        kieSession.fireAllRules();
        kieSession.dispose();
        return fileRules.getClassification();
    }
}

