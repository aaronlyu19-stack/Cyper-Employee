package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.clearing.ClearingFileComponentChangeBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanAmountItemBo;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.analyzer.ClearingHbPlanFileAnalyzer;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;

@Service
@Slf4j
public class ClearingSyncHbPlanHandler extends AbstractClearingPlanSyncHandler {

    @Autowired
    private ClearingHbPlanFileAnalyzer clearingHbPlanFileAnalyzer;
    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public void handle(ClearingSyncComponentBo clearingSyncComponentBo) {

        //  解析文件获取对应应还成分数据
        List<ClearingFileComponentChangeBo> clearingFileComponentChangeBos = clearingHbPlanFileAnalyzer.readFileAndAnalyze(clearingSyncComponentBo);
        clearingFileComponentChangeBos.stream().forEach(handleChangePlan());

    }

    private Consumer<ClearingFileComponentChangeBo> handleChangePlan() {
        return (bo -> {
            String lockKey = "";
            try {
                StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(bo.getStageOrderNo());
                if (stageOrder == null) {
                    log.warn("二清计划更新，未发现次订单,{}", JSON.toJSONString(bo));
                    return;
                }
                lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
                distributedLock.lock(lockKey);
                Date projectEndTime = fundConfigService.getProjectEndTime(stageOrder.getFund(), stageOrder.getAssetId());
                Date nowDate = new Date();
                if (projectEndTime != null && nowDate.compareTo(projectEndTime) >= 0) {
                    String msg = String.format("推送时间%s晚于信托结束时间%s!", DateUtils.dateToString(nowDate, DateStyle.YYYY_M_D_CN), DateUtils.dateToString(projectEndTime, DateStyle.YYYY_M_D_CN));
                    throw new CjjClientException(ErrorResponse.PROJECT_ALREADY_END_ERROR_CODE, msg);
                }

                // 原始还款计划
                RepayPlanItemBo origRepayPlan = checkAndSyncPlan(stageOrder, Integer.parseInt(bo.getStageNo()));
                RepayPlanAmountItemBo amountItemBo = bo.getDueAmountItem();
                RepayPlanItemBo changeItemBo = new RepayPlanItemBo();
                BeanUtils.copyProperties(origRepayPlan, changeItemBo);

                //应还成分
                changeItemBo.setDueInterest(checkOrDefault(amountItemBo.getInterest()));
                changeItemBo.setDuePenalty(checkOrDefault(amountItemBo.getPenalty()));
                changeItemBo.setDueBreachOverdue(checkOrDefault(amountItemBo.getBreachOverdue()));
                changeItemBo.setDueBreachEarlySettle(checkOrDefault(amountItemBo.getBreachEarlySettle()));
                changeItemBo.setDueFee(checkOrDefault(amountItemBo.getFee()));
                changeItemBo.setDueCharge(checkOrDefault(amountItemBo.getCharge()));
                Integer reduAmount = checkOrDefault(amountItemBo.getReduAmount());
                Integer dueReduAmount = checkOrDefault(origRepayPlan.getDueReduAmount());
                changeItemBo.setDueReduAmount(reduAmount == 0 && dueReduAmount > 0 ? dueReduAmount : reduAmount);
                int dueTotalAmount = IntegerMathUtil.minus(IntegerMathUtil.add(changeItemBo.getDuePrincipal(), changeItemBo.getDueBreachOverdue(), changeItemBo.getDueBreachEarlySettle(),
                        changeItemBo.getDueFee(), changeItemBo.getDueCharge(), changeItemBo.getDuePenalty(), changeItemBo.getDueInterest()), changeItemBo.getDueReduAmount());
                changeItemBo.setDueTotalAmount(dueTotalAmount);

                // 更新对应未还信息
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
                changeItemBo.setLastPenaltyDate(LocalDateUtils.localDate2String(LocalDate.now(), DateStyle.YYYY_MM_DD));
                // 检测未变更的还款计划剔除
                if (!checkUnChangeRepayPlan(changeItemBo, origRepayPlan)) {
                    return;
                }

                updateRepayPlan(changeItemBo, origRepayPlan);
            } catch (Exception e) {
                log.warn("二清同步器异常,{}", JSON.toJSONString(bo), e);
            } finally {
                if (StringUtils.isNotEmpty(lockKey)) {
                    distributedLock.unlock(lockKey);
                }
            }
        });
    }

    @Override
    public SyncFileComponentType getComponentType() {
        return SyncFileComponentType.SYNC_HB_PLAN;
    }
}
