package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon.builder;

import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清获对账构建
 **/
@Slf4j
public abstract class AbstractRepayReconBuilder implements ClearingRepayReconBuilder {

    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    protected ClearingCheckHelper clearingCheckHelper;


    protected void buildUnpaidAmount(RepayPlanItemBo repayPlanItemBo) {
        repayPlanItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getActualRepaidPrincipal()));
        repayPlanItemBo.setUnpaidInterest(IntegerMathUtil.minus(repayPlanItemBo.getDueInterest(), repayPlanItemBo.getActualRepaidInterest()));
        repayPlanItemBo.setUnpaidCharge(IntegerMathUtil.minus(repayPlanItemBo.getDueCharge(), repayPlanItemBo.getActualRepaidCharge()));
        repayPlanItemBo.setUnpaidPenalty(IntegerMathUtil.minus(repayPlanItemBo.getDuePenalty(), repayPlanItemBo.getActualRepaidPenalty()));
        repayPlanItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getActualRepaidBreachOverdue()));
        repayPlanItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getActualRepaidBreachEarlySettle()));
        repayPlanItemBo.setUnpaidFee(IntegerMathUtil.minus(repayPlanItemBo.getDueFee(), repayPlanItemBo.getActualRepaidFee()));
        repayPlanItemBo.setUnpaidReduAmount(repayPlanItemBo.getDueReduAmount());
        repayPlanItemBo.setUnpaidTotalAmount(IntegerMathUtil.minus(IntegerMathUtil.add(repayPlanItemBo.getUnpaidPrincipal(), repayPlanItemBo.getUnpaidInterest(), repayPlanItemBo.getUnpaidCharge(),
                repayPlanItemBo.getUnpaidPenalty(), repayPlanItemBo.getUnpaidBreachEarlySettle(), repayPlanItemBo.getUnpaidBreachOverdue(), repayPlanItemBo.getUnpaidFee())
                , repayPlanItemBo.getUnpaidReduAmount()));
    }

    protected void buildDueAmount(RepayPlanItemBo repayPlanItemBo) {
        repayPlanItemBo.setDuePrincipal(repayPlanItemBo.getActualRepaidPrincipal());
        repayPlanItemBo.setDueInterest(repayPlanItemBo.getActualRepaidInterest());
        repayPlanItemBo.setDuePenalty(repayPlanItemBo.getActualRepaidPenalty());
        repayPlanItemBo.setDueBreachOverdue(repayPlanItemBo.getActualRepaidBreachOverdue());
        repayPlanItemBo.setDueBreachEarlySettle(repayPlanItemBo.getActualRepaidBreachEarlySettle());
        repayPlanItemBo.setDueFee(repayPlanItemBo.getActualRepaidFee());
        repayPlanItemBo.setDueCharge(repayPlanItemBo.getActualRepaidCharge());
        int dueTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getDuePrincipal(), repayPlanItemBo.getDueInterest(), repayPlanItemBo.getDuePenalty(),
                repayPlanItemBo.getDueBreachOverdue(), repayPlanItemBo.getDueBreachEarlySettle(), repayPlanItemBo.getDueFee(), repayPlanItemBo.getDueCharge());

        repayPlanItemBo.setDueTotalAmount(dueTotalAmount);
    }

    /**
     * 构建实结金额
     *
     * @param repayPlanItemBo
     * @param repayPlanAmountItem
     */
    protected void buildActualAmount(RepayPlanItemBo repayPlanItemBo, RepayPlanAmountItemBo repayPlanAmountItem) {
        repayPlanItemBo.setActualRepaidPrincipal(check2SetDefault(repayPlanAmountItem.getPrincipal()));
        repayPlanItemBo.setActualRepaidInterest(check2SetDefault(repayPlanAmountItem.getInterest()));
        repayPlanItemBo.setActualRepaidCharge(check2SetDefault(repayPlanAmountItem.getCharge()));
        repayPlanItemBo.setActualRepaidPenalty(check2SetDefault(repayPlanAmountItem.getPenalty()));
        repayPlanItemBo.setActualRepaidBreachOverdue(check2SetDefault(repayPlanAmountItem.getBreachOverdue()));
        repayPlanItemBo.setActualRepaidBreachEarlySettle(check2SetDefault(repayPlanAmountItem.getBreachEarlySettle()));
        repayPlanItemBo.setActualRepaidFee(check2SetDefault(repayPlanAmountItem.getFee()));
        int actualTotalAmount = IntegerMathUtil.add(repayPlanItemBo.getActualRepaidPrincipal(), repayPlanItemBo.getActualRepaidPenalty(), repayPlanItemBo.getActualRepaidInterest(), repayPlanItemBo.getActualRepaidBreachOverdue(),
                repayPlanItemBo.getActualRepaidBreachEarlySettle(), repayPlanItemBo.getActualRepaidFee(), repayPlanItemBo.getActualRepaidCharge());
        repayPlanItemBo.setActualRepaidTotalAmount(actualTotalAmount);
    }

    protected ClearingExtraComponentBo getExtraComponent(RepayPlanItemBo itemBo) {
        return ClearingCommonHelper.getClearingExtraComponentBo(itemBo.getExtraComponent());
    }

    protected Byte setFundStatus(ClearingRepayReconBo clearingRepayReconBo, BuildItemBo buildItemBo) {
        if(clearingRepayReconBo.getFundStatus() != null) {
            return clearingRepayReconBo.getFundStatus().getCode();
        }
        return ClearingRepayPlanStatusEnum.ALL_REPAY.getCode();
    }

    protected int check2SetDefault(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }
}
