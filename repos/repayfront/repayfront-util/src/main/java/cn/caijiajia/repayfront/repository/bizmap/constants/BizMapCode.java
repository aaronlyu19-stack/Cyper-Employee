package cn.caijiajia.repayfront.repository.bizmap.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/2/26
 */
public enum BizMapCode {

    /**
     * bizMapCode
     */
    UID_WHITE_LIST("uidWhiteList", "UID白名单"),
    ALIPAY_UID_WHITE_LIST("aliPayUidWhiteList", "支付宝支付UID白名单"),
    AUDIT_POLICY_MAIN("auditPolicyMain", "全局审核策略"),
    AUDIT_POLICY_UPDATE("auditPolicyUpdate", "审核策略更新"),
    ;

    @Getter
    private String mapKey;

    @Getter
    private String caption;

    BizMapCode(String mapKey, String caption) {
        this.mapKey = mapKey;
        this.caption = caption;
    }
}
