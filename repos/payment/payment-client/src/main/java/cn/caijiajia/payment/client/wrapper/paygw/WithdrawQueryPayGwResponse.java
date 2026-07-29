package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 提现结果查询
 */
@Setter
@Getter
public class WithdrawQueryPayGwResponse extends BaseTransResultResponse implements IBaseResult {
}
