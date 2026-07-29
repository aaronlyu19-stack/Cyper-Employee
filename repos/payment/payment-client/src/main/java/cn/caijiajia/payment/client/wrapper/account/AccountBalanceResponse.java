package cn.caijiajia.payment.client.wrapper.account;

import cn.caijiajia.payment.client.wrapper.common.BaseTransResultResponse;
import cn.caijiajia.payment.domain.bo.userpay.IBaseResult;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户余额查询
 *
 * @author: wuqingwu
 * @create: 2025/05/21 17:10
 */
@Setter
@Getter
public class AccountBalanceResponse extends BaseTransResultResponse implements IBaseResult {

    /**
     * 账户余额
     */
    private Long accountBalance;
    /**
     * 在途金额
     */
    private Long onWayBalance;
    /**
     * 冻结金额
     */
    private Long frozenBalance;
    /**
     * 可用金额
     */
    private Long availableAmount;
}
