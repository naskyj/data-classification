package com.nasky.dataclassification.util;

public enum ConfidentialityLevel {
    CREDIT_CARD_NUMBER("1"),
    US_SOCIAL_SECURITY_NUMBER("1"),
    PHONE_NUMBER("2"),
    PERSON_NAME("2"),
    IP_ADDRESS ("2"),
    MAC_ADDRESS("2"),
    API_KEY("1"),
    CRYPTOGRAPHIC_KEY("1");

    private final String group;

    ConfidentialityLevel(String group) {
        this.group = group;
    }

    public String getGroup() {
        return group;
    }

    public static ConfidentialityLevel fromString(String str) {
        for (ConfidentialityLevel confidentialityLevel : ConfidentialityLevel.values()) {
            if (confidentialityLevel.name().equalsIgnoreCase(str)) {
                return confidentialityLevel;
            }
        }
        return null;
    }
}
