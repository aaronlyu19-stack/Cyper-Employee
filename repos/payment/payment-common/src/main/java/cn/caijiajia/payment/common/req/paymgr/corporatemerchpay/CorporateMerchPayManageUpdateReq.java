package cn.caijiajia.payment.common.req.paymgr.corporatemerchpay;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author liMingLiang
 * @date 2019-04-28
 */
@Data
public class CorporateMerchPayManageUpdateReq {

    /**
     * 唯一标识
     */
    @NotBlank(message = "id 不能为空")
    private String id;

    /**
     * 合作方「资金方」
     */
    @NotBlank(message = "合作方「资金方」 不能为空")
    private String assetBank;

    /**
     * 业务编码
     */
    @NotBlank(message = "业务编码 不能为空")
    private String bizCode;

    /**
     * 收款账号
     */
    @NotBlank(message = "收款账号 不能为空")
    private String merchPayTargetAccountNo;

    /**
     * 收款账户名
     */
    @NotBlank(message = "收款账户名 不能为空")
    private String merchPayTargetAccountName;

    /**
     * 收款账号银行代码
     */
    @NotBlank(message = "收款账号银行代码 不能为空")
    private String merchPayTargetAccountBankCode;

    /**
     * 收款账号支付行号，可为空
     */
    private String merchPayTargetAccountUnionBank;

    /**
     * 用途
     */
    private String purpose;

    /**
     * 操作人
     */
    private String operator;
}
