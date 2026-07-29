package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @desc ：还款还款计划
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixRestoreRepayPlanFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private DistributedLock distributedLock;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {

        CommFixRepayPlanReq bizData = context.getBizData();
        String stageOrderNo = bizData.getStageOrderNo();
        int stageNo = Integer.parseInt(bizData.getStageNo());
        String lockKey = ClearingCommonHelper.lockKey(bizData.getBank(), stageOrderNo);
        try {
            distributedLock.lock(lockKey);

            RepayPlanItemBo oldItemBo = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
            RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
            BeanUtils.copyProperties(oldItemBo, changeItemBo);
            if (changeItemBo == null) {
                log.warn("FixRestoreRepayPlanFixer,查询失败，bizData:{}", JSONObject.toJSONString(bizData));
                return;
            }
            changeItemBo.setDuePrincipal(changeItemBo.getOrigDuePrincipal());
            changeItemBo.setDueInterest(changeItemBo.getOrigDueInterest());
            changeItemBo.setDuePenalty(0);
            changeItemBo.setDueCharge(0);
            changeItemBo.setDueBreachOverdue(0);
            changeItemBo.setDueBreachEarlySettle(0);
            changeItemBo.setDueReduAmount(0);
            changeItemBo.setDueFee(0);
            changeItemBo.setDueTotalAmount(IntegerMathUtil.add(changeItemBo.getDuePrincipal(), changeItemBo.getDueInterest()));

            // 实结
            changeItemBo.setActualRepaidPrincipal(0);
            changeItemBo.setActualRepaidInterest(0);
            changeItemBo.setActualRepaidPenalty(0);
            changeItemBo.setActualRepaidCharge(0);
            changeItemBo.setActualRepaidBreachOverdue(0);
            changeItemBo.setActualRepaidBreachEarlySettle(0);
            changeItemBo.setActualRepaidFee(0);
            changeItemBo.setActualRepaidTotalAmount(0);
            // 更新对应未还信息
            changeItemBo.setUnpaidPrincipal(IntegerMathUtil.minus(changeItemBo.getDuePrincipal(), changeItemBo.getActualRepaidPrincipal()));
            changeItemBo.setUnpaidInterest(IntegerMathUtil.minus(changeItemBo.getDueInterest(), changeItemBo.getActualRepaidInterest()));
            changeItemBo.setUnpaidPenalty(IntegerMathUtil.minus(changeItemBo.getDuePenalty(), changeItemBo.getActualRepaidPenalty()));
            changeItemBo.setUnpaidBreachOverdue(IntegerMathUtil.minus(changeItemBo.getDueBreachOverdue(), changeItemBo.getActualRepaidBreachOverdue()));
            changeItemBo.setUnpaidBreachEarlySettle(IntegerMathUtil.minus(changeItemBo.getDueBreachEarlySettle(), changeItemBo.getActualRepaidBreachEarlySettle()));
            changeItemBo.setUnpaidFee(IntegerMathUtil.minus(changeItemBo.getDueFee(), changeItemBo.getActualRepaidFee()));
            changeItemBo.setUnpaidCharge(IntegerMathUtil.minus(changeItemBo.getDueCharge(), changeItemBo.getActualRepaidCharge()));
            changeItemBo.setUnpaidReduAmount(changeItemBo.getDueReduAmount());
            int unpaidTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getUnpaidPrincipal(), changeItemBo.getUnpaidPenalty(), changeItemBo.getUnpaidInterest(), changeItemBo.getUnpaidBreachOverdue(),
                    changeItemBo.getUnpaidBreachEarlySettle(), changeItemBo.getUnpaidFee(), changeItemBo.getUnpaidCharge()), changeItemBo.getDueReduAmount());
            changeItemBo.setUnpaidTotalAmount(unpaidTotalAmount);
            
            clearingRepayRepository.updateRepayPlanByDueAdjust2NotSelective(changeItemBo, oldItemBo);

        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        } finally {
            distributedLock.unlock(lockKey);
        }

    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_RESTORE_PLAN.equals(context.getFixRepayPlanScene());
    }
}
