package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 代付查询账户余额
 */
@Setter
@Getter
public class MerchPayQueryAccountBalanceGwResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 账户余额
     */
    private Long accountBalance = null;

}
