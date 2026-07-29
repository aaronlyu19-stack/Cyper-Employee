package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.task.factory.HeavyRepayRunnableFactory;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.standingbook.common.utils.CollectUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 还款试算
 * @author: wuqingwu
 * @create: 2023/09/04 15:48
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140030V1)
public class RepayApplyBizFlowPH140030V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private HeavyRepayRunnableFactory heavyRepayRunnableFactory;
    @Autowired
    private ThreadPoolTaskExecutor heavyAssetSyncExecutor;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH140030V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();
        try {
            dealTrial(repayApplyBo, stageOrderWrapperList);
            checkStagePlanInfo(repayApplyBo.getRepaymentBillList());
        } catch (Exception e) {
            RE_LOG.warn(e, "还款试算「PH140030」发生异常");
            repayContext.setMessage(e.getMessage());
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }

    private void checkStagePlanInfo(List<BaseRepaymentBill> repaymentBillList) {
        if(repaymentBillList.stream().anyMatch(item -> CollectionUtils.isEmpty(item.getStageOrderItemList()))){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_PLAN_NOT_FOUND);
        }
        if(repaymentBillList.stream().map(BaseRepaymentBill::getStageOrderItemList).flatMap(Collection::stream).anyMatch(item -> CollectionUtils.isEmpty(item.getStagePlanItemList()))){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_PLAN_NOT_FOUND);
        }
    }

    private void dealTrial(RepayApplyBo repayApplyBo, List<StageOrderWrapper> stageOrderWrapperList) throws InterruptedException {
        List<BaseRepaymentBill> repaymentBillList = repayApplyBo.getRepaymentBillList();
        repayApplyBo.fetchExtInfoMap().put(CommonConst.GRAY_FLAG, CommonConst.V4_FLOW);
        //单还款单直接试算
        if(repaymentBillList.size() == 1){
            BaseRepaymentBill repaymentBill = repaymentBillList.get(0);

            RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,null);

            checkRepayTrialResp(repayTrialV3Resp, repaymentBill);

            repaymentBill.fetchExtInfo().setEarlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE == repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getEarlySettleType());
            repaymentBill.fetchExtInfo().setFeeAmount(calAmt(repayTrialV3Resp, ComponentsEnum.FEE));
            repaymentBill.fetchExtInfo().setEarlySettleFee(calAmt(repayTrialV3Resp,ComponentsEnum.EARLY_SETTLE_FEE));
            repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, stageOrderWrapperList, repayApplyBo);
            //更新试算后的分期信息
            refreshPlanInfo(repayTrialV3Resp,repaymentBill);
            return;
        }

        //多还款单并行执行试算

        CopyOnWriteArrayList<BaseRepaymentBill> baseRepaymentBillList = new CopyOnWriteArrayList<>(repaymentBillList);
        CopyOnWriteArrayList<String> errorMsgList = new CopyOnWriteArrayList<>();
        CountDownLatch countDownLatch = new CountDownLatch(repaymentBillList.size());
        baseRepaymentBillList.stream().forEach(item -> {
            heavyAssetSyncExecutor.execute(heavyRepayRunnableFactory.dealRepayTrialTask(item, repayApplyBo, errorMsgList, countDownLatch));
        });
        boolean await = countDownLatch.await(configs.getHeavyRepaySynWaitMilliSeconds(), TimeUnit.MILLISECONDS);
        if (countDownLatch.getCount() > 0) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_LIGHT_ASSET_ORDER_ERROR,"还款试算超时");
        }
        if(CollectUtils.isNotEmpty(baseRepaymentBillList.stream().filter(BaseRepaymentBill::getHeavyAssetFailedflag).collect(Collectors.toList()))){
            throw new CjjClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getCode(), buildMsg(errorMsgList));
        }


    }
    /**
     * 成分金额计算
     * @return
     */
    private Integer calAmt(RepayTrialV3Resp repayTrialV3Resp, ComponentsEnum componentsEnum) {
        if(repayTrialV3Resp == null || CollectionUtils.isEmpty(repayTrialV3Resp.getStageOrderRepayComponentList())){
            return null;
        }
        List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList = repayTrialV3Resp.getStageOrderRepayComponentList().stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList).flatMap(Collection::stream).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(stagePlanRepayComponentList)){
            return null;
        }
        List<RepayComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream).collect(Collectors.toList());
        if(CollectionUtils.isEmpty(repayComponentInfoList)){
            return null;
        }
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepayComponentInfo::getRepayAmount).sum();
    }


    private void refreshPlanInfo(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        //取出试算后还款金额大于0的订单号
        List<String> orderNoList = repayTrialV3Resp.getStageOrderRepayComponentList().stream()
                .filter(item -> item.getRepayAmount() > 0).map(RepayTrialV3Resp.StageOrderRepayComponent::getStageOrderNo)
                .collect(Collectors.toList());
        //取出试算后还款金额大于0的分期号map
        Map<String,List<RepayTrialV3Resp.StagePlanRepayComponent>> planAmountByPlanMap = repayTrialV3Resp.getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .filter(item -> item.getPlanRepayAmount() > 0)
                .collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getStagePlanNo));
        if(CollectionUtils.isEmpty(orderNoList) || MapUtils.isEmpty(planAmountByPlanMap)){
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR,"试算返回数据异常");
        }
        Set<String> planNoList = planAmountByPlanMap.keySet();
        repaymentBill.getStageOrderItemList().removeIf(item -> !orderNoList.contains(item.getStageOrderNo()));
        repaymentBill.getStageOrderItemList().forEach(stageOrderItem -> {
                    //过滤出本次还款分期
                    stageOrderItem.setStagePlanItemList(stageOrderItem.getStagePlanItemList().stream()
                            .filter(stagePlanItem -> planNoList.contains(stagePlanItem.getStagePlanNo()))
                            .collect(Collectors.toList()));
                    //赋值分期还款金额
                    stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
                        RepayTrialV3Resp.StagePlanRepayComponent stagePlanRepayComponent = planAmountByPlanMap.get(stagePlanItem.getStagePlanNo()).get(0);
                        stagePlanItem.setAmount(stagePlanRepayComponent.getPlanRepayAmount());
                        // 还款场景
                        stagePlanItem.setRepayScene(stagePlanRepayComponent.getRepayScene());
                        // 回灌方式
                        stagePlanItem.setRechargeType(stagePlanRepayComponent.getRechargeType());
                    });
                });
    }


    private void checkRepayTrialResp(RepayTrialV3Resp repayTrialV3Resp, BaseRepaymentBill repaymentBill) {
        if (repaymentBill.getRepayAmount() != repayTrialV3Resp.getRepayAmount()) {
            RE_LOG.warn(null, LogPayLoad.of(String.format(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT.getMsg(),
                    repaymentBill.getRepayAmount(), repayTrialV3Resp.getRepayAmount()), repaymentBill.getRepaymentBillNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT,
                    String.valueOf(repaymentBill.getRepayAmount()), String.valueOf(repayTrialV3Resp.getRepayAmount()));
        }
        List<RepayTrialV3Resp.StagePlanRepayComponent> repayComponentList = repayTrialV3Resp.getStageOrderRepayComponentList().stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList).flatMap(Collection::stream)
                .filter(item -> StringUtils.isBlank(item.getRepayScene())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(repayComponentList)){
            RE_LOG.warn(null, String.format(ErrorCode.REPAY_TRIAL_ERROR.getMsg(),repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getStageOrderNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_TRIAL_ERROR, repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getStageOrderNo());
        }
    }


    private String buildMsg(CopyOnWriteArrayList<String> errorMsgList) {
        if(CollectionUtils.isEmpty(errorMsgList)){
            return "还款试算异常";
        }
        return String.join(",", errorMsgList);
    }
}
