package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.Indicator;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;
import java.util.stream.Collectors;

/**
 * <pre>
 * 还款订单业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
public class RepayLoanBO {
    /**
     * 还款回灌
     */
    private Indicator recharge  = Indicator.N;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 还款分期信息
     */
    private List<RepayTermBO> repayTermList;

    /**
     * 回灌的明细
     */
    private List<RepayTermRechargeBO> repayTermRechargeList;

    public List<Integer> repayTermNos(){
        return repayTermList.stream().map(RepayTermBO::getTermNo).collect(Collectors.toList());
    }



}
