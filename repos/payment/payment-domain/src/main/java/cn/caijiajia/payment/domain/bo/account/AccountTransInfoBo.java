package cn.caijiajia.payment.domain.bo.account;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountTransInfoBo {

    /**
     * 银行流水号
     */
    private String bankSerialNumber;

    /**
     * 交易流水号
     */
    private String transactionSerialNumber;

    /**
     * 银行交易日期
     */
    private Date bankTransactionDate;

    /**
     * 起息日
     */
    private Date valueDate;

    /**
     * 借贷类型
     */
    private LoanTypeEnum loanType;

    /**
     * 发生额
     */
    private long incurredAmount;

    /**
     * 交易后余额
     */
    private long accountBalance;

    /**
     * 用途
     */
    private String purpose;

    /**
     * 摘要
     */
    private String digest;

    /**
     * 对方账号
     */
    private String oppositeAccount;

    /**
     * 对方户名
     */
    private String oppositeName;

    /**
     * 对方开户行
     */
    private String oppositeOpeningBank;

    /**
     * 交易代码
     */
    private String transactionCode;

    private CurrencyEnum currency;

    private String checkCode;

    /**
     * 扩展信息
     */
    private ExtJson extJson;


    /**
     * 扩展信息
     */
    @Data
    public static class ExtJson {

        /**
         * 担保方
         */
        private String guarantor;

        /**
         * 资金方
         */
        private String funder;

        /**
         * 担保模式
         */
        private String guaranteeMode;

        /**
         * 预存款类型
         */
        private String preDepositType;

        /**
         * 认领段
         */
        private String claimCode;

    }

}
