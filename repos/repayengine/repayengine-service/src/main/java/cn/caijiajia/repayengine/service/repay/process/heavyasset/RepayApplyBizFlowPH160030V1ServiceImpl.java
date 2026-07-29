package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.SubComponentsEnum;
import cn.caijiajia.fundconfig.common.workshop.constant.RechargeTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.enums.DeductBillAmtTypeEnum;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.RepaySubComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.common.vo.DeductAmtTypeConfigVo;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.bo.strategy.DeductStrategyOutputBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.deduct.util.DeductBillBuilder;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.billextend.RepayTrialResultComponent;
import cn.caijiajia.repayengine.service.route.decisionroute.repaychannel.DeductChannelStrategyRespParser;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @description: 拆扣款单
 */
@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030V1)
public class RepayApplyBizFlowPH160030V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private IRepayCommonTrialService repayCommonTrialService;

    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160030V1;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        try {
            dealProcess(repayContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "按照策略结果聚合拆扣款单「PH160030V1」异常");
            throw e;
        }
        return createSuccessProcessResult();

    }

    private void dealProcess(RepayApplyContext repayContext) {
        RepayApplyBo repayApplyBo = repayContext.getBo();
        String currentRepaymentBillNo = repayApplyBo.getCurrentRepaymentBillNo();
        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(currentRepaymentBillNo, repayApplyBo.getRepaymentBillList());

        String repaymentBillBaseNo = repaymentBill.getRepaymentBillBaseNo();
        // 获取当前还款单对应试算单信息
        RepayTrialBill repayTrialBill = repayCommonTrialService.filterCurrRepatTrialBill(repayCommonTrialService.safetyGetOneByTrialBillNo(repaymentBillBaseNo), currentRepaymentBillNo);

        // 策略结果对象
        List<DeductStrategyOutputBo> deductChannelStrategyBoList = repaymentBill.getDeductChannelStrategyBoList();
        // 分期明细
        RepayTrialResultComponent trialResultComponent = repayTrialBill.getTrialResultComponent();
        List<RepayTrialV3Resp.StagePlanRepayComponent> planRepayComponentList = trialResultComponent.getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        Integer principalTotal = calAmt(planRepayComponentList, ComponentsEnum.PRINCIPAL);
        Integer feeTotal = calAmt(planRepayComponentList, ComponentsEnum.FEE);


        Map<String, Object> deductAmtMapByType = Maps.newHashMap();
        deductAmtMapByType.put(DeductBillAmtTypeEnum.CUSTOMER_TOTAL.name(), repaymentBill.getRepayAmount());
        deductAmtMapByType.put(DeductBillAmtTypeEnum.PRINCIPAL_TOTAL.name(), principalTotal);
        deductAmtMapByType.put(DeductBillAmtTypeEnum.FEE_TOTAL.name(), feeTotal);
        deductAmtMapByType.put(DeductBillAmtTypeEnum.EARLY_SETTLE_FEE.name(), calAmt(planRepayComponentList, ComponentsEnum.EARLY_SETTLE_FEE));
        deductAmtMapByType.put(DeductBillAmtTypeEnum.WARRANTY_FEE.name(), calAmt(planRepayComponentList, ComponentsEnum.WARRANTY_FEE));
        deductAmtMapByType.put(DeductBillAmtTypeEnum.WARRANTY_FEE_IN.name(), calAmt(planRepayComponentList, SubComponentsEnum.WARRANTY_FEE_IN));


        Map<String, DeductAmtTypeConfigVo> deductAmtTypeConfigMap = configs.getDeductAmtTypeConfig();
        //扣款单列表
        List<DeductBill> deductBillList = Lists.newArrayList();
        deductChannelStrategyBoList.sort(Comparator.comparingInt(DeductStrategyOutputBo::getDeductSeqNo));
        List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
        PayToolItem payToolItem = getPayTypeItem(payToolItemList);

        for (DeductStrategyOutputBo deductStrategyOutputBo : deductChannelStrategyBoList) {
            //当金额大于0时，无需计算金额。线下还款场景进入该逻辑
            if(deductStrategyOutputBo.getDeductAmount() != null && deductStrategyOutputBo.getDeductAmount() > 0){
                deductBillList.add(DeductBillBuilder.buildDeductBill(deductStrategyOutputBo, repaymentBill, payToolItem, buildStagePlanRepayList(planRepayComponentList)));
                continue;
            }
            deductAmtMapByType.put(DeductBillAmtTypeEnum.PRE_DEDUCT_AMT.name(), deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum());

            DeductAmtTypeConfigVo deductAmtTypeConfigVo = deductAmtTypeConfigMap.get(deductStrategyOutputBo.getDeductAmtType());

            if (BooleanUtils.isTrue(deductAmtTypeConfigVo.getNeedFundTrial())) {
                Integer fundTotal = calFundTotalAmt(repaymentBill,principalTotal,feeTotal);
                deductAmtMapByType.put(DeductBillAmtTypeEnum.FUND_TOTAL.name(), fundTotal);
            }

            Integer deductBillAmt = DeductChannelStrategyRespParser.calDeductBillAmt(deductAmtMapByType, deductAmtTypeConfigVo.getExpressionString());
            if (deductBillAmt == null) {
                RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL.getMsg(), "计算" + deductStrategyOutputBo.getDeductAmtType()) + "类型金额为空");
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_SPLIT_AMOUNT_NOT_EQUAL);
            }
            deductStrategyOutputBo.setDeductAmount(deductBillAmt);
            deductBillList.add(DeductBillBuilder.buildDeductBill(deductStrategyOutputBo, repaymentBill, payToolItem, buildStagePlanRepayList(planRepayComponentList)));
        }
        //因拆扣款单时按照策略返回的渠道拆，会出现策略输出的成分渠道无成分值，即该成分金额为0，会生成金额为0 的扣款单，此处过滤掉。
        deductBillList = deductBillList.stream().filter(deductBill -> deductBill.getDeductAmount() > 0).collect(Collectors.toList());

        //金额检查及随借随还则不进行限额拆单处理
        checkDeductBillAmount(repaymentBill, deductBillList);
        repayApplyBo.setCurrentDeductBillList(deductBillList);
    }

    private List<StagePlanRepayComponent> buildStagePlanRepayList(List<RepayTrialV3Resp.StagePlanRepayComponent> planRepayComponentList) {
        List<StagePlanRepayComponent> stagePlanRepayComponentList = Lists.newArrayList();
        planRepayComponentList.forEach(planRepayComponent -> {
            stagePlanRepayComponentList.add(StagePlanRepayComponent.builder()
                    .stageOrderNo(planRepayComponent.getStageOrderNo())
                    .stagePlanNo(planRepayComponent.getStagePlanNo())
                    .stageNo(planRepayComponent.getStageNo())
                    .build());
        });
        return stagePlanRepayComponentList;
    }

    /**
     * 计算资方应收金额
     * @param repaymentBill
     * @param principalTotal
     * @param feeTotal
     * @return
     */
    private Integer calFundTotalAmt(BaseRepaymentBill repaymentBill, Integer principalTotal, Integer feeTotal) {
        if(configFunctions.checkFundDeductPrincipalFeeAsset(repaymentBill.getAssetId())){
            // 特殊配置资金包资金扣资金应收按照客账本息计算。
            return principalTotal + feeTotal;
        }
        // 需要调用资方试算，构建资金方试算
        String rechargeType = fundConfig.getRechargeType(repaymentBill.getAssetBank().name(), repaymentBill.getAssetId());
        if (RechargeTypeEnum.ALL_RECHARGE.name().equals(rechargeType)
                || RechargeTypeEnum.PRINCIPAL_INTEREST_RECHARGE.name().equals(rechargeType)) {
            // 全回灌 || 本息回灌，回灌资方则调用资方试算获取扣款金额

            StageOrderItem stageOrderItem = repaymentBill.getStageOrderItemList().get(0);
            List<Integer> stageNoList = stageOrderItem.getStagePlanItemList().stream().map(stagePlanItem -> (int) stagePlanItem.getStageNo()).collect(Collectors.toList());
            CommonRepayTrialReq req = CommonRepayTrialReq.builder()
                    .bank(repaymentBill.getAssetBank().name())
                    .orderNo(stageOrderItem.getStageOrderNo())
                    .uid(repaymentBill.getUid())
                    .stageNoList(stageNoList)
                    .repayLiftToken(repaymentBill.getRepayApplyNo())
                    .build();
            CommonRepayTrialResp resp = bankGateWayClient.commonTrial(req);
            if (resp.getRepayAmount() == null || resp.getRepayAmount() <= 0) {
                throw REExceptionUtils.newServerException(ErrorCode.REPAY_COMPONENT_ERROR);
            }
            //特殊场景会出现大于客账总金额，取小
            return Math.min(resp.getRepayAmount(),repaymentBill.getRepayAmount());
        }
        // 非回灌资方(信托)按照客账本息计算扣款金额
        return principalTotal + feeTotal;
    }


    /**
     * 扣款单各项金额校验
     *
     * @param repaymentBill
     * @param deductBillList
     */
    private void checkDeductBillAmount(BaseRepaymentBill repaymentBill, List<DeductBill> deductBillList) {
        int deductBillAmountSum = deductBillList.stream().mapToInt(DeductBill::getDeductAmount).sum();
        int repaymentBillAmount = repaymentBill.getRepayAmount();
        if (deductBillAmountSum != repaymentBillAmount) {
            RE_LOG.warn(null, LogPayLoad.of(ErrorCode.REPAY_BILL_AMOUNT_ERROR.getMsg(), "deductBillAmountSum:" + deductBillAmountSum + ", repaymentBillAmount:" + repaymentBillAmount));
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_BILL_AMOUNT_ERROR);
        }
    }

    /**
     * 计算成分总金额
     *
     * @param stagePlanRepayComponentList
     * @param componentsEnum
     * @return
     */
    private Integer calAmt(List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList, ComponentsEnum componentsEnum) {
        List<RepayComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream().map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayComponentInfoList).flatMap(Collection::stream)
                .collect(Collectors.toList());
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepayComponentInfo::getRepayAmount).sum();
    }

    /**
     * 计算子成分金额
     *
     * @param stagePlanRepayComponentList
     * @param componentsEnum
     * @return
     */
    private Integer calAmt(List<RepayTrialV3Resp.StagePlanRepayComponent> stagePlanRepayComponentList, SubComponentsEnum componentsEnum) {
        List<RepaySubComponentInfo> repayComponentInfoList = stagePlanRepayComponentList.stream()
                .filter(item -> CollectionUtils.isNotEmpty(item.getSubRepayComponentInfo()))
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getSubRepayComponentInfo)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
        return repayComponentInfoList.stream().filter(item -> item.getComponentsEnum() == componentsEnum).mapToInt(RepaySubComponentInfo::getRepayAmount).sum();
    }


    private PayToolItem getPayTypeItem(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0);
    }
}
