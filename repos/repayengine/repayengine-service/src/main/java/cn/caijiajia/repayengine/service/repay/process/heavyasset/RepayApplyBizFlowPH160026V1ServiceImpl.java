package cn.caijiajia.repayengine.service.repay.process.heavyasset;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StageOrderItem;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.configuration.FundConfig;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.constants.RouteFactConstants;
import cn.caijiajia.repayengine.service.flowtrace.FlowTraceBo;
import cn.caijiajia.repayengine.service.flowtrace.RepayFlowTraceProxy;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.repay.process.annotation.Process;
import cn.caijiajia.repayengine.service.repay.process.impl.AbstractRepayBizFlowServiceImpl;
import cn.caijiajia.repayengine.service.repaymentbill.util.RepaymentBillUtils;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.dto.RepayTrialV3Resp;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.route.decisionroute.DecisionRouteFactCreator;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description: 渠道策略入参
 */

@Slf4j
@Process(BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026V1)
public class RepayApplyBizFlowPH160026V1ServiceImpl extends AbstractRepayBizFlowServiceImpl {
    private static final RELog RE_LOG = RELog.of(log);


    @Autowired
    private RepayFlowTraceProxy repayFlowTraceProxy;
    @Autowired
    private IRepayCommonTrialService repayTrialService;
    @Autowired
    private BankGateWayClient bankGateWayClient;
    @Autowired
    private FundConfig fundConfig;
    @Autowired
    private ConfigFunctions configFunctions;

    @Override
    public void init() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public String getName() {
        return BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_PH160026V1;
    }


    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            dealInitFacts(processContext);
        } catch (Exception e) {
            RE_LOG.warn(e, "策略输入项准备「PH160026」异常");
            throw e;
        }
    }

    private void dealInitFacts(ProcessContext<RepayContext> processContext) {

        RepayApplyContext repayContext = (RepayApplyContext) processContext.getRequestParam();
        RepayApplyBo repayApplyBo = repayContext.getBo();

        //添加还款视图埋点
        repayFlowTraceProxy.repayApplyStrategy(FlowTraceBo.builder().uid(repayContext.getUid()).repayLifeToken(repayContext.getBizSerial()).build());


        Map<String, Object> routeFacts = Maps.newHashMap();
        String payType = getPayType(repayContext.getBo().getPayToolItemList());
        routeFacts.put(RouteFactConstants.UID, repayContext.getUid());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PAY_TYPE, payType);
        //线下还款场景，不过多设置参数数据
        if(PayType.AO_OFFLINE_PAY.name().equals(payType)){
            processContext.addFacts(routeFacts);
            return;
        }

        //只有支付宝、微信支付且是多订单打包还款时才会走到此逻辑，一笔还款交易只调用一次策略。
        if (PayType.ALIPAY_SDK.name().equals(payType)
                || PayType.WECHAT_PAY.name().equals(payType)) {
            List<StageOrderItem> stageOrderItemList = repayApplyBo.getRepaymentBillList().get(0).getStageOrderItemList();
            if (CollectionUtils.isNotEmpty(stageOrderItemList) && stageOrderItemList.size() > 1) {
                routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, true);
                processContext.addFacts(routeFacts);
                return;
            }
        }

        // 走到此逻辑时，必定是按照单订单调策略。所以必为false。
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_PACK_REPAY, false);

        BaseRepaymentBill repaymentBill = RepaymentBillUtils.safetyBaseRepaymentBill(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        // 所有分期
        List<StagePlanItem> stagePlanItemList = RepaymentBillUtils.safetyBaseRepaymentBillStagePlanInfoList(repayApplyBo.getCurrentRepaymentBillNo(), repayApplyBo.getRepaymentBillList());
        //还款日最早的分期
        StagePlanItem stagePlanItem = stagePlanItemList.stream()
                .min(Comparator.comparing(StagePlanItem::getRepaymentDate))
                .orElseThrow(() -> REExceptionUtils.newServerException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND));

        BankEnum assetBank = stagePlanItem.getAssetBank();
        String assetBankName = assetBank.name();
        String assetId = stagePlanItem.getAssetId();
        String assetKey = assetBankName + Constant.MIDDLE_LINE_SPLIT_CHAR + assetId;

        //还款试算明细
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repaymentBill.getRepaymentBillBaseNo());
        List<String> stagePlanNoList = stagePlanItemList.stream()
                .map(StagePlanItem::getStagePlanNo)
                .collect(Collectors.toList());
        //当前还款单对应的试算明细
        List<RepayTrialV3Resp.StagePlanRepayComponent> planRepayComponentList = repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().stream()
                .map(RepayTrialV3Resp.StageOrderRepayComponent::getStagePlanRepayComponentList)
                .flatMap(Collection::stream)
                .filter(trialStagePlanItem -> stagePlanNoList.contains(trialStagePlanItem.getStagePlanNo()))
                .collect(Collectors.toList());
        // 是否全额还款
        boolean planAllPayOff = planRepayComponentList.stream()
                .map(RepayTrialV3Resp.StagePlanRepayComponent::getPlanAllPayOff)
                .allMatch(BooleanUtils::isTrue);

        BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(assetBankName, assetId, stagePlanItem.getStageOrderNo(), repayContext.getUid());
        //资方要求协议支付配置
        Boolean protocolPaymentConfig = fundConfig.getProtocolPaymentConfig(assetBankName, assetId);

        //还款场景列表
        List<String> repaySceneList = planRepayComponentList.stream().filter(item -> StringUtils.isNotBlank(item.getRepayScene())).map(RepayTrialV3Resp.StagePlanRepayComponent::getRepayScene).distinct().collect(Collectors.toList());


        routeFacts.put(RouteFactConstants.ASSET_BANK, assetBankName);
        routeFacts.put(RouteFactConstants.ASSET_ID, assetId);
        routeFacts.put(RouteFactConstants.ORDER_CHANNEL, stagePlanItem.getChannel());

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_COMPONENTS, stagePlanItemList.stream()
                .anyMatch(DecisionRouteFactCreator::calcDownAmountForStagePlan));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_DOWN_BY_PLAN_ALL_COMPONENTS, stagePlanItemList.stream()
                .anyMatch(DecisionRouteFactCreator::calcDownAllAmount));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ASSET_PAY_OFF, getBankStatusByPlan(bankStageOrderBo, stagePlanItemList));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_DAYS, fundConfig.getIsOverdueLimit(stagePlanItem.getRepaymentDate(), assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_OVERDUE_LIMIT_TIME, fundConfig.getIsOverdueLimitTime(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_CUT_DEDUCT, fundConfig.checkCutDeductTime(stagePlanItem.getRepaymentDate(),assetBankName,assetId));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_ALL_AMOUNT_REPAY, planAllPayOff);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_IN_DARK_TIME, fundConfig.compareNowAndExeDate(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_BUSINESS_TYPE, stagePlanItem.getBusinessType().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_ORDER_NO, stagePlanItem.getStageOrderNo());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_WAY, repayApplyBo.getRepayWay().name());
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_COMPENSATOR, fundConfig.getCompensator(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_WAY, fundConfig.getDeductWay(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROJECT_IS_END, fundConfig.checkProjectEnd(assetKey));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_IS_BOTH_WARRANTYFEE_ORDER, BooleanUtils.isTrue(stagePlanItem.getBothWarrantyFeeOrder()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_FLAG, getDeductFlag(bankStageOrderBo, stagePlanItemList));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_DEDUCT_COMPONENT, fundConfig.getFundDeductComponent(assetBankName, assetId));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_FUND_ATTRIBUTE, fundConfig.getFundAttribute(assetBankName, assetId));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_PROTOCOL_PAYMENT_CONFIG, protocolPaymentConfig);
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_CARD_FUND_SIGNED, bankGateWayClient.isFundSigned(assetBankName,repayContext.getUid(),protocolPaymentConfig,repayContext.getBo().getPayToolItemList()));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_REPAY_SCENE_LIST, repaySceneList);

        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_FUND_TAG, refreshFundTag(bankStageOrderBo));
        routeFacts.put(RouteFactConstants.DEDUCT_CHANNEL_AMC_CODE, stagePlanItem.getAmcCode());

        //清除前一次策略结果
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_DECISION_RESULT);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PAYMENT_DEDUCT_SUPPORTED);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_THREE_PARTY_SPLIT_ACCOUNT);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_SPLIT_PROFITS_TYPE);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_REPAY_CHANNEL);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_PRINCIPAL_BIZ_CODE);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_REPAY_CHANNEL);
        processContext.getFacts().remove(RouteFactConstants.DEDUCT_CHANNEL_FEE_BIZ_CODE);
        processContext.addFacts(routeFacts);

    }

    /**
     * 校验订单是否存在资金HOLD中表示
     * 任一分期在HOLD账中则认为HOLD账
     * @param bankStageOrderBo 资方订单明细
     * @return HOLD标识
     */
    private String refreshFundTag(BankStageOrderBo bankStageOrderBo) {
        if (bankStageOrderBo == null) {
            return CommonConst.NORMAL;
        }
        if(bankStageOrderBo.getStagePlans().stream().filter(item -> item.getHoldFlag() != null).anyMatch(item -> BooleanUtils.isTrue(item.getHoldFlag()))){
            return CommonConst.HOLD;
        }
        return CommonConst.NORMAL;
    }

    private String getDeductFlag(BankStageOrderBo bankStageOrderBo, List<StagePlanItem> stagePlanItemList) {
        if (bankStageOrderBo == null) {
            return null;
        }
        if (CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, bankStageOrderBo.getOrderNo());
        }
        List<BankStagePlanBo> repayStagePlanList = bankStageOrderBo.getStagePlans().stream()
                .filter(t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo()) && StringUtils.isNotBlank(t.getDeductFlag()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(repayStagePlanList) || repayStagePlanList.get(0) == null) {
            return null;
        }
        return repayStagePlanList.get(0).getDeductFlag();

    }

    private String getPayType(List<PayToolItem> payToolItemList) {
        if (payToolItemList.size() != 1) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAY_TOOL_ERROR, JSON.toJSONString(payToolItemList));
        }
        return payToolItemList.get(0).getPayType().name();
    }


    private Boolean getBankStatusByPlan(BankStageOrderBo bankStageOrderBo,
                                        List<StagePlanItem> stagePlanItemList) {

        if (bankStageOrderBo == null) {
            return true;
        }
        if (CollectionUtils.isEmpty(bankStageOrderBo.getStagePlans())) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_STAGE_PLAN_NOT_FOUND, bankStageOrderBo.getOrderNo());
        }
        List<BankStagePlanBo> repayStagePlans = bankStageOrderBo.getStagePlans().stream().filter(
                t -> stagePlanItemList.stream().anyMatch(t2 -> t2.getStageNo() == t.getStageNo())
        ).collect(Collectors.toList());
        return repayStagePlans.stream().anyMatch(item -> StagePlanStatusEnum.PAY_OFF.name().equals(item.getFundStatus())
                                                        || BooleanUtils.isTrue(item.getIsPreMargin()));
    }

    private BankStageOrderBo getBankStageOrderBo(String bankName, String assetId, String orderNo, String uid) {
        //策略入参默认处理，已配置的资金包不需要获取资方状态，按照资方已结清处理。主要针对历史老资金包。
        if (configFunctions.checkBankAsset(bankName, assetId)) {
            return null;
        }
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(orderNo)
                .bank(bankName)
                .uid(uid)
                .build();
        BankStageOrderBo stageOrder = bankGateWayClient.getStageOrder(getStageOrderReq);
        if (Objects.isNull(stageOrder)) {
            throw REExceptionUtils.newServerException(ErrorCode.STAGE_ORDER_CAN_NOT_FOUND_FOR_QUERY);
        }
        return stageOrder;
    }

    @Override
    public ProcessResult process(RepayApplyContext repayContext) {
        return createSuccessProcessResult();
    }
}
