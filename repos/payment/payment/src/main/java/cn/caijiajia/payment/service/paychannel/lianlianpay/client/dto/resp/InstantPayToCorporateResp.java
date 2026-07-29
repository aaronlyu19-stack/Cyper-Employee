package cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.resp;

import cn.caijiajia.payment.common.constant.PayStatus;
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
public class InstantPayToCorporateResp {

    private PayStatus status;

    private boolean needConfirm;
    /**
     * 确认码。 用于确认付款API
     */
    private String confirmCode;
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
