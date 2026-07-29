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
public class AllInChinaPayCreditCardRepayBindDebitCardResultResp extends AllInPayBaseResp {

    /**
     * 开通结果
     * <p>
     * 03：开通中
     * 04：卡通失败
     * 05：异常
     * 06：开通成功
     */
    private String bindResult;

    /**
     * 开通结果描述信息
     */
    private String bindResultDesc;
}
