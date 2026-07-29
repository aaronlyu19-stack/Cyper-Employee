package cn.caijiajia.repayengine.service.repay.process.impl;

import cn.caijiajia.accountingconfig.AccountingConfigProvider;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleReq;
import cn.caijiajia.bankgateway.common.bo.FundCanSettleResp;
import cn.caijiajia.bankgateway.common.req.GetStageOrderReq;
import cn.caijiajia.bankgateway.common.req.PreRepayReq;
import cn.caijiajia.bankgateway.common.resp.PreRepayResp;
import cn.caijiajia.bankgateway.rpc.BankgatewayRpc;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feeclearing.common.req.settle.SettleTrialReq;
import cn.caijiajia.feeclearing.common.req.splitprofitstrial.SplitProfitsTrialReq;
import cn.caijiajia.feeclearing.common.resp.settle.SettleTrialResp;
import cn.caijiajia.feeclearing.common.resp.splitprofitstrial.SplitProfitsTrialResp;
import cn.caijiajia.feeclearing.rpc.feign.SettleCalculateFeignClient;
import cn.caijiajia.feeclearing.rpc.feign.SplitProfitsTrialFeignClient;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.repayengine.client.feign.BankGateWayClient;
import cn.caijiajia.repayengine.common.constant.BizFlowConstants;
import cn.caijiajia.repayengine.common.constant.CommonConst;
import cn.caijiajia.repayengine.common.enums.ErrorCode;
import cn.caijiajia.repayengine.common.enums.PayType;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.common.StagePlanItem;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.DebitCardPayTool;
import cn.caijiajia.repayengine.domain.bo.paytool.impl.PayToolItem;
import cn.caijiajia.repayengine.domain.bo.repay.RepayApplyBo;
import cn.caijiajia.repayengine.domain.context.RepayApplyContext;
import cn.caijiajia.repayengine.domain.context.RepayContext;
import cn.caijiajia.repayengine.service.clearing.IClearingService;
import cn.caijiajia.repayengine.service.clearing.dto.ClearingReqParam;
import cn.caijiajia.repayengine.service.handler.PayToolsHandler;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.repay.bill.handler.RepaymentBillSplitter;
import cn.caijiajia.repayengine.util.NumberUtils;
import cn.caijiajia.repayengine.util.REExceptionUtils;
import cn.caijiajia.repayengine.util.RELog;
import cn.caijiajia.repayengine.util.REUtils;
import cn.caijiajia.repayengine.util.dto.LogPayLoad;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 应还本息费初始化节点
 */
@Slf4j
@Builder
@Getter
@Setter
public class RepayApplyBizFlowP040020S4ServiceImpl extends AbstractRepayBizFlowServiceImpl {

    private static final RELog RE_LOG = RELog.of(log);

    @Autowired
    private RepaymentBillSplitter repaymentBillSplitter;

    @Autowired
    private BankGateWayClient bankGateWayClient;

    @Autowired
    private ConfigFunctions configFunctions;

    @Autowired
    private PayToolsHandler payToolsHandler;

    @Autowired
    private SplitProfitsTrialFeignClient splitProfitsTrialFeignClient;

    @Autowired
    private SettleCalculateFeignClient settleCalculateFeignClient;

    @Autowired
    private BankgatewayRpc bankgatewayRpc;

    @Autowired
    private AccountingConfigProvider accountingConfigProvider;

    @Autowired
    private IClearingService clearingService;

    @Override
    public void init() {
        this.currentPid = BizFlowConstants.REPAY_APPLY_SUBMIT_PROCESS_NODE_P040020S4;

    }

    @Override
    public void initFacts(ProcessContext<RepayContext> processContext) {
        try {
            //先清空上一次决策结果
            processContext.getFacts().remove(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_BY_ROUTE);
            RepayApplyContext context = (RepayApplyContext) processContext.getRequestParam();
            RepayApplyBo repayApplyBo = context.getBo();
            repayApplyBo.setCurrentRepaymentBillNo(StringUtils.EMPTY);
            Optional<BaseRepaymentBill> repaymentBillOpt = repayApplyBo.getRepaymentBillList().stream()
                    .filter(Objects::nonNull)
                    .filter(repaymentBill -> ObjectUtils.isEmpty(repaymentBill.getDecisionRoute()))
                    .findFirst();

            //决策结束，跳过解决流程
            if (repaymentBillOpt.isPresent()) {
                //决策未结束，继续执行决策
                repaymentBillOpt.ifPresent(repaymentBill -> {
                    repayApplyBo.setCurrentRepaymentBillNo(repaymentBill.getRepaymentBillNo());
                    repaymentBill.setDecisionRoute(Boolean.FALSE);
                    boolean thirdPayFlag = CollectionUtils.isNotEmpty(repayApplyBo.getPayToolItemList()) && repayApplyBo.getPayToolItemList().size() == 1 && PayType.ALIPAY_SDK == repayApplyBo.getPayToolItemList().get(0).getPayType();
                    processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_BY_ROUTE, thirdPayFlag || configFunctions.repayChannelByRoute(repaymentBill.getAssetBank(), repaymentBill.getAssetId()));
                });
            } else {
                processContext.getFacts().put(CommonConst.BIZ_FACTS_KEY_REPAY_CHANNEL_DECISION_FINISHED, Boolean.TRUE);
            }

        } catch (Exception e) {
            RE_LOG.warn(e, "bizFlow流程P040020节点处理发生异常");
            throw e;
        }
    }

    @Override
    public void destroy() {

    }

    /**
     * 本息费信息初始化
     */
    @Override
    public ProcessResult process(RepayApplyContext repayApplyContext) {

        RepayApplyBo repayApplyBo = repayApplyContext.getBo();

        try {
            repayApplyBo.getRepaymentBillList().forEach(repaymentBillItem -> {
                if (repaymentBillItem.getRepaymentBillNo().equals(repayApplyBo.getCurrentRepaymentBillNo()) && BooleanUtils.isFalse(repaymentBillItem.getDecisionRoute())) {
                    List<PayToolItem> payToolItemList = repayApplyBo.getPayToolItemList();
                    List<PayToolItem> reservedPayToolList = payToolsHandler.getPayToolsByPayType(payToolItemList, PayType.DEBIT_CARD);
                    String payInstrumentNo = null;
                    if(CollectionUtils.isNotEmpty(reservedPayToolList)){
                        payInstrumentNo = calcCardNo(reservedPayToolList.get(0));
                    }
                    if(CollectionUtils.isEmpty(reservedPayToolList)
                            && !configFunctions.needPreRepayCheck(repaymentBillItem.getAssetBank(),repaymentBillItem.fetchExtInfo().getAssetId(),payToolItemList.stream().map(PayToolItem::getPayType).distinct().collect(Collectors.toList()))){
                        return;
                    }

                    PreRepayResp preRepayResp = repayRouteByPreRepay(payInstrumentNo, repaymentBillItem, repayApplyBo.getRepayWay(),repayApplyContext.getBizSerial());

                    refreshRepaymentBillExtInfo(repaymentBillItem, preRepayResp);

                    repaymentBillItem.fetchExtInfo().setClaimed(preRepayResp.getIsClaim());

                    splitAmountForFuqihxb(preRepayResp, repaymentBillItem.getAssetBank(), repaymentBillItem);

                    // 三方分账 保存信息到 repaymentBill 目前只有大地保险、福祺华夏
                    threePartySplitAccount(repayApplyBo, repaymentBillItem.getAssetBank(), repaymentBillItem);
                }
            });
        } catch (Exception e) {
            RE_LOG.suppressWarn(e, LogPayLoad.of("应还本息费初始化发生异常", null));
            return createErrorProcessResult(e.getMessage());
        }

        return createSuccessProcessResult();
    }


    private PreRepayResp repayRouteByPreRepay(String payInstrumentNo, BaseRepaymentBill repaymentBillItem, RepayWay repayWay,String bizSerial) {
        List<StagePlanItem> stagePlanItemList = repaymentBillItem.getStageOrderItemMap().values().stream().flatMap(Collection::stream).collect(Collectors.toList());

        // 还款请求分期上总金额
        int remainAmount = 0;
        if (configFunctions.deductByDocking(repaymentBillItem.getAssetBank(), repaymentBillItem.fetchExtInfo().getAssetId()) || configFunctions.deductByOnce(repaymentBillItem.getAssetBank())) {
            remainAmount = repaymentBillItem.getRepayAmount();
        } else {
            remainAmount = stagePlanItemList.stream().mapToInt(StagePlanItem::getPrincipalFee).sum();
        }

        PreRepayResp preRepayResp = getPreRepayResp(repaymentBillItem, payInstrumentNo, stagePlanItemList, remainAmount, repayWay,bizSerial);

        if (!configFunctions.repayChannelByRoute(repaymentBillItem.getAssetBank(), repaymentBillItem.fetchExtInfo().getAssetId()) && preRepayResp.getChannel() == null) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAYCAHNNEL_NOT_NULL, repaymentBillItem.getAssetBank());
        }
        return preRepayResp;
    }

    private void splitAmountForFuqihxb(PreRepayResp preRepayResp, BankEnum assetBank, BaseRepaymentBill repaymentBill) {
        if (BankEnum.FUQIHXB != assetBank) {
            return;
        }
        repaymentBill.fetchExtInfo().setClaimed(BooleanUtils.isTrue(preRepayResp.getIsClaim()));
        int bankAmount = NumberUtils.intValue(preRepayResp.getBankAmount());
        int shuheAmount = NumberUtils.intValue(preRepayResp.getShuheAmount());
        if (repaymentBill.getRepayAmount() != bankAmount + shuheAmount) {
            return;
        }
        repaymentBill.fetchExtInfo().setFuqihxbV2(Boolean.TRUE);
        repaymentBill.fetchExtInfo().setThreePartySplitAccount(Boolean.TRUE);
        repaymentBill.fetchExtInfo().setShareAmount(bankAmount);
        repaymentBill.fetchExtInfo().setShuheAmount(shuheAmount);
    }

    /**
     * 设置分账信息
     */
    private void threePartySplitAccount(RepayApplyBo repayApplyBo, BankEnum assetBank, BaseRepaymentBill repaymentBill) {

        // 大地特殊分账
        if (configFunctions.dadiAsset(assetBank)) {
            BankStageOrderBo bankStageOrderBo = getBankStageOrderBo(repayApplyBo.getUid(), repaymentBill.getStageOrderItemMap().keySet().iterator().next(), repaymentBill.getAssetBank());
            boolean multiShare = clearingService.calcShareInfo(repayApplyBo, repaymentBill, ClearingReqParam.builder().claimed(bankStageOrderBo.getIsClaim()).build());
            repaymentBill.fetchExtInfo().setMultiShare(multiShare);
            return;
        }

        // 三方分账
        if (configFunctions.threePartySplitAccount(assetBank)) {
            if (BooleanUtils.isTrue(repaymentBill.fetchExtInfo().getFuqihxbV2())) {
                return;
            }
//            RE_LOG.warn(null, "福琪华夏还款流程异常，扣款分账历史逻辑已废弃，此段代码不应该被调用");
            // 构造分账参数
            SplitProfitsTrialReq splitProfitsTrialReq = buildSplitProfitsReq(repayApplyBo, assetBank, repaymentBill);
            SplitProfitsTrialResp splitTrialResp = splitProfitsTrialFeignClient.splitProfitsTrial(splitProfitsTrialReq);

            // 数禾求和
            Integer ourAmount = splitTrialResp.getStageAmountDetails().stream().mapToInt(SplitProfitsTrialResp.StageAmountDetailResp::getOurAmount).sum();
            // 资方求和
            Integer fundAmount = splitTrialResp.getStageAmountDetails().stream().mapToInt(SplitProfitsTrialResp.StageAmountDetailResp::getFundAmount).sum();
            // 每期总额求和
            Integer repayAmount = splitTrialResp.getStageAmountDetails().stream().mapToInt(SplitProfitsTrialResp.StageAmountDetailResp::getTotalAmount).sum();

            if (fundAmount != null && ourAmount != null) {
                checkSplitAccount(ourAmount, fundAmount, repayAmount);
                // 设置分账
                repaymentBill.fetchExtInfo().setThreePartySplitAccount(Boolean.TRUE);
                repaymentBill.fetchExtInfo().setShareAmount(fundAmount);
                repaymentBill.fetchExtInfo().setShuheAmount(ourAmount);
            }
        }
    }

    private BankStageOrderBo getBankStageOrderBo(String uid, String stageOrderNo, BankEnum assetBank) {
        GetStageOrderReq getStageOrderReq = GetStageOrderReq.builder()
                .orderNo(stageOrderNo)
                .bank(assetBank.name())
                .uid(uid)
                .build();
        return bankGateWayClient.getStageOrder(getStageOrderReq);
    }

    private void checkSplitAccount(Integer ourAmount, Integer fundAmount, Integer repayAmount) {
        if (fundAmount + ourAmount != repayAmount) {
            log.warn(new StringBuffer("三方分账金额返回错误:repayAmount:").append(repayAmount)
                    .append("bankAmount").append(fundAmount)
                    .append("shuheAmount").append(ourAmount)
                    .toString());

            throw REExceptionUtils.newClientException(ErrorCode.SHARE_AMOUNT_TRIAL_ERROR, new StringBuffer("repayAmount:").append(repayAmount)
                    .append("bankAmount").append(fundAmount)
                    .append("shuheAmount").append(ourAmount)
                    .toString());
        }
    }

    /**
     * 构造分账参数
     *
     * @param repayApplyBo
     * @param assetBank
     * @param repaymentBill
     * @return
     */
    private SplitProfitsTrialReq buildSplitProfitsReq(RepayApplyBo repayApplyBo, BankEnum assetBank, BaseRepaymentBill repaymentBill) {
        // 订单号
        String orderNo = repaymentBill.fetchExtInfo().getOrderRepayTrialList().get(0).getStageOrderNo();
        List<SplitProfitsTrialReq.StageAmountDetailReq> list = buildStageAmountDetailList(repayApplyBo, assetBank, repaymentBill);

        return SplitProfitsTrialReq.builder()
                .orderNo(orderNo)
                .bank(assetBank.name())
                .stageAmountDetails(list)
                .build();
    }

    /**
     * 构造每期详情列表
     *
     * @param repayApplyBo
     * @param assetBank
     * @param repaymentBill
     * @return
     */
    private List<SplitProfitsTrialReq.StageAmountDetailReq> buildStageAmountDetailList(RepayApplyBo repayApplyBo, BankEnum assetBank, BaseRepaymentBill repaymentBill) {
        // feecalculator试算结果
        RepayTrialResp.OrderRepayTrial orderRepayTrial = repaymentBill.fetchExtInfo().getOrderRepayTrialList().get(0);
        String orderNo = orderRepayTrial.getStageOrderNo();// 订单号
        Boolean isEarlySettle = orderRepayTrial.getEarlySettle();//提前结清标记
        List<SplitProfitsTrialReq.StageAmountDetailReq> list = new ArrayList<>();//分期详情列表
        // 分期号列表
        List<Integer> stageNos = repaymentBill.getStageOrderItemMap().get(orderNo).stream()
                .map(StagePlanItem::getStageNo).map(item -> Integer.valueOf(item)).sorted().collect(Collectors.toList());

        // 判断是否提前结清
        if (isEarlySettle != null && isEarlySettle) {
            //1. 结清试算
            SettleTrialReq settleTrialReq = SettleTrialReq.builder()
                    .orderNo(orderNo)
                    .bank(assetBank.name())
                    .build();
            SettleTrialResp settleTrialResp = settleCalculateFeignClient.settleTrial(settleTrialReq);

            Integer totalAmount = repayApplyBo.getRepayAmount();
            SplitProfitsTrialReq.StageAmountDetailReq stageAmountDetailReq1 = SplitProfitsTrialReq.StageAmountDetailReq.builder()
                    .stageNo(stageNos.get(0)) // 提前结清，此处只填当前期号
                    .payTotalAmount(totalAmount) // 还款总额度
                    .fundCanSettleAmount(settleTrialResp.getAmount()) // 1中试算Amount
                    .build();
            list.add(stageAmountDetailReq1);
        } else {
            // 2. 非提前结清，查询资方金额
            FundCanSettleReq fundCanSettleReq = FundCanSettleReq.builder()
                    .orderNo(orderNo) //订单号
                    .bank(assetBank.name()) //资方
                    .stageNos(stageNos) // 分期编号
                    .build();
            FundCanSettleResp fundCanSettleResp = bankgatewayRpc.getFundCanSettleAmount(fundCanSettleReq);

            // 设置理赔标，用于扣款时选择BizCode使用
            repaymentBill.fetchExtInfo().setClaimed(calcClaimed(fundCanSettleResp));

            // 封装每期参数列表
            for (StagePlanItem stagePlanItem : repaymentBill.getStageOrderItemMap().get(orderNo)) {
                FundCanSettleResp.StageAccountDetail stageAccountDetail = fundCanSettleResp.getStageAccountDetails().stream()
                        .filter(item -> item.getStageNo() == stagePlanItem.getStageNo()).findFirst().get();

                SplitProfitsTrialReq.StageAmountDetailReq stageAmountDetailReq = SplitProfitsTrialReq.StageAmountDetailReq.builder()
                        .stageNo(stageAccountDetail.getStageNo()) // 期号
                        .payTotalAmount(stagePlanItem.getAmount()) // 每期还款额度
                        .fundCanSettleAmount(stageAccountDetail.getTotalAmount()) // 2中totalAmount，这个值有可能是0，是0代表被理赔或回购
                        .build();

                list.add(stageAmountDetailReq);
            }
        }
        return list;
    }

    private boolean calcClaimed(FundCanSettleResp fundCanSettleResp) {
        JSONObject extend = JSON.parseObject(fundCanSettleResp.getExt());
        if (extend != null) {
            return extend.getBooleanValue("claims");
        }
        return false;
    }

    private void refreshRepaymentBillExtInfo(BaseRepaymentBill repaymentBill, PreRepayResp preRepayResp) {

        // docking 返回扣款渠道
        if(preRepayResp.getChannel() != null){
            repaymentBill.fetchExtInfo().setRepayChannel(preRepayResp.getChannel().name());
        }
        repaymentBill.fetchExtInfo().setCanSplit(BooleanUtils.isTrue(preRepayResp.getCanSplit()));
    }

    private PreRepayResp getPreRepayResp(BaseRepaymentBill repaymentBill, String payInstrumentNo, List<StagePlanItem> stagePlanItemList, int remainAmount,RepayWay repayWay,String bizSerial) {
        List<String> stagePlanNoList = stagePlanItemList.stream().map(StagePlanItem::getStagePlanNo).collect(Collectors.toList());
        PreRepayReq preRepayReq = repaymentBillSplitter.buildPreRepayReq(repaymentBill.getUid(), payInstrumentNo, stagePlanNoList, repaymentBill.getAssetBank(), remainAmount, repaymentBill.getStageOrderItemMap(), repaymentBill.getDeductBillExtInfo(), repayWay);
        //还款视图埋点
        preRepayReq.setRepayLiftToken(bizSerial);
        try {
            return bankGateWayClient.preRepay(preRepayReq);
        } catch (Exception e) {
            throw REExceptionUtils.newClientException(ErrorCode.REPAY_SUBMIT_ERROR, REUtils.getErrorMsg(e.getMessage()));
        }
    }

    private String calcCardNo(PayToolItem debitCardPay) {
        String cardNo = null;
        if (debitCardPay instanceof DebitCardPayTool) {
            DebitCardPayTool debitCardPayTool = (DebitCardPayTool) debitCardPay;
            cardNo = debitCardPayTool.getPayToolNo();
        }
        return TradeUtils.nvl(cardNo, debitCardPay.getPayInstrumentNo());
    }
}
