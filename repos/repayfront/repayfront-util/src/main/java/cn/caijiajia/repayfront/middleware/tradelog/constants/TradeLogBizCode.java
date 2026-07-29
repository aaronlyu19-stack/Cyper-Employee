package cn.caijiajia.repayfront.middleware.tradelog.constants;

import lombok.Getter;

/**
 * @author liMingLiang
 * @date 2020/3/11
 */
public enum TradeLogBizCode {

    /**
     * tradeLogBizCode
     */
    AUDIT_POLICY_UPDATE("审批规则配置"),
    AUDIT_POLICY_MAIN_UPDATE("全局审批规则配置"),
    ;

    @Getter
    private String caption;

    TradeLogBizCode(String caption) {
        this.caption = caption;
    }
}
