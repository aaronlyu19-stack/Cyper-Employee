package cn.caijiajia.payment.service.paychannel.yqb.service.caps.bo.resp;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 信用卡还款请求
 *
 * @author liMingLiang
 * @date 2019-01-10
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditCardRepayResultResp {
    /**
     * 响应编码
     */
    private String respCode;
    /**
     * 响应备注
     */
    private String respMsg;
    /**
     * 商户还款流水号
     */
    private String reqSerial;
    /**
     * 还款单号，平安付的还款业务流水号
     */
    private String orderNo;
    /**
     * 还款发起时间
     */
    private Date orderTime;
    /**
     * 订单完成时间
     */
    private Date orderCompleteTime;
    /**
     * 还款状态
     */
    private String orderStatus;
    /**
     * 还款交易码
     */
    private String transCode;
    /**
     * 还款交易描述
     */
    private String transDesc;
    /**
     * 交易金额
     */
    private BigDecimal transAmt;
}
