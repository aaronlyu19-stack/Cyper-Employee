package cn.caijiajia.payment.domain.bo.userpay.app;

import lombok.Data;

/**
 * Created by zhangrong on 17/4/10.
 */
@Data
public class WeiXinPayResult {
    private String orderId;
    private String merchantId;
    private Integer payPrice;
    private String openId;
    private String payTime;

}
