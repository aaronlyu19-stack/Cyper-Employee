package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 账户工单枚举
 *
 * @author: wuqingwu
 * @create: 2025/08/19 16:06
 */
@Getter
public enum AccountBPMKeyEnum {
    OPEN_ACCOUNT("bpm_account_open_process", "开户流程"),
    ENABLED_ACCOUNT("bpm_account_status_process", "账户启用/禁用流程"),
    MODIFY_ACCOUNT("bpm_account_edit_process", "账户修改流程"),
    ;

    private String processKey;
    private String issue;

    AccountBPMKeyEnum(String processKey,String issue) {
        this.processKey = processKey;
        this.issue = issue;
    }

}
