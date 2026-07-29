package cn.caijiajia.payment.service.paychannel.cmbcpay.client.dto.resp;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-07-16
 */
@Data
public class BaseResp {

    private TransResultStatus status;

    private String respCode;

    private String respMsg;

    private String reqStatus;

    private String transCode;
}
