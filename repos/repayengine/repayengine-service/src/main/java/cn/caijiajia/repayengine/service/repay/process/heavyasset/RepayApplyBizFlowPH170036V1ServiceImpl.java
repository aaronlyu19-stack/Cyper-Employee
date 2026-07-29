package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bo.BankStagePlan;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.*;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentIncomeBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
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
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repay.repaytrialformer.RepayTrialV3Tool;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repayapply.RepayApply;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentIncomeBillService;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.sunline.feignclient.model.tfc.repay.RepayIncomeV2RespFeign;
import cn.sunline.feignclient.model.tfc.repay.RepayLoanInfo;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: 客账入账
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170036V1)
public class RepayApplyBizFlowPH170036V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {


    private static final RELog RE_LOG = RELog.of(log);
    /**
     * 扣款结束状态
     */
    private static final Set<DeductStatus> DEDUCT_FINISH_SET = Sets.newHashSet(DeductStatus.DEDUCT_SUCCESS, DeductStatus.DEDUCT_FAILED);

    @Autowired
    private IDeductBillService deductBillService;
    @Autowired
    private IRepayDataService repayDataService;
    @Autowired
    private LoanCoreRepayService loanCoreRepayService;
    @Autowired
    private TRepaymentStagePlanItemMapper repaymentStagePlanItemMapper;
    @Autowired
    private RepayTrialV3Tool repayTrialV3Tool;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private ConfigFunctions configFunctions;
    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private IRepaymentIncomeBillService repaymentIncomeBillService;

    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH170036V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            doIncome(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "分期制重资产入账「PH170036V1」异常");
            throw e;
        }
        return createSuccessProcessResult();
    }

    private void doIncome(RepayApplyContext repayContext) {
        //添加还款视图埋点
        repayFlowTraceProxy.dealRepayIncome(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());

        RepayApplyBo repayApplyBo = repayContext.getBo();
        //所有未入账的扣款单列表
        List<DeductBill> unRecordDeductBillList = deductBillService.getByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo()).stream()
                .filter(item -> !item.getDeductStatus().isRepayFinished())
                .collect(Collectors.toList());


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

        //扣款成功，则需要入账，否则直接更新当前扣款单为入账失败
        if (CollectionUtils.isEmpty(deductSuccessBillList)) {
            return;
        }


        repayApplyBo.setCurrentDeductBillList(deductSuccessBillList);
        List<StageOrderWrapper> stageOrderWrapperList = refreshStageOrderWrapperByRepaymentBillNo(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getUid());

        //资方入账明细
        Map<String, List<StagePlanRepayComponent>> repayComponetByOrderNoMap = CollectionUtils.isEmpty(repayApplyBo.getStagePlanRepayComponentList()) ? Maps.newHashMap()
                : repayApplyBo.getStagePlanRepayComponentList().stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getStageOrderNo));

        //还款试算结果
        RepayTrialBill repayTrialBill = repayTrialService.filterCurrRepatTrialBill(repayTrialService.safetyGetOneByTrialBillNo(repayApplyBo.getCurrentRepaymentBaseBillNo()),repayApplyBo.getCurrentRepaymentBillNo());

        Map<String, List<RepayTrialV3Resp.StageOrderRepayComponent>> repayTrialResultByOrderNoMap = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().stream().collect(Collectors.groupingBy(RepayTrialV3Resp.StageOrderRepayComponent::getStageOrderNo));


        List<RepayLoanInfo> repayLoanInfoList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            RepayLoanInfo repayLoanInfo = new RepayLoanInfo();
            String orderNo = stageOrderWrapper.getStageOrderNo();
            repayLoanInfo.setBillNo(orderNo);
            repayLoanInfo.setRepayTermInfos(mergeRepayTermInfo(stageOrderWrapper.getPlanInfoList(), repayApplyBo.getExtInfoMap()));
            //中原、海尔分润只有单订单，也不会拆单。只有一个扣款单
            repayLoanInfo.setRepaySceneExtInfoMap(buildExtInfoMap(repayComponetByOrderNoMap.get(orderNo), deductSuccessBillList.get(0), orderNo,repayTrialResultByOrderNoMap.get(orderNo)));
            repayLoanInfo.setBankRepayPlans(buildBankRepayPlanList(repayApplyBo.getStagePlanRepayComponentList(), deductSuccessBillList.get(0)));
            repayLoanInfoList.add(repayLoanInfo);
        });

        RepayApply repayApply = repayApplyService.getByRepayApplyNo(repayApplyBo.getRepayApplyNo(), false);
        RepayIncomeV2RespFeign incomeV2Resp = loanCoreRepayService.packageRepayIncome(repayApply, deductSuccessBillList
                , Lists.newArrayList(), repayLoanInfoList, repayApplyBo.getCurrentRepaymentBaseBillNo());
        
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

    private List<StageOrderWrapper> refreshStageOrderWrapperByRepaymentBillNo(String repaymentBillNo, String uid) {
        List<StagePlanItem> stagePlanItemList = Lists.newArrayList();
        TRepaymentStagePlanItemExample stagePlanItemExample = new TRepaymentStagePlanItemExample();
        stagePlanItemExample.createCriteria().andRepaymentBillNoEqualTo(repaymentBillNo);

        List<TRepaymentStagePlanItem> tRepaymentStagePlanList = repaymentStagePlanItemMapper.selectByExample(stagePlanItemExample);
        tRepaymentStagePlanList.forEach(tRepaymentStagePlanItem -> {
            StagePlanItem stagePlanWrapper = StagePlanItem.builder()
                    .stageOrderNo(tRepaymentStagePlanItem.getStageOrderNo())
                    .stagePlanNo(tRepaymentStagePlanItem.getStagePlanNo())
                    .stageNo(tRepaymentStagePlanItem.getStageNo())
                    .build();
            stagePlanItemList.add(stagePlanWrapper);
        });

        return convert2StageOrderWrapperList(stagePlanItemList, uid);
    }

    private List<StageOrderWrapper> convert2StageOrderWrapperList(List<StagePlanItem> stagePlanItemList, String uid) {
        List<StageOrderWrapper> stageOrderWrapperList = Lists.newArrayList();
        Map<String, List<StagePlanItem>> stagePlanItemMap = stagePlanItemList.stream().collect(Collectors.groupingBy(StagePlanItem::getStageOrderNo));
        stagePlanItemMap.forEach((stageOrderNoItem, stagePlanListItem) -> {
            StageOrderWrapper stageOrderWrapper = StageOrderWrapper.builder()
                    .uid(uid)
                    .stageOrderNo(stageOrderNoItem)
                    .build();
            List<OrdersInfo.PlanInfo> planInfoList = Lists.newArrayList();
            stagePlanListItem.forEach(stagePlanItem -> {
                OrdersInfo.PlanInfo planInfo = OrdersInfo.PlanInfo.builder().build();
                BeanUtils.copyProperties(stagePlanItem, planInfo);
                planInfo.setStageNo((int) stagePlanItem.getStageNo());
                planInfoList.add(planInfo);
            });
            stageOrderWrapper.setPlanInfoList(planInfoList);
            stageOrderWrapperList.add(stageOrderWrapper);
        });
        return stageOrderWrapperList;
    }

    private List<RepayLoanInfo.RepayTermInfo> mergeRepayTermInfo(List<OrdersInfo.PlanInfo> stagePlanList, Map<String, String> extInfoMap) {
        if (MapUtils.isNotEmpty(extInfoMap) && CommonConst.FLAG_Y.equals(extInfoMap.get(CommonConst.FREE_REPAY))) {
            return Lists.newArrayList();
        }
        List<RepayLoanInfo.RepayTermInfo> termInfoList = Lists.newArrayList();
        stagePlanList.forEach(stagePlan -> {
            RepayLoanInfo.RepayTermInfo termInfo = new RepayLoanInfo.RepayTermInfo();
            termInfo.setTermId(stagePlan.getStagePlanNo());
            termInfo.setTermNo(stagePlan.getStageNo());
            termInfoList.add(termInfo);
        });
        return termInfoList;
    }

    private Map<String, RepayLoanInfo.OrderExtInfoByScene> buildExtInfoMap(List<StagePlanRepayComponent> stagePlanRepayComponentList,
                                                                           DeductBill deductBill, String stageOrderNo,List<RepayTrialV3Resp.StageOrderRepayComponent> repayTrialList) {

        //回灌时不处理该数据
        // AMC 需求添加，合作方扣款，不需要资账明细，只返回场景信息
        if (PayType.isSuccessRecharge(deductBill.getPayType()) || PayChannel.PARTNER.equals(deductBill.getPayChannel())) {
            return reBuildDefaultExtInfo(repayTrialList);
        }

        if(CollectionUtils.isNotEmpty(stagePlanRepayComponentList)){
            //只有灵活还款会进到该逻辑。
            Map<String, RepayLoanInfo.OrderExtInfoByScene> extInfoBySceneMap = Maps.newHashMap();
            Map<String, List<StagePlanRepayComponent>> repaySceneMap = stagePlanRepayComponentList.stream().collect(Collectors.groupingBy(StagePlanRepayComponent::getRepayScene));
            Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> stagePlanByRepaySceneMap = repayTrialList.stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                    .flatMap(Collection::stream)
                    .collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getRepayScene));
            repaySceneMap.forEach((repayScene,repayComponentList) -> {
                extInfoBySceneMap.put(repayScene,buildOrderExt(repayComponentList,stagePlanByRepaySceneMap.get(repayScene)));
            });
            return extInfoBySceneMap;
        }

        //有不需要资方入账明细配置的资方直接返回null
        if (!configFunctions.needFundIncomeDetail(deductBill.getAssetBank(), deductBill.fetchExtInfo().getAssetId())
                //ZAFR资方线下还款以客账为准所以也不需要,此处只有needFundIncomeDetail为true的资方才会进到此判断，
                // 目前为true资方只有ZAFR有AO_OFFLINE_PAY还款方式,后续新增此类资方此处存在风险,暂不动。
                || PayType.AO_OFFLINE_PAY.equals(deductBill.getPayType())) {
            return reBuildDefaultExtInfo(repayTrialList);
        }
        //如果是数禾扣款则不需要查询资方入账明细，也查询不到。XWBANK新增，XWBANK回购后由数禾扣款，客账不以资账入账。
        if (PayChannel.PAYMENT.name().equals(deductBill.getPayChannel().name())
                || PayChannel.PARTNER.name().equals(deductBill.getPayChannel().name())) {
            return reBuildDefaultExtInfo(repayTrialList);
        }

        CommonRepayTrialResp commonRepayTrialResp = getComponentAmount(deductBill.getAssetBank().name(), stageOrderNo, deductBill.getDeductBillNo(), deductBill.getRepayApplyNo(), deductBill.getUid());
        List<BankStagePlan> bankStagePlanList = repayTrialV3Tool.assembleBankStagePlansV3(commonRepayTrialResp);
        //获取入账单，分润只会有单场景，所以后续直接get(0),
        List<RepaymentIncomeBill> repaymentIncomeBillList = repaymentIncomeBillService.getByRepaymentBillNo(deductBill.getRepaymentBillNo(), IncomeBillStatusEnum.INCOME_SUCCESS);
        if(CollectionUtils.isEmpty(repaymentIncomeBillList) || repaymentIncomeBillList.size() > 1){
            throw REExceptionUtils.newServerException(ErrorCode.INCOME_BILL_STATUS_ERROR);
        }

        //试算明细
        Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> stagePlanByRepaySceneMap = repayTrialList.stream().map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getRepayScene));


        RepayLoanInfo.OrderExtInfoByScene extInfoByScene = new RepayLoanInfo.OrderExtInfoByScene();
        extInfoByScene.setBankRepayPlans(bankStagePlanList);
        extInfoByScene.setRechargeTypeEnum(calRechargeType(stagePlanByRepaySceneMap.get(repaymentIncomeBillList.get(0).getRepayScene())));

        Map<String, RepayLoanInfo.OrderExtInfoByScene> extInfoBySceneMap = Maps.newHashMap();
        extInfoBySceneMap.put(repaymentIncomeBillList.get(0).getRepayScene(),extInfoByScene);

        return extInfoBySceneMap;
    }

    /**
     * 构建默认场景扩展信息
     * @return
     */
    private Map<String, RepayLoanInfo.OrderExtInfoByScene> reBuildDefaultExtInfo(List<RepayTrialV3Resp.StageOrderRepayComponent> repayOrderTrialList) {
        Map<String, RepayLoanInfo.OrderExtInfoByScene> extInfoBySceneMap = Maps.newHashMap();
        for(RepayTrialV3Resp.StageOrderRepayComponent repayTrialPlanListComponent : repayOrderTrialList) {
            Map<String, List<RepayTrialV3Resp.StagePlanRepayComponent>> repayPlanByRepaySceneMap = repayTrialPlanListComponent.getStagePlanRepayComponentList().stream()
                    .collect(Collectors.groupingBy(RepayTrialV3Resp.StagePlanRepayComponent::getRepayScene));

            repayPlanByRepaySceneMap.forEach((repayScene,stagePlanRepayComponentList) ->{
                RepayLoanInfo.OrderExtInfoByScene extInfoByScene = new RepayLoanInfo.OrderExtInfoByScene();
                extInfoByScene.setRechargeTypeEnum(calRechargeType(stagePlanRepayComponentList));
                extInfoBySceneMap.put(repayScene,extInfoByScene);
            });
        }
        return extInfoBySceneMap;
    }

    private RepayLoanInfo.OrderExtInfoByScene buildOrderExt(List<StagePlanRepayComponent> repayComponentList,List<RepayTrialV3Resp.StagePlanRepayComponent> repayRecahgetList) {

        RepayLoanInfo.OrderExtInfoByScene extInfoByScene = new RepayLoanInfo.OrderExtInfoByScene();
        List<StagePlanRepayComponent> planRepayComponentList = repayComponentList.stream().filter(item -> CollectionUtils.isNotEmpty(item.getRepayComponentInfoList())).collect(Collectors.toList());
        if(CollectionUtils.isNotEmpty(planRepayComponentList)){
            extInfoByScene.setBankRepayPlans(repayTrialV3Tool.assembleBankStagePlansV3(planRepayComponentList));
            extInfoByScene.setRechargeTypeEnum(calRechargeType(repayRecahgetList));
        }
        return extInfoByScene;
    }

    private String calRechargeType(List<RepayTrialV3Resp.StagePlanRepayComponent> repayComponentList) {
        List<String> rechargeTypeList = repayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getRechargeType).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(rechargeTypeList) || rechargeTypeList.size() > 1){
            throw REExceptionUtils.newClientException(ErrorCode.RECHARGE_TYPE_STATUS_ERROR, JSON.toJSONString(rechargeTypeList));
        }
        return rechargeTypeList.get(0);
    }


    private List<BankStagePlan> buildBankRepayPlanList(List<StagePlanRepayComponent> stagePlanRepayComponentList, DeductBill deductBill) {
        //非回灌不处理。
        if (!PayType.isSuccessRecharge(deductBill.getPayType())) {
            return null;
        }
        //回灌时、该值不能为空
        if (CollectionUtils.isEmpty(stagePlanRepayComponentList)) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_QUERY_LOANCORE_INCOME_DETAIL_ERROR,deductBill.getRepayApplyNo());
        }
        return repayTrialV3Tool.assembleBankStagePlansV3(stagePlanRepayComponentList);
    }

    private CommonRepayTrialResp getComponentAmount(String bankName, String orderNo, String deductBillNo, String bizSerial, String uid) {
        // 获取资方入账成分金额
        CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                .bank(bankName)
                .orderNo(orderNo)
                .uid(uid)
                .repayLiftToken(bizSerial)
                .build();
        if (StringUtils.isNotBlank(deductBillNo)) {
            Map<String, Object> extParam = Maps.newHashMap();
            extParam.put(CommonConst.REPAY_BIZ_SERIAL, deductBillNo);
            req.setExt(extParam);
        }
        CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
        if (resp == null || CollectionUtils.isEmpty(resp.getBalanceItemList())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
        }
        return resp;
    }

}
