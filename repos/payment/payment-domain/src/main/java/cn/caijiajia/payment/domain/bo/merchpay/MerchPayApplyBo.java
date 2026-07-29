package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.AccountTypeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

/**
 * 代扣申请
 *
 * @date 2021-10-31 16:54
 */
@Setter
@Getter
public class MerchPayApplyBo {

    /**
     * 金额:分
     */
    private long amount;

    /**
     * 交易流水号
     */
    private String thirdPartyMerchSerial;

    /**
     * 支付渠道
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 商户号
     */
    private String thirdPartyMerchId;

    /**
     * 代付交易结果回调地址
     */
    private String notifyUrl;

    /**
     * 代付交易结果回调请求方式:GET POST
     */
    private String notifyMethod;

    /**
     * 收款方账户信息------------------------------------------------begin
     */
    /**
     * 收款人账户类型: 对公，对私
     */
    private AccountTypeEnum payeeAccountType;

    /**
     * 收款方账户名
     */
    private String payeeBankUserName;

    /**
     * 收款方账号
     */
    private String payeeBankNo;

    /**
     * 收款方账号银行名称 - 渠道方银行名称
     */
    private String payeeBankName;

    /**
     * 收款方账号银行code- 渠道方银行code
     */
    private String payeeBankCode;

    /**
     * 收款银行名称 - 数禾体系银行名称
     */
    private String bankName;

    /**
     * 收款账户银行备注，该备注会上送至对应收款行展示
     */
    private String payeeBankRemark;
    /**
     * 收款方账户信息------------------------------------------------end
     */


    /**
     * 付款方账户信息------------------------------------------------begin
     */
    /**
     * 付款银行账号
     */
    private String payorBankNo;

    /**
     * 代扣银行编码
     */
    private String payorBankNoCode;
    /**
     * 付款方账户信息------------------------------------------------end
     */

}
