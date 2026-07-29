package cn.caijiajia.channelcore.openapi.constant.xykd;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author wuxiaoxing
 * @date 2023/6/15 15:30
 */
@Getter
@AllArgsConstructor
public enum RepayType {
    MANUAL_REPAY(1, "线上还款"),
    OFFLINE_REPAY(2, "线下还款"),
    AUTO_DEDUCT(3, "批扣还款"),
    ;
    private Integer code;
    private String msg;
}
