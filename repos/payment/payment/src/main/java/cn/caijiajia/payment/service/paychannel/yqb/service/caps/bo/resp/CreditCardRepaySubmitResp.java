package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 信用卡还款交易结果
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRepaySubmitResp {
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应描述
     */
    private String respMsg;
    /**
     * 还款单号，平安付的还款业务流水号
     */
    private String orderNo;
    /**
     * 还款发起时间
     */
    private String orderTime;
}
