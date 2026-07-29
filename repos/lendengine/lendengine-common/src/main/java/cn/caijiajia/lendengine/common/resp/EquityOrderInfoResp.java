package cn.caijiajia.lendengine.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 权益订单信息查询返回
 *
 * @author: 黄昊
 * @date: 2025/8/13 3:25 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EquityOrderInfoResp {

    /**
     * 借款流水号
     */
    private String bizSerial;

    /**
     * 借款金额
     */
    private Integer lendAmount;

    /**
     * 期数
     */
    private Integer stage;

    /**
     * 还款方式
     */
    private String repayMethod;

    /**
     * 借款卡id
     */
    private String lendCardId;

    /**
     * 资金包id
     */
    private String assetId;

    /**
     * 资方bank
     */
    private String assetBank;

    /**
     * 真实放款利率 （轻资产没有）
     */
    private BigDecimal lendFeeRate;

    /**
     * 客户年化利率 （轻资产没有）
     */
    private BigDecimal customerIrr;

    /**
     * 还款计划信息
     */
    private RepayPlan repayPlan;

    /**
     * 当前借款订单的账户类型
     */
    private String accountType;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayPlan {

        /**
         * 首期还款日
         */
        private Date firstRepayDate;

        /**
         * 首期还款金额
         */
        private Integer firstRepayAmt;
    }


}
