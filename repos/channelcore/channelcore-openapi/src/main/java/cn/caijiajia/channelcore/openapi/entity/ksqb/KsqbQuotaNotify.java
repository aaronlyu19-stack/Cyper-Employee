package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditContractState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRateType;
import lombok.*;

import java.util.List;

/**
 * 快手额度通知
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class KsqbQuotaNotify {

    /**
     * 还呗授信申请单号
     */
    private String institutionCreditApplyNo;
    /**
     * ksqb授信申请单号
     */
    private String creditApplyNo;

    /**
     * 授信合同状态
     *
     * @see KsqbCreditContractState
     */
    private String creditContractState;

    /**
     * 授信总额度（分）
     */
    private Integer creditLimitFen;

    /**
     * 剩余可用额度（分）
     */
    private Integer remainLimitFen;

    /**
     * 利率
     */
    private List<RateInfo> rateList;

    /**
     * 借款申请限制
     */
    private List<LoanApplyLimitInfo> loanApplyLimit;

    /**
     * 额度失效时间	时间戳（毫秒）
     */
    private String expireTime;

    /**
     * 额度解冻时间，冻结状态时返回
     */
    private Long unfrozenTime;

    /**
     * 额度不可用原因
     */
    private String limitDisableReason;

    /**
     * 利率
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class RateInfo {

        /**
         * 利率类型
         *
         * @see KsqbRateType
         */
        private String loanRateType;


        /**
         * 利率值
         */
        private String loanRate;
    }

    /**
     * 借款申请限制
     */
    @Getter
    @Setter
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class LoanApplyLimitInfo {

        /**
         * 最小借款申请金额
         */
        private Integer minLoanApplyFen;

        /**
         * 最大借款申请金额
         */
        private Integer maxLoanApplyFen;

        /**
         * 借款申请金额间隔
         */
        private Integer loanApplyFenStep;

        /**
         * 可申请期数
         */
        private List<Integer> loanPeriodLimit;
    }
}
