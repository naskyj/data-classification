package com.nasky.dataclassification.service;

import ai.nightfall.scan.model.*;

import java.util.Arrays;
import java.util.List;

public class NightfallService {

    public static ScanTextRequest buildScanTextRequest(List<String> payload) {
        // Define some detectors to use to scan your data
        Detector creditCard = new Detector("CREDIT_CARD_NUMBER");
        creditCard.setMinConfidence(Confidence.LIKELY);
        creditCard.setMinNumFindings(1);

        Detector ssn = new Detector("US_SOCIAL_SECURITY_NUMBER");
        ssn.setMinConfidence(Confidence.POSSIBLE);
        ssn.setMinNumFindings(1);

        Detector name = new Detector("PERSON_NAME");
        name.setMinConfidence(Confidence.LIKELY);
        name.setMinNumFindings(1);

        Detector phoneNumber = new Detector("PHONE_NUMBER");
        phoneNumber.setMinConfidence(Confidence.POSSIBLE);
        phoneNumber.setMinNumFindings(1);

        Detector ipAddress = new Detector("IP_ADDRESS");
        ipAddress.setMinConfidence(Confidence.LIKELY);
        ipAddress.setMinNumFindings(1);

        Detector macAddress = new Detector("MAC_ADDRESS");
        macAddress.setMinConfidence(Confidence.POSSIBLE);
        macAddress.setMinNumFindings(1);

        Detector apiKey = new Detector("API_KEY");
        apiKey.setMinConfidence(Confidence.LIKELY);
        apiKey.setMinNumFindings(1);

        Detector cryptographicKey = new Detector("CRYPTOGRAPHIC_KEY");
        cryptographicKey.setMinConfidence(Confidence.POSSIBLE);
        cryptographicKey.setMinNumFindings(1);

        DetectionRule rule = new DetectionRule(Arrays.asList(creditCard, ssn, name, phoneNumber, ipAddress, macAddress, apiKey, cryptographicKey), LogicalOp.ANY);
        //DetectionRule rule = new DetectionRule(Arrays.asList(creditCard, ssn), LogicalOp.ANY);
        //System.out.println("detection rule: " + rule.getDetectors());
        ScanTextConfig config = ScanTextConfig.fromDetectionRules(Arrays.asList(rule), 20);

        return new ScanTextRequest(payload, config);
    }

    public static ScanFileRequest buildFileScanRequest(){
        Detector creditCard = new Detector("CREDIT_CARD_NUMBER");
        creditCard.setMinConfidence(Confidence.LIKELY);
        creditCard.setMinNumFindings(1);

        Detector ssn = new Detector("US_SOCIAL_SECURITY_NUMBER");
        ssn.setMinConfidence(Confidence.POSSIBLE);
        ssn.setMinNumFindings(1);

        DetectionRule rule = new DetectionRule(Arrays.asList(creditCard, ssn), LogicalOp.ANY);
        ScanTextConfig config = ScanTextConfig.fromDetectionRules(Arrays.asList(rule), 20);

        return null;//new ScanFileRequest(config, "");
    }
}
