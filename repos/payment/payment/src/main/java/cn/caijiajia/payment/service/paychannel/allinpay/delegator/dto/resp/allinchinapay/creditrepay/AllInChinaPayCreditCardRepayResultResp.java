package cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay;

import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019/12/2
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class AllInChinaPayCreditCardRepayResultResp extends AllInPayBaseResp {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 状态
     * <p>
     * 00|成功 10|处理中 20|失败 90|异常
     */
    private String stat;

    /**
     * 信息
     */
    private String message;

    /**
     * 备注
     */
    private String remark;
}
