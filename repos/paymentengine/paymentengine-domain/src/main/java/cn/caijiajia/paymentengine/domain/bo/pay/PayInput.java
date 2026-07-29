package cn.caijiajia.paymentengine.domain.bo.pay;

import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import lombok.Data;

/**
 * @author wuxiaoxing
 * @create 2019-02-11 09:50
 */
@Data
public class PayInput {

    private String uid;

    //一次提交流水号，要求唯一
    private String bizSerial;

    //前置交易流水号
    private String frontBizNo;

    //支付类型
    private PayBizTypeCode payBizType;

    //请求来源
    private String requestSource;

    //交易金额，单位分
    private Long amount;

    /**
     * 交易信息,json结构，不同的业务类型结构体会不一样
     * merch_pay cn.caijiajia.payment.common.req.MerchPayReq
     * user_pay cn.caijiajia.payment.common.req.UserPayReq
     */
    private String payInfo;

    //交易扩展信息
    private String extend;

}
