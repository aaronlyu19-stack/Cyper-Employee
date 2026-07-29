package cn.caijiajia.repayfront.audit.constants.auditpolicy;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public interface IAuditPolicyOption {

    /**
     * 枚举值，策略选项编码
     */
    String name();

    /**
     * 选项描述
     */
    String getCaption();

    /**
     * 选项输入类型
     */
    InputType getInputType();

    /**
     * 选项填写注意事项，提示
     */
    String getHint();
}
