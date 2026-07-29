package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductStatus;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItem;
import cn.caijiajia.repayengine.repository.dto.TRepaymentStagePlanItemExample;
import cn.caijiajia.repayengine.repository.mapper.TRepaymentStagePlanItemMapper;
import cn.caijiajia.repayengine.service.bill.IDeductBillService;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.bo.StagePlanStatus;
import cn.caijiajia.repayengine.service.loan.LoanCoreRepayService;
import cn.caijiajia.repayengine.service.repay.persistence.IRepayDataService;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repaytrial.repository.impl.RepayTrialBillUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayLoanInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 订单制入账
 * @author: wuqingwu
 * @create: 2022/06/08 15:30
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070036)
public class RepayApplyBizFlowPR070036ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    @Override
    public void init() {

    }
    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PR070036;
    }

    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 扣款结束状态
     */
    private static final Set<DeductStatus> DEDUCT_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED);

    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;


    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            doIncome(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "订单制重资产入账「PR070036」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void doIncome(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayIncome(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        //所有未入账的扣款单列表
        List<DeductBill> unRecordDeductBillList = deductBillService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo()).stream()
                .filter(item -> !item.getDeductStatus().isRepayFinished())
                .collect(Collectors.toList());


        if (StringUtils.isNotBlank(repayApplyBo.getCurrentRepaymentBillNo())) {
            unRecordDeductBillList = unRecordDeductBillList.stream()
                    .filter(deductBill -> deductBill.getRepaymentBillNo().equals(repayApplyBo.getCurrentRepaymentBillNo()))
                    .collect(Collectors.toList());
        }

        //需要入账的扣款单只能是扣款成功或者扣款失败的扣款单
        if (!unRecordDeductBillList.stream().allMatch(item -> DEDUCT_FINISH_SET.contains(item.getDeductStatus()))) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR.getMsg(), repayApplyBo.getRepayApplyNo()));
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_DEDUCT_BILL_STATUS_ERROR);
        }

        //扣款失败的扣款单直接置为入账失败
        updateDeductFailedBill(unRecordDeductBillList);
        List<DeductBill> deductSuccessBillList = unRecordDeductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_SUCCESS.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());


        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }
        repayContext.getBo().setCurrentDeductBillList(deductSuccessBillList);
        List<StageOrderWrapper> stageOrderWrapperList = refreshStageOrderWrapperByRepaymentBillNo(repayApplyBo);
        List<RepayLoanInfo> repayLoanInfoList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            RepayLoanInfo repayLoanInfo = new RepayLoanInfo();
            repayLoanInfo.setBillNo(stageOrderWrapper.getStageOrderNo());
            repayLoanInfo.setRepayTermInfos(Lists.newArrayList());
            repayLoanInfo.setBankRepayPlans(buildBankRepayPlan(repayApplyBo.getStagePlanRepayComponentList(),deductSuccessBillList.get(0).getAssetBank(),deductSuccessBillList.get(0).fetchExtInfo().getAssetId()));
            repayLoanInfoList.add(repayLoanInfo);
        });
        String repaymentBillNo = StringUtils.isNotBlank(repayContext.getSubBizSerial()) ? repayContext.getSubBizSerial() : repayApplyBo.getCurrentRepaymentBillNo();

        List<DeductBill> finalUnRecordDeductBillList = unRecordDeductBillList;
        Map<String,List<DeductBill>> sdeductBillListByRepaymentBillNoMap = new HashMap<String,List<DeductBill>>(){{put(repaymentBillNo, finalUnRecordDeductBillList);}};
        Map<String,List<RepayLoanInfo>> repayLoanInfoListByRepaymentBillNoMap = new HashMap<String,List<RepayLoanInfo>>(){{put(repaymentBillNo,repayLoanInfoList);}};
        RepayIncomeV2RespFeign incomeV2Resp = loanCoreRepayService.packageRepayIncome(repayApplyBo, sdeductBillListByRepaymentBillNoMap, Maps.newHashMap(),
                repayLoanInfoListByRepaymentBillNoMap, repaymentBillNo);
        // 结清订单状态更新
        Set<String> settleOrderNoSet = new HashSet<>(incomeV2Resp.getSettleLoanList());
        Set<String> settlePlanNoSet = new HashSet<>(incomeV2Resp.getSettleTermList());
        //结清订单状态更新
        if (CollectionUtils.isNotEmpty(repayApplyBo.getStagePlanItemList())) {
            repayApplyBo.getStagePlanItemList().forEach(stagePlanItem -> {
                if (settleOrderNoSet.contains(stagePlanItem.getStageOrderNo())) {
                    stagePlanItem.setOrderStatus(StageOrderStatus.PAY_OFF.name());
                }
                if (settlePlanNoSet.contains(stagePlanItem.getStagePlanNo())) {
                    stagePlanItem.setLendStatus(StagePlanStatus.PAY_OFF.name());
                }
            });
        }
        //更新入账成功
        deductSuccessBillList.forEach(deductBill -> {
            repayDataService.repayDeductBillSuccessful(deductBill);
        });
    }

    private List<BankStagePlan> buildBankRepayPlan(List<StagePlanRepayComponent> stagePlanRepayComponentList, BankEnum assetBank,String assetId) {
        if(CollectionUtils.isEmpty(stagePlanRepayComponentList) || !configFunctions.needFundIncomeEarly(assetBank,assetId)){
            return null;
        }
        return repayTrialV3Tool.assembleBankStagePlansV3(stagePlanRepayComponentList);

    }

    private List<StageOrderWrapper> refreshStageOrderWrapperByRepaymentBillNo(RepayApplyBo repayApplyBo) {
        List<String> repaymentBillNoList = repayApplyBo.getCurrentDeductBillList().stream().map(DeductBill::getRepaymentBillNo).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repaymentBillNoList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAYMENT_BILL_NOT_NULL_ERROR);
        }
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        TRepaymentStagePlanItemExample.Criteria criteria = stagePlanItemExample.createCriteria();
        if (repaymentBillNoList.size() == 1) {
            criteria.andRepaymentBillNoEqualTo(repaymentBillNoList.get(0));
        } else {
            criteria.andRepaymentBillNoIn(repaymentBillNoList);
        }
        List<TRepaymentStagePlanItem> tRepaymentStagePlanList = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        tRepaymentStagePlanList.forEach(tRepaymentStagePlanItem -> {
            StagePlanItem stagePlanWrapper = StagePlanItem.builder()
                    .stageOrderNo(tRepaymentStagePlanItem.getStageOrderNo())
                    .stagePlanNo(tRepaymentStagePlanItem.getStagePlanNo())
                    .stageNo(tRepaymentStagePlanItem.getStageNo())
                    .build();
            stagePlanItemList.add(stagePlanWrapper);
        });

        return RepayTrialBillUtils.convert2StageOrderWrapperList(stagePlanItemList, repayApplyBo);
    }


    //将扣款结果失败的扣款单自动置换为入账失败状态
    private void updateDeductFailedBill(List<DeductBill> deductBillList) {
        deductBillList = deductBillList.stream()
                .filter(item -> DeductStatus.DEDUCT_FAILED.equals(item.getDeductStatus()))
                .sorted(Comparator.comparing(DeductBill::getDeductSeqNo))
                .collect(Collectors.toList());
        for (DeductBill deductBill : deductBillList) {
            repayDataService.repayDeductBillFailure(deductBill);
        }
    }


}
