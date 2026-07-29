package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户提现响应
 *
 * @author: wuqingwu
 * @create: 2025/05/22 14:53
 */
@Setter
@Getter
public class AccountWithdrawResponse extends BaseTransResultResponse implements IBaseResult {
}
