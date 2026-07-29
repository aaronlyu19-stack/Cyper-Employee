package cn.caijiajia.payment.domain.bo.merchpay;

import lombok.Getter;
import lombok.Setter;

/**
 * 代付交易付款人信息
 */
@Setter
@Getter
public class MerchPayPayInfo {

    /**
     * 付款账号
     */
    private String payAccountNo;

    /**
     * 付方账号户名
     */
    private String payAccName;

    /**
     * 渠道付款账号code
     * cn.caijiajia.payment.service.paychannel.baidupay.BaiduFullCardPayImpl#baiduConfigAdapter
     * todo-gzz: error 待完善
     */
    private String thirdPartyChannelPayBankNoCodeFullParam;

    /**
     * 付方开户地区代码
     */
    private String payDbtbbk;

    /**
     * 付方银行编码
     */
    private String payBankCode;

    /**
     * 付方银行全称
     */
    private String payBankFullName;

}
