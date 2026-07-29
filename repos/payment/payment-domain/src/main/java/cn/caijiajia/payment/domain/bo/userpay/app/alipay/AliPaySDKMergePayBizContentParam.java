package cn.caijiajia.payment.domain.bo.userpay.app.alipay;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Getter;
import lombok.Setter;

/**
 * alipay.trade.app.merge.pay(app合并支付接口)
 * https://opendocs.alipay.com/pre-apis/00a6wi
 *
 * @date 2021-09-22 14:46
 */
@Setter
@Getter
public class AliPaySDKMergePayBizContentParam {

    @JSONField(name = "pre_order_no")
    private String preOrderNo;

}
