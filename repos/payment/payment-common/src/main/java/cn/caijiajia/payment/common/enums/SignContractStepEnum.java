package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 协议签约步骤
 */
@Getter
public enum SignContractStepEnum {
    APPLY("申请"),
    QUERY("查询"),
    SYNC_STATUE("同步签约状态"),
    FIND("根据四要素信息查询签约记录"),
    ;

    /**
     * 步骤描述
     */
    private String desc;

    SignContractStepEnum(String desc) {
        this.desc = desc;
    }
}
