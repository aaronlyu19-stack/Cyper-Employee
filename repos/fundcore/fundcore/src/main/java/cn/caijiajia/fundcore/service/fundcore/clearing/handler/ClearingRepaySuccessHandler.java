package cn.caijiajia.fundcore.service.fundcore.clearing.handler;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.clearing.TransLogCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilder;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.builder.ClearingRepaySuccessBuilderFactory;
import cn.caijiajia.fundcore.service.fundcore.clearing.repaysuccess.processor.ClearingRepaySuccessProcessorFactory;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 还款成功流程处理类
 **/
@Slf4j
@Component
public class ClearingRepaySuccessHandler extends AbstractClearingRepayHandler<ClearingRepaySuccessContext> {

    @Autowired
    private ClearingRepaySuccessBuilderFactory clearingRepaySuccessBuilderFactory;

    @Autowired
    private ClearingRepaySuccessProcessorFactory clearingRepaySuccessProcessorFactory;

    /**
     * 还款成功 二清还款计划变更相关信息
     *
     * @param repaySuccessContext
     */
    @Override
    public void handle(ClearingRepaySuccessContext repaySuccessContext) {
        RepayTransBo repayTransBo = repaySuccessContext.getRepayTransBo();
        String bank = repayTransBo.getBank();
        String orderNo = repayTransBo.getOrderNo();
        RepayReq repayReq = repayTransBo.getRepayReq();
        boolean isOnline = repayReq == null ? false : RepayTypeEnum.ONLINE.equals(repayReq.getRepayTypeEnum());
        String lockKey = lockKey(bank, orderNo);
        try {

            // 分布式锁
            distributedLock.lock(lockKey);

            // 根据配置 可支持的二清资方 做二清还款计划保存
            if (!supportBank(bank)) {
                return;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(orderNo);
            List<StagePlan> stagePlanList = stagePlanService.getStagePlanByStageOrderNo(orderNo);

            TransLog transLog = getTransLog(repayTransBo);

            // 获取当前的还款计划，获取期中对应期数的应还本金、利息等字段
            // 检测是否存在该还款计划 不存在则同步
            Map<Integer, RepayPlanItemBo> oriRepayPlanItemBoMap = checkAndSyncPlan(stageOrder, stagePlanList);

            Map<Integer, StagePlan> stagePlanMap = stagePlanList.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));

            // 通过资方还款计划获取应还罚息、手续费等信息，进行入库参数组装
            ClearingRepaySuccessBuilder.BuildItemBo buildItemBo = new ClearingRepaySuccessBuilder.BuildItemBo();
            buildItemBo.setStagePlanMap(stagePlanMap);
            buildItemBo.setStageOrder(stageOrder);
            buildItemBo.setOnline(isOnline);
            buildItemBo.setOriRepayPlanItemMap(oriRepayPlanItemBoMap);
            buildItemBo.setDeductChannel(transLog == null ? null : transLog.getDeductChannel());
            buildItemBo.setRepayTransBo(repayTransBo);
            buildItemBo.setNotSupportPlanQuery(notSupportQueryPlan(stageOrder.getFund(), Optional.ofNullable(stageOrder.getAssetId()).orElse(repayTransBo.getAssetId())));
            buildItemBo.setRepaidBankAmount(repayTransBo.getBankAmount());
            buildItemBo.setRepaidShuHeAmount(repayTransBo.getShuHeAmount());
            List<RepayPlanItemBo> changeRepayPlanItemList = clearingRepaySuccessBuilderFactory.getBuilder(stageOrder)
                    .buildPlan(buildItemBo);

            // 检测未变更的还款计划剔除
            if (repayReq == null) {
                changeRepayPlanItemList = checkUnChangeRepayPlan(changeRepayPlanItemList, oriRepayPlanItemBoMap, buildItemBo.getRStageList());
            }
            if (CollectionUtils.isEmpty(changeRepayPlanItemList)) {
                log.warn("二清还款成功未发现成分变动,{}", JSON.toJSONString(repaySuccessContext));
                return;
            }

            repaySuccessContext.setOriRepayPlanItemBoMap(oriRepayPlanItemBoMap);
            repaySuccessContext.setChangeRepayPlanItemList(changeRepayPlanItemList);
            repaySuccessContext.setStageOrder(stageOrder);

            clearingRepaySuccessProcessorFactory.getProcessor(stageOrder).processor(repaySuccessContext);

        } catch (Exception e) {
            log.warn("还款成功，二清处理异常,{}", JSON.toJSONString(repaySuccessContext), e);
            throw e;
        } finally {
            distributedLock.unlock(lockKey);
        }
    }


    private TransLog getTransLog(RepayTransBo repayTransBo) {
        TransLog transLog = transLogService.getTransLogNoBlobByBizSerial(repayTransBo.getBizSerial());
        List<String> transTypes = Arrays.asList(TransType.INCOME.name(), TransType.REPAY.name());
        if (transLog != null && !transTypes.contains(transLog.getTransType())) {
            transLog = null;
        }
        if (transLog == null) {
            if (CollectionUtils.isEmpty(repayTransBo.getStageNoList())) {
                return null;
            }
            int beginStage = repayTransBo.getStageNoList().stream().min(Integer::compareTo).get();
            int endStage = repayTransBo.getStageNoList().stream().max(Integer::compareTo).get();
            TransLogCondition condition = TransLogCondition.builder()
                    .bank(repayTransBo.getBank())
                    .stageOrderNo(repayTransBo.getOrderNo())
                    .beginStage(beginStage)
                    .endStage(endStage)
                    .build();
            transLog = transLogService.getTransLogNoBlobByCondition(condition);
            if (transLog != null && !TransResultStatus.FAILED.name().equals(transLog.getResult())) {
                return transLog;
            } else {
                return null;
            }
        }
        return transLog;
    }

    private List<RepayPlanItemBo> checkUnChangeRepayPlan(List<RepayPlanItemBo> changeRepayPlanItemList, Map<Integer, RepayPlanItemBo> oriRepayPlanItemBoMap, List<Integer> stageList) {
        return changeRepayPlanItemList.stream().filter(repayPlanItemBo ->
                        ClearingCompareHelper.checkIfChangeRepayPlan(repayPlanItemBo, oriRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo()), ClearingCompareHelper.COMPARE_REPAY_SUCCESS)
                                || (Optional.ofNullable(stageList).orElse(Lists.newArrayList()).contains(repayPlanItemBo.getStageNo())))
                .filter(repayPlanItemBo -> ClearingCompareHelper.checkIfAllRepay(oriRepayPlanItemBoMap.get(repayPlanItemBo.getStageNo()))).collect(Collectors.toList());

    }


    /**
     * 检测是否存在该还款计划 不存在则同步
     *
     * @param stageOrder
     * @param stagePlanList
     */
    private Map<Integer, RepayPlanItemBo> checkAndSyncPlan(StageOrder stageOrder, List<StagePlan> stagePlanList) {
        List<RepayPlanItemBo> oriRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        if (CollectionUtils.isEmpty(oriRepayPlanList)) {
            ClearingSyncPlanContext context = ClearingSyncPlanContext.builder()
                    .stageOrder(stageOrder)
                    .stagePlans(stagePlanList)
                    .build();
            clearingSyncPlanService.syncPlan(context);
            oriRepayPlanList = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        }
        return oriRepayPlanList.stream().collect(Collectors.toMap(RepayPlanItemBo::getStageNo, Function.identity()));
    }


    @Override
    public String bizType() {
        return ClearingBizType.REPAY_SUCCESS.name();
    }

}
