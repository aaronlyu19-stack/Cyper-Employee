package cn.caijiajia.repayfront.repository.auditpolicy.po;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Data
public class AuditPolicyForm {

    /**
     * 审核策略选项
     */
    @Valid
    @NotEmpty(message = "auditPolicyOptionList「审核策略选项」不能为空")
    private List<AuditPolicySection> auditPolicySectionList;

    /**
     * 策略匹配操作
     */
    @Valid
    @NotNull(message = "policyMatchActionOption「策略匹配执行操作」不能为空")
    private AuditPolicySection policyMatchActionSection;

    @Data
    public static class AuditPolicySection {

        /**
         * 编码
         */
        @NotBlank(message = "code「父选项编码」不能为空")
        private String code;

        /**
         * 选项定义
         */
        @Valid
        @NotEmpty(message = "optionList「子选项列表」不能为空")
        private List<AuditPolicySection.Option> optionList;

        @Data
        public static class Option {

            /**
             * 编码
             */
            @NotBlank(message = "option.code「子选项编码」不能为空")
            private String code;

            /**
             * 值，根据InputType，如果需要传值的话，则该值不能为空
             */
            private List<String> valueList;
        }

        /**
         * API渠道code、name
         * 只有当code "code「父选项编码」不能为空" 为BIZ_TYPE时有值
         * 仅限内部使用。
         */
        private Map<String, String> apiChannelNameMap;
    }
}
