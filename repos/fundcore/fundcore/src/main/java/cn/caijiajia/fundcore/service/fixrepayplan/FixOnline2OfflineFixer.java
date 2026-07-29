package cn.caijiajia.fundcore.service.fixrepayplan;

import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.req.CommFixRepayPlanReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingExtraComponentBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.RepayModeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayPlanStatusEnum;
import cn.caijiajia.fundcore.enums.clearing.FixRepayPlanScene;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @desc ：修复线上转线下
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@Component
public class FixOnline2OfflineFixer implements IRepayPlanFixer<CommFixRepayPlanReq> {

    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private ClearingRepayRepository clearingRepayRepository;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private TransLogService transLogService;

    @Override
    public void fix(FixRepayPlanContext<CommFixRepayPlanReq> context) {
        CommFixRepayPlanReq bizData = context.getBizData();
        String bizSerial = bizData.getStageOrderNo();
        String lockKey = null;
        try {
            TransLog transLog = transLogService.findTransLogByBizSerial(bizSerial);
            if (!TransResultStatus.SUCCESS.name().equals(transLog.getResult())
                    || !TransType.REPAY.name().equals(transLog.getTransType())) {
                return;
            }
            lockKey = ClearingCommonHelper.lockKey(bizData.getBank(), transLog.getStageOrderNo());
            distributedLock.lock(lockKey);
            List<Integer> stageNos = IntStream.rangeClosed(transLog.getBeginStage(), transLog.getEndStage()).boxed().collect(Collectors.toList());
            for (Integer stageNo : stageNos) {

                RepayPlanItemBo itemBo = repayPlanService.getRepayPlanByOrderNo(transLog.getStageOrderNo(), stageNo);

                RepayPlanItemBo backItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(itemBo, backItemBo);
                if (backItemBo == null) {
                    log.warn("FixRestoreRepayPlanFixer,查询失败，bizData:{}", JSONObject.toJSONString(bizData));
                    continue;
                }
                if (!backItemBo.getFundStatus().equals(ClearingRepayPlanStatusEnum.ALL_REPAY.getCode()) || RepayModeEnum.OFFLINE.name().equals(backItemBo.getRepayMode())) {
                    log.warn("FixRestoreRepayPlanFixer,状态异常，bizData:{}", JSONObject.toJSONString(bizData));
                    continue;
                }

                // 实结
                backItemBo.setActualRepaidPrincipal(0);
                backItemBo.setActualRepaidInterest(0);
                backItemBo.setActualRepaidPenalty(0);
                backItemBo.setActualRepaidCharge(0);
                backItemBo.setActualRepaidBreachOverdue(0);
                backItemBo.setActualRepaidBreachEarlySettle(0);
                backItemBo.setActualRepaidFee(0);
                backItemBo.setActualRepaidTotalAmount(0);

                buildUnpaid(backItemBo);

                RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(itemBo, changeItemBo);
                changeItemBo.setRepayMode(RepayModeEnum.OFFLINE.name());

                ClearingExtraComponentBo clearingExtraComponentBo = new ClearingExtraComponentBo();
                clearingExtraComponentBo.setDeductChannel(RepayChannelEnum.PAYMENT.name());
                changeItemBo.setExtraComponent(JSONObject.toJSONString(clearingExtraComponentBo));

                changeItemBo.setActualRepaidPrincipal(itemBo.getActualRepaidPrincipal());
                changeItemBo.setActualRepaidInterest(itemBo.getActualRepaidInterest());
                changeItemBo.setActualRepaidPenalty(itemBo.getActualRepaidPenalty());
                changeItemBo.setActualRepaidCharge(itemBo.getActualRepaidCharge());
                changeItemBo.setActualRepaidBreachOverdue(itemBo.getActualRepaidBreachOverdue());
                changeItemBo.setActualRepaidBreachEarlySettle(itemBo.getActualRepaidBreachEarlySettle());
                changeItemBo.setActualRepaidFee(itemBo.getActualRepaidFee());
                changeItemBo.setActualRepaidTotalAmount(itemBo.getActualRepaidTotalAmount());
                buildUnpaid(changeItemBo);
                clearingRepayRepository.fixBackSnapshot2Record(changeItemBo, itemBo,backItemBo);
            }
            transLogService.updateTransLogFailByBizSerials(Arrays.asList(transLog.getBizSerial()), "资方扣款异常");
        } catch (Exception e) {
            log.warn("FixRestoreRepayPlanFixer,异常,bizData:{}", JSONObject.toJSONString(bizData), e);
        } finally {
            if (lockKey != null) {
                distributedLock.unlock(lockKey);
            }
        }

    }

    private void buildUnpaid(RepayPlanItemBo changeItemBo) {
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
    }

    @Override
    public boolean support(FixRepayPlanContext context) {
        return FixRepayPlanScene.FIX_ONLINE_2_OFFLINE.equals(context.getFixRepayPlanScene());
    }
}
