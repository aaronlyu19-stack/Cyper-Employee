package cn.caijiajia.channelcore.difference.skzx.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 360权益还款计划状态
 *
 * @author liuchenglong
 * @date 2025-08-12 15:01
 */
@Getter
@AllArgsConstructor
public enum SkzxEquityPlanStatus {
    /**
     * 映射权益订单开通中
     */
    UN_SETTLE("0", "未结清"),
    SETTLE("2", "结清"),
    ;

    /**
     * 状态
     */
    private final String status;

    /**
     * 描述
     */
    private final String desc;
}
