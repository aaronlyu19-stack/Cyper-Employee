package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;

/**
 * 标准的试算流程
 * <p>
 * Created by huangshimin on 2022-07-04.
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.ZXBANK, supportBanks = {BankEnum.PACFC,BankEnum.CQRCB,BankEnum.NYFBCFC,BankEnum.YILLION,BankEnum.YLYXBANK,BankEnum.ZSBANK,BankEnum.AIBANK,BankEnum.XIAOMIXJ,BankEnum.KUNLUNBANK,BankEnum.HECFC})
public class FundStandardCommonRepayTrialService implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private SparklingStrategyService sparklingStrategyService;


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

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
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

        List<String> repayTrialScene = getRepayTrialScene(order);

        Map<String, Integer> repayTypeMap = getRepayScene(stagePlans, stageNoList, order);


        RepayTrialResp repayTrialResp = null;
        // 判断试算的场景是否包含
        for (String scene : repayTrialScene) {
            if (repayTypeMap.containsKey(scene)) {
                // 结清调用资方的还款计划试算返回应还金额
                RepayTransBo repayTransBo = RepayTransBo.builder()
                        .bank(commonRepayTrialReq.getBank())
                        .loanNo(order.getLoanReceiptNo())
                        .amount(commonRepayTrialReq.getTrialAmount())
                        .orderNo(orderNo)
                        .uid(order.getUid())
                        .resultMap(repayTypeMap)
                        .stageNoList(stageNoList)
                        .build();

                JSONObject dataJson = new JSONObject();
                // 获取试算需要的参数
                dataJson.putAll(obtainDataFlowService.obtainDate(commonRepayTrialReq.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo));

                repayTransBo.setDataJson(dataJson);

                repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
                if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
                    throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
                }
            }
        }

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

    /**
     * 获取还款试算的类型
     *
     * @param stagePlans
     * @return
     */
    public Map<String, Integer> getRepayScene(List<StagePlan> stagePlans, List<Integer> stageNoList, StageOrder order) {
        Date now = new Date();
        StagePlan plan = stagePlans.get(0);

        Map<String, Integer> resultMap = new HashMap<>(2);

        int compareValue = DateUtils.compareDate(now, plan.getRepayDate());
        if (order.getTotalStage().equals(Collections.max(stageNoList)) && compareValue < 0) {
            resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
            resultMap.put(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.name(), 1);
        } else if (order.getTotalStage().equals(Collections.max(stageNoList)) && compareValue == 0 && stageNoList != null && stageNoList.size() > 1) {
            resultMap.put(RepayCheckEnum.SETTLE_ADVANCE.name(), 1);
        } else {
            switch (compareValue) {
                case -1:// 提前还当期试算
                    resultMap.put(RepayCheckEnum.REPAY_ADVANCE.name(), 1);
                    break;
                case 0:// 还款日走试算
                    resultMap.put(RepayCheckEnum.ON_REPAY_DATE_NEED_REPAY_TRIAL.name(), 1);
                    break;
                case 1:// 逾期走试算
                    resultMap.put(RepayCheckEnum.IN_GRACE_NEED_REPAY_TRIAL.name(), 1);
                    resultMap.put(RepayCheckEnum.OVERDUE.name(), 1);
                    break;
                default:
            }
        }
        resultMap.put(RepayCheckEnum.ALL_SCENES_NEED_REPAY_TRIAL.name(), 1);

        return resultMap;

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

    private List<String> getRepayTrialScene(StageOrder order) {
        // 数据输入项，与远程决策有关
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, order.getFund());
        factsMap.put(ASSET_ID, order.getAssetId());
        SparklingStrategyOutBo sparklingStrategyOutBo = sparklingStrategyService.obtainSparklingStrategy(
                SparklingStrategyTransBo.build().
                        setBank(order.getFund())
                        .setBizSupport(BizSupportEnum.REPAY)
                        .setFacts(factsMap));
        // 获取需要试算的场景
        return Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayTrialScenes)
                .orElse(new ArrayList<>());
    }
}
