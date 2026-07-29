package cn.caijiajia.repayengine.common.msg;

import cn.caijiajia.repayengine.common.enums.PayType;
import lombok.Data;

/**
 * @author liMingLiang
 * @date 2018/12/24
 */
@Data
public class PayResultItem {

    /**
     * 支付工具类型
     */
    private PayType payType;

    /**
     * 支付成功的金额
     */
    private Integer successAmount;

    /**
     * 支付失败的金额
     */
    private Integer failureAmount;
    
    /**
     * 消息
     */
    private String message;

    /**
     * 渠道
     */
    private String repayChannel;
    /**
     * 支付凭证号
     * DEBIT_CARD: cardNo
     * WECHAT_PAY: bizSerial
     * OVER_PAY:accountNo
     * AO_OFFLINE_PAY:工单号
     */
    private String payInstrumentNo;
}
