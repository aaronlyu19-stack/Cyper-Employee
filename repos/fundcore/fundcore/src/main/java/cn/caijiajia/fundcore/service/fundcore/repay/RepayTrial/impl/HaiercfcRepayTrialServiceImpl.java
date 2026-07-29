package cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.impl;

import cn.caijiajia.bankgateway.common.req.CommonRepayTrialReq;
import cn.caijiajia.bankgateway.common.resp.CommonRepayTrialResp;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.impl.ObtainDataFlowService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.pipeline.v2.repay.haiercfc.HaiercfcBatchDeductProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 海尔分润
 *
 * 不同场景下的返回内容
 *
 *                  还款成功后查询                             还款试算
 * balanceItems:    本次实际还款成功金额                      为本次试算实际应还金额
 * currentItems:    当为单期时，为应还总金额                   单期试算时，为当期应还总金额
 *                  如果是结清，跟balanceItems保持一致        结清试算时，为结清应还的实际金额，不是初始金额
 * Created by huangshimin on 2021-07-22.
 */
@Slf4j
@Service
@SupportBank(BankEnum.HAIERCFC)
public class HaiercfcRepayTrialServiceImpl implements DefaultRepayTrialService {

    // 结清
    private static final String REPAY_SETTLE = "REPAY_SETTLE";
    // 单期还款
    private static final String REPAY_SINGLE = "REPAY_SINGLE";
    // 逾期还款
    private static final String REPAY_OVERDUE = "REPAY_OVERDUE";
    // 还款类型
    private static final String REPAY_TYPE = "repayType";
    // 还款期次
    private static final String REPAY_STAGE_LIST = "repayStageList";

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Autowired
    protected ObtainDataFlowService obtainDataFlowService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;
    @Autowired
    private HaiercfcBatchDeductProcess haiercfcBatchDeductProcess;

    @Autowired
    private Configs configs;

    @Override
    public CommonRepayTrialResp getPaymentQuery(CommonRepayTrialReq commonRepayTrialReq) {
        // 如果扩展字段中包含repayBizSerial，就是查询用户在还呗这边的主动还款记录
        if (commonRepayTrialReq.getExt() != null && commonRepayTrialReq.getExt().containsKey("repayBizSerial")) {
            String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
            Map<String, Object> haiercfcConfigMap = configs.getBankProperties().get(commonRepayTrialReq.getBank());
            return haiercfcConfigMap.containsKey(repayBizSerial)
                    ? JSONObject.parseObject(String.valueOf(haiercfcConfigMap.get(repayBizSerial)), CommonRepayTrialResp.class)
                    : getRepayInfoResp(commonRepayTrialReq);
        }

        return getRepayTrialResp(commonRepayTrialReq);
    }

    private CommonRepayTrialResp getRepayInfoResp(CommonRepayTrialReq commonRepayTrialReq) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayBizSerial, TransType.REPAY.name());
        if (transLog == null) {
            log.info("未拉取还款交易记录repayBizSerial:{}", repayBizSerial);
            return null;
        }

        if (CollectionUtils.isEmpty(commonRepayTrialReq.getStageNoList())) {
            commonRepayTrialReq.setStageNoList(getStageNoList(transLog));
        }

        // 查询资方还款计划判断该笔是否结清，因为存在部分还款，无法判断那一次还款分期全部结清
        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);
        if (!StatusEnum.SUCCESS.equals(repayPlanStoreResult.getStatus()) || CollectionUtils.isEmpty(repayPlanStoreResult.getPlans())) {
            log.warn("{}查询资方还款计划出错", order.getStageOrderNo());
            return null;
        }

        List<RepayPlanStoreResult.RepayPlan> plans = new ArrayList<>();

        List<StagePlan> localPlanList = stagePlanService.getStagePlans(order.getStageOrderNo(), getStageNoList(transLog));

        // 针对部分还款异常的订单进行修复
        String configKey = new StringBuilder(order.getFund()).append("#").append(order.getStageOrderNo()).append("#").append(transLog.getBeginStage()).toString();
        boolean fixStagePlanFlag = configs.getBankProperties().containsKey(configKey);
        if (fixStagePlanFlag) {
            plans.addAll(haiercfcBatchDeductProcess.buildFixRepayInfo(configKey, transLog.getBeginStage()));
            return buildCommonRepayTrialResp(commonRepayTrialReq, plans, repayPlanStoreResult.getSettleUp(), localPlanList);
        }

        // 如果不是结清，就调用资方的主动还款查询接口，返回金额明细
        if (transLog.getBeginStage().equals(transLog.getEndStage())) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("repayApplyNo", transLog.getSerialNo());
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(order.getFund(), TransCodeEnum.REPAY_QUERY, jsonObject.toJSONString(), RepayResult.class);
            plans.addAll(haiercfcBatchDeductProcess.buildBatchCallBackParam(repayResult, order, repayPlanStoreResult));
        } else {
            // 结清还款成功后，调用资方的还款计划查询为主
            plans = repayPlanStoreResult.getPlans();
        }

        return buildCommonRepayTrialResp(commonRepayTrialReq, plans, repayPlanStoreResult.getSettleUp(), localPlanList);

    }

    /**
     * 这边是还款成功后来查询
     *
     * balanceItems：这边展示的是本次还款的实际还款成分
     * currentItems：这边展示的是本次还款的应还金额成分
     *
     * @param commonRepayTrialReq
     * @param plans
     * @param settleUp
     * @return
     */
    private CommonRepayTrialResp buildCommonRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq, List<RepayPlanStoreResult.RepayPlan> plans, boolean settleUp, List<StagePlan> localPlanList) {
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(getRealRepayInfoTotalAmount(plans, commonRepayTrialReq.getStageNoList()))
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(buildRepayBalanceItems(plans, commonRepayTrialReq.getStageNoList(), settleUp, localPlanList))
                .build();
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayBalanceItems(List<RepayPlanStoreResult.RepayPlan> plans, List<Integer> stageNoList, boolean settleUp, List<StagePlan> localPlanList) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Integer firstStageNo = Collections.min(stageNoList);
        plans.forEach(repayStagePlan -> {
            localPlanList.forEach(localPlan -> {
                if (repayStagePlan.getStageNo().equals(localPlan.getStageNo()) && stageNoList.contains(repayStagePlan.getStageNo())) {
                    balanceItemList.add(buildBalanceItem(repayStagePlan, firstStageNo, Collections.max(stageNoList).equals(localPlan.getTotalStage())
                            && DateUtils.compareDate(localPlan.getRepayDate(), localPlan.getHbRepaidTime()) >= 0
                            && settleUp));
                }
            });
        });
        log.info("海尔试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }

    private CommonRepayTrialResp.BalanceItemPlan buildBalanceItem(RepayPlanStoreResult.RepayPlan plan, Integer firstStageNo, boolean isSettle) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();
        List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();


        if (!isSettle) {
            plan.getComponents().forEach(component -> {
                currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), component.getAmount()));
            });
        } else {
            plan.getRealComponents().forEach(realComponent -> {
                currentItems.add(new CommonRepayTrialResp.BalanceItem(realComponent.getType(), realComponent.getAmount()));
            });
        }

        plan.getRealComponents().forEach(realComponent -> {
            balanceItems.add(new CommonRepayTrialResp.BalanceItem(realComponent.getType(), realComponent.getAmount()));
        });

        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(plan.getStageNo())
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .build();
    }

    private Integer getRealRepayInfoTotalAmount(List<RepayPlanStoreResult.RepayPlan> plans, List<Integer> stageNoList) {

        Integer amount = 0;
        for (Integer stageNo : stageNoList) {
            Optional<RepayPlanStoreResult.RepayPlan> first = plans.stream().filter(plan -> plan.getStageNo().equals(stageNo)).findFirst();
            if (first.isPresent()) {
                RepayPlanStoreResult.RepayPlan fundPlan = first.get();
                amount += fundPlan.getPaidAmount();
            }
        }

        return amount;
    }

    private List<Integer> getStageNoList(TransLog transLog) {
        List<Integer> stageNoList = new ArrayList<>();
        for (int stageNo = transLog.getBeginStage(); stageNo <= transLog.getEndStage(); stageNo++) {
            stageNoList.add(stageNo);
        }
        return stageNoList;
    }


    /**
     * 调用资方试算接口获取金额
     *
     * @param commonRepayTrialReq
     * @return
     */
    private CommonRepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq) {
        CommonRepayTrialResp commonRepayTrialResp = CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .bank(commonRepayTrialReq.getBank())
                .build();

        String orderNo = commonRepayTrialReq.getOrderNo();
        List<Integer> stageNoList = commonRepayTrialReq.getStageNoList();
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(orderNo);
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(orderNo, stageNoList);
        stagePlans.sort(Comparator.comparingInt(StagePlan::getStageNo));


        // 判断本次还款类型
        String repayType = opinionRepayType(order, stagePlans, commonRepayTrialReq.getTrialAmount());

        RepayPlanStoreResult repayPlanStoreResult = commonOrderQueryService.getRepayPlanStoreResult(order);


        // 如果是逾期还款查询资方还款计划返回。部分还款会拿剩余欠款的金额成分
        if (REPAY_OVERDUE.equals(repayType)) {
            List<RepayPlanStoreResult.RepayPlan> plans = repayPlanStoreResult.getPlans();

            List<RepayPlanStoreResult.RepayPlan> shdRepayPlanList = plans.stream().filter(plan -> stageNoList.contains(plan.getStageNo())).collect(Collectors.toList());
            int repayAmount = 0;
            for (RepayPlanStoreResult.RepayPlan repayPlan : shdRepayPlanList) {
                Integer amount = repayPlan.getOweComponents().stream().filter(owePlan -> ComponentsEnum.AMOUNT.name().equals(owePlan.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();
                repayAmount += amount;
            }
            commonRepayTrialResp.setRepayAmount(repayAmount);
            commonRepayTrialResp.setBalanceItemList(buildMultiOverdueItemList(shdRepayPlanList, stagePlans));
        } else {
            // 正常还款、结清调用资方的还款计划试算返回应还金额
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(commonRepayTrialReq.getBank())
                    .loanNo(order.getLoanReceiptNo())
                    .amount(commonRepayTrialReq.getTrialAmount())
                    .orderNo(orderNo)
                    .build();

            JSONObject dataJson = new JSONObject();
            dataJson.putAll(obtainDataFlowService.obtainDate(commonRepayTrialReq.getBank(), ObtainTypeEnum.REPAY_TRAIL, repayTransBo));

            dataJson.put(REPAY_TYPE, repayType);
            dataJson.put(REPAY_STAGE_LIST, stageNoList);

            repayTransBo.setDataJson(dataJson);

            RepayTrialResp repayTrialResp = sendRepayTrial(repayTransBo);
            if (repayTrialResp == null || !StatusEnum.SUCCESS.equals(repayTrialResp.getStatus())) {
                throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, ErrorResponse.REPAY_ERROR_MSG);
            }

            commonRepayTrialResp.setBalanceItemList(buildRepayTrialResp(repayTrialResp, repayPlanStoreResult, commonRepayTrialReq, stagePlans, repayType));
            commonRepayTrialResp.setRepayAmount(repayTrialResp.getTrialAmount().intValue());
        }

        return commonRepayTrialResp;
    }

    /**
     * 针对逾期试算请求，调用资方的还款计划查询接口，拿欠款的oweComponents成分。
     *
     * @param shdRepayPlanList
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItemPlan> buildMultiOverdueItemList(List<RepayPlanStoreResult.RepayPlan> shdRepayPlanList, List<StagePlan> localPlans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();

        shdRepayPlanList.forEach(fundPlan -> {
            // 每次拿资方还款计划查询返回的真实还款总金额覆盖本地的。有可能部分还款，金额不可以拿本次还款金额，需要累计的金额

            List<BankStagePlanBo.BalanceItem> oweComponents = fundPlan.getOweComponents();

            Integer ownDamageFee = oweComponents.stream().filter(item -> ComponentsEnum.INTEREST.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer ownFee = oweComponents.stream().filter(item -> ComponentsEnum.EARLY_SETTLE_FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer ownRepayAmount = oweComponents.stream().filter(item -> ComponentsEnum.AMOUNT.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer ownPrincipal = oweComponents.stream().filter(item -> ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

            Integer ownInterest = oweComponents.stream().filter(item -> ComponentsEnum.FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();



            buildBalanceItemPlan(fundPlan, ownPrincipal, ownFee, ownInterest, 0, ownDamageFee, ownRepayAmount, balanceItemList, REPAY_OVERDUE);

        });

        return balanceItemList;
    }

    /**
     * 构建试算请求的返回
     *
     * @param repayTrialResp
     * @param commonRepayTrialReq
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItemPlan> buildRepayTrialResp(RepayTrialResp repayTrialResp, RepayPlanStoreResult repayPlanStoreResult, CommonRepayTrialReq commonRepayTrialReq, List<StagePlan> localPlans, String repayType) {
        return buildBalanceItemsByTrial(repayTrialResp, localPlans, commonRepayTrialReq, repayType, repayPlanStoreResult);

    }

    /**
     * 正常还款和结清构建试算返回
     *
     * @param repayTrialResp
     * @param localPlans
     * @param commonRepayTrialReq
     * @param repayType
     * @return
     */
    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayTrialResp, List<StagePlan> localPlans, CommonRepayTrialReq commonRepayTrialReq, String repayType, RepayPlanStoreResult repayPlanStoreResult) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        commonRepayTrialReq.getStageNoList().sort(Integer::compareTo);

        localPlans.sort(Comparator.comparingInt(StagePlan::getStageNo).reversed());

        // 结清试算的返回
        if (REPAY_SETTLE.equals(repayType)) {
            Integer trialAmount = repayTrialResp.getTrialAmount().intValue();

            for (StagePlan localPlan : localPlans) {
                RepayPlanStoreResult.RepayPlan fundPlan = haiercfcBatchDeductProcess.queryFundPlanByStageNo(repayPlanStoreResult, localPlan);
                // 这边采取倒叙，拿还款总额依次减每期本金
                if (!Collections.min(commonRepayTrialReq.getStageNoList()).equals(localPlan.getStageNo())) {
                    trialAmount -= localPlan.getPrincipal();

                    buildBalanceItemPlan(fundPlan, localPlan.getPrincipal(), 0, 0, 0, 0, localPlan.getPrincipal(), balanceItemList, repayType);

                } else {
                    Integer minStagePrincipal = trialAmount - repayTrialResp.getEarlySettleFee().intValue() - repayTrialResp.getInterest().intValue() - repayTrialResp.getCompoundInterest().intValue();
                    buildBalanceItemPlan(fundPlan, minStagePrincipal, repayTrialResp.getEarlySettleFee().intValue(), repayTrialResp.getInterest().intValue(), repayTrialResp.getCompoundInterest().intValue(), 0, trialAmount, balanceItemList, repayType);
                }
            }

        } else {
            // 单期试算返回
            RepayPlanStoreResult.RepayPlan fundPlan = haiercfcBatchDeductProcess.queryFundPlanByStageNo(repayPlanStoreResult, localPlans.get(0));
            buildBalanceItemPlan(fundPlan, repayTrialResp.getPrincipal().intValue(), repayTrialResp.getEarlySettleFee().intValue(), repayTrialResp.getInterest().intValue(), repayTrialResp.getCompoundInterest().intValue(), repayTrialResp.getPenaltyInterest().intValue(), repayTrialResp.getTrialAmount().intValue(), balanceItemList, REPAY_SINGLE);

        }

        return balanceItemList;
    }

    private RepayTrialResp sendRepayTrial(RepayTransBo repayTransBo) {
        return fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
    }

    /**
     * 选择试算类型
     *
     * @param order
     * @param stagePlans
     * @return
     */
    public String opinionRepayType(StageOrder order, List<StagePlan> stagePlans, Integer trialAmount) {
        List<Integer> integers = Lists.transform(stagePlans, StagePlan::getStageNo);

        Integer repayAmount = stagePlans.stream().mapToInt(StagePlan::getTotalAmount).sum();

        String repayType;
        // 等于最大其次，并且首期还款时间在当前之间之后
        if (order.getTotalStage().equals(Collections.max(integers)) && DateUtils.compareDate(new Date(), stagePlans.get(0).getRepayDate()) <= 0) {
            repayType = REPAY_SETTLE;
        } else if (integers.size() == 1 && trialAmount >= repayAmount && stagePlans.stream().allMatch(plan -> DateUtils.compareDate(new Date(), plan.getRepayDate()) <= 0)) {
            // 单期还款，在还款日之前还款，并且是全额还款，传NF
            repayType = REPAY_SINGLE;
        } else {
            // 逾期部分还款传NM
            repayType = REPAY_OVERDUE;
        }

        return repayType;
    }

    /**
     *
     *
     * @param fundPlan
     * @param principal
     * @param fee
     * @param interest
     * @param compoundInterest
     * @param penaltyFee
     * @param amount
     * @param balanceItemList
     */
    private void buildBalanceItemPlan(RepayPlanStoreResult.RepayPlan fundPlan, Integer principal, Integer fee, Integer interest, Integer compoundInterest, Integer penaltyFee, Integer amount, List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList, String repayType) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), principal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), interest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), penaltyFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), fee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), amount));

        List<BankStagePlanBo.BalanceItem> components = fundPlan.getComponents();

        boolean isSettle = REPAY_SETTLE.equals(repayType);

        Integer shdDamageFee = isSettle ? penaltyFee : components.stream().filter(item -> ComponentsEnum.INTEREST.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer shdFee = isSettle ? fee : components.stream().filter(item -> ComponentsEnum.EARLY_SETTLE_FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer shdRepayAmount = isSettle ? amount : components.stream().filter(item -> ComponentsEnum.AMOUNT.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer shdPrincipal = isSettle ? principal : components.stream().filter(item -> ComponentsEnum.PRINCIPAL.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        Integer shdInterest = isSettle ? interest : components.stream().filter(item -> ComponentsEnum.FEE.name().equals(item.getType())).findFirst().orElse(BankStagePlanBo.BalanceItem.builder().amount(0).build()).getAmount();

        List<CommonRepayTrialResp.BalanceItem> currentItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), shdPrincipal),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), shdInterest),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), shdDamageFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.LATE_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.MERCHANT_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), shdFee),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), shdRepayAmount));


        balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(fundPlan.getStageNo())
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .build());
    }
}
