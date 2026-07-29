package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialSceneEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.fundcore.repay.trial.CommonRepayTrialService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

import static cn.caijiajia.fundcore.constant.ErrorResponse.NO_SUPPORT_CODE;

/***
 * 富民还款试算-灵活还款
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.FMBANK, supportBanks = {BankEnum.FMXWDBANK})
public class FmbankRepayTrialSericeImpl implements DefaultRepayTrialService {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private CommonRepayTrialService commonRepayTrialService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;


    public static final List<String> FMBANK_ASSETID_List = Lists.newArrayList("FMBANK_ZSPH_LHHK", "FMBANK_YLC_LHHK");
    //提前结清
    public static final String FMBANK_REPAY_TYPE_ADVANCE = "ADVANCE";
    //逾期还款
    public static final String FMBANK_REPAY_TYPE_OVERDUE = "OVERDUE";
    //按期还款
    public static final String FMBANK_REPAY_TYPE_ON_TIME = "ON_TIME";
    //部分还款
    public static final String FMBANK_REPAY_TYPE_PAY_DOWN = "PAY_DOWN";
    //利息
    public static final String FMBANK_REPAY_TRIAL_FEE = "FEE";
    //本金
    public static final String FMBANK_REPAY_TRIAL_PRINCIPAL = "PRINCIPAL";
    //总金额
    public static final String FMBANK_REPAY_TRIAL_AMOUNT = "AMOUNT";

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderWithBLOBsByOrderNo(commonRepayTrialReq.getOrderNo());
        String initRepayType = initRepayType(stageOrder);

        if (FMBANK_ASSETID_List.contains(stageOrder.getAssetId())) {
            RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq, initRepayType);
            String repayType = getRepayType(commonRepayTrialReq, repayResult, initRepayType);
            //检查是否需要再次试算
            if (checkIsRepayTrial(repayType)) {
                repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq, repayType);
            }
            List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItemsByTrial(repayResult, commonRepayTrialReq, repayType);
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(repayResult.getTrialAmount().intValue())
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(balanceItemList)
                    .build();
        }
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(getRepayAmount(stageOrder, commonRepayTrialReq))
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(new ArrayList<>())
                .build();
    }

    private Integer getRepayAmount(StageOrder stageOrder,
                                   CommonRepayTrialReq commonRepayTrialReq) {
        String stageOrderNo = commonRepayTrialReq.getOrderNo();
        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();
        if (CollectionUtils.isEmpty(stageNoList)) {
            throw CommonExceptionFactory.requestValidException;
        }
        List<StagePlan> stagePlanList = stagePlanService.getStagePlansByOrderNoAndStageNo(stageNoList, stageOrderNo);
        Pair<Boolean, RepayTrialSceneEnum> invokeResult = commonRepayTrialService.needInvokeFundRepayTrial(stagePlanList);
        boolean supportInvoke = Objects.equals(invokeResult.getLeft(), Boolean.TRUE);
        if (supportInvoke) {
            String repayType = getRepayType(invokeResult.getRight());
            RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq, repayType);
            return repayResult.getTrialAmount().intValue();
        }
        return stagePlanList.stream().mapToInt(v -> v.getPrincipal() + v.getInterest()).sum();
    }

    /**
     * 初始化试算场景
     *
     * @param stageOrder
     * @return
     */
    private String initRepayType(StageOrder stageOrder) {
        StagePlan stagePlan = stagePlanService.firstUnRepayPlan(stageOrder.getStageOrderNo());
        if (stagePlanService.isRepayAdvance(stagePlan)) {
            return FMBANK_REPAY_TYPE_ADVANCE;
        }
        if (stagePlanService.isOverdue(stagePlan)) {
            return FMBANK_REPAY_TYPE_OVERDUE;
        }
        return FMBANK_REPAY_TYPE_ON_TIME;
    }

    /**
     * 重新获取试算场景
     *
     * @param commonRepayTrialReq
     * @param trialResult
     * @param initRepayType
     * @return
     */
    private String getRepayType(CommonRepayTrialReq commonRepayTrialReq, RepayTrialResp trialResult, String initRepayType) {
        if (FMBANK_REPAY_TYPE_ADVANCE.equals(initRepayType)) {
            return commonRepayTrialReq.getTrialAmount() >= trialResult.getTrialAmount().intValue() ? FMBANK_REPAY_TYPE_ADVANCE : FMBANK_REPAY_TYPE_PAY_DOWN;
        }

        if (FMBANK_REPAY_TYPE_OVERDUE.equals(initRepayType)) {
            return commonRepayTrialReq.getTrialAmount() >= trialResult.getTrialAmount().intValue() ? FMBANK_REPAY_TYPE_OVERDUE : FMBANK_REPAY_TYPE_PAY_DOWN;
        }

        return commonRepayTrialReq.getTrialAmount() >= trialResult.getTrialAmount().intValue() ? FMBANK_REPAY_TYPE_ON_TIME : FMBANK_REPAY_TYPE_PAY_DOWN;
    }


    private boolean checkIsRepayTrial(String repayType) {
        return FMBANK_REPAY_TYPE_PAY_DOWN.equals(repayType);
    }

    /**
     * 组装还款试算明细
     *
     * @param repayTrialResp
     * @param trialReq
     * @param repayType
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayTrialResp, CommonRepayTrialReq trialReq, String repayType) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        StagePlan stagePlan = stagePlanService.firstUnRepayPlan(trialReq.getOrderNo());
        if (extraParam != null && extraParam.containsKey("plans")) {

            List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
            Integer minStageNo = stagePlan.getStageNo();
            for (RepayPlanStoreResult.RepayPlan plan : planList) {
                if (plan.getStageNo() >= minStageNo) {
                    balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                            .stage(plan.getStageNo())
                            .balanceItems(buildBalanceItems(repayTrialResp, minStageNo, plan.getStageNo()))//实还明细
                            .currentItems(buildCurrentItems(trialReq.getOrderNo(), repayTrialResp, plan, minStageNo, repayType))//应还明细
                            .build());
                }
            }
        }
        log.info("试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }

    /**
     * 实还明细
     *
     * @param repayTrialResp
     * @param minStageNo
     * @param stageNo
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItem> buildBalanceItems(RepayTrialResp repayTrialResp, Integer minStageNo, Integer stageNo) {
        Integer totalAmt = 0;
        Integer principal = 0;
        Integer interest = 0;
        Integer fee = 0;
        Integer penalty = 0;
        if (stageNo.equals(minStageNo)) {
            totalAmt = repayTrialResp.getTrialAmount().intValue();
            principal = repayTrialResp.getPrincipal().intValue();
            interest = repayTrialResp.getPenaltyInterest().intValue();
            fee = repayTrialResp.getInterest().intValue();
        }
        //本金
        CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal);
        //利息
        CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), fee);
        //罚息
        CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), interest);
        //复利
        CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), penalty);
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), totalAmt);
        return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, amountItem);
    }

    /**
     * 应还明细
     *
     * @param orderNo
     * @param plan
     * @param minStageNo
     * @param repayType
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItem> buildCurrentItems(String orderNo, RepayTrialResp repayTrialResp, RepayPlanStoreResult.RepayPlan plan, Integer minStageNo, String repayType) {
        List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();
        if (repayType.equals(FMBANK_REPAY_TYPE_ADVANCE)) {
            if (plan.getStageNo().equals(minStageNo)) {
                plan.getComponents().forEach(component ->
                        currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), getCurrentAmount(orderNo, repayTrialResp, component.getType(), minStageNo))));
            } else {
                plan.getComponents().forEach(component ->
                        currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), 0)));
            }
        } else {
            plan.getComponents().forEach(component ->
                    currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), component.getAmount())));
        }
        return currentItems;
    }

    private Integer getCurrentAmount(String orderNo, RepayTrialResp repayTrialResp, String type, Integer minStageNo) {
        Integer repayAmount = 0;
        Map<String, Object> extraParam = repayTrialResp.getExtraParam();
        List<RepayPlanStoreResult.RepayPlan> planList = JSONObject.parseArray(extraParam.get("plans").toString(), RepayPlanStoreResult.RepayPlan.class);
        List<Integer> amountList = new ArrayList<>();
        if (type.equals(FMBANK_REPAY_TRIAL_FEE) || type.equals(FMBANK_REPAY_TRIAL_PRINCIPAL) || type.equals(FMBANK_REPAY_TRIAL_AMOUNT)) {
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andStageOrderNoEqualTo(orderNo)
                    .andBeginStageEqualTo(minStageNo)
                    .andEndStageEqualTo(minStageNo)
                    .andTransTypeEqualTo(TranType.REPAY.name())
                    .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                    .andBankEqualTo(BankEnum.FMBANK.name());
            List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(transLogExample);
            if (CollectionUtils.isNotEmpty(transLogs)) {
                transLogs.stream().forEach(transLog -> {
                    RepayResult repayResult = Optional.ofNullable(transLog.getRespInfo()).map(transLogRspInfo -> JSON.parseObject(transLogRspInfo, RepayResult.class)).orElse(null);
                    if (repayResult != null && CollectionUtils.isNotEmpty(repayResult.getAmountDetails())) {
                        repayResult.getAmountDetails().stream().forEach(amountDetail -> {
                            if (amountDetail.getStage().equals(minStageNo) && amountDetail.getRepayBalanceType().equals(type)) {
                                amountList.add(amountDetail.getAmount());
                            }
                        });
                    }
                });
            }
        }
        log.info("富民试算历史已还利息成分:{}", JSONObject.toJSONString(amountList));

        planList.stream().forEach(
                repayPlan -> {
                    if (repayPlan.getStageNo() >= minStageNo) {
                        repayPlan.getComponents().stream().forEach(planInfo -> {
                            if (repayPlan.getStageNo().equals(minStageNo)) {
                                if (planInfo.getType().equals(FMBANK_REPAY_TRIAL_FEE) && type.equals(FMBANK_REPAY_TRIAL_FEE)) {
                                    amountList.add(repayTrialResp.getInterest().intValue());
                                }
                                if (planInfo.getType().equals(FMBANK_REPAY_TRIAL_PRINCIPAL) && type.equals(FMBANK_REPAY_TRIAL_PRINCIPAL)) {
                                    amountList.add(repayTrialResp.getPrincipal().intValue());
                                }
                                if (planInfo.getType().equals(FMBANK_REPAY_TRIAL_AMOUNT) && type.equals(FMBANK_REPAY_TRIAL_AMOUNT)) {
                                    amountList.add(repayTrialResp.getTrialAmount().intValue());
                                }
                            }
                        });
                    }
                }
        );
        log.info("富民试算利息成分:{}", JSONObject.toJSONString(amountList));

        if (CollectionUtils.isNotEmpty(amountList) && amountList.size() > 0) {
            repayAmount = amountList.stream().mapToInt((s) -> s).sum();
        }
        return repayAmount;
    }

    private boolean checkAnyRepay(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> planList) {
        if (trialReq.getStageNoList().size() == 1) {
            RepayPlanStoreResult.RepayPlan repayPlan = planList.get(0);
            if (DateUtils.compareDate(repayPlan.getRepayDate(), new Date()) > 0) {
                return true;
            }
        }
        return false;
    }

    private RepayTrialResp getRepayTrialInfo(StageOrder stageOrder, CommonRepayTrialReq req, String repayType) {
        try {
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(req.getBank())
                    .uid(stageOrder.getUid())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .stageNoList(req.getStageNoList())
                    .amount(req.getTrialAmount())
                    .build();
            JSONObject dataJson = new JSONObject();
            dataJson.put("stageOrder", stageOrder);
            dataJson.put("validationLogList", validationLogService.getAllSuccessCardByUid(stageOrder.getUid()));
            dataJson.put("repayType", repayType);
            repayTransBo.setDataJson(dataJson);
            RepayTrialResp repayTrialResp = commonRepayTrialService.repayTrialV2(repayTransBo);
            if (repayTrialResp.getStatus() == StatusEnum.SUCCESS) {
                return repayTrialResp;
            }
            log.info("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款试算返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }


    private String getRepayType(RepayTrialSceneEnum repayTrialSceneEnum) {
        if (Objects.isNull(repayTrialSceneEnum)) {
            throw new CjjClientException(NO_SUPPORT_CODE, "场景为空");
        }
        switch (repayTrialSceneEnum) {
            case EARLY_SETTLE:
                return FMBANK_REPAY_TYPE_ADVANCE;
            case OVERDUE_REPAY:
                return FMBANK_REPAY_TYPE_OVERDUE;
            case REPAY_ON_BILLING_DATE:
            case REPAY_ADVANCE:
                return FMBANK_REPAY_TYPE_ON_TIME;
            default:
                throw new CjjClientException(NO_SUPPORT_CODE, "暂不支持此种场景试算");
        }
    }
}
