package leetCode.Arrays;

import java.util.ArrayList;
import java.util.List;
//step1 : 

public class MatchingRule {
    public static void main(String[] args) {
        String ruleKey = "Sri";
        String ruleValue = "hari";
        List<List<String>> itesm = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            itesm.add(new ArrayList<>());
        }
        matchingRule(itesm, ruleKey, ruleValue);
    }

    private static void matchingRule(List<List<String>> items, String ruleKey, String ruleValue) {

    }

}
