package cn.caijiajia.channelcore.openapi.entity.ksqb;

import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbCreditContractState;
import cn.caijiajia.channelcore.openapi.constant.ksqb.KsqbRateType;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 快手借款提交响应
 *
 * @author wuxiaoxing
 * @date 2024/5/10 17:46
 */
@Data
@Accessors(chain = true)
public class KsqbCreditLimittResponse {
    /**
     * 响应码，参考“通用接口响应码sheet”
     */
    private String code;
    /**
     * 响应描述
     */
    private String msg;

    /**
     * 授信合同状态
     *
     * @see KsqbCreditContractState
     */
    @JSONField(name = "credit_contract_state")
    private String creditContractState;

    /**
     * 授信总额度（分）
     */
    @JSONField(name = "credit_limit_fen")
    private Long creditLimitFen;

    /**
     * 剩余可用额度（分）
     */
    @JSONField(name = "remain_limit_fen")
    private Long remainLimitFen;

    /**
     * 利率
     */
    @JSONField(name = "rate_list")
    private List<RateInfo> rateList;

    /**
     * 借款申请限制
     */
    @JSONField(name = "loan_apply_limit")
    private List<LoanApplyLimitInfo> loanApplyLimit;

    /**
     * 额度失效时间	时间戳（毫秒）
     */
    @JSONField(name = "expire_time")
    private Long expireTime;

    /**
     * 额度解冻时间，冻结状态时返回
     */
    @JSONField(name = "unfrozen_time")
    private Long unfrozenTime;

    /**
     * 额度不可用原因
     */
    @JSONField(name = "limit_disable_reason")
    private String limitDisableReason;

    /**
     * 利率
     */
    @Data
    public static class RateInfo {

        /**
         * 利率类型
         *
         * @see KsqbRateType
         */
        @JSONField(name = "loan_rate_type")
        private String loanRateType;


        /**
         * 利率值
         */
        @JSONField(name = "loan_rate")
        private String loanRate;
    }

    /**
     * 借款申请限制
     */
    @Data
    public static class LoanApplyLimitInfo {

        /**
         * 最小借款申请金额
         */
        @JSONField(name = "min_loan_apply_fen")
        private Long minLoanApplyFen;

        /**
         * 最大借款申请金额
         */
        @JSONField(name = "max_loan_apply_fen")
        private Long maxLoanApplyFen;

        /**
         * 借款申请金额间隔
         */
        @JSONField(name = "loan_apply_fen_step")
        private Long loanApplyFenStep;

        /**
         * 可申请期数
         */
        @JSONField(name = "loan_period_limit")
        private List<Integer> loanPeriodLimit;
    }
}
