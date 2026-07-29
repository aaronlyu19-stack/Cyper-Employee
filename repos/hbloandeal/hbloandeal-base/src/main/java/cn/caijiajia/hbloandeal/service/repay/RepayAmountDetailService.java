package cn.caijiajia.hbloandeal.service.repay;

import cn.caijiajia.feecalculator.common.constant.RepayTrialTypeEnum;
import cn.caijiajia.hbloandeal.common.bo.RepayAmountComponent;
import cn.caijiajia.hbloandeal.common.bo.repay.RepayAmountDetailInfo;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.common.enums.StagePlanStatus;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.delegator.RepayengineFeignClient;
import cn.caijiajia.hbloandeal.delegator.TradeOrderDelegator;
import cn.caijiajia.hbloandeal.service.LandBankRepayTrialService;
import cn.caijiajia.hbloandeal.service.PendingRepaymentService;
import cn.caijiajia.hbloandeal.service.TransLogService;
import cn.caijiajia.hbloandeal.service.config.AssetBankConfigService;
import cn.caijiajia.hbloandeal.util.DateUtil;
import cn.caijiajia.hbloandeal.util.LPUtils;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.QueryPlanListReq;
import cn.caijiajia.loan.common.resp.StagePlanResp;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import cn.caijiajia.loan.proxy.LoanOrderFeignClientProxy;
import cn.caijiajia.loanproduct.common.constant.PendingRepaymentTypeEnum;
import cn.caijiajia.loanutil.bo.BankStageOrderBo;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.repayengine.common.enums.RepayCategory;
import cn.caijiajia.repayengine.common.req.RepayTrialCalculationReq;
import cn.caijiajia.repayengine.common.req.RepayTrialReq;
import cn.caijiajia.repayengine.common.resp.RepayTrialCalculationResp;
import cn.caijiajia.repayengine.common.resp.RepayTrialResp;
import cn.caijiajia.tradecommon.tradebase.constants.BizTypeTag;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import cn.caijiajia.tradeorder.common.req.stageorder.StagePlanQueryReq;
import cn.caijiajia.tradeorder.common.resp.stageorder.StagePlanDom;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.joda.time.Days;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RepayAmountDetailService {

    @Autowired
    private LoanOrderFeignClientProxy loanStagePlanFeignClient;

    @Autowired
    private RepayengineFeignClient repayengineFeignClient;

    @Autowired
    private TradeOrderDelegator tradeOrderDelegator;

    @Autowired
    private PendingRepaymentService pendingRepaymentService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private AssetBankConfigService assetBankConfigService;

    @Autowired
    private LoanFeignClientProxy loanFeignClient;

    @Autowired
    private EarlySettleService earlySettleService;

    @Autowired
    private Configs configs;

    @Autowired
    private LandBankRepayTrialService repayTrialService;

    /**
     * 根据还款订单或分期列表，获取还款费用明细
     *
     * @param repaymentList
     * @param repaymentType
     * @param uid
     * @return
     */
    public RepayAmountDetailInfo buildRepayAmountDetailInfo(String uid, List<String> repaymentList, String repaymentType) {
        if (CollectionUtils.isEmpty(repaymentList)) {
            return null;
        }
        RepayAmountDetailInfo repayAmountDetailInfo;
        if (PendingRepaymentTypeEnum.TOTAL.name().equals(repaymentType)) {
            repayAmountDetailInfo = buildOrderRepayAmountDetailInfo(repaymentList, uid);
        } else {
            repayAmountDetailInfo = buildPlanRepayAmountDetailInfo(repaymentList, uid);
        }
        return repayAmountDetailInfo;
    }


    /**
     * 获取订单维度还款详情
     *
     * @param repaymentList
     * @param uid
     * @return
     */
    private RepayAmountDetailInfo buildOrderRepayAmountDetailInfo(List<String> repaymentList, String uid) {
        //获取订单所有分期
        List<StagePlanDom> stagePlanDomList = tradeOrderDelegator.queryStagePlan(StagePlanQueryReq.builder()
                .uid(uid)
                .orderNoList(repaymentList)
                .fetchPendingPlan(true)
                .build());
        //随借随还
        boolean repayAny = repaymentList.stream().allMatch(orderNo -> BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo)));

        //是否提前结清
        boolean earlySettle = stagePlanDomList.stream().anyMatch(stagePlanDom -> stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage())
                && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDom.getRepayDate())).getDays() > 0);

        boolean seamless = stagePlanDomList.stream().allMatch(stagePlanDom -> assetBankConfigService.isLightAssetBank(stagePlanDom.getAssetBank()));

        //是否是大地保险
        boolean isLandBank = repayTrialService.landBankRepayTrial(uid,repaymentList,PendingRepaymentTypeEnum.TOTAL.name());

        RepayAmountDetailInfo repayAmountDetailInfo;
        if (repayAny) {
            repayAmountDetailInfo = buildRepayAnyAmountDetailInfoByTradeOrder(uid, repaymentList, stagePlanDomList);
        } else if (earlySettle || isLandBank) {
            //调用还款试算接口，获取各项费用明细
            RepayTrialResp repayTrialResp = buildRepayTrialResp(uid, stagePlanDomList);
            repayAmountDetailInfo = buildRepayAmountDetailInfoByNewTrial(repayTrialResp, false, seamless);
            //设置优惠券追回
            setCouponLoseAmount(repaymentList, uid, repayAmountDetailInfo);
        } else {
            repayAmountDetailInfo = buildRepayAmountDetailInfoByPlanByTradeOrder(stagePlanDomList, false, seamless);
        }

        return repayAmountDetailInfo;
    }

    /**
     * 获取试算结果
     *
     * @param uid
     * @param stagePlanDomList
     * @return
     */
    private RepayTrialResp buildRepayTrialResp(String uid, List<StagePlanDom> stagePlanDomList) {
        List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = stagePlanDomList.stream()
                .map(stagePlanDom -> RepayTrialReq.StageRepayTrial.builder()
                        .stagePlanNo(stagePlanDom.getPlanNo())
                        .stageOrderNo(stagePlanDom.getOrderNo())
                        .stageNo(stagePlanDom.getCurrStage())
                        .build()).collect(Collectors.toList());
        return getRepayTrialResp(uid, stageRepayTrialList, stagePlanDomList.stream().mapToInt(StagePlanDom::getLeftAmount).sum());
    }

    /**
     * 获取分期维度还详情
     *
     * @param repaymentList
     * @param uid
     * @return
     */
    private RepayAmountDetailInfo buildPlanRepayAmountDetailInfo(List<String> repaymentList, String uid) {
        List<StagePlanResp> stagePlanDtoList = getStagePlanDtoList(uid, repaymentList);
        Map<String, List<StagePlanResp>> stagePlanDtoMap = stagePlanDtoList.stream().collect(Collectors.groupingBy(StagePlanResp::getOrderNo));
        boolean repayAny = stagePlanDtoMap.entrySet().stream().allMatch(mapEntry -> BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(mapEntry.getKey())));

        List<String> orderNoList = new ArrayList<>(stagePlanDtoMap.keySet());
        StageOrdersResp ordersInfo = loanFeignClient.getOrdersInfo(uid, null, orderNoList, null, false, false);
        boolean seamless = ordersInfo.getOrdersInfoList().stream().allMatch(orderInfo -> assetBankConfigService.isLightAssetBank(orderInfo.getBank()));
        //是否是大地保险
        boolean isLandBank = repayTrialService.landBankRepayTrial(uid,repaymentList,null);

        if (seamless) {
            buildSeamlessPlan(stagePlanDtoList, ordersInfo.getOrdersInfoList());
        }

        RepayAmountDetailInfo repayAmountDetailInfo;
        boolean earlySettle = stagePlanDtoList.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageNo().equals(stagePlanDto.getStageTotal())
                && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays() > 0);
        if (repayAny) {
            repayAmountDetailInfo = buildRepayAnyAmountDetailInfoByLoan(uid, orderNoList, stagePlanDtoList);
        } else if (earlySettle || isLandBank){
            //调用还款试算接口，获取各项费用明细
            List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = stagePlanDtoList.stream().map(stagePlanDto -> RepayTrialReq.StageRepayTrial.builder()
                    .stagePlanNo(stagePlanDto.getStagePlanNo())
                    .stageOrderNo(stagePlanDto.getOrderNo())
                    .stageNo(stagePlanDto.getStageNo())
                    .build()).collect(Collectors.toList());
            RepayTrialResp repayTrialResp = getRepayTrialResp(uid, stageRepayTrialList, stagePlanDtoList.stream().mapToInt(StagePlanResp::getLeftAmount).sum());
            repayAmountDetailInfo = buildRepayAmountDetailInfoByNewTrial(repayTrialResp, false, seamless);
            setCouponLoseAmount(orderNoList, uid, repayAmountDetailInfo);
        } else {
            repayAmountDetailInfo = buildRepayAmountDetailInfoByPlanByLoan(stagePlanDtoList, false, seamless);
        }

        return repayAmountDetailInfo;
    }

    /**
     * 重置还款计划数据
     *
     * @param stagePlanDtoList
     * @param ordersInfoList
     */
    private void buildSeamlessPlan(List<StagePlanResp> stagePlanDtoList, List<OrdersInfo> ordersInfoList) {
        Map<String, BankStageOrderBo> bankStageOrderBoMap = Maps.newHashMap();
        ordersInfoList.forEach(ordersInfo -> bankStageOrderBoMap.put(ordersInfo.getOrderNo(), pendingRepaymentService.getStageOrderFromBankGateway(ordersInfo.getBank(), ordersInfo.getOrderNo())));
        stagePlanDtoList.forEach(stagePlanDto -> {
            BankStageOrderBo bankStageOrderBo = bankStageOrderBoMap.get(stagePlanDto.getOrderNo());
            for (BankStagePlanBo bankStagePlanBo : bankStageOrderBo.getStagePlans()) {
                if (stagePlanDto.getStageNo().equals(bankStagePlanBo.getStageNo())) {
                    stagePlanDto.setLeftAmount(bankStagePlanBo.getTotalAmount());
                    stagePlanDto.setLeftFee(bankStagePlanBo.getInterest());
                    stagePlanDto.setLeftLateFee(bankStagePlanBo.getDamageFee() != null ? bankStagePlanBo.getDamageFee() : 0);
                    stagePlanDto.setExceedStatus("M0");
                    stagePlanDto.setStatus(bankStagePlanBo.getHbStatus());
                    stagePlanDto.setRepaymentDate(bankStagePlanBo.getRepayDate());
                    if (StagePlanStatus.LENDING.name().equals(bankStagePlanBo.getHbStatus())
                            || StagePlanStatus.THIRD_PAYING.name().equals(bankStagePlanBo.getHbStatus())) {
                        if (Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(bankStagePlanBo.getRepayDate())).getDays() < 0) {
                            stagePlanDto.setExceedStatus("M1");
                        }
                        if (StagePlanStatus.THIRD_PAYING.name().equals(stagePlanDto.getStatus())) {
                            stagePlanDto.setStatus(StagePlanStatus.THIRD_PAYING.name());
                        }
                    }
                    break;
                }
            }
        });
    }

    /**
     * 构建随借随还金额详情 by tradeorder
     *
     * @param uid
     * @param repaymentList
     * @param stagePlanDomList
     * @return
     */
    private RepayAmountDetailInfo buildRepayAnyAmountDetailInfoByTradeOrder(String uid, List<String> repaymentList, List<StagePlanDom> stagePlanDomList) {
        //全都包含【随借随还标签】且待还分期中最后一期满足还款日大于当前日期
        boolean repayAnyTrial = repaymentList.stream().allMatch(orderNo -> BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo)))
                && stagePlanDomList.stream().anyMatch(stagePlanDom -> stagePlanDom.getCurrStage().equals(stagePlanDom.getTotalStage()) && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDom.getRepayDate())).getDays() > 0);
        if (repayAnyTrial) {
            if (configs.getRepayAnyTrialSwitchConfig() != null && configs.getRepayAnyTrialSwitchConfig() == 1) {
                RepayTrialResp repayTrialResp = buildRepayTrialResp(uid, stagePlanDomList);
                return buildRepayAmountDetailInfoByNewTrial(repayTrialResp, true,false);
            } else {
                RepayTrialCalculationResp repayTrialCalculationResp = getRepayTrialCalculationResp(uid, stagePlanDomList.stream().map(StagePlanDom::getPlanNo).collect(Collectors.toList()));
                return buildRepayAnyAmountDetailInfoByTrial(repayTrialCalculationResp);
            }
        } else {
            return buildRepayAmountDetailInfoByPlanByTradeOrder(stagePlanDomList, true, false);
        }
    }

    /**
     * 构建随借随还金额详情 by loan
     *
     * @param uid
     * @param repaymentList
     * @param stagePlanDtoList
     * @return
     */
    private RepayAmountDetailInfo buildRepayAnyAmountDetailInfoByLoan(String uid, List<String> repaymentList, List<StagePlanResp> stagePlanDtoList) {
        boolean repayAnyTrial = repaymentList.stream().allMatch(orderNo -> BizTypeTag.hasRepayAnyTag(transLogService.getBizTypeTag(orderNo)))
                && stagePlanDtoList.stream().anyMatch(stagePlanDto -> stagePlanDto.getStageNo().equals(stagePlanDto.getStageTotal()) && Days.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), new DateTime(stagePlanDto.getRepaymentDate())).getDays() > 0);
        if (repayAnyTrial) {
            if (configs.getRepayAnyTrialSwitchConfig() != null && configs.getRepayAnyTrialSwitchConfig() == 1) {
                List<RepayTrialReq.StageRepayTrial> stageRepayTrialList = stagePlanDtoList.stream()
                        .map(stagePlanDto -> RepayTrialReq.StageRepayTrial.builder()
                                .stagePlanNo(stagePlanDto.getStagePlanNo())
                                .stageOrderNo(stagePlanDto.getOrderNo())
                                .stageNo(stagePlanDto.getStageNo())
                                .build()).collect(Collectors.toList());
                RepayTrialResp repayTrialResp = getRepayTrialResp(uid, stageRepayTrialList, stagePlanDtoList.stream().mapToInt(StagePlanResp::getLeftAmount).sum());
                return buildRepayAmountDetailInfoByNewTrial(repayTrialResp, true,false);
            } else {
                RepayTrialCalculationResp repayTrialCalculationResp = getRepayTrialCalculationResp(uid, stagePlanDtoList.stream().map(StagePlanResp::getStagePlanNo).collect(Collectors.toList()));
                return buildRepayAnyAmountDetailInfoByTrial(repayTrialCalculationResp);
            }
        } else {
            return buildRepayAmountDetailInfoByPlanByLoan(stagePlanDtoList, true, false);
        }
    }

    /**
     * 获取优惠券追回信息
     *
     * @param repaymentList
     * @param uid
     * @param repayAmountDetailInfo
     */
    private void setCouponLoseAmount(List<String> repaymentList, String uid, RepayAmountDetailInfo repayAmountDetailInfo) {
        if (repayAmountDetailInfo != null && repayAmountDetailInfo.isEarlySettle()) {
            Integer couponLoseAmount = earlySettleService.getCouponLoseInfo(uid, repaymentList);
            repayAmountDetailInfo.setCouponLoseAmount(couponLoseAmount);
        }
    }

    /**
     * 根据试算结果组装费用明细
     *
     * @param repayTrialCalculationResp
     * @return
     */
    private RepayAmountDetailInfo buildRepayAnyAmountDetailInfoByTrial(RepayTrialCalculationResp repayTrialCalculationResp) {
        final Integer[] principal = {0};
        final Integer[] fee = {0};
        final Integer[] lateFee = {0};
        final Integer[] interest = {0};
        final Integer[] warrantyFee = {0};
        RepayTrialCalculationResp.PlanRepayTrial planRepayTrial = repayTrialCalculationResp.getPlanRepayTrialList().get(0);
        int reduceInterestAmount = repayTrialCalculationResp.getTotalAmount() - repayTrialCalculationResp.getRepayAmount() + LPUtils.nvl(planRepayTrial.getEarlySettleFee(), 0);
        Integer earlySettleFee = LPUtils.nvl(planRepayTrial.getEarlySettleFee(), 0);
        repayTrialCalculationResp.getPlanRepayTrialList().forEach(stagePlanDto -> {
            principal[0] += stagePlanDto.getPrincipal();
            fee[0] += stagePlanDto.getFee();
            lateFee[0] += LPUtils.nvl(stagePlanDto.getLateFee(), 0);
            interest[0] += LPUtils.nvl(stagePlanDto.getInterest(), 0);
            warrantyFee[0] += LPUtils.nvl(stagePlanDto.getWarrantyFee(), 0);
        });
        return RepayAmountDetailInfo.builder()
                .amount(repayTrialCalculationResp.getRepayAmount())
                .totalAmount(repayTrialCalculationResp.getTotalAmount())
                .earlySettleFee(earlySettleFee)
                .fee(fee[0])
                .interest(interest[0])
                .lateFee(lateFee[0])
                .principal(principal[0])
                .reduceInterestAmount(reduceInterestAmount)
                .warrantyFee(warrantyFee[0])
                .earlySettle(true)
                .repayAny(true)
                .seamless(false)
                .build();
    }

    /**
     * 根据分期信息组装随借随还明细 by tradeorder
     *
     * @param stagePlanDomList
     * @return
     */
    private RepayAmountDetailInfo buildRepayAmountDetailInfoByPlanByTradeOrder(List<StagePlanDom> stagePlanDomList, boolean repayAny, boolean seamless) {
        final Integer[] principal = {0};
        final Integer[] fee = {0};
        final Integer[] lateFee = {0};
        final Integer[] interest = {0};
        final Integer[] amount = {0};
        Integer earlySettleFee = LPUtils.nvl(stagePlanDomList.get(0).getOrderEarlySettleFee(), 0);
        stagePlanDomList.forEach(stagePlanDom -> {
            amount[0] += stagePlanDom.getLeftAmount();
            principal[0] += stagePlanDom.getPrincipal();
            fee[0] += stagePlanDom.getFee();
            lateFee[0] += LPUtils.nvl(stagePlanDom.getLateFee(), 0);
            interest[0] += LPUtils.nvl(stagePlanDom.getInterest(), 0);
        });
        return RepayAmountDetailInfo.builder()
                .amount(amount[0])
                .totalAmount(amount[0])
                .earlySettleFee(earlySettleFee)
                .fee(fee[0])
                .interest(interest[0])
                .lateFee(lateFee[0])
                .principal(principal[0])
                .reduceInterestAmount(0)
                .earlySettle(false)
                .repayAny(repayAny)
                .seamless(seamless)
                .build();
    }

    /**
     * 根据分期信息组装随借随还明细 by loan
     *
     * @param stagePlanDtoList
     * @return
     */
    private RepayAmountDetailInfo buildRepayAmountDetailInfoByPlanByLoan(List<StagePlanResp> stagePlanDtoList, boolean repayAny, boolean seamless) {
        final Integer[] principal = {0};
        final Integer[] fee = {0};
        final Integer[] lateFee = {0};
        final Integer[] interest = {0};
        final Integer[] amount = {0};
        stagePlanDtoList.forEach(stagePlanDto -> {
            amount[0] += stagePlanDto.getLeftAmount();
            principal[0] += stagePlanDto.getLeftPrincipal();
            fee[0] += stagePlanDto.getLeftFee();
            lateFee[0] += LPUtils.nvl(stagePlanDto.getLeftLateFee(), 0);
            interest[0] += LPUtils.nvl(stagePlanDto.getLeftInterest(), 0);
        });
        return RepayAmountDetailInfo.builder()
                .amount(amount[0])
                .totalAmount(amount[0])
                .earlySettleFee(0)
                .fee(fee[0])
                .interest(interest[0])
                .lateFee(lateFee[0])
                .principal(principal[0])
                .reduceInterestAmount(0)
                .earlySettle(false)
                .repayAny(repayAny)
                .seamless(seamless)
                .build();
    }

    /**
     * 根据试算结果组装费用明细
     *
     * @param repayTrialResp
     * @return
     */
    private RepayAmountDetailInfo buildRepayAmountDetailInfoByNewTrial(RepayTrialResp repayTrialResp, boolean repayAny, boolean seamless) {
        //计算本金
        Integer principal = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getPrincipal()).orElse(0)).sum();
        //计算息费
        Integer fee = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getFee()).orElse(0)).sum();
        //计算滞纳金
        Integer lateFee = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getLateFee()).orElse(0)).sum();
        //计算罚息
        Integer interest = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getInterest()).orElse(0)).sum();
        //计算提前结清手续费
        Integer earlySettleFee = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getEarlySettleFee()).orElse(0)).sum();

        //计算担保费
        Integer warrantyFee = repayTrialResp.getPlanRepayTrialList().stream()
                .mapToInt(stageRepayTrial -> Optional.ofNullable(stageRepayTrial.getWarrantyFee()).orElse(0)).sum();

        //计算减免金额
        int reduceInterestAmount = repayTrialResp.getTotalAmount() - repayTrialResp.getRepayAmount() + earlySettleFee;

        RepayAmountDetailInfo repayAmountDetailInfo = RepayAmountDetailInfo.builder()
                .amount(repayTrialResp.getRepayAmount())
                .totalAmount(repayTrialResp.getTotalAmount())
                .earlySettleFee(earlySettleFee)
                .fee(fee)
                .interest(interest)
                .lateFee(lateFee)
                .principal(principal)
                .reduceInterestAmount(reduceInterestAmount)
                .warrantyFee(warrantyFee)
                .earlySettle(true)
                .repayAny(repayAny)
                .seamless(seamless)
                .build();
        if (!repayAny && !seamless) {
            repayAmountDetailInfo.setTotalAmount(repayTrialResp.getRepayAmount());
            repayAmountDetailInfo.setAmount(repayTrialResp.getTotalAmount());
        }

        return repayAmountDetailInfo;
    }

    /**
     * 根据分期等信息进行还款试算
     *
     * @param uid
     * @param stageRepayTrialList
     * @return
     */
    public RepayTrialResp getRepayTrialResp(String uid, List<RepayTrialReq.StageRepayTrial> stageRepayTrialList, Integer totalAmount) {
        try {
            return repayengineFeignClient.repayTrial(RepayTrialReq.builder()
                    .uid(uid)
                    .repayAmount(totalAmount)
                    .stageRepayTrialList(stageRepayTrialList)
                    .bizSerial(UUID.randomUUID().toString())
                    .repayCategory(RepayCategory.STAGE)
                    .build());
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.REPAY_TRIAL_ERROR_CODE, ErrorResponseConstants.REPAY_TRIAL_ERROR_MSG);
        }

    }

    /**
     * 帐期制还款试算
     *
     * @param uid
     * @param billRepayTrialList
     * @param repayAmount
     * @return RepayTrialResp
     */
    public RepayTrialResp getEnjoyPayRepayTrialResp(String uid, List<RepayTrialReq.BillRepayTrial> billRepayTrialList, Integer repayAmount) {
        try {
            return repayengineFeignClient.repayTrial(RepayTrialReq.builder()
                    .uid(uid)
                    .repayAmount(repayAmount)
                    .billRepayTrialList(billRepayTrialList)
                    .bizSerial(UUID.randomUUID().toString())
                    .repayCategory(RepayCategory.BILL)
                    .build());
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstants.REPAY_TRIAL_ERROR_CODE, ErrorResponseConstants.REPAY_TRIAL_ERROR_MSG);
        }
    }


    /**
     * 老还款试算接口
     *
     * @param uid
     * @param stagePlanNoList
     * @return
     */
    public RepayTrialCalculationResp getRepayTrialCalculationResp(String uid, List<String> stagePlanNoList) {
        try {
            RepayTrialCalculationReq repayTrialCalculationReq = new RepayTrialCalculationReq();
            repayTrialCalculationReq.setUid(uid);
            repayTrialCalculationReq.setRepayTrialType(RepayTrialTypeEnum.STAGE_ORDER);
            repayTrialCalculationReq.setStagePlanNoList(stagePlanNoList);
            return repayengineFeignClient.repayTrial(repayTrialCalculationReq);
        } catch (Exception e) {
            log.warn("获取还款试算接口异常");
        }
        return null;
    }

        /**
         * 根据分期号，获取分期信息
         *
         * @param uid
         * @param planNoList
         * @return
         */
    private List<StagePlanResp> getStagePlanDtoList(String uid, List<String> planNoList) {
        QueryPlanListReq queryPlanListDto = new QueryPlanListReq();
        queryPlanListDto.setPlanNoList(planNoList);
        queryPlanListDto.setUid(uid);
        return loanStagePlanFeignClient.getPlanInfo(queryPlanListDto);
    }

    /**
     * 费用细项
     *
     * @param repayAmountDetailInfo
     * @return
     */
    public RepayAmountComponent getRepayAmountComponent(RepayAmountDetailInfo repayAmountDetailInfo) {
        boolean repayAny = repayAmountDetailInfo.isRepayAny();
        boolean seamless = repayAmountDetailInfo.isSeamless();
        boolean isCouponLose = repayAmountDetailInfo.getCouponLoseAmount() != null && repayAmountDetailInfo.getCouponLoseAmount() > 0;
        if (!repayAny && !seamless && !isCouponLose) {
            return null;
        }
        List<RepayAmountComponent.Item> itemList = com.google.common.collect.Lists.newArrayList();
        if (LPUtils.nvl(repayAmountDetailInfo.getPrincipal(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("本金")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getPrincipal()))
                    .build());
        }
        if (LPUtils.nvl(repayAmountDetailInfo.getFee(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("利息")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getFee()))
                    .build());
        }
        if (repayAny && LPUtils.nvl(repayAmountDetailInfo.getWarrantyFee(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("担保费")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getWarrantyFee()))
                    .build());
        }
        if (repayAny && LPUtils.nvl(repayAmountDetailInfo.getInterest(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("罚息")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getInterest()))
                    .build());
        }
//        if (repayAny && LPUtils.nvl(repayAmountDetailInfo.getReduceInterestAmount(), 0) > 0) {
//            itemList.add(RepayAmountComponent.Item.builder()
//                    .name("已减免利息")
//                    .value("-" + TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getReduceInterestAmount()))
//                    .build());
//        }
        if (repayAny && LPUtils.nvl(repayAmountDetailInfo.getLateFee(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("滞纳金")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getLateFee()))
                    .build());
        }

        if (repayAny && LPUtils.nvl(repayAmountDetailInfo.getEarlySettleFee(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("提前结清手续费")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getEarlySettleFee()))
                    .build());
        }

        if (LPUtils.nvl(repayAmountDetailInfo.getCouponLoseAmount(), 0) > 0) {
            itemList.add(RepayAmountComponent.Item.builder()
                    .name("优惠券失效")
                    .value(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getCouponLoseAmount()))
                    .build());
        }

        if (LPUtils.nvl(repayAmountDetailInfo.getAmount(), 0) > 0) {
            return RepayAmountComponent.builder()
                    .amount(TradeUtils.decimalFormatFromFen(repayAmountDetailInfo.getAmount()))
                    .amountCaption("总费用")
                    .items(itemList)
                    .build();
        } else {
            return null;
        }
    }
}
