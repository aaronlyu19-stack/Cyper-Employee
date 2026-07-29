package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户余额查询
 *
 * @author: wuqingwu
 * @create: 2025/05/21 17:09
 */
@Setter
@Getter
public class AccountBalanceRequest extends BasePayGwRequest {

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
}
