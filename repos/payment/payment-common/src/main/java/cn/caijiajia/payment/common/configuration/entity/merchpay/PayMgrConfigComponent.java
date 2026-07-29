package cn.caijiajia.payment.common.configuration.entity.merchpay;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-04-26
 */
@Data
public class PayMgrConfigComponent {

    /**
     * 唯一标识
     */
    private String id;

    /**
     * 合作方「资金方」
     */
    private String assetBank;

    /**
     * 收款账号
     */
    private String merchPayTargetAccountNo;

    /**
     * 收款账户名
     */
    private String merchPayTargetAccountName;

    /**
     * 收款账号银行代码
     */
    private String merchPayTargetAccountBankCode;

    /**
     * 收款账号支付行号，可为空
     */
    private String merchPayTargetAccountUnionBank;

    /**
     * 用途
     */
    private String purpose;
}
