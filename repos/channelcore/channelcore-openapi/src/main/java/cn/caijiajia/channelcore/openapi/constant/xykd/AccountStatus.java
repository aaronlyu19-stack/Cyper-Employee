package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 账户额度状态
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/27
 */
@Getter
@AllArgsConstructor
public enum AccountStatus {
    /**
     * 正常
     */
    ACTIVE("正常"),
    /**
     * 审核中
     */
    AUDITING("审核中"),
    /**
     * 拒绝
     */
    REFUSE("拒绝"),
    /**
     * 失效
     */
    EXPIRED("失效"),
    /**
     * 存在审核中借款单
     */
    APPLYING_ERR("存在审核中借款单"),
    /**
     * 存在放款中借款单
     */
    LENDING_ERR("存在放款中借款单"),
    /**
     * 存在逾期订单不可借款
     */
    OVERDUE_ERR("存在逾期订单不可借款"),
    /**
     * 额度不可用
     */
    UNAVAILABLE_ERR("额度不可用"),
    /**
     * 其他原因
     */
    OTHER_ERR("其他原因"),


    ;
    private final String msg;
}
