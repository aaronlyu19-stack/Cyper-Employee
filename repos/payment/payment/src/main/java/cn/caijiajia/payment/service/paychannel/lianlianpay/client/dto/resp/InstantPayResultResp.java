package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.constants.LlPayInnerStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liMingLiang
 * @date 2019/9/2
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstantPayResultResp {

    private PayStatus status;

    /**
     * 请求结果代码
     */
    private String retCode;

    /**
     * 请求结果描述
     */
    private String retMsg;

    /**
     * 渠道订单号
     */
    private String backendOrderNo;

    /**
     * 原始付款结果
     */
    private LlPayInnerStatus resultPay;

    /**
     * 清算日期
     */
    private String settleDate;

    /**
     * 付款异常备注， 失败的原因
     */
    private String memo;
}
