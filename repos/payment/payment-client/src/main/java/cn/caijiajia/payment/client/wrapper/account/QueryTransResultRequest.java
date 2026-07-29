package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.paygw.BasePayGwRequest;
import lombok.Getter;
import lombok.Setter;

/**
 * 查询交易结果
 *
 * @author: wuqingwu
 * @create: 2025/05/22 16:03
 */
@Setter
@Getter
public class QueryTransResultRequest extends BasePayGwRequest {

    /**
     * 请求流水号 商户编号（8位）+交易发起系统交易日期时间（14位）+交易发起方系统流水号（10位）
     */
    private String outBizSerial;
    /**
     * 原始请求流水号
     */
    private String origBizSerial;

    /**
     * 商户号
     */
    private String merchantId;
}
