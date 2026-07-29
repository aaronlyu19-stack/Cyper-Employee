package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/***
 * 富民分润
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.FMFR)
public class FmfrBankRepayTrialServiceImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    protected TransLogService transLogService;


    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        if (commonRepayTrialReq.getExt() != null && commonRepayTrialReq.getExt().containsKey("repayBizSerial")) {
            // 还款明细
            return getRepayInfoResp(commonRepayTrialReq);
        }
        //试算逻辑处理
        return getRepayTrialResp(commonRepayTrialReq);

    }

    private CommonRepayTrialResp getRepayInfoResp(CommonRepayTrialReq commonRepayTrialReq) {
        String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
        TransLog transLogSuccessByBizSerial = transLogService.getWithBLOBsSuccessByBizSerial(repayBizSerial);
        if (transLogSuccessByBizSerial != null) {

            RepayResult repayResult = JSONObject.parseObject(transLogSuccessByBizSerial.getRespInfo(), RepayResult.class);
            Map<String, String> repayExts = repayResult.getRepayExts();
            CommonRepayTrialResp commonRepayTrialResp = CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .bank(commonRepayTrialReq.getBank())
                    .build();
            commonRepayTrialResp.setBalanceItemList(buildRepayTrialResp(repayExts, transLogSuccessByBizSerial));
            commonRepayTrialResp.setRepayAmount(Integer.parseInt(repayExts.get("AMOUNT")));

            return commonRepayTrialResp;


        }
        throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayTrialResp(Map<String, String> repayExts, TransLog transLogSuccessByBizSerial) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(transLogSuccessByBizSerial.getStageOrderNo(), transLogSuccessByBizSerial.getBank());
        List<CommonRepayTrialResp.BalanceItemPlan> result = new ArrayList<>();
        Integer principal = convertInt(repayExts.get("PRINCIPAL"));
        // 利息
        Integer fee = convertInt(repayExts.get("FEE"));
        // 罚息
        Integer interest = convertInt(repayExts.get("INTEREST"));
        Integer remainPrincipal = principal;
        for (RepayPlanItemBo repayPlanItemBo : repayPlanItemBos) {
            if (transLogSuccessByBizSerial.getBeginStage().equals(transLogSuccessByBizSerial.getEndStage())
                    && repayPlanItemBo.getStageNo().equals(transLogSuccessByBizSerial.getBeginStage())) {
                CommonRepayTrialResp.BalanceItemPlan build = CommonRepayTrialResp.BalanceItemPlan.builder()
                        .stage(repayPlanItemBo.getStageNo())
                        //  TODO fmfr_part_repay 实还
                        .balanceItems(buildBalanceItems(principal, fee, interest))
                        // TODO fmfr_part_repay 应还
                        .currentItems(buildBalanceItems(principal, fee, interest))
                        .build();
                result.add(build);
                break;
            }
            if (repayPlanItemBo.getStageNo() < transLogSuccessByBizSerial.getBeginStage()) {
                continue;
            }
            // 提前结清
            Integer currPrincipal = remainPrincipal > repayPlanItemBo.getDuePrincipal() ? repayPlanItemBo.getDuePrincipal() : remainPrincipal;
            if (transLogSuccessByBizSerial.getBeginStage().equals(repayPlanItemBo.getStageNo())) {
                CommonRepayTrialResp.BalanceItemPlan build = CommonRepayTrialResp.BalanceItemPlan.builder()
                        .stage(repayPlanItemBo.getStageNo())
                        .balanceItems(buildBalanceItems(currPrincipal, fee, interest))
                        .currentItems(buildBalanceItems(currPrincipal, fee, interest))
                        .build();
                result.add(build);
                continue;
            }
            CommonRepayTrialResp.BalanceItemPlan build = CommonRepayTrialResp.BalanceItemPlan.builder()
                    .stage(repayPlanItemBo.getStageNo())
                    .balanceItems(buildBalanceItems(currPrincipal, 0, 0))
                    .currentItems(buildBalanceItems(currPrincipal, 0, 0))
                    .build();
            result.add(build);
            remainPrincipal = remainPrincipal - repayPlanItemBo.getDuePrincipal();


        }
        return result;
    }

    private Integer convertInt(String amt) {
        if (StringUtils.isBlank(amt)) {
            return 0;
        }
        return Integer.parseInt(amt);
    }

    private List<CommonRepayTrialResp.BalanceItem> buildBalanceItems(Integer principal, Integer fee, Integer interest) {
        return Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), principal + fee + interest));
    }


    private CommonRepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq) {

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


        // 结清调用资方的还款计划试算返回应还金额
        RepayTransBo repayTransBo = RepayTransBo.builder()
                .bank(commonRepayTrialReq.getBank())
                .loanNo(order.getLoanReceiptNo())
                .amount(commonRepayTrialReq.getTrialAmount())
                .orderNo(orderNo)
                .uid(order.getUid())
                .stageNoList(stageNoList)
                .build();

        JSONObject dataJson = new JSONObject();
        // 获取试算需要的参数
        dataJson.putAll(obtainDataFlowService.obtainDate(commonRepayTrialReq.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo));
        String repayType = getRepayType(isSettle, stagePlans);
        dataJson.put("repayType", repayType);

        repayTransBo.setDataJson(dataJson);

        RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
        if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
        }
        if ("ADVANCE".equals(repayType)) {
            buildAdvanceRepayTrialResp(commonRepayTrialResp, repayTrialResp, commonRepayTrialReq, stagePlans);
        } else {
            buildRepayTrialResp(commonRepayTrialResp, repayTrialResp, commonRepayTrialReq, stagePlans);
        }
        return commonRepayTrialResp;

    }

    private String getRepayType(boolean isSettle, List<StagePlan> stagePlans) {
        if (isSettle) {
            return "ADVANCE";
        }
        if (isOverdue(stagePlans.get(stagePlans.size() - 1))) {
            return "OVERDUE";
        }
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            Integer maxStageNo = stagePlans.stream().map(StagePlan::getStageNo).reduce(Integer::max).orElse(0);
            if (maxStageNo == stagePlans.get(0).getTotalStage()) {
                return "ADVANCE";
            }
        }
        return "ON_TIME";
    }

    public boolean isOverdue(StagePlan stagePlan) {
        if (stagePlanService.isOverdue(stagePlan)) {
            return true;
        }
        return false;
    }

    private void buildRepayTrialResp(CommonRepayTrialResp commonRepayTrialResp, RepayTrialResp repayTrialResp, CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> localPlans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        commonRepayTrialReq.getStageNoList().sort(Integer::compareTo);

        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo).reversed());
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
        Map<Integer, RepayPlanStoreResult.RepayPlan> repayPlanMap = planList.stream().collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));

        Integer trialAmount = 0;
        for (StagePlan localPlan : localPlans) {
            RepayPlanStoreResult.RepayPlan repayPlan = repayPlanMap.get(localPlan.getStageNo());
            CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = buildBalanceItemPlan(repayPlan, localPlan.getIsMargin());
            trialAmount += Optional.ofNullable(repayPlan.getTotalAmount()).orElse(0);
            balanceItemList.add(balanceItemPlan);

        }
        commonRepayTrialResp.setBalanceItemList(balanceItemList);
        commonRepayTrialResp.setRepayAmount(trialAmount);
    }


    private void buildAdvanceRepayTrialResp(CommonRepayTrialResp commonRepayTrialResp, RepayTrialResp repayTrialResp, CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> stagePlans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        commonRepayTrialReq.getStageNoList().sort(Integer::compareTo);
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo).reversed());

        Integer trialAmount = repayTrialResp.getTrialAmount().intValue();
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
        Map<Integer, RepayPlanStoreResult.RepayPlan> repayPlanMap = planList.stream().collect(Collectors.toMap(RepayPlanStoreResult.RepayPlan::getStageNo, Function.identity()));

        for (StagePlan localPlan : stagePlans) {
            RepayPlanStoreResult.RepayPlan repayPlan = repayPlanMap.get(localPlan.getStageNo());
            balanceItemList.add(buildAdvanceBalanceItemPlan(repayPlan, localPlan.getIsMargin()));
        }
        commonRepayTrialResp.setBalanceItemList(balanceItemList);
        commonRepayTrialResp.setRepayAmount(repayTrialResp.getTrialAmount().intValue());
    }


    /**
     * 构建成分明细
     *
     * @param repayPlan
     * @param isMargin
     * @return
     */
    private CommonRepayTrialResp.BalanceItemPlan buildBalanceItemPlan(RepayPlanStoreResult.RepayPlan repayPlan, Boolean isMargin) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayPlan.getPrincipal()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), Optional.ofNullable(repayPlan.getInterest()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), Optional.ofNullable(repayPlan.getDamageFee()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), Optional.ofNullable(repayPlan.getBreachEarlySettle()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayPlan.getTotalAmount()));
        List<CommonRepayTrialResp.BalanceItem> currentItems = repayPlan.getComponents().stream().map(v -> new CommonRepayTrialResp.BalanceItem(v.getType(), v.getAmount())).collect(Collectors.toList());
        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(repayPlan.getStageNo())
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .isClaim(Optional.ofNullable(isMargin).orElse(Boolean.FALSE))
                .build();
    }

    private CommonRepayTrialResp.BalanceItemPlan buildAdvanceBalanceItemPlan(RepayPlanStoreResult.RepayPlan repayPlan, Boolean isMargin) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayPlan.getPrincipal()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), Optional.ofNullable(repayPlan.getInterest()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), Optional.ofNullable(repayPlan.getDamageFee()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), Optional.ofNullable(repayPlan.getBreachEarlySettle()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayPlan.getTotalAmount()));
        List<CommonRepayTrialResp.BalanceItem> currentItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayPlan.getPrincipal()),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), Optional.ofNullable(repayPlan.getInterest()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), Optional.ofNullable(repayPlan.getDamageFee()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), Optional.ofNullable(repayPlan.getBreachEarlySettle()).orElse(0)),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayPlan.getTotalAmount()));
        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(repayPlan.getStageNo())
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .isClaim(Optional.ofNullable(isMargin).orElse(Boolean.FALSE))
                .build();
    }
}
