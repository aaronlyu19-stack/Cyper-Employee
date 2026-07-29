package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Data;

/**
 * 二次开户请求
 *
 * @author: wuqingwu
 * @create: 2025/05/19 13:51
 */
@Data
public class SecondOpenAccountRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;


    /**
     * 原渠道账户号
     */
    private String channelAccountNo;

    /**
     * 原渠道会员号
     */
    private String channelMemberNo;


}
