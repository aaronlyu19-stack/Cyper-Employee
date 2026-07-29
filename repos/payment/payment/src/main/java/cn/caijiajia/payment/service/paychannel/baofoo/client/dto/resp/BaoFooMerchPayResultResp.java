package cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp;

import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.base.BaoFooBaseMerchPayResp;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @author liMingLiang
 * @date 2019/12/31
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class BaoFooMerchPayResultResp extends BaoFooBaseMerchPayResp {

    /**
     * 交易手续费
     */
    private String transFee;

    /**
     * 订单交易处理状态
     * <p>
     * 0：转账中
     * 1：转账成功
     * -1：转账失败
     * 2：转账退款
     */
    private Integer state;

    /**
     * 收款方宝付会员号（宝付账户交易返回）
     */
    private String toMemberId;
}
