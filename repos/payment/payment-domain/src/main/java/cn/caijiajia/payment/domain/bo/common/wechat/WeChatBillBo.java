package cn.caijiajia.payment.domain.bo.common.wechat;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Created by huchaofeng on 2017/5/4.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WeChatBillBo {

    //示例：
    //交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,总金额,企业红包金额,商品名称,商户数据包,手续费,费率
    //`2017-04-11 15:34:08,`wx1d8cef8d079e06ce,`1432244702,`0,`,`4009162001201704116635772298,`WeChat2017-04-11-9,`oVx0-wAi7qzYHUhZP3ZHn9lz_vZM,`APP,`SUCCESS,`CFT,`CNY,`0.01,`0.00,`hb-test,`,`0.00000,`0.20%
    //交易时间,公众账号ID,商户号,子商户号,设备号,微信订单号,商户订单号,用户标识,交易类型,交易状态,付款银行,货币种类,总金额,代金券或立减优惠金额,微信退款单号,商户退款单号,退款金额,代金券或立减优惠退款金额，退款类型，退款状态,商品名称,商户数据包,手续费,费率
    //`2017-06-20 16:29:30,`wx1d8cef8d079e06ce,`1432244702,`0,`,`4010082001201706206557894400,`WeChat2017-06-20-6,`oVx0-wBRWq3vvd5Kuvrn4AyhjACY,`APP,`REFUND,`CFT,`CNY,`0.00,`0.00,`50000003202017062001266637906,`WeChat-refund-2017-06-20-6,`0.01,`0.00,`ORIGINAL,`SUCCESS,`还呗-还款,`,`0.00000,`0.20%
    private String transTime;

    private String appId;

    private String merchantId;

    private String merchantChildrenId;

    private String deviceId;

    private String weChatOrderNo;

    private String bizSerial;

    private String userId;

    private String transType;

    private String transStatus;

    private String paymentBank;

    private String currencyType;

    //单位转化为分
    private Integer totalAmount;

    //单位转化为分
    private Integer redPacketsAmount;

    private String transactionId;

    private String outRefundNo;

    //单位转化为分
    private Integer refundFee;

    private Integer refundFeeOfCoupon;

    private String refundType;

    private String refundStatus;

    private String goodsName;

    private String merchantDataPackets;

    //单位转化为0.0001分
    private Integer fee;

    private String rate;

}
