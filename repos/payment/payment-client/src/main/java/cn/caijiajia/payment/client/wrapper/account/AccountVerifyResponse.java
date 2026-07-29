package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户金额验证响应
 *
 * @author: wuqingwu
 * @create: 2025/05/15 17:28
 */
@Setter
@Getter
public class AccountVerifyResponse extends BaseTransResultResponse implements IBaseResult {
}
