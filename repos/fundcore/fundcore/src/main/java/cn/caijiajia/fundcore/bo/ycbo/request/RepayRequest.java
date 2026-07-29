package cn.caijiajia.fundcore.bo.ycbo.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @Description: 还款请求入参
 * @Author: zhanghua
 * @CreateDate: 2019/5/10 10:27 AM
 * @UpdateUser: zhanghua
 * @UpdateDate: 2019/5/10 10:27 AM
 * @UpdateRemark:
 * @Version: 1.0
 */

public class RepayRequest extends BaseRequest<RepayRequest.CreditRepayReqBo> {


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class CreditRepayReqBo {
        /**
         * 交易流水号
         */
        private String tradeFlowNo;
        /**
         * 进件渠道
         */
        private String channel;
        /**
         * 证件类型
         */
        private String certType;
        /**
         * 证件号码
         */
        private String certNo;
        /**
         * 借据编号
         */
        private String loanNo;
        /**
         * 还款类型
         * 1-本方收款
         * 3-合作方代收（入本方账号）
         * 5-合作方代收（入对方账号）
         */
        private String repayType;
        /**
         * 还款期数
         */
        private String repayTerm;
        /**
         * 还款金额
         */
        private BigDecimal amount;
        /**
         * 本金
         */
        private BigDecimal principal;
        /**
         * 利息
         */
        private BigDecimal interest;
        /**
         * 罚息
         */
        private BigDecimal penaltyInterest;
        /**
         * 复利
         */
        private BigDecimal compoundInterest;
        /**
         * 费用
         */
        private BigDecimal fee;

        /**
         * 利息减免
         */
        private BigDecimal interestDeduction;
        /**
         * 手机号
         * 对应银行预留手机号，还款类型为1的时候必输
         */
        private String cellPhone;
        /**
         * 还款账号
         */
        private String repayAccountNo;
        /**
         * 还款账号开户名
         */
        private String repayAccountName;
        /**
         * 还款账号总行号
         */
        private String repayAccountBankNo;
        /**
         * 还款账号账号类型
         */
        private String repayAccountType;
        /**
         * 还款账号-支行名称
         */
        private String repayBranchName;
        /**
         * 还款账号-城市代码
         */
        private String repayBankCityNo;
        /**
         * 还款模式
         */
        private String repayModeCode;
    }

}
