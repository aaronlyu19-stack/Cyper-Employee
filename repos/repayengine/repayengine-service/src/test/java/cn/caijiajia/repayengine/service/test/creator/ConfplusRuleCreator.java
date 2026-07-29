package cn.caijiajia.repayengine.service.test.creator;

import com.google.common.collect.Lists;

import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/7/23
 */
public class ConfplusRuleCreator {

    private ConfplusRuleCreator() {
    }

    public static List<String> createDefaultRule() {
        List<String> list = Lists.newArrayList();
        list.add(createRule("default", 1));
        return list;
    }

    private static String createRule(String rule, int ruleIndex) {
        return rule + ":" + ruleIndex;
    }
}
