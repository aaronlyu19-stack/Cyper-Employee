package cn.caijiajia.channelcore.openapi.constant.htjr;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 额度使用状态
 * @author wuxiaoxing
 * @date 2024/8/14 10:37
 */
@Getter
@AllArgsConstructor
public enum HtjrLimitUseErrStatus {
    APPLYING_ERR("存在审核中借款单"),
    LENDING_ERR("存在放款中借款单"),
    OVERDUE_ERR("存在逾期订单不可借款"),
    LIMIT_ERR("可用额度不足不可借款"),
    PAYING_ERR("有在贷单不可借款"),
    OTHER_ERR("其他原因");

    private String desc;
}
