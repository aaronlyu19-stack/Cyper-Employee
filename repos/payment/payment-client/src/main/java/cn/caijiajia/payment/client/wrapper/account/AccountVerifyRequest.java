package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 账户金额验证
 *
 * @author: wuqingwu
 * @create: 2025/05/15 17:26
 */
@Setter
@Getter
public class AccountVerifyRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;

    /**
     * 商户号
     */
    private String merchantId;
    /**
     * 金额
     */
    private Integer amount;

    /**
     * 原始请求流水号，企业绑卡开户、或变更绑定卡、或添加绑定卡接口请求的 流水号
     */
    private String origBizSerial;


    /**
     * 原始交易日期  yyyyMMdd
     */
    private Date origTransDate;

}
