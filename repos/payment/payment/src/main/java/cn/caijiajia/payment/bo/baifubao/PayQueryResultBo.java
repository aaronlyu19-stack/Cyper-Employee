package cn.caijiajia.payment.bo.baifubao;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@XStreamAlias("response")
public class PayQueryResultBo {

    //表示查询的错误码
    @XStreamAlias("query_status")
    private Integer queryStatus;

    //百度钱包商户号
    @XStreamAlias("sp_no")
    private String spNo;

    //订单号
    @XStreamAlias("order_no")
    private String orderNo;

    //百度钱包交易号
    @XStreamAlias("bfb_order_no")
    private String bfbOrderNo;

    //百度钱包交易创建时间
    @XStreamAlias("bfb_order_create_time")
    private String bfbOrderCreateTime;

    //支付时间
    @XStreamAlias("pay_time")
    private String payTime;

    //支付类型
    @XStreamAlias("pay_type")
    private String payType;

    @XStreamAlias("paytype_info")
    private String payTypeInfo;

    //用于支付的银行编号
    @XStreamAlias("bank_no")
    private String bankNo;

    //商品的名称
    @XStreamAlias("goods_name")
    private String goodsName;

    //商品单价，以分为单位
    @XStreamAlias("unit_amount")
    private Integer unitAmount;

    //商品数量
    @XStreamAlias("unit_count")
    private Integer unitCount;

    //运费，以分为单位
    @XStreamAlias("transport_amount")
    private Integer transportAmount;

    //总金额，以分为单位
    @XStreamAlias("total_amount")
    private Integer totalAmount;

    //交易现金金额，以分为单位
    @XStreamAlias("cash_amount")
    private Integer cashAmount;

    //手续费，以分为单位
    @XStreamAlias("fee_amount")
    private Integer feeAmount;

    //买家在商户网站的用户名
    @XStreamAlias("buyer_sp_username")
    private String buyerSpUsername;

    //币种
    private Integer currency;

    //支付结果代码
    @XStreamAlias("pay_result")
    private Integer payResult;

    //签名结果
    private String sign;

    //签名方法
    @XStreamAlias("sign_method")
    private String signMethod;

    /**
     * 交易错误码，非负整数，交易存在时才会有
     */
    @XStreamAlias("pay_errno")
    private Integer payErrno;

    /**
     * 交易错误描述
     */
    @XStreamAlias("pay_errmsg")
    private String payErrmsg;

}
