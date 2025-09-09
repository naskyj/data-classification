package com.nasky.dataclassification.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

class Location {
    private Range byteRange;
    private Range codepointRange;
    private String commitHash;
    private String commitAuthor;

    public Range getByteRange() {
        return byteRange;
    }

    public void setByteRange(Range byteRange) {
        this.byteRange = byteRange;
    }

    public Range getCodepointRange() {
        return codepointRange;
    }

    public void setCodepointRange(Range codepointRange) {
        this.codepointRange = codepointRange;
    }

    public String getCommitHash() {
        return commitHash;
    }

    public void setCommitHash(String commitHash) {
        this.commitHash = commitHash;
    }

    public String getCommitAuthor() {
        return commitAuthor;
    }

    public void setCommitAuthor(String commitAuthor) {
        this.commitAuthor = commitAuthor;
    }
}

class Range {
    private int start;
    private int end;

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public int getEnd() {
        return end;
    }

    public void setEnd(int end) {
        this.end = end;
    }
}

class DetectorMetadata {
    private String name;
    private String uuid;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }
}

public class Finding {
    private String finding;
    @JsonProperty("redactedFinding")
    private String redactedFinding;
    private String beforeContext;
    private String afterContext;
    private DetectorMetadata detector;
    private String confidence;
    private Location location;
    @JsonProperty("redactedLocation")
    private Location redactedLocation;

    public String getFinding() {
        return finding;
    }

    public void setFinding(String finding) {
        this.finding = finding;
    }

    public String getRedactedFinding() {
        return redactedFinding;
    }

    public void setRedactedFinding(String redactedFinding) {
        this.redactedFinding = redactedFinding;
    }

    public String getBeforeContext() {
        return beforeContext;
    }

    public void setBeforeContext(String beforeContext) {
        this.beforeContext = beforeContext;
    }

    public String getAfterContext() {
        return afterContext;
    }

    public void setAfterContext(String afterContext) {
        this.afterContext = afterContext;
    }

    public DetectorMetadata getDetector() {
        return detector;
    }

    public void setDetector(DetectorMetadata detector) {
        this.detector = detector;
    }

    public String getConfidence() {
        return confidence;
    }

    public void setConfidence(String confidence) {
        this.confidence = confidence;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Location getRedactedLocation() {
        return redactedLocation;
    }

    public void setRedactedLocation(Location redactedLocation) {
        this.redactedLocation = redactedLocation;
    }
}


