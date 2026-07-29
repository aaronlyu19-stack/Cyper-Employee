package cn.caijiajia.fundcore.service.reconv2.joiner;

import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.reconv2.FundCoreRepayReconContext;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundrecon.bo.reconv2.RepayReconBo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author MJC
 * @create 2022/9/2
 * @desc 没有金额成分，还款对账 拼接器
 **/
@Slf4j
@Service
public class NotAmountItemRepayReconJoiner extends AbstractRepayReconJoiner {

    @Override
    public void process(RepayReconBo reconBo, StageOrder stageOrder, FundCoreRepayReconContext repayReconContext) {
        RepayPlanItemBo repayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), reconBo.getStageNo());
        Integer transTotalAmount = reconBo.getTransTotalAmount();
        reconBo.setActualRepaidPrincipal(repayPlan.getDuePrincipal());
        Integer balance = IntegerMathUtil.minus(transTotalAmount, repayPlan.getDuePrincipal());
        Integer interest2Balance = IntegerMathUtil.minus(balance, repayPlan.getDueInterest());
        reconBo.setActualRepaidInterest(interest2Balance > 0 ? repayPlan.getDueInterest() : balance);
        if (interest2Balance <= 0) {
            return;
        }
        if (DateUtils.compareDate(repayPlan.getAgreedRepayDate(), reconBo.getTransDate()) > 0) {
            reconBo.setActualRepaidBreachEarlySettle(interest2Balance);
        } else {
            reconBo.setActualRepaidPenalty(interest2Balance);
        }
    }

    @Override
    public boolean support(RepayReconBo reconBo, StageOrder stageOrder) {
        return notAmountItem(reconBo, stageOrder);
    }
}
