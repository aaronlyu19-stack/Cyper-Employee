package cn.caijiajia.lendengine.constant;

import lombok.Getter;

/**
 * 事件中心枚举
 *
 * @author 刘豪
 * @date 2023/2/23 3:51 PM
 */
@Getter
public enum LeEventSdkEnum {

    /**
     * 借款结果事件
     */
    USR_LOAN("usr_loan", "lendengine.exchange.lendResult"),

    // 订单创建事件
    USR_LOAN_SBM_SUC("usr_loan_sbm_suc", "lendengine.exchange.monitor.createOrder"),

    // 权益hold单开始事件
    EQUITY_HOLD_START("usr_loan_eqt_hd_start", "lendengine.exchange.lendOrderHold"),

    // 权益hold单开始事件
    EQUITY_HOLD_END("usr_loan_eqt_hd_end", "lendengine.exchange.lendOrderHold"),

    // 类型的hold单开始事件
    VIPSHIP_HOLD_START("usr_loan_vipship_hd_start", "lendengine.exchange.lendOrderHold"),

    // 会员hold单开始事件
    VIPSHIP_HOLD_END("usr_loan_vipship_hd_end", "lendengine.exchange.lendOrderHold"),
    ;

    /**
     * 编码
     */
    private final String code;
    /**
     * exchange
     */
    private final String exchange;

    LeEventSdkEnum(String code, String exchange) {
        this.code = code;
        this.exchange = exchange;
    }
}
