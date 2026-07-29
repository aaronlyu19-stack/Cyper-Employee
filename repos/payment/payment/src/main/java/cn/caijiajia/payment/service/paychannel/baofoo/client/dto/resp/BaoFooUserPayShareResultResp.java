package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp;

import cn.caijiajia.payment.common.constant.PayStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019/9/30
 */
@Data
public class BaoFooUserPayShareResultResp {

    /**
     * 扣款状态
     */
    private PayStatus status;

    private String respCode;

    private String respMsg;
}
