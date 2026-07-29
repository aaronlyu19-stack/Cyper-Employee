package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp;

import cn.caijiajia.payment.common.constant.PayStatus;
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
public class InstantPayConfirmResp {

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
}
