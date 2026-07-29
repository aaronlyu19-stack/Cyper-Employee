package cn.caijiajia.payment.service.paychannel.cmbcpay.bo;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-03-07
 */
@Data
public class MerchPayResp implements IBaseResult {

    private Integer code;

    private String message;

    private TransResultStatus result;
}
