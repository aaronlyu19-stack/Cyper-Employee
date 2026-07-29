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
public class FixDueEqActualRepayPlanFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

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
            RepayPlanItemBo itemBo = repayPlanService.getRepayPlanByOrderNo(stageOrderNo, stageNo);
            if (itemBo == null) {
                log.warn("FixRestoreRepayPlanFixer,查询失败，bizData:{}", JSONObject.toJSONString(bizData));
                return;
            }
            RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
            BeanUtils.copyProperties(itemBo, changeItemBo);
            if (!changeItemBo.getFundStatus().equals(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode()) || Optional.ofNullable(changeItemBo.getActualRepaidTotalAmount()).orElse(0) <= 0) {
                log.warn("FixRestoreRepayPlanFixer,状态异常，bizData:{}", JSONObject.toJSONString(bizData));
                return;
            }
            changeItemBo.setDuePrincipal(changeItemBo.getActualRepaidPrincipal());
            changeItemBo.setDueInterest(changeItemBo.getActualRepaidInterest());
            changeItemBo.setDuePenalty(changeItemBo.getActualRepaidPenalty());
            changeItemBo.setDueCharge(changeItemBo.getActualRepaidCharge());
            changeItemBo.setDueBreachOverdue(changeItemBo.getActualRepaidBreachOverdue());
            changeItemBo.setDueBreachEarlySettle(changeItemBo.getActualRepaidBreachEarlySettle());
            changeItemBo.setDueReduAmount(0);
            changeItemBo.setDueFee(changeItemBo.getActualRepaidFee());
            changeItemBo.setDueTotalAmount(changeItemBo.getActualRepaidTotalAmount());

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

            clearingRepayRepository.updateRepayPlanByDueAdjust(changeItemBo, itemBo);

        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        } finally {
            distributedLock.unlock(lockKey);
        }

    }


    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_DUE_EQ_ACTUAL.equals(context.getFixRepayPlanScene());
    }
}
