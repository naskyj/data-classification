package com.nasky.dataclassification.util;

import java.util.ArrayList;
import java.util.List;

public class ConfidentialityComparator {

    public static String getConfidentialityLevel(List<String> detectorNames){

        List<String> groups = new ArrayList<>();

        if (detectorNames.isEmpty()){
            return "Public";
        }

        for (String name : detectorNames){

            ConfidentialityLevel enumItem = ConfidentialityLevel.fromString(name);

            if (enumItem != null){
                groups.add(enumItem.getGroup());
            }

        }

        if (groups.contains("1")){
            return "TopSecret";
        }else {
            return "Confidential";
        }

    }
}
