package cn.caijiajia.payment.common.enums;

import lombok.Getter;

/**
 * 指标key
 */
@Getter
public enum MetricsInfoNameEnum {

    MERCH_PAY_CHANNEL_ACCOUNT_INFO_BALANCE("merchPayChannelAccountInfoBalance", "代付渠道账户信息账户余额"),
    MERCH_PAY_CHANNEL_ACCOUNT_INFO_QUERY_STATUS("merchPayChannelAccountInfoQueryStatus", "代付渠道账户信息查询结果"),
    ;


    /**
     * 指标名称
     */
    private String key;

    /**
     * 指标名称描述
     */
    private String desc;

    MetricsInfoNameEnum(String key, String desc) {
        this.key = key;
        this.desc = desc;
    }
}
