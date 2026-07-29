package cn.caijiajia.fundcore.service.fundcore.repay.message.xwbank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 新网银行批扣期次明细
 *
 * @author liuchenglong
 * @date 2022/06/29/11:22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XwbankBatchDeductStageDetail {


    /**
     * 还款对应期数；
     * 该笔还款对应还款计划的第几期，提前结清时为最后一期且仅有一笔数据，提前部分还本金时期数为0，且仅有一笔数据
     */
    private String tenorNo;
    /**
     * 还款利息
     */
    private String interestAmount;
    /**
     * 逾期罚息
     */
    private String penaltyIntAmount;
    /**
     * 还款总额；
     * 本次还款的总额，包括本金、利息、罚息、费用、平台费用、滞纳金、提前结清手续费等
     */
    private String totalAmount;
    /**
     * 还款本金
     */
    private String principalAmount;
    /**
     * 还款费用
     */
    private String serviceFee;
    /**
     * 还款平台费用
     */
    private String parterFee;
    /**
     * 还款平台罚费
     */
    private String parnerOverPayFee;
    /**
     * 还款提前还款手续费
     */
    private String repayEarlypayFee;
    /**
     * 还款提前结清手续费；
     * 本期次状态 1.未结清 2,已结清 3,已逾期
     */
    private String repayEarlvclrFee;

}
