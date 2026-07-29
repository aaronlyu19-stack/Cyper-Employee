package cn.caijiajia.payment.common.resp.paymgr.corporatemerchpay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CorporeteMerchPayComponentVo {

    /**
     * 唯一标识
     */
    private String id;

    /**
     * 合作方「资金方」
     */
    private String assetBank;

    /**
     * 业务编码
     */
    private String bizCode;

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
