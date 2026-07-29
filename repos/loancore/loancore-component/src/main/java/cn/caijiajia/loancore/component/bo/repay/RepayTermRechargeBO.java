package cn.caijiajia.loancore.component.bo.repay;

import cn.caijiajia.loancore.common.type.ComponentAmountType;
import cn.caijiajia.loancore.common.type.TermAmountDefinition;
import cn.caijiajia.loancore.common.type.TermComponentType;
import cn.caijiajia.loancore.component.bo.sync.SyncTermItemBO;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * <pre>
 * 回灌还款分期业务对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/12
 */
@Getter
@Setter
@ToString
public class RepayTermRechargeBO extends SyncTermItemBO {
    /**
     * 还款本金
     */
    @TermAmountDefinition(componentType = TermComponentType.PRINCIPAL, amountType = ComponentAmountType.PAID)
    private Integer repayPrincipal;
    /**
     * 还款利息
     */
    @TermAmountDefinition(componentType = TermComponentType.INTEREST, amountType = ComponentAmountType.PAID)
    private Integer repayInterest;
    /**
     * 还款保费
     */
    @TermAmountDefinition(componentType = TermComponentType.GUARANTEE_FEE, amountType = ComponentAmountType.PAID)
    private Integer repayGuaranteeFee;
    /**
     * 还款罚息
     */
    @TermAmountDefinition(componentType = TermComponentType.PENALTY, amountType = ComponentAmountType.PAID)
    private Integer repayPen;
    /**
     * 还款提前结清手续费
     */
    @TermAmountDefinition(componentType = TermComponentType.ADV_SETTLE_FEE, amountType = ComponentAmountType.PAID)
    private Integer repayPreFee;



    /**
     * 还款金额初始化
     *
     */
    public void initRepay() {
        repayPrincipal = 0;
        repayInterest = 0;
        repayGuaranteeFee = 0;
        repayPen = 0;
        repayPreFee = 0;
    }

    /**
     * 获取所有还款金额详情
     *
     * @return Map 包含每种类型的还款金额
     */
    public Integer getAmounts() {
        return IntegerUtil.sum(repayPrincipal, repayInterest, repayGuaranteeFee, repayPen, repayPreFee);
    }

    /**
     * 构建一个全零的还款对象
     *
     * @param termNo termNo
     * @return RepayTermRechargeBO
     */
    public static RepayTermRechargeBO buildZero(int termNo) {
        RepayTermRechargeBO repayTermRechargeBO = new RepayTermRechargeBO();
        repayTermRechargeBO.setTermNo(termNo);
        repayTermRechargeBO.setPrincipal(0);
        repayTermRechargeBO.setInterest(0);
        repayTermRechargeBO.setGuaranteeFee(0);
        repayTermRechargeBO.setPen(0);
        repayTermRechargeBO.setPreFee(0);
        repayTermRechargeBO.setRepayPrincipal(0);
        repayTermRechargeBO.setRepayInterest(0);
        repayTermRechargeBO.setRepayGuaranteeFee(0);
        repayTermRechargeBO.setRepayPen(0);
        repayTermRechargeBO.setRepayPreFee(0);
        return repayTermRechargeBO;
    }
}
