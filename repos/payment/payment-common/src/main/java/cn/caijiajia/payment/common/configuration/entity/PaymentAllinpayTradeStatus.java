package cn.caijiajia.payment.common.configuration.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * 交易返回响应码
 *
 * Created by Panyuanyuan on 2017/9/11.
 */
public class PaymentAllinpayTradeStatus {

    @Getter
    @Setter
    private String msg;

    @Getter
    @Setter
    private String status;
}
