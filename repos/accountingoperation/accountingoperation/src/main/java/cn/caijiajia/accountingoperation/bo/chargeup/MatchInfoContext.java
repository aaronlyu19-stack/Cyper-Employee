package cn.caijiajia.accountingoperation.bo.chargeup;

import lombok.Getter;
import lombok.Setter;


/**
 * 订单匹配信息上下文
 * @author xiayu
 */
@Getter
@Setter
public class MatchInfoContext {

    /**
     * 扣款优先级
     */
    private int sequence;


    /**
     * 改组合需要的还款金额
     */
    private int repayAmount;

    /**
     * 剩余要匹配流水的金额
     */
    private int repayAmountLast;

    /**
     * 累计匹配流水成功的金额
     */
    private int realTotalAmount;

}
