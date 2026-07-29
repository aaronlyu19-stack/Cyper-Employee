package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.resp;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/8/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstantPaySubmitInnerResp {
    /**
     * 请求结果代码
     */
    @JSONField(name = "ret_code")
    private String retCode;
    /**
     * 请求结果描述
     */
    @JSONField(name = "ret_msg")
    private String retMsg;
    /**
     * 原请求中商户订单号
     */
    @JSONField(name = "no_order")
    private String bizSerial;
    /**
     * 签名类型
     */
    @JSONField(name = "sign_type")
    private String signType;
    /**
     * 签名
     */
    @JSONField(name = "sign")
    private String sign;
    /**
     * 商户号
     */
    @JSONField(name = "oid_partner")
    private String merchantId;
    /**
     * 渠道订单号
     */
    @JSONField(name = "oid_paybill")
    private String backendOrderNo;
    /**
     * ret_code 为4002, 4003, 4004 时返回，确认码。 用于确认付款API
     */
    @JSONField(name = "confirm_code")
    private String confirmCode;
}
