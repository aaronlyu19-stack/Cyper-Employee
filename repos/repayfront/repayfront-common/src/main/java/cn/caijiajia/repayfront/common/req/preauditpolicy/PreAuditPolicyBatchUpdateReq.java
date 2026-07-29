package cn.caijiajia.repayfront.common.req.preauditpolicy;

import lombok.Getter;
import lombok.Setter;

import javax.validation.Valid;
import javax.validation.constraints.*;
import java.util.List;

/**
 * 预审规则批量更新请求
 *
 * @author repayfront-dev
 * @since 2026-03-03
 */
@Setter
@Getter
public class PreAuditPolicyBatchUpdateReq {

    @Valid
    @NotEmpty(message = "规则列表不能为空")
    @Size(max = 20, message = "规则列表最多20条")
    private List<PreAuditPolicyRuleInfo> rules;

    @NotBlank(message = "操作人不能为空")
    @Size(max = 50, message = "操作人长度不能超过50")
    private String operator;

    /**
     * 预审规则信息
     */
    @Setter
    @Getter
    public static class PreAuditPolicyRuleInfo {

        /**
         * 规则ID
         */
        @Size(max = 100, message = "规则ID长度不能超过100")
        private String ruleId;

        /**
         * 规则名称
         */
        @Size(max = 100, message = "规则名称长度不能超过100")
        private String ruleName;

        /**
         * 优先级
         */
        @NotNull(message = "优先级不能为空")
        @Min(value = 1, message = "优先级范围1-100（可配置规则优先级范围）")
        @Max(value = 100, message = "优先级范围1-100（可配置规则优先级范围）")
        private Integer priority;

        /**
         * 特征主题域
         * 支持的值：UID-用户，STG_ORD_NO-订单
         */
        @NotBlank(message = "特征主题域不能为空")
        @Pattern(regexp = "^(UID|STG_ORD_NO)$", message = "特征主题域只支持UID或STG_ORD_NO")
        private String featureSubjectDomain;

        /**
         * 特征字段名
         */
        @NotBlank(message = "特征字段名不能为空")
        @Size(max = 200, message = "特征字段名长度不能超过200")
        private String featureName;

        /**
         * 特征key，用于查询特征值
         */
        @Size(max = 200, message = "特征key长度不能超过200")
        private String featureKey;

        /**
         * 特征计算规则
         * 支持的值：>-大于，>=-大于等于，==-等于，<-小于，<=-小于等于，!=-不等于
         */
        @NotBlank(message = "特征计算规则不能为空")
        @Pattern(regexp = "^(>|>=|==|<|<=|!=)$", message = "特征计算规则只支持>、>=、==、<、<=、!=")
        private String featureCalculationRule;

        /**
         * 特征阈值
         */
        @NotBlank(message = "特征阈值不能为空")
        @Size(max = 100, message = "特征阈值长度不能超过100")
        private String featureThreshold;

        /**
         * 规则状态：ONLINE-上线，OFFLINE-下线
         */
        @NotBlank(message = "规则状态不能为空")
        @Pattern(regexp = "^(ONLINE|OFFLINE)$", message = "规则状态只支持ONLINE或OFFLINE")
        private String status;

        /**
         * 规则描述
         */
        @Size(max = 500, message = "规则描述长度不能超过500")
        private String description;
    }
}