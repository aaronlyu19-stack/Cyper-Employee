package cn.caijiajia.customercenter.card.bo;

import com.google.common.collect.Lists;
import lombok.Data;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 银行名称映射规则
 *
 * @author 黄昊
 * @date 2024/5/6 3:37 PM
 */
@Data
public class BankNameMappingRuleConfig {

    /**
     * 规则
     * {
     * "equals":{"key":"value"},
     * "contains":{"key":"value"},
     * "regex":{"key":"value"}
     * }
     */
    private Map<String, Map<String, String>> rules = new HashMap<>();

    /**
     * 支持的规则以及优先级
     */
    private List<String> rulePriority = Lists.newArrayList("equals", "contains", "regex");
}
