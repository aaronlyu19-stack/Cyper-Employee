package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户提现
 *
 * @author: wuqingwu
 * @create: 2025/05/22 14:52
 */
@Setter
@Getter
public class AccountWithdrawRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;

    /**
     * 渠道账户号
     */
    private String channelAccountNo;

    /**
     * 渠道会员号
     */
    private String channelMemberNo;


    /**
     * 收款卡号
     */
    private String cardNo;
    /**
     * 收款卡号账户名称
     */
    private String cardName;

    /**
     * 开户行名称
     */
    private String bankName;

    /**
     * 开户行行号
     */
    private String bankBranchCode;

    /**
     * 交易金额
     */
    private Integer amount;
}
