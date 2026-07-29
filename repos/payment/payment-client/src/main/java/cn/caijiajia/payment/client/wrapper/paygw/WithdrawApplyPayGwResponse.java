package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 代付申请
 */
@Setter
@Getter
public class WithdrawApplyPayGwResponse extends BaseTransResultResponse implements IBaseResult {
}
