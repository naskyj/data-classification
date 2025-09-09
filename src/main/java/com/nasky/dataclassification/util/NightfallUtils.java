package com.nasky.dataclassification.util;

import ai.nightfall.scan.NightfallClient;
import ai.nightfall.scan.model.Finding;
import ai.nightfall.scan.model.NightfallAPIException;
import ai.nightfall.scan.model.ScanTextResponse;
import com.nasky.dataclassification.entity.NightfallResponse;

import java.util.ArrayList;
import java.util.List;

import static com.nasky.dataclassification.service.NightfallService.buildScanTextRequest;

public class NightfallUtils {

    public static List<String> checkFile(String filepath){

        List<String> payload =  FileUtils.readFileIntoStringList(filepath);

        List<String> detectorNames = new ArrayList<>();

        try (NightfallClient c = NightfallClient.Builder.defaultClient()) {

            try {
                ScanTextResponse scanTextResponse = c.scanText(buildScanTextRequest(payload));


                List<List<Finding>> jsonResponse = scanTextResponse.getFindings();
                //System.out.println("response: " + jsonResponse);

                NightfallResponse nightfallResponse = new NightfallResponse();
                nightfallResponse.setResponse(jsonResponse);

                List<List<Finding>> findings = nightfallResponse.getResponse();



                if (findings == null) {
                    System.out.println("Response is null.");
                } else if (findings.isEmpty()) {

                } else {
                    System.out.println("Response contains data.");

                    for (List<Finding> findingList : findings) {

                        for (Finding finding : findingList) {
                            detectorNames.add(finding.getDetector().getName());
                            System.out.println(finding.getDetector().getName());
                        }

                    }
                }

            } catch (NightfallAPIException e) {

                System.out.println("got error: " + e);
            }
        }

        return detectorNames;
    }
}
