package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBillExtInfo;
import cn.caijiajia.repayengine.domain.bill.deduct.extend.LoanTagCalcExport;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.bill.ByStagePlanRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.service.loantag.LoanStagePlanTagService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 还款试算
 * @author: wuqingwu
 * @create: 2022/06/02 13:26
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040010)
public class RepayApplyBizFlowPR040010ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private LoanStagePlanTagService loanStagePlanTagService;

    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;


    private static final RELog RE_LOG = RELog.of(log);
    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR040010;
    }

    /**
     * 获取还款单
     */
    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.applyRepayTrial(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        List<StageOrderWrapper> stageOrderWrapperList = repayContext.getStageOrderWrapperList();
        try {
            dealTrial(repayApplyBo, stageOrderWrapperList);
        } catch (Exception e) {
            RE_LOG.warn(e, "还款试算「PR040010」发生异常");
            repayContext.setMessage(e.getMessage());
            throw e;
        }

        return createSuccessProcessResult();
    }

    private void dealTrial(RepayApplyBo repayApplyBo, List<StageOrderWrapper> stageOrderWrapperList) {
        int repayTotalAmount = 0;

        for (BaseRepaymentBill repaymentBillItem : repayApplyBo.getRepaymentBillList()) {
            ByStagePlanRepaymentBill repaymentBill = (ByStagePlanRepaymentBill) repaymentBillItem;
            repaymentBill.setStageOrderItemList(repaymentBill.getStageOrderItemMap().entrySet().stream()
                    .map(this::buildStageOrderItem)
                    .collect(Collectors.toList()));
            repaymentBill.setStageOrderItemMap(null);
            RepayTrialV3Resp repayTrialV3Resp = repayTrialService.repayTrialV3(repaymentBill, repayApplyBo,null);
            checkRepayTrialResp(repayTrialV3Resp, repaymentBill);
            repayTotalAmount += repayTrialV3Resp.getRepayAmount();
            repaymentBill.fetchExtInfo().setEarlySettle(EarlySettleTypeEnum.ALL_EARLY_SETTLE == repayTrialV3Resp.getStageOrderRepayComponentList().get(0).getEarlySettleType());
            repayTrialService.saveTrialResultV3(repaymentBill, repayTrialV3Resp, stageOrderWrapperList, repayApplyBo);
            //更新试算后的分期信息
            refreshPlanInfo(repayTrialV3Resp,repaymentBill);
            saveStagePlanTag(repaymentBill.fetchExtInfo(), stageOrderWrapperList);
        }

        if (repayTotalAmount != repayApplyBo.getRepayAmount()) {
            //添加还款视图埋点
            repayFlowTraceProxy.trialInterrupt(FlowTraceBo.builder().uid(repayApplyBo.getUid()).repayLifeToken(repayApplyBo.getBizSerial()).build());
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_AMOUNT_NOT_EQUAL_REPAY_TRIAL_AMOUNT, String.valueOf(repayApplyBo.getRepayAmount()), String.valueOf(repayTotalAmount));
        }
    }

    private StageOrderItem buildStageOrderItem(Map.Entry<String, List<StagePlanItem>> stringListEntry) {
        return StageOrderItem.builder()
                .stageOrderNo(stringListEntry.getKey())
                .stagePlanItemList(stringListEntry.getValue())
                .build();
    }

    private void refreshPlanInfo(RepayTrialV3Resp repayTrialV3Resp, ByStagePlanRepaymentBill repaymentBill) {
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
        repaymentBill.getStageOrderItemList().stream().filter(stageOrderItem -> orderNoList.contains(stageOrderItem.getStageOrderNo()))
                .forEach(stageOrderItem -> {
                    //过滤出本次还款分期
                    stageOrderItem.setStagePlanItemList(stageOrderItem.getStagePlanItemList().stream()
                            .filter(stagePlanItem -> planNoList.contains(stagePlanItem.getStagePlanNo()))
                            .collect(Collectors.toList()));
                    //赋值分期还款金额
                    stageOrderItem.getStagePlanItemList().forEach(stagePlanItem -> {
                        stagePlanItem.setAmount(planAmountByPlanMap.get(stagePlanItem.getStagePlanNo()).get(0).getPlanRepayAmount());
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
    }




    /**
     * 保存loan分期信息中记录的标签
     */
    @SuppressWarnings("DuplicatedCode")
    private void saveStagePlanTag(DeductBillExtInfo fetchExtInfo, List<StageOrderWrapper> stageOrderWrapperList) {
        Set<String> tagSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getStagePlanList)
                .flatMap(Collection::stream)
                .map(StageOrderWrapper.StagePlan::getHandleTagType)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Set<String> assetBankSet = stageOrderWrapperList.stream()
                .map(StageOrderWrapper::getBank)
                .map(Enum::name)
                .collect(Collectors.toSet());
        LoanTagCalcExport export = loanStagePlanTagService.calcExport(tagSet, assetBankSet).orElse(null);
        fetchExtInfo.setLoanTagCalcExport(export);
    }
}
