package cn.caijiajia.payment.client.wrapper.paygw;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 代扣关单结果
 *
 * @date 2021-09-30 11:06
 */
@Setter
@Getter
public class UserPayCloseTradeResponse extends BaseTransResultResponse implements IBaseResult {

}
