package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.RepayExtParamConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author :  MAJC
 * @create :  2022/11/7
 * @Description: 浦发还款试算
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.SPDBANK)
public class SpdbankRepayTrialServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;


    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private SequenceUtil sequenceUtil;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        CommonRepayTrialResp commonRepayTrialResp = CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .bank(commonRepayTrialReq.getBank())
                .build();

        String orderNo = commonRepayTrialReq.getOrderNo();
        // 请求的扩展参数
        Map<String, Object> ext = commonRepayTrialReq.getExt();
        // 是否提前结清
        boolean isSettle = ext != null && ext.containsKey("settle") ? (Boolean) ext.get("settle") : false;

        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();

        List<StagePlan> stagePlans;
        // 如果是结清，查所有未结清的分期
        if (isSettle) {
            stagePlans = stagePlanService.getPlansByOrderNoAndFundStatus(orderNo, StagePlanStatusEnum.LENDING.name());
            stageNoList = stagePlans.stream().map(StagePlan::getStageNo).collect(Collectors.toList());
            commonRepayTrialReq.setStageNoList(stageNoList);
        } else {
            stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);
        }
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));

        RepayTrialResp repayTrialResp = getRepayTrialResp(commonRepayTrialReq, stagePlans, isSettle);

        if (repayTrialResp == null) {
            StagePlan plan = stagePlans.get(0);
            BigDecimal damageFee = plan.getDamageFee() != null ? new BigDecimal(plan.getDamageFee()) : BigDecimal.ZERO;
            BigDecimal fee = plan.getFee() != null ? new BigDecimal(plan.getFee()) : BigDecimal.ZERO;
            BigDecimal interest = new BigDecimal(plan.getInterest());
            BigDecimal principal = new BigDecimal(plan.getPrincipal());

            repayTrialResp = RepayTrialResp.builder()
                    .interest(interest)
                    .principal(principal)
                    .trialAmount(damageFee.add(fee).add(interest).add(principal))
                    .penaltyInterest(damageFee)
                    .advanceRepayFee(fee)
                    .compoundInterest(BigDecimal.ZERO)
                    .earlySettleFee(BigDecimal.ZERO)
                    .premium(BigDecimal.ZERO)
                    .build();
        }


        commonRepayTrialResp.setBalanceItemList(buildRepayTrialResp(repayTrialResp, commonRepayTrialReq, stagePlans));
        commonRepayTrialResp.setRepayAmount(repayTrialResp.getTrialAmount().intValue());

        return commonRepayTrialResp;
    }

    private RepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> stagePlans, boolean isSettle) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        if (stagePlans.stream().mapToInt(StagePlan::getStageNo).max().orElse(0) == stageOrder.getTotalStage()) {
            if (CollectionUtils.isNotEmpty(commonRepayTrialReq.getStageNoList()) && commonRepayTrialReq.getStageNoList().size() == 1 ) {
                StagePlan lastStagePlan = stagePlans.stream()
                        .filter(stagePlan -> stagePlan.getStageNo().equals(stageOrder.getTotalStage()))
                        .findFirst().get();
                int compareValue = DateUtils.compareDate(lastStagePlan.getHbRepaidTime() != null ? lastStagePlan.getHbRepaidTime() : new Date(), lastStagePlan.getRepayDate());
                if (compareValue < 1) {
                    isSettle = true;
                }
            } else {
                isSettle = true;
            }
        }
        RepayTrialResp repayTrialResp = null;
        RepayTransBo repayTransBo = new RepayTransBo();
        repayTransBo.setBank(commonRepayTrialReq.getBank());
        repayTransBo.setLoanNo(stageOrder.getLoanReceiptNo());
        repayTransBo.setRequestNo(sequenceUtil.getSeqNo(commonRepayTrialReq.getBank(), BizSupportEnum.REPAY_TRIAL));
        repayTransBo.setStageNoList(commonRepayTrialReq.getStageNoList());

        if (isSettle) {
            repayTrialResp = fundGatewayAdaptor.sendMsg(commonRepayTrialReq.getBank(),
                    TransCodeEnum.REPAY_TRIAL,
                    JSON.toJSONString(repayTransBo),
                    RepayTrialResp.class);
            if (repayTrialResp == null) {
                throw new RuntimeException("资方网络异常");
            }
            return repayTrialResp;

        }

        Map<String, String> repayExtParam = new HashMap<>();
        // 针对还款日还款是否调用资方试算的配置
        if (CollectionUtils.isNotEmpty(commonRepayTrialReq.getStageNoList()) && commonRepayTrialReq.getStageNoList().size() == 1) {
            Date now = new Date();
            StagePlan plan = stagePlanService.getStagePlanByStage(commonRepayTrialReq.getOrderNo(), commonRepayTrialReq.getStageNoList().get(0));
            int compareValue = DateUtils.compareDate(plan.getHbRepaidTime() != null ? plan.getHbRepaidTime() : now, plan.getRepayDate());
            if (compareValue == 1) {
                StagePlan lastStage = stagePlanService.getStagePlanByStage(commonRepayTrialReq.getOrderNo(), stageOrder.getTotalStage());
                repayExtParam.put(RepayExtParamConstant.SDP_REPAY_START_DATE, DateUtils.dateToString(stageOrder.getBizDate(), DateStyle.YYYYMMDD));
                repayExtParam.put(RepayExtParamConstant.SDP_REPAY_END_DATE, DateUtils.dateToString(lastStage.getRepayDate(), DateStyle.YYYYMMDD));
                repayTransBo.setRepayExtParam(repayExtParam);

                repayExtParam.put(RepayExtParamConstant.SDP_TRIAL_FLAG, TransCodeEnum.REPAY_TRIAL_V2.name());
                repayTransBo.setStagePlans(stagePlans);

                repayTransBo.setRequestNo(sequenceUtil.getSeqNo(commonRepayTrialReq.getBank(), BizSupportEnum.REPAY_TRIAL));

                repayTrialResp = fundGatewayAdaptor.sendMsg(commonRepayTrialReq.getBank(),
                        TransCodeEnum.REPAY_TRIAL_V2, JSON.toJSONString(repayTransBo),
                        RepayTrialResp.class);
                if (repayTrialResp == null) {
                    throw new RuntimeException("资方网络异常");
                }
                return repayTrialResp;

            }
        }

        return null;
    }


    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayTrialResp(RepayTrialResp repayTrialResp, CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> localPlans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        commonRepayTrialReq.getStageNoList().sort(Integer::compareTo);

        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo).reversed());

        Integer trialAmount = repayTrialResp.getTrialAmount().intValue();

        for (StagePlan localPlan : localPlans) {
            // 这边采取倒叙，拿还款总额依次减每期本金
            if (!Collections.min(commonRepayTrialReq.getStageNoList()).equals(localPlan.getStageNo())) {
                trialAmount -= localPlan.getPrincipal();

                buildBalanceItemPlan(localPlan.getPrincipal(), 0, 0, 0, 0, localPlan.getPrincipal(), balanceItemList, localPlan.getStageNo(), localPlan.getIsMargin());

            } else {
                buildBalanceItemPlan(localPlan.getPrincipal(), repayTrialResp.getEarlySettleFee().intValue(), repayTrialResp.getInterest().intValue(), repayTrialResp.getCompoundInterest().intValue(), repayTrialResp.getPenaltyInterest().intValue(), trialAmount, balanceItemList, localPlan.getStageNo(), localPlan.getIsMargin());
            }
        }
        return balanceItemList;
    }

    /**
     * @param principal
     * @param fee
     * @param interest
     * @param compoundInterest
     * @param penaltyFee
     * @param amount
     * @param balanceItemList
     */
    private void buildBalanceItemPlan(Integer principal, Integer fee, Integer interest, Integer compoundInterest, Integer penaltyFee, Integer amount, List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList, Integer stageNo, Boolean isMargin) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), penaltyFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), amount));

        List<CommonRepayTrialResp.BalanceItem> currentItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), penaltyFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), amount));


        balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(stageNo)
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .isClaim(Optional.ofNullable(isMargin).orElse(Boolean.FALSE))
                .build());
    }

}
