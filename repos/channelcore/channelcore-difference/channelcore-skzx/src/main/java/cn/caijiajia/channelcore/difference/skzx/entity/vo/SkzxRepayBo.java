package cn.caijiajia.channelcore.difference.skzx.entity.vo;

import lombok.Data;

/**
 * @author wuxiaoxing
 * @date 2022/12/19 17:55
 */
@Data
public class SkzxRepayBo {

    private String repayApplyNo;

    private String orderNo;

    /**
     * 实还总额
     * 实扣客户的金额
     * <p>
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer totalAmt=0;

    /**
     * 实还本金
     * 本次还款分配，本金部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer prinAmt=0;

    /**
     * 实还利息
     * 本次还款分配，利息部分
     * repayStatus 成功有值，没有此费 用项则为 0
     * 如有减免金额，该字段为减免后的 金额
     */
    private Integer intAmt=0;

    /**
     * 实还罚息
     * 本次还款分配，罚息部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer ointAmt=0;

    /**
     * 实还手续费
     * 本次还款分配，手续费部分
     * repayStatus 成功有值，没有此费则为 0
     */
    private Integer feeAmt=0;

    /**
     * 实还违约金
     * 本次还款分配，违约金部分
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer lateFeeAmt=0;

    /**
     * 分润金额
     * 分润给智信引擎的金额
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer shareAmt=0;

    /**
     * 担保费
     * 本次还款分配，减免金额
     * repayStatus 成功有值，没有此费 用项则为 0
     */
    private Integer guaranteeAmt=0;
}
