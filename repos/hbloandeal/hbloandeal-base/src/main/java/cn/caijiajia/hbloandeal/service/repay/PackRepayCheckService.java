package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.accountbalance.common.constant.AccountTypeEnum;
import cn.caijiajia.accountbalance.common.resp.GetBalanceResp;
import cn.caijiajia.accountbalance.feignclient.AccountBalanceFeignClient;
import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.annotation.BizAopSlice;
import cn.caijiajia.hbloandeal.aspect.BizScenario;
import cn.caijiajia.hbloandeal.bo.AppVersionEnum;
import cn.caijiajia.hbloandeal.bo.BizTypeCode;
import cn.caijiajia.hbloandeal.bo.configs.EarlySettleTipBo;
import cn.caijiajia.hbloandeal.bo.configs.VcodeConfig;
import cn.caijiajia.hbloandeal.bo.repay.*;
import cn.caijiajia.hbloandeal.common.bo.DebitCardListVo;
import cn.caijiajia.hbloandeal.common.bo.HbDebitCard;
import cn.caijiajia.hbloandeal.common.bo.PoundageInfo;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.repay.EarlySettleTip;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayAmountDetailInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.WeChatPayStatus;
import cn.caijiajia.hbloandeal.common.req.PackRepayCheckReq;
import cn.caijiajia.hbloandeal.common.resp.CardBriefResp;
import cn.caijiajia.hbloandeal.common.resp.PackRepayCheckResp;
import cn.caijiajia.hbloandeal.configuration.AppVersionConfig;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.service.LandBankRepayTrialService;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.hbloandeal.service.enjoypay.EnjoyPayThirdPayService;
import cn.caijiajia.hbloandeal.service.impl.CardManagerServiceImpl;
import cn.caijiajia.hbloandeal.service.impl.LoandealRepayServiceImpl;
import cn.caijiajia.hbloandeal.service.repay.builder.PendingRepayOrderService;
import cn.caijiajia.hbloandeal.service.repay.builder.PendingRepaySignBankService;
import cn.caijiajia.hbloandeal.service.repayment.RepayCheckService;
import cn.caijiajia.hbloandeal.util.ExceptionUtils;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.hbloandeal.util.MoneyUtil;
import cn.caijiajia.hbloandeal.util.component.ParameterThreadLocalUtils;
import cn.caijiajia.loan.common.bo.BillDetailBo;
import cn.caijiajia.loan.common.req.bill.BillQueryReq;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.bill.BillQueryResp;
import cn.caijiajia.loan.proxy.LoanBillFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.Constants;
import cn.caijiajia.loanproduct.common.constant.LoanProductConstants;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanproduct.common.constant.RepayChannelEnum;
import cn.caijiajia.repayfront.common.resp.repaytool.RepayToolCheckWrapper;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @author shehong
 * @date 2019/7/11
 */
@Slf4j
@Service
public class PackRepayCheckService {

    public static final String PACK = "PACK";
    @Autowired
    private Configs configs;

    @Autowired
    private CardManagerServiceImpl cardManagerService;

    @Autowired
    private LoandealRepayServiceImpl loandealRepayService;

    @Autowired
    private RepayCheckService repayCheckService;

    @Autowired
    private CommonCheckService commonCheckService;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private ThirdPayService thirdPayService;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private RepayAnyService repayAnyService;

    @Autowired
    private AccountBalanceFeignClient accountBalanceFeignClient;

    @Autowired
    private LoanOrderFeignClientProxy loanOrderFeignClient;

    @Autowired
    private RepayAmountDetailService repayAmountDetailService;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private PendingRepayOrderService pendingRepayOrderService;

    @Autowired
    private PendingRepaySignBankService pendingRepaySignBankService;

    @Autowired
    private RepayAuditService repayAuditService;

    @Autowired
    private LandBankRepayTrialService repayTrialService;

    @Autowired
    private LoanBillFeignClientProxy loanBillFeignClient;

    @Autowired
    private EnjoyPayThirdPayService enjoyPayThirdPayService;

    private DecimalFormat df = new DecimalFormat(",##0.00");

    @BizAopSlice(scenario = BizScenario.PACK_REPAY_CHECK)
    public PackRepayCheckResp checkPackRepayment(PackRepayCheckReq packRepayCheckReq) {
        //参数校验
        validateReq(packRepayCheckReq);
        //还享花
        if (BizTypeCode.ENJOY_PAY.name().equals(packRepayCheckReq.getProductType())) {
            return getEnjoyPayPackResp(packRepayCheckReq);
        }
        //还款校验
        PackRepayCheckResp repayCheckResp = new PackRepayCheckResp();
        String behaviorId = UUID.randomUUID().toString();
        repayCheckResp.setBehaviorId(behaviorId);
        String uid = packRepayCheckReq.getUid();
        List<String> repaymentList = packRepayCheckReq.getRepaymentList();
        String repaymentType = packRepayCheckReq.getRepaymentType();

        PendingRepayOrderInfo pendingRepayOrderInfo = pendingRepayOrderService.build(uid, repaymentList, repaymentType, PACK);

        commonCheckService.checkRepay(pendingRepayOrderInfo);

        //客服审核预提交
        RepayAuditDetailBo repayAuditPopInfo = repayAuditService.getRepayAuditDetailByPackRepay(repaymentType, repaymentList, uid);
        if (repayAuditPopInfo != null && repayAuditPopInfo.getPopInfo() != null) {
            repayCheckResp.setShowDialog(true);
            repayCheckResp.setEarlySettle(true);
            repayCheckResp.setPopInfo(repayAuditPopInfo.getPopInfo());
            repayCheckResp.setEarlySettleOrderNoList(repayAuditPopInfo.getManualAuditElementNos());
            return repayCheckResp;
        }

        //组装打包还款前置页信息
        RepayCheckBo repayCheckBo = buildRepayCheckBo(packRepayCheckReq);
        repayCheckResp.setCards(repayCheckBo.getCards());

        if (CollectionUtils.isNotEmpty(repayCheckBo.getBanks())) {
            repayCheckResp.setAssetBanks(StringUtils.join(repayCheckBo.getBanks().toArray(), ","));
        }

        Integer totalAmount = packRepayCheckReq.getTotalAmount();

        boolean earlySettleDisplay = earlySettleService.earlySettleDisplaySupported(uid, repaymentList, repaymentType);

        //大地需要试算
        if (earlySettleDisplay || repayTrialService.landBankRepayTrial(uid, repaymentList, repaymentType)) {
            RepayAmountDetailInfo repayAmountDetailInfo = repayAmountDetailService.buildRepayAmountDetailInfo(uid, repaymentList, repaymentType);
            if (repayAmountDetailInfo != null) {
                RepayAmountComponent repayAmountComponent = repayAmountDetailService.getRepayAmountComponent(repayAmountDetailInfo);
                buildRepayAmount(repayCheckResp, repayAmountComponent, repayAmountDetailInfo);
            }
        } else {
            RepayAnyAmountDetailBo repayAnyAmountDetailBo = repayAnyService.getRepayAnyAmountDetail(repaymentList, repaymentType, uid);
            if (repayAnyAmountDetailBo != null && repayAnyAmountDetailBo.getAmount() > 0) {
                totalAmount = repayAnyAmountDetailBo.getAmount();
                buildTotalAmount(repayCheckResp, loandealRepayService.getRepayAmountComponent(repayAnyAmountDetailBo), repayAnyAmountDetailBo.getAmount());
            }
            if (PendingRepaymentTypeEnum.TOTAL.toString().equals(repaymentType)) {
                checkTotalRepayAmount(totalAmount, repaymentList, repayCheckResp, repayAnyAmountDetailBo);
            } else {
                checkThirtyDayRepayAmount(totalAmount, repaymentList, repayCheckResp, repayAnyAmountDetailBo, uid);
            }
        }

        //设置切换卡的话术，以及打包还款添加新卡话术
        setRepaymentCheckResp(repayCheckResp, repayCheckBo);

        // 开关打开，设置待签约资方
        if (configs.getPendingRepaySignBankSwitch() == 1) {
            try {
                pendingRepayOrderService.fillSignBank(uid, repaymentList, repaymentType, repayCheckResp);
            } catch (Exception e) {
                log.info("获取资方信息{}", JSON.toJSONString(pendingRepayOrderInfo));
                repayCheckResp.setBank(pendingRepaySignBankService.getSignBank(pendingRepayOrderInfo.getBankMap()));
            }

        }

        //第三方支付
        Integer isSupportThirdPay = configs.getIsSupportThirdPaySwitch();
        switch (isSupportThirdPay) {
            case Constants.WXPAY_NOT_SUPPORT:
                buildWXPayNotSupportParam(packRepayCheckReq, repayCheckResp);
                break;
            case Constants.WXPAY_SUPPORT_SINGLE:
                buildWXPaySupportSingleParam(packRepayCheckReq, repayCheckResp);
                break;
            case Constants.WXPAY_NOT_SUPPORT_COMBINED:
                buildWXPayNotSupportCombinedParam(packRepayCheckReq, repayCheckResp);
                break;
            case Constants.WXPAY_SUPPORT_COMBINED:
                buildWXPaySupportCombinedParam(packRepayCheckReq, repayCheckResp);
                break;
            default:
                break;
        }
        return repayCheckResp;
    }


    private void buildTotalAmount(PackRepayCheckResp repayCheckResp, RepayAmountComponent repayAmountComponent, Integer amount) {
        repayCheckResp.setRepayAmountComponent(repayAmountComponent);
        repayCheckResp.setRepayAmount(amount);
        repayCheckResp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(amount));
        repayCheckResp.setActualRepayAmount(amount);
        repayCheckResp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(amount));
    }

    private void buildRepayAmount(PackRepayCheckResp repayCheckResp, RepayAmountComponent repayAmountComponent, RepayAmountDetailInfo repayAmountDetailInfo) {
        Integer totalAmount = repayAmountDetailInfo.getTotalAmount();
        Integer amount = repayAmountDetailInfo.getAmount();
        repayCheckResp.setRepayAmount(totalAmount);
        repayCheckResp.setRepayAmountStr(TradeUtils.decimalFormatFromFen(totalAmount));
        repayCheckResp.setActualRepayAmount(amount);
        repayCheckResp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(amount));
        repayCheckResp.setEarlySettle(repayAmountDetailInfo.isEarlySettle());
        if (repayAmountDetailInfo.isRepayAny()) {
            repayCheckResp.setRepayAmountComponent(repayAmountComponent);
        } else {
            if (repayAmountDetailInfo.isEarlySettle()) {
                if (!repayAmountDetailInfo.isSeamless()) {
                    repayCheckResp.setRepayAmountComponent(repayAmountComponent);
                }
                Map<String, EarlySettleTipBo> earlySettleTipConfig = configs.getEarlySettleTipConfig();
                EarlySettleTipBo lightEarlySettleTip = earlySettleTipConfig.get("LIGHT");
                EarlySettleTipBo heavyEarlySettleTip = earlySettleTipConfig.get("HEAVY");
                EarlySettleTipBo heavyActualTip = earlySettleTipConfig.get("HEAVY_ACTUAL");
                if (repayAmountDetailInfo.isSeamless() && !totalAmount.equals(amount) && lightEarlySettleTip != null) {
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(lightEarlySettleTip.getTipMarkDown())
                            .backgroundColor(lightEarlySettleTip.getBackgroundColor())
                            .trackName(lightEarlySettleTip.getTrackName())
                            .build());
                } else if (!repayAmountDetailInfo.isSeamless() && repayAmountDetailInfo.getCouponLoseAmount() != null
                        && repayAmountDetailInfo.getCouponLoseAmount() > 0 && heavyEarlySettleTip != null) {
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(heavyEarlySettleTip.getTipMarkDown())
                            .backgroundColor(heavyEarlySettleTip.getBackgroundColor())
                            .trackName(heavyEarlySettleTip.getTrackName())
                            .build());
                } else if (!repayAmountDetailInfo.isSeamless() && !repayAmountDetailInfo.isRepayAny() && configs.getShowActualAmountSwitch() != null && configs.getShowActualAmountSwitch() == 1 && heavyActualTip != null && amount - totalAmount > 0) {
                    repayCheckResp.setActualRepayAmount(totalAmount);
                    repayCheckResp.setActualRepayAmountStr(TradeUtils.decimalFormatFromFen(totalAmount));
                    repayCheckResp.setEarlySettleTip(EarlySettleTip.builder()
                            .tipMarkDown(heavyActualTip.getTipMarkDown())
                            .backgroundColor(heavyActualTip.getBackgroundColor())
                            .trackName(heavyActualTip.getTrackName())
                            .build());
                }
            }
        }

    }

    private void buildWXPayNotSupportParam(PackRepayCheckReq packRepayCheckReq, PackRepayCheckResp repayCheckResp) {
        repayCheckResp.setStatus(WeChatPayStatus.INVISIBLE.name());

        Map<String, List<String>> stagePlanGroup = buildWXPayNotSupportStagePlanGroup(packRepayCheckReq);
        repayCheckResp.setStagePlanGroup(stagePlanGroup);

        Map<String, Integer> amountGroup = Maps.newHashMap();
        amountGroup.put(RepayChannelEnum.BANK.toString(), repayCheckResp.getActualRepayAmount());
        amountGroup.put(RepayChannelEnum.WECHAT.toString(), 0);
        repayCheckResp.setAmountGroup(amountGroup);

        String token = UUID.randomUUID().toString();
        repayCheckResp.setStagePlanGroupToken(token);
        cacheService.set(token, JSON.toJSONString(stagePlanGroup), 1, TimeUnit.HOURS);
    }

    private Map<String, List<String>> buildWXPayNotSupportStagePlanGroup(PackRepayCheckReq packRepayCheckReq) {
        Map<String, List<String>> stagePlanGroup = Maps.newHashMap();
        List<String> stages = Lists.newArrayList();
        stages.addAll(packRepayCheckReq.getRepaymentList());

        stagePlanGroup.put(RepayChannelEnum.BANK.toString(), stages);
        stagePlanGroup.put(RepayChannelEnum.WECHAT.toString(), Lists.<String>newArrayList());
        return stagePlanGroup;
    }


    private void buildWXPaySupportSingleParam(PackRepayCheckReq packRepayCheckReq, PackRepayCheckResp repaymentCheckResp) {

        Map<String, List<String>> stageGroup = buildWXPaySupportSingleOrderGroup(packRepayCheckReq);
        repaymentCheckResp.setStagePlanGroup(stageGroup);

        Map<String, Integer> amountGroup = Maps.newHashMap();
        List<String> stages = stageGroup.get(RepayChannelEnum.BANK.toString());
        if (CollectionUtils.isEmpty(stages)) {
            repaymentCheckResp.setStatus(WeChatPayStatus.WECHAT.name());
            amountGroup.put(RepayChannelEnum.WECHAT.toString(), repaymentCheckResp.getActualRepayAmount());
            amountGroup.put(RepayChannelEnum.BANK.toString(), 0);
        } else {
            repaymentCheckResp.setStatus(WeChatPayStatus.INVALID.name());
            amountGroup.put(RepayChannelEnum.BANK.toString(), repaymentCheckResp.getActualRepayAmount());
            amountGroup.put(RepayChannelEnum.WECHAT.toString(), 0);
        }
        repaymentCheckResp.setAmountGroup(amountGroup);
        if (!CollectionUtils.isEmpty(stageGroup.get(RepayChannelEnum.WECHAT.toString())) && !CollectionUtils.isEmpty(stageGroup.get(RepayChannelEnum.BANK.toString()))) {
            repaymentCheckResp.setWeChatRemark(getThirdPayRemark(amountGroup));
        }

        String token = UUID.randomUUID().toString();
        repaymentCheckResp.setStagePlanGroupToken(token);
        cacheService.set(token, JSON.toJSONString(stageGroup), 1, TimeUnit.HOURS);
    }

    private Map<String, List<String>> buildWXPaySupportSingleOrderGroup(PackRepayCheckReq packRepayCheckReq) {
        String uid = packRepayCheckReq.getUid();
        List<String> repaymentList = packRepayCheckReq.getRepaymentList();
        Map<String, List<String>> stagePlanGroup = Maps.newHashMap();
        if (CollectionUtils.isEmpty(packRepayCheckReq.getRepaymentList())) {
            return stagePlanGroup;
        }
        List<String> bankStages = Lists.newArrayList();
        List<String> weixinStages = Lists.newArrayList();
        boolean isSupport = true;
        if (PendingRepaymentTypeEnum.TOTAL.toString().equals(packRepayCheckReq.getRepaymentType())) {
            isSupport = repaymentList.size() == 1;
            if (isSupport) {
                StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder().uid(uid).orderNo(repaymentList.get(0)).fetchPendingPlan(false).build();
                List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
                if (CollectionUtils.isNotEmpty(stagePlanDoms) && !isSupportWXPay(uid, stagePlanDoms.get(0).getOrderNo(), stagePlanDoms.get(0).getAssetBank())) {
                    isSupport = false;
                }
            }
        } else {
            List<StagePlanResp> stagePlanList = loanOrderFeignClient.getPlanInfo(QueryPlanListReq.builder().planNoList(repaymentList).uid(uid).build());
            List<String> orders = stagePlanList.stream().map(StagePlanResp::getOrderNo).distinct().collect(Collectors.toList());
            StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(repaymentList.get(0));
            if (orders.size() != 1 || !isSupportWXPay(uid, stagePlanResp.getOrderNo(), stagePlanResp.getBank())) {
                isSupport = false;
            }
        }
        if (isSupport) {
            weixinStages.addAll(repaymentList);
        } else {
            bankStages.addAll(repaymentList);
        }

        stagePlanGroup.put(RepayChannelEnum.BANK.toString(), bankStages);
        stagePlanGroup.put(RepayChannelEnum.WECHAT.toString(), weixinStages);
        return stagePlanGroup;
    }


    private void buildWXPayNotSupportCombinedParam(PackRepayCheckReq packRepayCheckReq, PackRepayCheckResp repayCheckResp) {

        Map<String, List<String>> stageGroup = buildWXPayNotSupportCombinedStagePlanGroup(packRepayCheckReq);
        repayCheckResp.setStagePlanGroup(stageGroup);

        Map<String, Integer> amountGroup = Maps.newHashMap();
        List<String> stageplans = stageGroup.get(RepayChannelEnum.WECHAT.toString());
        if (CollectionUtils.isEmpty(stageplans)) {
            repayCheckResp.setStatus(WeChatPayStatus.INVALID.name());
            amountGroup.put(RepayChannelEnum.BANK.toString(), repayCheckResp.getActualRepayAmount());
            amountGroup.put(RepayChannelEnum.WECHAT.toString(), 0);
        } else {
            repayCheckResp.setStatus(WeChatPayStatus.WECHAT.name());
            amountGroup.put(RepayChannelEnum.WECHAT.toString(), repayCheckResp.getActualRepayAmount());
            amountGroup.put(RepayChannelEnum.BANK.toString(), 0);
        }
        repayCheckResp.setAmountGroup(amountGroup);

        if (!CollectionUtils.isEmpty(stageGroup.get(RepayChannelEnum.WECHAT.toString())) && !CollectionUtils.isEmpty(stageGroup.get(RepayChannelEnum.BANK.toString()))) {
            repayCheckResp.setWeChatRemark(getThirdPayRemark(amountGroup));
        }

        String token = UUID.randomUUID().toString();
        repayCheckResp.setStagePlanGroupToken(token);
        cacheService.set(token, JSON.toJSONString(stageGroup), 1, TimeUnit.HOURS);
    }

    private Map<String, List<String>> buildWXPayNotSupportCombinedStagePlanGroup(PackRepayCheckReq packRepayCheckReq) {
        Map<String, List<String>> stagePlanGroup = Maps.newHashMap();
        List<String> bankStages = Lists.newArrayList();
        List<String> weixinStages = Lists.newArrayList();
        String uid = packRepayCheckReq.getUid();
        List<String> repaymentList = packRepayCheckReq.getRepaymentList();
        List<String> orderList = packRepayCheckReq.getRepaymentList();
        boolean isCombinedPay = true;
        if (!PendingRepaymentTypeEnum.TOTAL.toString().equals(packRepayCheckReq.getRepaymentType())) {
            List<StagePlanResp> stagePlanList = loanOrderFeignClient.getPlanInfo(QueryPlanListReq.builder().planNoList(repaymentList).uid(uid).build());
            orderList = stagePlanList.stream().map(StagePlanResp::getOrderNo).distinct().collect(Collectors.toList());
        }
        for (String orderNo : orderList) {
            List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder().uid(uid).orderNo(orderNo).build());
            if (CollectionUtils.isNotEmpty(stagePlanDoms) && !isSupportWXPay(uid, stagePlanDoms.get(0).getOrderNo(), stagePlanDoms.get(0).getAssetBank())) {
                isCombinedPay = false;
            }
        }
        if (isCombinedPay) {
            weixinStages.addAll(repaymentList);
        } else {
            bankStages.addAll(repaymentList);
        }

        stagePlanGroup.put(RepayChannelEnum.BANK.toString(), bankStages);
        stagePlanGroup.put(RepayChannelEnum.WECHAT.toString(), weixinStages);
        return stagePlanGroup;
    }

    private void buildWXPaySupportCombinedParam(PackRepayCheckReq packRepayCheckReq, PackRepayCheckResp repayCheckResp) {
        repayCheckResp.setStatus(WeChatPayStatus.COMBINED.name());

        Map<String, List<String>> stageGroupAndAmount = buildWXPaySupportCombinedStagePlanGroupAndAmount(packRepayCheckReq);
        Map<String, List<String>> stagePlanGroup = new HashMap<>();
        stagePlanGroup.put(RepayChannelEnum.BANK.toString(), stageGroupAndAmount.get(RepayChannelEnum.BANK.toString()));
        stagePlanGroup.put(RepayChannelEnum.WECHAT.toString(), stageGroupAndAmount.get(RepayChannelEnum.WECHAT.toString()));
        repayCheckResp.setStagePlanGroup(stagePlanGroup);

        Map<String, Integer> amountGroup = Maps.newHashMap();
        //银行还款金额可能包含轻资产，使用之前已经check的总额-微信可还款的金额
        amountGroup.put(RepayChannelEnum.BANK.toString(), repayCheckResp.getActualRepayAmount() - Integer.valueOf(stageGroupAndAmount.get("wechatAmount").get(0)));
        amountGroup.put(RepayChannelEnum.WECHAT.toString(), Integer.valueOf(stageGroupAndAmount.get("wechatAmount").get(0)));
        repayCheckResp.setAmountGroup(amountGroup);

        if (!CollectionUtils.isEmpty(stageGroupAndAmount.get(RepayChannelEnum.WECHAT.toString())) && !CollectionUtils.isEmpty(stageGroupAndAmount.get(RepayChannelEnum.BANK.toString()))) {
            DecimalFormat df = new DecimalFormat("0.00");
            String bankAmountStr = df.format(Double.valueOf(amountGroup.get(RepayChannelEnum.BANK.toString())) / 100);
            String weChatAmountStr = df.format(Double.valueOf(amountGroup.get(RepayChannelEnum.WECHAT.toString())) / 100);
            repayCheckResp.setWeChatRemark(String.format(Constants.WECHAT_REPAYMENT_MSG, weChatAmountStr, bankAmountStr));
        }
        if (CollectionUtils.isEmpty(stageGroupAndAmount.get(RepayChannelEnum.WECHAT.toString()))) {
            repayCheckResp.setStatus(WeChatPayStatus.INVALID.name());
        }
        if (CollectionUtils.isEmpty(stageGroupAndAmount.get(RepayChannelEnum.BANK.toString()))) {
            repayCheckResp.setStatus(WeChatPayStatus.WECHAT.name());
        }
        String token = UUID.randomUUID().toString();
        repayCheckResp.setStagePlanGroupToken(token);
        stageGroupAndAmount.remove("bankCardAmount");
        stageGroupAndAmount.remove("wechatAmount");
        cacheService.set(token, JSON.toJSONString(stageGroupAndAmount), 1, TimeUnit.HOURS);
    }

    private Map<String, List<String>> buildWXPaySupportCombinedStagePlanGroupAndAmount(PackRepayCheckReq packRepayCheckReq) {
        Map<String, List<String>> stagePlanGroupAndAmount = Maps.newHashMap();
        List<String> bankStages = Lists.newArrayList();
        List<String> weixinStages = Lists.newArrayList();
        Integer bankTotalAmount = 0;
        Integer wechatAmount = 0;
        String uid = packRepayCheckReq.getUid();
        if (PendingRepaymentTypeEnum.TOTAL.toString().equals(packRepayCheckReq.getRepaymentType())) {
            for (String orderNo : packRepayCheckReq.getRepaymentList()) {
                List<StagePlanDom> stagePlanDoms = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder().uid(uid).orderNo(orderNo).fetchPendingPlan(true).build());
                if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
                    if (isSupportWXPay(uid, stagePlanDoms.get(0).getOrderNo(), stagePlanDoms.get(0).getAssetBank())) {
                        weixinStages.add(orderNo);
                        wechatAmount += stagePlanDoms.stream().mapToInt(StagePlanDom::getLeftAmount).sum();
                    } else {
                        bankStages.add(orderNo);
                        bankTotalAmount += stagePlanDoms.stream().mapToInt(StagePlanDom::getLeftAmount).sum();
                    }
                }
            }
        } else {
            for (String stagePlanNo : packRepayCheckReq.getRepaymentList()) {
                StagePlanResp stagePlanResp = loanOrderFeignClient.getRepayInfoStagePlan(stagePlanNo);
                if (stagePlanResp != null) {
                    if (!isSupportWXPay(uid, stagePlanResp.getOrderNo(), stagePlanResp.getBank())) {
                        bankTotalAmount += stagePlanResp.getLeftAmount();
                        bankStages.add(stagePlanNo);
                    } else {
                        wechatAmount += stagePlanResp.getLeftAmount();
                        weixinStages.add(stagePlanNo);
                    }
                }
            }
        }

        stagePlanGroupAndAmount.put(RepayChannelEnum.BANK.toString(), bankStages);
        stagePlanGroupAndAmount.put("bankCardAmount", Lists.newArrayList(bankTotalAmount.toString()));
        stagePlanGroupAndAmount.put(RepayChannelEnum.WECHAT.toString(), weixinStages);
        stagePlanGroupAndAmount.put("wechatAmount", Lists.newArrayList(wechatAmount.toString()));

        return stagePlanGroupAndAmount;
    }

    /**
     * 根据放款银行和os版本号判断是否支持微信支付
     *
     * @param bank 银行简写  eg:ZYB
     * @return
     */
    private boolean isSupportWXPay(String uid, String orderNo, String bank) {
        if (thirdPayService.graySupportWeChatPay(bank)) {
            List<RepayToolCheckWrapper> thirdPayList = thirdPayService.getThirdPayList(uid, Lists.newArrayList(orderNo));
            return thirdPayService.supportWeChatPay(thirdPayList);
        }
        return thirdPayService.isSupportWeChatPay(bank) && thirdPayService.isSupportOSAndVersionOfThirdPay();
    }


    private String getThirdPayRemark(Map<String, Integer> amountGroup) {
        DecimalFormat df = new DecimalFormat("0.00");
        String bankAmountStr = df.format(Double.valueOf(amountGroup.get(RepayChannelEnum.BANK.toString())) / 100);
        String weChatAmountStr = df.format(Double.valueOf(amountGroup.get(RepayChannelEnum.WECHAT.toString())) / 100);

        return String.format(Constants.WECHAT_REPAYMENT_MSG, weChatAmountStr, bankAmountStr);
    }


    private PackRepayCheckResp getEnjoyPayPackResp(PackRepayCheckReq packRepayCheckReq) {
        if (CollectionUtils.isNotEmpty(packRepayCheckReq.getRepaymentList())) {
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_CHECK_ERROR, ErrorResponseConstants.ENJOY_PAY_CHECK_ERROR_MSG);
        }
        if (CollectionUtils.isNotEmpty(packRepayCheckReq.getBillCycleList()) && packRepayCheckReq.getBillCycleList().size() > 1) {
            throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_TRADE_STAGE_REPAY_ERROR, ErrorResponseConstants.ENJOY_PAY_TRADE_STAGE_REPAY_ERROR_MSG);
        }

        enjoyPayCheckSkipBillCycle(packRepayCheckReq.getUid(), packRepayCheckReq.getBillCycleList());

        String uid = packRepayCheckReq.getUid();
        PackRepayCheckResp packRepayCheckResp = new PackRepayCheckResp();
        packRepayCheckResp.setProductType(packRepayCheckReq.getProductType());

        Integer repayAmount = packRepayCheckReq.getTotalAmount();

        //还享花提前结清客服审核
        RepayAuditDetailBo repayAuditDetail = repayAuditService.getEnjoyPayRepayAuditDetail(uid, packRepayCheckReq.getBillCycleList());
        if (repayAuditDetail != null && repayAuditDetail.getPopInfo() != null) {
            packRepayCheckResp.setShowDialog(true);
            packRepayCheckResp.setPopInfo(repayAuditDetail.getPopInfo());
            packRepayCheckResp.setEarlySettle(true);
            packRepayCheckResp.setEarlySettleOrderNoList(repayAuditDetail.getManualAuditElementNos());
            return packRepayCheckResp;
        }

        packRepayCheckResp.setRepayAmount(repayAmount);
        packRepayCheckResp.setRepayAmountStr(MoneyUtil.decimalFormatForYuan(repayAmount));
        packRepayCheckResp.setActualRepayAmount(repayAmount);
        packRepayCheckResp.setActualRepayAmountStr(MoneyUtil.decimalFormatForYuan(repayAmount));

        //获取溢缴款金额
        try {
            //List<GetBalanceResp> list = accountBalanceRpc.listBalances(getBalanceReq);
            List<GetBalanceResp> list = accountBalanceFeignClient.listBalances(uid, AccountTypeEnum.DEBIT, Lists.newArrayList(BizTypeCode.ENJOY_PAY.name()));
            if (CollectionUtils.isNotEmpty(list)) {
                Integer overPaymentAmount = list.get(0).getAvailableBalance();
                if (overPaymentAmount > 0) {
                    packRepayCheckResp.setOverpayment(PackRepayCheckResp.Overpayment.builder()
                            .defaultSelected(true)
                            .overpaymentAmount(overPaymentAmount)
                            .overpaymentTips("使用溢缴款余额<font size=12 color='FF673F'>抵扣" + MoneyUtil.decimalFormatForYuan(overPaymentAmount) + "元</font>")
                            .build());
                }
            }
        } catch (Exception e) {
            log.warn("accountBalanceRpc.listBalances fail uid:" + uid);
        }


        //获取默认还款卡
        List<CardBriefResp> cards = Lists.newArrayList();
        DebitCardListVo debitCardListVo = cardManagerService.getDebitCardList(null, null, null, BizTypeCode.ENJOY_PAY.name(),null);
        convertCards(cards, debitCardListVo);
        packRepayCheckResp.setCards(cards);

        //支持微信支付
        if (enjoyPayThirdPayService.supportThirdPay(uid, packRepayCheckReq.getBillCycleList())) {
            packRepayCheckResp.setStatus(WeChatPayStatus.WECHAT.name());
            Map<String, Integer> amountGroup = Maps.newHashMap();
            amountGroup.put(RepayChannelEnum.WECHAT.toString(), packRepayCheckResp.getActualRepayAmount());
            amountGroup.put(RepayChannelEnum.BANK.toString(), 0);
            packRepayCheckResp.setAmountGroup(amountGroup);
        }

        //translogId
        String parentTransLogId = UUID.randomUUID().toString();
        packRepayCheckResp.setStagePlanGroupToken(parentTransLogId);
        return packRepayCheckResp;
    }

    public void convertCards(List<CardBriefResp> cards, DebitCardListVo debitCardListVo) {
        List<HbDebitCard> debitCardList = debitCardListVo.getDebitCardList();
        if (!org.springframework.util.CollectionUtils.isEmpty(debitCardList)) {
            o:
            for (HbDebitCard hbDebitCard : debitCardList) {
                boolean have = false;
                for (CardBriefResp card : cards) {
                    if (card.getCardId().equals(hbDebitCard.getCardId())) {
                        if (!card.getAvailable()) {
                            //该卡不可用
                            break o;
                        } else {
                            card.setAvailable(hbDebitCard.isAvailable());
                            card.setMsg(hbDebitCard.getMsg());
                        }
                        have = true;
                    }
                }
                if (!have) {
                    //添加
                    CardBriefResp card = new CardBriefResp();
                    card.setAvailable(hbDebitCard.isAvailable());
                    card.setBankLogo(hbDebitCard.getBankLogo());
                    card.setBankName(hbDebitCard.getBankName());
                    card.setCardId(hbDebitCard.getCardId());
                    card.setEndColor(hbDebitCard.getEndColor());
                    card.setIsDefault(hbDebitCard.getIsDefault());
                    card.setMsg(hbDebitCard.getMsg());
                    card.setShortCardNo(hbDebitCard.getShortCardNo());
                    card.setStartColor(hbDebitCard.getStartColor());
                    card.setCardType(CardType.DEBIT.name());
                    cards.add(card);
                }

            }
        }
    }


    private RepayCheckBo buildRepayCheckBo(PackRepayCheckReq packRepayCheckReq) {
        Set<String> banks = Sets.newHashSet();
        Map<String, String> assetIdMap = Maps.newHashMap();
        boolean haveInner = false;
        boolean haveOut = false;
        List<CardBriefResp> cards = Lists.newArrayList();
        String uid = packRepayCheckReq.getUid();

        List<StagePlanDom> stagePlanDoms;
        List<String> repaymentList = packRepayCheckReq.getRepaymentList();
        if (PendingRepaymentTypeEnum.THIRTY_DAY.name().equals(packRepayCheckReq.getRepaymentType())) {
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .fetchPendingPlan(true)
                    .uid(uid)
                    .build();
            stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
            if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
                stagePlanDoms = stagePlanDoms.stream().filter(stagePlanDom -> repaymentList.contains(stagePlanDom.getPlanNo())).collect(Collectors.toList());
            }
        } else {
            StagePlanQueryReq stagePlanQueryReq = StagePlanQueryReq.builder()
                    .uid(uid)
                    .fetchPendingPlan(true)
                    .orderNoList(repaymentList)
                    .build();
            stagePlanDoms = tradeOrderDelegator.queryStagePlan(stagePlanQueryReq);
        }
        // 待还资方获取
        if (CollectionUtils.isNotEmpty(stagePlanDoms)) {
            for (StagePlanDom stagePlanDom : stagePlanDoms) {
                banks.add(stagePlanDom.getAssetBank());
                assetIdMap.put(stagePlanDom.getAssetProductId(), stagePlanDom.getAssetBank());
            }
        }

        // 判断是否存在轻重资产
        for (String bank : banks) {
            if (repayCheckService.isOut(bank)) {
                haveOut = true;
            } else {
                haveInner = true;
            }
        }

        // 查询重资产卡列表
        if (haveInner) {
            DebitCardListVo debitCardListVo = cardManagerService.getDebitCardList(null, null, null, null,null);
            convertCards(cards, debitCardListVo);
        }

        // 资方卡设置
        String assetId = "";
        String bank = "";
        for (Map.Entry<String, String> stringBankEnumEntry : assetIdMap.entrySet()) {
            DebitCardListVo debitCardListVo = cardManagerService.getDebitCardList(stringBankEnumEntry.getKey(), stringBankEnumEntry.getValue(), null, null,null);
            convertCards(cards, debitCardListVo);
            assetId = stringBankEnumEntry.getKey();
            bank = stringBankEnumEntry.getValue();
        }

        // 卡排序
        cards.sort((card1, card2) -> {
            if (card1.getCardId().equals(card2.getCardId())) {
                return 0;
            }
            return card1.getAvailable() ? -1 : 1;
        });

        // 动码话术
        VcodeConfig vcodeConfig = configs != null ? configs.getVcodeConfig() : null;
        String addDebitCardTip = null;
        if (!Objects.requireNonNull(vcodeConfig).getBanks().isEmpty() && vcodeConfig.getBanks().contains(bank)) {
            addDebitCardTip = vcodeConfig.getBindCardIssuerSend();
        }
        return RepayCheckBo.builder()
                .banks(banks)
                .cards(cards)
                .bank(bank)
                .assetId(assetId)
                .haveOut(haveOut)
                .addDebitCardTip(addDebitCardTip)
                .build();
    }


    private void setRepaymentCheckResp(PackRepayCheckResp repaymentCheckResp, RepayCheckBo repayCheckBo) {
        repaymentCheckResp.setNeedPop(repayCheckBo.isHaveOut());
        if (repayCheckBo.isHaveOut()) {
            repaymentCheckResp.setPopMsg(LoanProductConstants.POP_MSG);
            repaymentCheckResp.setSwitchMsg(LoanProductConstants.SWITCH_MSG);
        }
        try {
            log.info("repayCheckBo {}", JSON.toJSONString(repayCheckBo));
            repaymentCheckResp.setBank(repayCheckBo.getBank());
            repaymentCheckResp.setAssetId(repayCheckBo.getAssetId());
        } catch (Exception e) {
            log.warn("bank set have error");
        }

        repaymentCheckResp.setAddDebitCardTip(repayCheckBo.getAddDebitCardTip());
    }

    private void checkThirtyDayRepayAmount(Integer totalAmount, List<String> repaymentList, PackRepayCheckResp repaymentCheckResp, RepayAnyAmountDetailBo repayAnyAmountDetailBo, String uid) {
        // 如果为空则不校验
        if (totalAmount == null) {
            return;
        }
        Integer actualTotalAmount = 0;
        Integer earlySettleFee = 0;
        if (repayAnyAmountDetailBo != null && repayAnyAmountDetailBo.getAmount() > 0) {
            actualTotalAmount = repayAnyAmountDetailBo.getAmount();
            earlySettleFee = LPUtils.nvl(repayAnyAmountDetailBo.getEarlySettleFee(), 0);
        } else {
            RepayAmountBo repayAmountBo = repayAnyService.getThirtyDayRepayAmountBo(repaymentList, uid);
            if (repayAmountBo != null) {
                actualTotalAmount = LPUtils.nvl(repayAmountBo.getActualTotalAmount(), 0);
                earlySettleFee = LPUtils.nvl(repayAmountBo.getEarlySettleFee(), 0);
                totalAmount = totalAmount + LPUtils.nvl(repayAmountBo.getCheckAmount(), 0);
            }
        }

        if (!totalAmount.toString().equals(actualTotalAmount.toString())) {
            throw new CjjClientException(ErrorResponseConstants.REPAY_AMOUNT_DIFFERENT_CODE, ErrorResponseConstants.REPAY_AMOUNT_DIFFERENT_MSG);
        }

        repaymentCheckResp.setActualRepayAmount(actualTotalAmount);

        setResponse(repaymentCheckResp, new BigDecimal(actualTotalAmount), new BigDecimal(earlySettleFee), new BigDecimal(earlySettleFee));
    }

    private void checkTotalRepayAmount(Integer totalAmount, List<String> repaymentList, PackRepayCheckResp repaymentCheckResp, RepayAnyAmountDetailBo repayAnyAmtDetailBo) {
        // 如果为空则不校验
        if (totalAmount == null) {
            return;
        }
        String uid = ParameterThreadLocal.getUid();
        Integer repayTotalAmount = 0;   //还款总金额（不包括提前结清手续费）
        Integer earlySettleFee = 0;      //现金贷提前结清手续费(未折扣)
        Integer discountEarlySettleFee = 0;      //现金贷提前结清折扣后的手续费

        if (repayAnyAmtDetailBo != null && repayAnyAmtDetailBo.getAmount() > 0) {
            repayTotalAmount = repayAnyAmtDetailBo.getAmount();
            earlySettleFee = LPUtils.nvl(repayAnyAmtDetailBo.getEarlySettleFee(), 0);
            discountEarlySettleFee = LPUtils.nvl(repayAnyAmtDetailBo.getDiscountEarlySettleFee(), 0);
        } else {
            RepayAmountBo totalRepayAmountBo = repayAnyService.getTotalRepayAmountBo(repaymentList, uid);
            if (totalRepayAmountBo != null) {
                repayTotalAmount = LPUtils.nvl(totalRepayAmountBo.getActualTotalAmount(), 0);
                earlySettleFee = LPUtils.nvl(totalRepayAmountBo.getEarlySettleFee(), 0);
                discountEarlySettleFee = LPUtils.nvl(totalRepayAmountBo.getDiscountEarlySettleFee(), 0);
            }
        }
        if (!repayTotalAmount.equals(totalAmount)) {
            throw new CjjClientException(ErrorResponseConstants.REPAY_AMOUNT_DIFFERENT_CODE, ErrorResponseConstants.REPAY_AMOUNT_DIFFERENT_MSG);
        }
        setResponse(repaymentCheckResp, new BigDecimal(repayTotalAmount), new BigDecimal(earlySettleFee), new BigDecimal(discountEarlySettleFee));
    }


    public void setResponse(PackRepayCheckResp repaymentCheckResp, BigDecimal repayTotalAmount, BigDecimal earlySettleFee, BigDecimal discountEarlySettleFee) {
        repaymentCheckResp.setActualRepayAmount(repayTotalAmount.intValue() + discountEarlySettleFee.intValue());
        repaymentCheckResp.setActualRepayAmountStr(df.format((repayTotalAmount.add(discountEarlySettleFee)).divide(new BigDecimal(100))));

        PoundageInfo poundageInfo = PoundageInfo.builder().build();
        if (earlySettleFee.intValue() != 0) {
            if (earlySettleFee.compareTo(discountEarlySettleFee) > 0 && discountEarlySettleFee.compareTo(new BigDecimal(0)) > 0) {
                poundageInfo.setDiscountAmount(discountEarlySettleFee.intValue());
                poundageInfo.setDiscountAmountStr(df.format(discountEarlySettleFee.divide(new BigDecimal(100))));
                poundageInfo.setOriginalAmountStr(df.format(earlySettleFee.divide(new BigDecimal(100))));
                poundageInfo.setOriginalAmount(earlySettleFee.intValue());
                poundageInfo.setLabel("限时优惠");
            }
            if (earlySettleFee.compareTo(discountEarlySettleFee) == 0) {
                poundageInfo.setDiscountAmount(earlySettleFee.intValue());
                poundageInfo.setDiscountAmountStr(df.format(earlySettleFee.divide(new BigDecimal(100))));
            }
            if (discountEarlySettleFee.compareTo(new BigDecimal(0)) == 0) {
                poundageInfo.setOriginalAmountStr(df.format(earlySettleFee.divide(new BigDecimal(100))));
                poundageInfo.setOriginalAmount(earlySettleFee.intValue());
                poundageInfo.setLabel("限时免费");
            }
            repaymentCheckResp.setPoundageInfo(poundageInfo);
            repaymentCheckResp.setActualRepayAmountStr(df.format(repayTotalAmount.add(discountEarlySettleFee).divide(new BigDecimal(100))));
            repaymentCheckResp.setActualRepayAmount(repayTotalAmount.add(discountEarlySettleFee).intValue());
        }
        repaymentCheckResp.setRepayAmountStr(df.format(repayTotalAmount.divide(new BigDecimal(100))));
        repaymentCheckResp.setRepayAmount(repayTotalAmount.intValue());
    }

    private void validateReq(PackRepayCheckReq packRepayCheckReq) {
        if (StringUtils.isEmpty(packRepayCheckReq.getRepaymentType())) {
            throw new cn.caijiajia.mvc.exceptions.CjjClientException();
        }
        if (StringUtils.isEmpty(packRepayCheckReq.getProductType()) && CollectionUtils.isEmpty(packRepayCheckReq.getRepaymentList())) {
            throw new cn.caijiajia.mvc.exceptions.CjjClientException();
        }
    }

    private void enjoyPayCheckSkipBillCycle(String uid, List<String> billCycleList) {
        // 异步还享未结清花账单
        Future<BillQueryResp> billQueryRespFuture = getBillQueryRespFuture(uid);
        BillQueryResp billQueryResp;
        try {
            billQueryResp = billQueryRespFuture.get();
        } catch (Exception e) {
            throw ExceptionUtils.getNormalizeException(e);
        }
        if (billQueryResp != null && CollectionUtils.isNotEmpty(billQueryResp.getBills())) {
            List<String> pendingBillCycle = billQueryResp.getBills().stream().map(BillDetailBo::getBillCycle).collect(Collectors.toList());
            String pendingBillCycleStr = "";
            String repayBillCycleStr = "";
            if (CollectionUtils.isNotEmpty(pendingBillCycle)) {
                pendingBillCycleStr = Joiner.on(",").join(pendingBillCycle);
            }
            if (CollectionUtils.isNotEmpty(billCycleList)) {
                repayBillCycleStr = Joiner.on(",").join(billCycleList);
            }

            if (StringUtils.isNotEmpty(pendingBillCycleStr) && StringUtils.isNotEmpty(repayBillCycleStr) && !pendingBillCycleStr.startsWith(repayBillCycleStr)) {
                throw new CjjClientException(ErrorResponseConstants.ENJOY_PAY_SKIP_CYCLE_REPAY_ERROR_CODE, ErrorResponseConstants.ENJOY_PAY_SKIP_CYCLE_REPAY_ERROR_MSG);
            }
        }
    }

    /**
     * 异步获取还享花账单
     *
     * @param uid
     * @return
     */
    private Future<BillQueryResp> getBillQueryRespFuture(String uid) {
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        return CompletableFuture.supplyAsync(() -> {
            ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
            if (AppVersionConfig.supported(AppVersionEnum.ENJOY_PAY, configs)) {
                BillQueryReq billQueryReq = new BillQueryReq();
                billQueryReq.setUid(uid);
                billQueryReq.setExcludePayOff(true);
                return loanBillFeignClient.billQuery(billQueryReq);
            }
            return null;
        });
    }

}
