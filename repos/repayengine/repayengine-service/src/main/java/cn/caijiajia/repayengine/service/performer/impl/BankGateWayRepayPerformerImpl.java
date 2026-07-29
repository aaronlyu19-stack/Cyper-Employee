package cn.caijiajia.repayengine.service.performer.impl;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.req.CipherRequest;
import cn.caijiajia.bankgateway.common.req.QueryTradeReq;
import cn.caijiajia.bankgateway.common.req.RepayListsReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.RepayResp;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.loan.feignclient.constant.ContractQueryRangeEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.config.GrayApiConfigs;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayChannel;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayComponentInfo;
import cn.caijiajia.repayengine.common.resp.StagePlanRepayComponent;
import cn.caijiajia.repayengine.domain.bill.deduct.DeductBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentBill;
import cn.caijiajia.repayengine.domain.bill.repayment.RepaymentStagePlanItem;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import cn.caijiajia.repayengine.domain.bo.wrapper.StageOrderWrapper;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.loan.LoanCoreQueryService;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductResultMonitor;
import cn.caijiajia.repayengine.service.monitor.annotation.DeductSubmitMonitor;
import cn.caijiajia.repayengine.service.performer.IRepayPerformer;
import cn.caijiajia.repayengine.service.performer.util.BankGatewayPerformerFunctions;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayQueryResult;
import cn.caijiajia.repayengine.service.repayapply.IRepayApplyService;
import cn.caijiajia.repayengine.service.repaymentbill.IRepaymentBillService;
import cn.caijiajia.repayengine.service.constants.Constant;
import cn.caijiajia.repayengine.service.repaytrial.IRepayCommonTrialService;
import cn.caijiajia.repayengine.service.repaytrial.repository.dto.RepayTrialBill;
import cn.caijiajia.repayengine.service.util.BizCodeGather;
import cn.caijiajia.repayengine.util.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * docking处理扣款及扣款结果查询执行类
 *
 * @author liMingLiang
 * @date 2018/12/5
 */
@Slf4j
@Service("bankGateWayRepayPerformer")
public class BankGateWayRepayPerformerImpl extends BaseBankGateWayRepayPerformer implements IRepayPerformer {

    private static final RELog RE_LOG = RELog.of(log);
    private static final String REPAY_FAIL_CODE = "REPAY_FAIL_CODE";

    @Autowired
    private CryptoUtils cryptoUtils;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private IRepaymentBillService repaymentBillService;

    @Autowired
    private BizCodeGather bizCodeGather;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private FocusLoanCoreRepayPerformerImpl focusLoanCoreRepayPerformer;
    @Autowired
    private LoanCoreQueryService loanCoreQueryService;
    @Autowired
    private BankGatewayPerformerFunctions bankGatewayPerformerFunctions;
    @Autowired
    private IRepayCommonTrialService repayTrialService;

    @Autowired
    private GrayApiConfigs grayApiConfigs;

    @Autowired
    private IRepayApplyService repayApplyService;

    @Autowired
    private PaymentRepayPerformerImpl paymentRepayPerformer;

    @Autowired
    private WeChatRepayPerformerImpl weChatRepayPerformer;

    @Autowired
    private ThirdPayRepayPerformerImpl thirdPayRepayPerformer;

    @Override
    @DeductSubmitMonitor
    public RepayQueryResult doRepay(BaseDeductBill deductBill) {
        // 灰度判断-小贷无担保资金包-根据支付方式路由
        boolean useV2 = grayApiConfigs.getXdUnsecuredAssetList().contains(deductBill.fetchExtInfo().getAssetId());
        if (useV2) {
            // 微信支付路由到weChatRepayPerformer
            if (PayType.WECHAT_PAY == deductBill.getPayType()) {
                return weChatRepayPerformer.doRepay(deductBill);
            }
            // 支付宝SDK支付路由到thirdPayRepayPerformer
            if (PayType.ALIPAY_SDK == deductBill.getPayType()) {
                return thirdPayRepayPerformer.doRepay(deductBill);
            }
            // 其他支付方式保持原有逻辑
            return paymentRepayPerformer.doRepayV2(deductBill);
        }
        // 在外层简单工厂选取该performer难度较高，难以排除线下还款等场景
        if (configFunctions.focusLoanCore(deductBill.getAssetBank(), deductBill.fetchExtInfo().getAssetId())) {
            return focusLoanCoreRepayPerformer.doRepay(deductBill);
        }
        List<String> stageOrderNoList = fetchBillStageOrderList(deductBill.getRepaymentBillNo());
        List<String> stagePlanNoList = fetchBillStagePlanList(deductBill.getRepaymentBillNo());
        RepayReq repayReq = buildRepayReqForBG(deductBill, stageOrderNoList, stagePlanNoList);
        repayReq.setRepayLiftToken(deductBill.fetchExtInfo().getBizSerial());
        repayReq.getExt().put("deductChannel", deductBill.getPayChannel());
        repayReq.getExt().put("bizCode", deductBill.fetchExtInfo().getBizCode());
        CipherRequest request = new CipherRequest();
        String bizCode = bizCodeGather.calcBizCodeV2(deductBill, repayReq);
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(repayReq)), bizCode), request);
        request.setBizCode(bizCode);
        RepayResp repayResp = bankGateWayClient.repay(request);

        // 轻资产同步还款 Vl3.2.0：BG返回需要验码时，保存验码信息到repay_apply扩展字段
        // needVerifyVcode 仅在 Vl3.2.0 同步还款场景下由BG返回true，其他场景BG不会设置此字段
        if (repayResp != null && BooleanUtils.isTrue(repayResp.getNeedVerifyVcode())) {
            repayApplyService.addExtInfoKV(deductBill.getRepayApplyNo(), Constant.EXT_VERIFY_REQUIRED, Boolean.TRUE.toString());
            if (StringUtils.isNotBlank(repayResp.getVcodeMobile())) {
                repayApplyService.addExtInfoKV(deductBill.getRepayApplyNo(), Constant.EXT_VERIFY_MOBILE, repayResp.getVcodeMobile());
            }
        }

        return buildRepayResp(deductBill, repayResp);
    }

    /**
     * 资方多订单扣款接口
     * @param deductBill
     * @return
     */
    @DeductSubmitMonitor
    public RepayQueryResult doMultiRepay(BaseDeductBill deductBill, RepaymentBillHandleForDcp repaymentBillHandleForDcp){

        List<String> orderNoList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStageOrderNo).collect(Collectors.toList());
        List<String> planNoList = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getStagePlanRepayComponentList().stream().map(StagePlanRepayComponent::getStagePlanNo).collect(Collectors.toList());
        //订单明细
        List<StageOrderWrapper> stageOrderWrapperList = loanCoreQueryService.listRepayStageOrderWrapper(deductBill.getUid(),
                orderNoList, planNoList, ContractQueryRangeEnum.BNP.getRange(),
                null, Lists.newArrayList(BusinessTypeEnum.ENJOY_PAY,BusinessTypeEnum.FUN_PAY),
                Lists.newArrayList(StageOrderStatus.LENDING, StageOrderStatus.EXCEED), CommonConst.FLAG_Y);

        Map<String, List<RepayComponentInfo>> planAmtMap = repaymentBillHandleForDcp.getRepayTrialPlanListComponent().getStagePlanRepayComponentList().stream().collect(Collectors.toMap(StagePlanRepayComponent::getStagePlanNo, StagePlanRepayComponent::getRepayComponentInfoList));
        List<RepayListsReq.StagePlanBo> stagePlanBoList = Lists.newArrayList();
        stageOrderWrapperList.forEach(stageOrderWrapper -> {
            stageOrderWrapper.getStagePlanList().forEach(stagePlan -> {
                RepayListsReq.StagePlanBo stagePlanBo = RepayListsReq.StagePlanBo.builder()
                        .stageOrderNo(stageOrderWrapper.getStageOrderNo())
                        .totalStage(stageOrderWrapper.getTotalStage())
                        .stage(stagePlan.getStageNo())
                        .repayTotal(planAmtMap.get(stagePlan.getStagePlanNo()).stream().filter(item -> item.getComponentsEnum() != null && item.getComponentsEnum() != ComponentsEnum.AMOUNT).mapToInt(RepayComponentInfo::getRepayAmount).sum())
                        .totalAmount(stagePlan.getAmount())//应还总金额
                        .principal(stagePlan.getPrincipal())//应还总本金
                        .interest(stagePlan.getFee())//应还总利息
                        .penaltyInterest(stagePlan.getInterest())//应还总罚息
                        .warrantyFee(stagePlan.getWarrantyFee())//应还总担保费
                        .build();

                stagePlanBoList.add(stagePlanBo);
            });
        });
        //构建入参
        RepayListsReq repayListsReq = RepayListsReq.builder().bank(deductBill.getAssetBank().name())
                .bizSerial(deductBill.getDeductBillNo())
                .repayTotal(deductBill.getDeductAmount())
                .repayTypeEnum(RepayTypeEnum.ONLINE)
                .uid(deductBill.getUid())
                .cardNo(deductBill.getPayToolItem().getPayInstrumentNo())
                .stagePlanListsMap(stagePlanBoList.stream().collect(Collectors.groupingBy(RepayListsReq.StagePlanBo::getStageOrderNo)))
                .build();
        JSONObject ext = new JSONObject();
        ext.put("repayApplyDate", DateUtil.toDate(deductBill.fetchExtInfo().getRepayApplyDate()));
        ext.put(CommonConst.BIZ_FACTS_KEY_DCP_EARLY_REPAY_CURR_PLAN,deductBill.fetchExtInfo().getDcpEarlyRepayCurrPlanFlag());
        repayListsReq.setExt(ext);
        RepayResp repayResp = bankGateWayClient.doMultiRepay(repayListsReq);

        return buildRepayResp(deductBill, repayResp);
    }


    public RepayQueryResult doIncome(BaseDeductBill deductBill, RepayWay repayWay) {
        List<String> stageOrderNoList = fetchBillStageOrderList(deductBill.getRepaymentBillNo());
        List<String> stagePlanNoList = fetchBillStagePlanList(deductBill.getRepaymentBillNo());
        RepayReq repayReq = buildRepayReqForBG(deductBill, stageOrderNoList, stagePlanNoList);
        repayReq.setRepayTypeEnum(repayWay == RepayWay.AO_OFFLINE ? RepayTypeEnum.OFFLINE : RepayTypeEnum.ONLINE);
        repayReq.getExt().put("repayWay", repayWay);
        repayReq.getExt().put("transTime", deductBill.fetchExtInfo().getTransChannelApplyTime());
        repayReq.getExt().put("repayTime", deductBill.fetchExtInfo().getTransChannelFinalTime());
        repayReq.getExt().put("settle", BooleanUtils.isTrue(deductBill.fetchExtInfo().getEarlySettle())
                || BooleanUtils.isTrue(deductBill.fetchExtInfo().getPlanSettle()));
        CipherRequest request = new CipherRequest();
        String bizCode = bizCodeGather.calcBizCodeV2(deductBill, repayReq);
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSON.parseObject(JSON.toJSONString(repayReq)), bizCode), request);
        request.setBizCode(bizCode);
        RepayResp repayResp = bankGateWayClient.repay(request);
        return buildRepayRespForIncome(repayResp);
    }

    private List<String> fetchBillStagePlanList(String repaymentBillNo) {
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true);
        return repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStagePlanNo).collect(Collectors.toList());
    }

    private List<String> fetchBillStageOrderList(String repaymentBillNo) {
        RepaymentBill repaymentBill = repaymentBillService.getByRepaymentBillNo(repaymentBillNo, true);
        return repaymentBill.getStagePlanItemList().stream().map(RepaymentStagePlanItem::getStageOrderNo).collect(Collectors.toList());
    }

    @Override
    @DeductResultMonitor
    public RepayQueryResult doQuery(BaseDeductBill deductBill) {
        // 灰度判断-小贷无担保资金包-根据支付方式路由
        boolean useV2 = grayApiConfigs.getXdUnsecuredAssetList().contains(deductBill.fetchExtInfo().getAssetId());
        if (useV2) {
            // 微信支付路由到weChatRepayPerformer
            if (PayType.WECHAT_PAY == deductBill.getPayType()) {
                return weChatRepayPerformer.doQuery(deductBill);
            }
            // 支付宝SDK支付路由到thirdPayRepayPerformer
            if (PayType.ALIPAY_SDK == deductBill.getPayType()) {
                return thirdPayRepayPerformer.doQuery(deductBill);
            }
            // 其他支付方式保持原有逻辑
            return paymentRepayPerformer.doQueryV2(deductBill);
        }
        // 在外层简单工厂选取该performer难度较高，难以排除线下还款等场景
        if (configFunctions.focusLoanCore(deductBill.getAssetBank(), deductBill.fetchExtInfo().getAssetId())) {
            return focusLoanCoreRepayPerformer.doQuery(deductBill);
        }
        QueryTradeReq req = new QueryTradeReq();
        req.setBank(deductBill.getAssetBank().name());
        req.setBizSerial(deductBill.getIncomeSerialNo());
        req.setUid(deductBill.getUid());
        req.setForceQuery(false);
        req.setRepayLiftToken(deductBill.fetchExtInfo().getBizSerial());
        RepayResp repayResp = bankGateWayClient.queryRepayStatus(req);
        return buildRepayResp(deductBill, repayResp);
    }

    public RepayResp doIncomeQuery(BaseDeductBill deductBill) {
        QueryTradeReq req = new QueryTradeReq();
        req.setBank(deductBill.getAssetBank().name());
        req.setBizSerial(deductBill.getIncomeSerialNo());
        req.setUid(deductBill.getUid());
        req.setForceQuery(false);
        RepayResp repayResp = bankGateWayClient.queryRepayStatus(req);
        return refreshRepayResp(repayResp);
    }

    public RepayQueryResult doFundIncome(DeductBill deductBill, RepayWay repayWay) {
        List<String> stageOrderNoList = fetchBillStageOrderList(deductBill.getRepaymentBillNo());
        List<String> stagePlanNoList = fetchBillStagePlanList(deductBill.getRepaymentBillNo());
        RepayReq repayReq = buildRepayReqForBG(deductBill, stageOrderNoList, stagePlanNoList);
        repayReq.setRepayTypeEnum(deductBill.getPayChannel() == PayChannel.DOCKING ? RepayTypeEnum.ONLINE : RepayTypeEnum.OFFLINE);
        repayReq.getExt().put("repayWay", repayWay);
        repayReq.getExt().put("transTime", deductBill.fetchExtInfo().getTransChannelApplyTime());
        repayReq.getExt().put("repayTime", deductBill.fetchExtInfo().getTransChannelFinalTime());
        repayReq.getExt().put("settle", BooleanUtils.isTrue(deductBill.fetchExtInfo().getEarlySettle()));
        repayReq.setLoanIncomeStagePlanBos(buildLoanIncomeBoList(deductBill.getRepaymentBillNo()));
        CipherRequest request = new CipherRequest();
        String bizCode = deductBill.getAssetBank().name();
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSON.parseObject(JSON.toJSONString(repayReq)), bizCode), request);
        request.setBizCode(bizCode);
        RepayResp repayResp = bankGateWayClient.repay(request);
        return buildRepayRespForIncome(repayResp);
    }

    private List<RepayReq.LoanIncomeStagePlanBo> buildLoanIncomeBoList(String repaymentBillNo) {
        List<RepayReq.LoanIncomeStagePlanBo> loanIncomeStagePlanBoList = Lists.newArrayList();
        RepayTrialBill repayTrialBill = repayTrialService.safetyGetOneByTrialBillNo(repaymentBillNo);
        repayTrialBill.getTrialResultComponent().getStageOrderRepayComponentList().forEach(stageOrderRepayComponent -> {
            stageOrderRepayComponent.getStagePlanRepayComponentList().stream().filter(item -> item.getPlanRepayAmount() > 0).forEach(stagePlanRepayComponent -> {
                loanIncomeStagePlanBoList.add(RepayReq.LoanIncomeStagePlanBo.builder()
                        .stageOrderNo(stagePlanRepayComponent.getStageOrderNo())
                        .stagePlanNo(stagePlanRepayComponent.getStagePlanNo())
                        .stage(stagePlanRepayComponent.getStageNo())
                        .principal(stagePlanRepayComponent.getRepayComponentInfoList().stream().filter(item -> ComponentsEnum.PRINCIPAL == item.getComponentsEnum())
                                    .mapToInt(RepayComponentInfo::getRepayAmount).sum())
                        .fee(stagePlanRepayComponent.getRepayComponentInfoList().stream().filter(item -> ComponentsEnum.FEE == item.getComponentsEnum())
                                .mapToInt(RepayComponentInfo::getRepayAmount).sum())
                        .interest(stagePlanRepayComponent.getRepayComponentInfoList().stream().filter(item -> ComponentsEnum.INTEREST == item.getComponentsEnum())
                                .mapToInt(RepayComponentInfo::getRepayAmount).sum())
                        .build());
            });
        });
        return loanIncomeStagePlanBoList;
    }

    private RepayQueryResult buildRepayRespForIncome(RepayResp repayResp) {
        if (repayResp == null) {
            return RepayQueryResult.builder()
                    .result(RepayQueryResult.RepayResult.UNKNOWN)
                    .build();
        }
        RepayQueryResult result = RepayQueryResult.builder()
                .result(Enums.getIfPresent(RepayQueryResult.RepayResult.class, repayResp.getTransResult()).orNull())
                .build();
        if (result.getResult() == RepayQueryResult.RepayResult.UNKNOWN) {
            result.setResult(RepayQueryResult.RepayResult.SUCCESS);
        }
        return result;
    }

    private RepayResp refreshRepayResp(RepayResp repayResp) {
        if (repayResp == null) {
            return RepayResp.builder()
                    .transResult(RepayQueryResult.RepayResult.UNKNOWN.name())
                    .build();
        }
        repayResp.setTransResult(Enums.getIfPresent(RepayQueryResult.RepayResult.class, repayResp.getTransResult()).or(RepayQueryResult.RepayResult.UNKNOWN).name());
        return repayResp;
    }



    private RepayQueryResult buildRepayResp(BaseDeductBill deductBill, RepayResp repayResp) {
        if (repayResp == null) {
            return RepayQueryResult.builder()
                    .result(RepayQueryResult.RepayResult.UNKNOWN)
                    .build();
        }
        RepayQueryResult repayResult = new RepayQueryResult();
        repayResult.setResult(Enums.getIfPresent(RepayQueryResult.RepayResult.class, repayResp.getTransResult()).or(RepayQueryResult.RepayResult.UNKNOWN));
        bankGatewayPerformerFunctions.refreshResult(deductBill, repayResult, repayResp);
        repayResult.fetchExtInfo().setRepayChannel(repayResp.getChannel());
        repayResult.fetchExtInfo().setMessage(repayResp.getMessage());
        //2022年08月01日10:21:00新增逻辑，渠道方返回实际扣款卡号则以渠道方卡号为准。
        repayResult.fetchExtInfo().setRepayCardNo(StringUtils.isNotBlank(repayResp.getRepayCard()) ? repayResp.getRepayCard() : null);

        if (repayResult.getResult() == RepayQueryResult.RepayResult.FAILED || repayResult.getResult() == RepayQueryResult.RepayResult.UNKNOWN) {
            repayResult.fetchExtInfo().setCode(getDockingFailCode(repayResp.getExt()));
            repayResult.setSuccessAmount(0);
            return repayResult;
        }

        if (repayResp.getRepaySuccessPlans() != null) {
            int amount = 0;
            for (RepayResp.RepaySuccessPlans repaySuccessPlan : repayResp.getRepaySuccessPlans()) {
                amount += repaySuccessPlan.getAmount();
            }
            repayResult.setSuccessAmount(amount);
        } else {
            repayResult.setSuccessAmount(deductBill.getDeductAmount());
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && StringUtils.isBlank(repayResult.fetchExtInfo().getRepayChannel())) {
            throw REExceptionUtils.newServerException(ErrorCode.REPAY_PAYMENT_CHANNEL_INTERCEPT, "BG");
        }
        if (RepayQueryResult.RepayResult.SUCCESS == repayResult.getResult() && repayResp.getRepayAmount() != null && repayResp.getRepayAmount() > 0) {
            repayResult.setRepaySuccessAmount(repayResp.getRepayAmount());
        }
        return repayResult;
    }

    private String getDockingFailCode(Map<String, Object> ext) {
        if(MapUtils.isEmpty(ext)){
            return null;
        }
        Object ob = ext.get(REPAY_FAIL_CODE);
        if(ob instanceof String){
            return ob.toString();
        }
        return null;
    }

    public RepayQueryResult checkFundDeduct(DeductBill deductBill, RepayWay repayWay) {
        List<String> stageOrderNoList = fetchBillStageOrderList(deductBill.getRepaymentBillNo());
        List<String> stagePlanNoList = fetchBillStagePlanList(deductBill.getRepaymentBillNo());
        RepayReq repayReq = buildRepayReqForBG(deductBill, stageOrderNoList, stagePlanNoList);
        repayReq.getExt().put("channel", null);
        CipherRequest request = new CipherRequest();
        String bizCode = bizCodeGather.calcBizCodeV2(deductBill, repayReq);
        REUtils.transMap2Bean(cryptoUtils.encryptBody(JSONObject.parseObject(JSONObject.toJSONString(repayReq)), bizCode), request);
        request.setBizCode(bizCode);
        RepayResp repayResp = bankGateWayClient.repay(request);
        return buildRepayRespForIncome(repayResp);

    }
}
