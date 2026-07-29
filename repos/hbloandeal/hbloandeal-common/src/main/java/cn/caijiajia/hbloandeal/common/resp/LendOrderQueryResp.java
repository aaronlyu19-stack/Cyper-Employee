package cn.caijiajia.hbloandeal.common.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 借款订单查询返回
 *
 * @author: 黄昊
 * @date: 2025/8/13 7:29 PM
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LendOrderQueryResp {

    /**
     * 借款流水号
     */
    private String loanLifeToken;

    /**
     * 当前订单的轻重类型 heavy/light
     */
    private String loanAccountType;

    /**
     * 权益息费减免金额
     */
    private Integer equityReliefFee;

    /**
     * 借款金额
     */
    private LendAmount lendAmount;

    /**
     * 借款期数
     */
    private LendStage lendStage;

    /**
     * 借款利率
     */
    private LendRate lendRate;

    /**
     * 借款银行卡
     */
    private LendCard lendCard;

    /**
     * 放款机构
     */
    private LendInstitution lendInstitution;

    /**
     * 还款计划信息
     */
    private RepayPlan repayPlan;

    /**
     * 还款方式
     */
    private RepayMethod repayMethod;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RepayMethod {

        /**
         * 还款方式code
         */
        private String repayMethodCode;

        /**
         * 还款方式名称
         */
        private String repayMethodName;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendAmount {

        /**
         * 借款金额 分
         */
        private Integer lendAmount;

        /**
         * 转元后的返回（20,000元）
         */
        private String lendAmountStr;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendStage {

        /**
         * 借款期数
         */
        private Integer stage;

    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendRate {

        /**
         * 借款利率
         */
        private BigDecimal lendRate;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendCard {

        /**
         * 借款卡id
         */
        private String cardId;

        /**
         * 借款卡行名称
         */
        private String cardName;

        /**
         * 卡号后四位
         */
        private String shortCardNo;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LendInstitution {

        /**
         * 放款资方
         */
        private String assetBank;

        /**
         * 放款资金包
         */
        private String assetId;

        /**
         * 放款行名称
         */
        private String bankName;
    }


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
