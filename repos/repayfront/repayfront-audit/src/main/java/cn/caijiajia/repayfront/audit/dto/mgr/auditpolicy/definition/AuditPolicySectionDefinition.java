package cn.caijiajia.repayfront.audit.dto.mgr.auditpolicy.definition;

import cn.caijiajia.repayfront.audit.constants.auditpolicy.InputType;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
@Data
public class AuditPolicySectionDefinition {

    /**
     * 编码
     */
    @NotBlank(message = "code「父选项编码」不能为空")
    private String code;

    /**
     * 标题
     */
    @NotBlank(message = "caption「父选项标题」不能为空")
    private String caption;

    /**
     * 输入方式类型
     */
    @NotNull(message = "inputType「父选项输入方式类型」不能为空")
    private InputType inputType;

    /**
     * 备注
     */
    private String remark;

    /**
     * 选项定义
     */
    @Valid
    @NotEmpty(message = "optionDefinitionList「子选项列表」不能为空")
    private List<OptionDefinition> optionDefinitionList;

    @Data
    public static class OptionDefinition {

        /**
         * 编码
         */
        @NotBlank(message = "optionDefinition.code「子选项编码」不能为空")
        private String code;

        /**
         * 标题
         */
        @NotBlank(message = "optionDefinition.caption「子选项标题」不能为空")
        private String caption;

        /**
         * 输入方式类型
         */
        @NotNull(message = "optionDefinition.inputType「子选项输入方式类型」不能为空")
        private InputType inputType;

        /**
         * 描述
         */
        private String desc;

    }
}
