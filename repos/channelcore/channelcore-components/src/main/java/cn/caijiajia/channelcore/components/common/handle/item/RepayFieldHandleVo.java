package cn.caijiajia.channelcore.components.common.handle.item;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 还款字段处理
 *
 * @author wuxiaoxing
 * @date 2023/5/4 17:08
 */
@Getter
@Setter
public class RepayFieldHandleVo {
    private String channel;
    private String serial;
    private String repayPeriod;
    /**
     * 小赢 还款方式
     * 1:正常还款;
     * 2:提前还款（还所有未还期次）
     */
    private Integer repayType;

    private String status;

    private Integer amount;

    private Integer successAmount;

    /**
     * 还款分期
     */
    private List<Integer> repayStages;

    /**
     * 还款模式
     */
    private String repayMode;

    // 担保费
    private Integer guaranteeFee;
    // 费用key
    private String feeKey;
}
