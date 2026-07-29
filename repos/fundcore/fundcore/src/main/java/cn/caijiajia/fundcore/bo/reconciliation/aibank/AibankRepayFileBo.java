package cn.caijiajia.fundcore.bo.reconciliation.aibank;

import cn.caijiajia.fundcore.annotation.ArrayMappingBean;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by zhanghao on 2019/8/1.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AibankRepayFileBo {
    /**
     * 合作方流水--数禾bizSerial
     */
    @ArrayMappingBean
    private String outerTransactionId;

    /**
     * 合作方借据号--数禾订单号
     */
    @ArrayMappingBean
    private String outerLoanId;

    /**
     * 百信还款订单号
     */
    @ArrayMappingBean
    private String unionOrderId;

    /**
     * 还款发生期数
     */
    @ArrayMappingBean
    private String scheduleNo;

    /**
     * 归还本金(元)
     */
    @ArrayMappingBean
    private String principalRepay;

    /**
     * 归还利息
     */
    @ArrayMappingBean
    private String interestRepay;

    /**
     * 归还罚息
     */
    @ArrayMappingBean
    private String penaltyRepay;

    /**
     * 归还费用
     */
    @ArrayMappingBean
    private String feeRepay;

    /**
     * 归还总金额 = 归还本金 + 归还利息 + 归还罚息 + 归还费用
     */
    @ArrayMappingBean
    private String totalAmt;

    /**
     * 还款渠道(字典项：0-资金方扣款，3-代偿)
     */
    @ArrayMappingBean
    private String paymentChannel;

    /**
     * 还款通知发起方(字典项：0-合作方联机交易还款，1-百信自动批扣)
     */
    @ArrayMappingBean
    private String autoRepayInd;

    /**
     * 交易日期(yyyyMMdd)
     */
    @ArrayMappingBean
    private String transactionDate;

    /**
     * 账务日期(yyyyMMdd)
     */
    @ArrayMappingBean
    private String accountDate;

    /**
     * 交易状态(字典项：0-放款失败，1-放款成功)
     */
    @ArrayMappingBean
    private String status;

}
