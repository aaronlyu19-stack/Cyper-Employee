package cn.caijiajia.payment.domain.bo.account;

import cn.caijiajia.payment.common.enums.CurrencyEnum;
import cn.caijiajia.payment.common.enums.LoanTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountElectronicBillInfoBo {

    /**
     * 银行流水号
     */
    private String bankSerialNumber;

    /**
     * 银行交易日期
     */
    private Date bankTransactionDate;

    /**
     * 借贷类型
     */
    private LoanTypeEnum loanType;

    /**
     * 发生额
     */
    private long incurredAmount;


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
     * 校验码
     */
    private String checkCode;

    /**
     * 回单编号
     */
    private String printInstanceNumber;

    /**
     * 业务参考号
     */
    private String settleBusinessReferenceCode;

    /**
     * 回单文件下载地址
     */
    private String bucketFileUrl;

    /**
     * 回单文件名称
     */
    private String bucketFileName;
    /**
     * 币种
     */
    private CurrencyEnum currency;

}
