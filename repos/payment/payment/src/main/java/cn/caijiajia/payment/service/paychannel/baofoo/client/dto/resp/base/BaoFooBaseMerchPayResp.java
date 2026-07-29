package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.base;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@Data
public class BaoFooBaseMerchPayResp {

    /**
     * 交易状态
     */
    private PayStatus status;

    private String respCode;

    private String respMsg;

    private String backendTradeNo;
}
