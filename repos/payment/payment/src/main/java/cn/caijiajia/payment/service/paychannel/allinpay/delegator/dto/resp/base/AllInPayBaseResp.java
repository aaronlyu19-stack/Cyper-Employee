package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base;

import lombok.Data;

/**
 * @author liMingLiang
 * @date 2019-03-26
 */
@Data
public class AllInPayBaseResp {

    private String respCode;

    private String respMsg;

    private Status respStatus;

    public enum Status {
        /**
         * status
         */
        SUCCESS,
        FAILURE,
        PROCESSING
    }
}
