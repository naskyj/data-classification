package com.nasky.dataclassification.util;

import java.util.Arrays;

public class ClassificationChecker {

    private String targetString;

    public ClassificationChecker(String targetString) {
        this.targetString = targetString;
    }

    public boolean contains(String substring) {
        return targetString.contains(substring);
    }

    public boolean containsAll(String... substrings) {
        return Arrays.stream(substrings)
                .allMatch(targetString::contains);
    }

    public boolean containsAny(String... substrings) {
        return Arrays.stream(substrings)
                .anyMatch(targetString::contains);
    }

    //Setter to change the target string
    public void setTargetString(String targetString) {
        this.targetString = targetString;
    }

}
