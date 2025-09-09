package com.nasky.dataclassification.entity;

import java.util.List;

public class NightfallResponse {

    private List<List<ai.nightfall.scan.model.Finding>> response;

    public List<List<ai.nightfall.scan.model.Finding>> getResponse() {
        return response;
    }

    public void setResponse(List<List<ai.nightfall.scan.model.Finding>> response) {
        this.response = response;
    }
}
