package cn.caijiajia.loancore.component.bo.lend;

import cn.caijiajia.loancore.component.bo.common.TermRechargeBO;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;


/**
 * <pre>
 * 放款请求对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/29
 */
@Getter
@Setter
@ToString
public class LendBO {

    /**
     * 借款对象
     */
    private WithdrawBO withdraw;

    /**
     * 优惠券信息对象
     */
    private CouponBO coupon;

    /**
     * 外部回灌还款计划
     */
    private List<TermRechargeBO> termRechargeList;

}
