package cn.sunline.cls.param.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * <pre>
 * 事件平台code
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/9/25
 */
@Getter
@AllArgsConstructor
public enum EventCode {

    /**
     * 用户最大逾期状态
     */
    LOAN_USER_EXCEED("usr_acct_square_overdue"),
    /**
     * 订单还款成功
     */
    LOAN_REPAY_SUCCESS("usr_rpy_coupon_used");

    private final String code;
}
