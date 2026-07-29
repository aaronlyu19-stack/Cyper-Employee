package cn.caijiajia.repayfront.audit.dto.preauditpolicy;

import cn.caijiajia.repayfront.audit.constants.FeatureCalculationRule;
import cn.caijiajia.repayfront.audit.constants.FeatureSubjectDomain;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * 规则条件对象
 * 用于解析和构建预审规则的 JSON 条件
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleCondition {

    /**
     * 特征主题域
     * 支持的值：
     * - STG_ORD_NO：订单主题域
     * - UID：用户主题域
     */
    private String featureSubjectDomain;

    /**
     * 特征字段名
     */
    private String featureName;

    /**
     * 特征key，用于查询特征值
     */
    private String featureKey;

    /**
     * 特征计算规则
     * 支持的值：>、>=、=、<、<=、!=
     */
    private String featureCalculationRule;

    /**
     * 特征阈值
     */
    private Object featureThreshold;

    /**
     * 获取主题域枚举
     *
     * @return 主题域枚举，如果无效返回null
     */
    public FeatureSubjectDomain getSubjectDomainEnum() {
        return FeatureSubjectDomain.fromCode(featureSubjectDomain);
    }

    /**
     * 检查主题域是否有效
     *
     * @return true-有效，false-无效
     */
    public boolean isSubjectDomainValid() {
        return FeatureSubjectDomain.isValid(featureSubjectDomain);
    }

    /**
     * 获取操作符枚举
     *
     * @return 操作符枚举，如果无效返回null
     */
    public FeatureCalculationRule getCalculationRuleEnum() {
        return FeatureCalculationRule.fromCode(featureCalculationRule);
    }

    /**
     * 检查操作符是否有效
     *
     * @return true-有效，false-无效
     */
    public boolean isCalculationRuleValid() {
        return FeatureCalculationRule.isValid(featureCalculationRule);
    }

    /**
     * 从 JSON 字符串解析为 RuleCondition 对象
     *
     * @param jsonString JSON 字符串
     * @return RuleCondition 对象
     */
    public static RuleCondition parse(String jsonString) {
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return null;
        }

        try {
            com.alibaba.fastjson.JSONObject jsonObject =
                com.alibaba.fastjson.JSON.parseObject(jsonString);

            return RuleCondition.builder()
                .featureSubjectDomain(jsonObject.getString("featureSubjectDomain"))
                .featureName(jsonObject.getString("featureName"))
                .featureKey(jsonObject.getString("featureKey"))
                .featureCalculationRule(jsonObject.getString("featureCalculationRule"))
                .featureThreshold(jsonObject.get("featureThreshold"))
                .build();
        } catch (Exception e) {
            throw new RuntimeException("解析规则条件失败: " + jsonString, e);
        }
    }

    /**
     * 转换为 JSON 字符串
     *
     * @return JSON 字符串
     */
    public String toJson() {
        com.alibaba.fastjson.JSONObject jsonObject = new com.alibaba.fastjson.JSONObject();
        jsonObject.put("featureSubjectDomain", featureSubjectDomain);
        jsonObject.put("featureName", featureName);
        jsonObject.put("featureKey", featureKey);
        jsonObject.put("featureCalculationRule", featureCalculationRule);
        jsonObject.put("featureThreshold", featureThreshold);
        return jsonObject.toJSONString();
    }

    /**
     * 获取字符串类型的 featureThreshold
     *
     * @return 字符串值
     */
    public String getFeatureThresholdAsString() {
        if (featureThreshold == null) {
            return null;
        }
        return featureThreshold.toString();
    }

    /**
     * 检查规则条件是否有效
     *
     * @return true-有效，false-无效
     */
    public boolean isValid() {
        return isSubjectDomainValid()
            && isCalculationRuleValid()
            && featureName != null && !featureName.trim().isEmpty()
            && featureThreshold != null;
    }
}