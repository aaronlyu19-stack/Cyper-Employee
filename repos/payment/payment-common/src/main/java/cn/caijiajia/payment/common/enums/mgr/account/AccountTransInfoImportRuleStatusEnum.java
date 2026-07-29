package cn.caijiajia.payment.common.enums.mgr.account;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * 账户交易明细导入规则状态
 */
@Getter
public enum AccountTransInfoImportRuleStatusEnum {

    INIT("INIT", "初始化"),
    ENABLE("ENABLE", "启用"),
    DISABLE("DISABLE", "禁用"),
    APPROVING("APPROVING", "审批中"),
    REJECTED("REJECTED", "审批拒绝"),
    APPROVED("APPROVED", "审批通过"),
    ;
    private String code;
    private String desc;

    AccountTransInfoImportRuleStatusEnum(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static AccountTransInfoImportRuleStatusEnum getByCode(String code) {
        for (AccountTransInfoImportRuleStatusEnum accountTransInfoImportRuleStatusEnum : AccountTransInfoImportRuleStatusEnum.values()) {
            if (accountTransInfoImportRuleStatusEnum.getCode().equals(code)) {
                return accountTransInfoImportRuleStatusEnum;
            }
        }
        return null;
    }

    /**
     * 当前状态枚举是否为审批状态
     *
     * @param accountTransInfoImportRuleStatusEnum
     * @return true:审批状态，false:非审批状态
     */
    public static boolean approvalProcessStatus(AccountTransInfoImportRuleStatusEnum accountTransInfoImportRuleStatusEnum) {
        // 审批状态
        List<AccountTransInfoImportRuleStatusEnum> approvalProcessStatusList = Arrays.asList(APPROVING, REJECTED, APPROVED);
        if (approvalProcessStatusList.contains(accountTransInfoImportRuleStatusEnum)) {
            return true;
        }
        return false;
    }
}
