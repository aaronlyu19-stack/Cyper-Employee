package cn.caijiajia.repayengine.service.test.data;

//import cn.caijiajia.confplus.starter.bo.Rules;

import cn.caijiajia.confplus.starter.bo.Rules;
import cn.caijiajia.repayengine.util.Args;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 测试ConfPlus信息
 *
 * @author liMingLiang
 * @date 2020/7/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestConfplusStore {

    private String rawRule;
    private Map<String, String> rawRuleMap;
    private String rawConfig;
    private Map<String, Map<Integer, Object>> rawConfigMap;

    private Map<String, Integer> defaultRuleMap;
    private Map<String, Object> defaultConfigMap;

    /**
     * 更新默认配置信息
     */
    public void refreshDefaultConfig() {
        Args.notNull(rawRule, "rawRule");
        Args.notNull(rawRuleMap, "rawRuleMap");
        Args.notNull(rawConfig, "rawConfig");
        Args.notNull(rawConfigMap, "rawConfigMap");

        defaultRuleMap = rawRuleMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, rule -> new Rules(rule.getValue()).getVersion(null, null, null, null, null, null)));

        defaultConfigMap = rawConfigMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> {
                    int version = defaultRuleMap.get(entry.getKey());
                    return entry.getValue().get(version);
                }));
    }
}
