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
public class InstantPayResultInnerResp {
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
     * 商户订单时间。格式为 YYMMDDHHMMSS， HH以24小时为准，如 20180130161010
     */
    @JSONField(name = "dt_order", format = "yyyyMMddHHmmss")
    private String submitTime;

    /**
     * 原请求中交易金额
     */
    @JSONField(name = "money_order")
    private String amount;

    /**
     * 付款结果， 结果以此字段为准， 详情可参考付款类订单状态说明。
     * APPLY， 付款申请。
     * CHECK， 复核申请。
     * SUCCESS， 成功。
     * PROCESSING，付款处理中。
     * CANCEL，付款退款， 付款成功后，有可能发生退款。
     * FAILURE， 失败 。
     * CLOSED， 付款关闭。
     */
    @JSONField(name = "result_pay")
    private String resultPay;

    /**
     * 清算日期
     */
    @JSONField(name = "settle_date", format = "yyyyMMdd")
    private String settleDate;

    /**
     * 订单描述
     */
    @JSONField(name = "info_order")
    private String infoOrder;

    /**
     * 付款异常备注， 失败的原因
     */
    @JSONField(name = "memo")
    private String memo;
}
