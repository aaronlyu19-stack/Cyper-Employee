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
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.ObtainTypeEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.repay.RepayTrial.DefaultRepayTrialService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.bo.BankStagePlanBo;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/***
 * 中原分润
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.ZYXJBANK)
public class ZyxjBankRepayTrialSericeImpl implements DefaultRepayTrialService {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private Configs configs;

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
        Integer repayAmount;
        List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItems;
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        String repayBizSerial = commonRepayTrialReq.getExt().get("repayBizSerial").toString();
        TransLog transLog = transLogService.selectRepayTransLogByBizSerial(repayBizSerial, TransType.REPAY.name());
        if (transLog == null) {
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andSerialNoEqualTo(repayBizSerial)
                    .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name());
            List<TransLog> transLogs = transLogService.selectTransLogs(transLogExample);
            if (CollectionUtils.isNotEmpty(transLogs)) {
                transLog = transLogs.get(0);
            }
        }
        if (transLog == null) {
            log.info("未拉取还款交易记录repayBizSerial:{}", repayBizSerial);
            return null;
        }

        if (CollectionUtils.isEmpty(commonRepayTrialReq.getStageNoList())) {
            commonRepayTrialReq.setStageNoList(getStageNoList(transLog));
        }

        //还款计划查询
        RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
        //还款交易明细
        RepayResult repayTransInfo = getRepayTransInfo(transLog.getSerialNo(), stageOrder, commonRepayTrialReq);
        if (repayPlanStoreResult == null || repayTransInfo == null) {
            log.info("流水{},调用资方还款计划或交易明细接口异常", transLog.getBizSerial());
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "调用资方接口异常！");
        }

        if (transLog.getBeginStage() != transLog.getEndStage()) {
            if (checkIsShrink(commonRepayTrialReq, repayPlanStoreResult.getPlans())) {
                //缩期拆分处理
                buildBalanceItems = buildShrinkBalanceItems(commonRepayTrialReq, repayPlanStoreResult.getPlans());
            } else {
                //还款期数明细查询
                RepayResult repayResult = zyxfbankOrderQueryService.getRepayInfoResult(stageOrder, repayTransInfo.getRepaymentNo());
                buildBalanceItems = buildBalanceItemListByRepayInfo(repayPlanStoreResult.getPlans(), repayResult);
            }
            repayAmount = getRelRepayAmt(buildBalanceItems);
        } else {
            StagePlan stagePlan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), transLog.getBeginStage());
            //只有最后一期会提前结清
            if (stagePlan != null && stagePlan.getRepayDate().after(new Date())) {
                repayAmount = repayTransInfo.getRepayAmount().intValue();
                buildBalanceItems = buildBalanceLastStageItem(commonRepayTrialReq, repayPlanStoreResult.getPlans(), repayTransInfo.getRepayStagePlanList());
            } else {
                if (checkIsOverDay(transLog)) {
                    RepayResult repayResult = zyxfbankOrderQueryService.getRepayInfoResult(stageOrder, repayTransInfo.getRepaymentNo());
                    buildBalanceItems = buildBalanceItemListByRepayInfo(repayPlanStoreResult.getPlans(), repayResult);
                    repayAmount = getRelRepayAmt(buildBalanceItems);
                } else {
                    //逾期90天内实还取交易明细，应还取还款计划
                    repayAmount = repayTransInfo.getRepayAmount().intValue();
                    buildBalanceItems = buildBalanceItem(commonRepayTrialReq, repayPlanStoreResult.getPlans(), repayTransInfo.getRepayStagePlanList());
                }
            }
        }

        if (!repayAmount.equals(transLog.getAmount())) {
            log.info("流水{},入账金额{},扣款金额:{}", transLog.getBizSerial(), repayAmount, transLog.getAmount());
            throw new CjjClientException(ErrorResponse.REPAY_ERROR_CODE, "入账金额校验失败！");
        }
        return CommonRepayTrialResp.builder()
                .orderNo(commonRepayTrialReq.getOrderNo())
                .repayAmount(repayAmount)
                .bank(commonRepayTrialReq.getBank())
                .balanceItemList(buildBalanceItems)
                .build();
    }

//    private void setBalanceItems(List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItems, String bizSerial) {
//        Map<String, Object> zyxfBankInfo = configs.getBankProperties().get(BankEnum.ZYXFBANK.name());
//        if (zyxfBankInfo.containsKey("setRepayPlan") && zyxfBankInfo.get("setRepayPlan").toString().equals("T")) {
//            if (zyxfBankInfo.containsKey("bizSerial")) {
//                if (zyxfBankInfo.get("bizSerial").toString().equals(bizSerial)) {
//                    for (CommonRepayTrialResp.BalanceItemPlan balanceItemPlan : buildBalanceItems) {
//                        String queryRepayPlanKey = bizSerial + "#" + balanceItemPlan.getStage();
//                        if (zyxfBankInfo.containsKey(queryRepayPlanKey)) {
//                            JSONObject repayInfoResult = JSONObject.parseObject(zyxfBankInfo.get(queryRepayPlanKey).toString());
//                            List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayInfoResult.getInteger("principal")),
//                                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayInfoResult.getInteger("fee")),
//                                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayInfoResult.getInteger("interest")),
//                                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), repayInfoResult.getInteger("compoundInterest")),
//                                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), repayInfoResult.getInteger("warrantyFee")),
//                                    new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayInfoResult.getInteger("amount")));
//                            balanceItemPlan.setBalanceItems(balanceItems);
//                            log.info("流水{},设置实还明细:{}", queryRepayPlanKey, JSONObject.toJSONString(buildBalanceItems));
//                        }
//                    }
//                }
//            }
//        }
//    }

    private CommonRepayTrialResp getRepayTrialResp(CommonRepayTrialReq commonRepayTrialReq) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(commonRepayTrialReq.getOrderNo());
        //查询本地计划
        List<StagePlan> localPlans = stagePlanService.queryStagePlanByOrderWithBLOBs(commonRepayTrialReq.getOrderNo());
        Integer maxStageNo = Collections.max(commonRepayTrialReq.getStageNoList());
        if (commonRepayTrialReq.getStageNoList().size() > 1 && maxStageNo.equals(stageOrder.getTotalStage())) {
            //结清还款走试算，明细倒推拆分
            RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq);
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(repayResult.getTrialAmount().setScale(0, RoundingMode.HALF_UP).intValue())
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(buildBalanceItemsByTrial(repayResult, localPlans, commonRepayTrialReq))
                    .build();
        } else if (commonRepayTrialReq.getStageNoList().size() > 1) {
            //多期非结清试算
            RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(getCurrentRepayInfoTotalAmount(repayPlanStoreResult.getPlans(), commonRepayTrialReq.getStageNoList()))
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(buildBalanceItems(commonRepayTrialReq, repayPlanStoreResult.getPlans()))
                    .build();
        } else if (checkPartRepay(commonRepayTrialReq, localPlans)) {
            //部分还款试算
            RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(commonRepayTrialReq.getTrialAmount())
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(buildBalanceItemByTrial(commonRepayTrialReq, localPlans, repayPlanStoreResult.getPlans()))
                    .build();
        } else if (commonRepayTrialReq.getStageNoList().size() == 1 && commonRepayTrialReq.getStageNoList().get(0).intValue() != stageOrder.getTotalStage()) {
            //指定期数试算
            RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
            return CommonRepayTrialResp.builder()
                    .orderNo(commonRepayTrialReq.getOrderNo())
                    .repayAmount(getCurrentRepayInfoTotalAmount(repayPlanStoreResult.getPlans(), commonRepayTrialReq.getStageNoList()))
                    .bank(commonRepayTrialReq.getBank())
                    .balanceItemList(buildBalanceItemByTrial(commonRepayTrialReq, repayPlanStoreResult.getPlans()))
                    .build();
        } else if (commonRepayTrialReq.getStageNoList().size() == 1 && commonRepayTrialReq.getStageNoList().get(0).intValue() == stageOrder.getTotalStage()) {
            List<StagePlan> planList = localPlans.stream().filter(plan -> plan.getStageNo() == commonRepayTrialReq.getStageNoList().get(0).intValue()).collect(Collectors.toList());
            if (planList != null && planList.get(0).getRepayDate().after(new Date())) {
                //结清还款走试算，明细倒推拆分
                RepayTrialResp repayResult = getRepayTrialInfo(stageOrder, commonRepayTrialReq);
                return CommonRepayTrialResp.builder()
                        .orderNo(commonRepayTrialReq.getOrderNo())
                        .repayAmount(repayResult.getTrialAmount().setScale(0, RoundingMode.HALF_UP).intValue())
                        .bank(commonRepayTrialReq.getBank())
                        .balanceItemList(buildBalanceItemsByTrial(repayResult, localPlans, commonRepayTrialReq))
                        .build();
            } else {
                //指定期数试算
                RepayPlanStoreResult repayPlanStoreResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
                return CommonRepayTrialResp.builder()
                        .orderNo(commonRepayTrialReq.getOrderNo())
                        .repayAmount(getCurrentRepayInfoTotalAmount(repayPlanStoreResult.getPlans(), commonRepayTrialReq.getStageNoList()))
                        .bank(commonRepayTrialReq.getBank())
                        .balanceItemList(buildBalanceItemByTrial(commonRepayTrialReq, repayPlanStoreResult.getPlans()))
                        .build();
            }
        } else {
            log.warn("不支持试算场景 commonRepayTrialReq：{}", commonRepayTrialReq);
            return null;
        }
    }

    private RepayResult getRepayTransInfo(String repayApplyNo, StageOrder stageOrder, CommonRepayTrialReq req) {
        try {
            JSONObject reqJson = new JSONObject();
            reqJson.put(GwParamKeyConstant.LOAN_NO, stageOrder.getLoanReceiptNo());
            reqJson.put(GwParamKeyConstant.REPAY_NO, repayApplyNo);
            reqJson.put("stageNos", req.getStageNoList());
            reqJson.put(GwParamKeyConstant.DATA_JSON, getDataJson(stageOrder));
            RepayResult repayResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.PAYMENT_QUERY, JSONObject.toJSONString(reqJson), RepayResult.class);
            if (repayResult.getStatus() == StatusEnum.SUCCESS && org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayResult.getRepayStagePlanList())) {
                return repayResult;
            }
            log.warn("bank={}, 还款交易明细返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo());
            throw CommonExceptionFactory.systemException;
        } catch (Exception e) {
            log.warn("bank={}, 还款交易明细返回异常, stageOrderNo={},", req.getBank(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }


    private boolean checkIsShrink(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
        for (RepayPlanStoreResult.RepayPlan plan : plans) {
            //资方缩期标识 hkTyp:Y
            if (trialReq.getStageNoList().contains(plan.getStageNo()) && plan.getExtParam().getString("hkTyp").equals("Y")) {
                return true;
            }
        }
        return false;
    }

//    private boolean checkIsRealRepay(List<BankStagePlanBo.BalanceItem> realComponents) {
//        for (BankStagePlanBo.BalanceItem item : realComponents) {
//            if (item.getType().equals(ComponentsEnum.AMOUNT.toString()) && item.getAmount() > 0) {
//                return true;
//            }
//        }
//        return false;
//    }

    private boolean checkIsOverDay(TransLog transLog) {
        StagePlan stagePlan = stagePlanService.getStagePlan(transLog.getStageOrderNo(), transLog.getBeginStage());
        Map<String, Object> bankMap = configs.getBankProperties().get(transLog.getBank());
        Integer overdueDay = bankMap.get("overdueDay") == null ? 90 : (Integer) bankMap.get("overdueDay");
        Date repayDateTime = new DateTime(transLog.getCreatedAt()).minusDays(overdueDay).withTimeAtStartOfDay().toDate();
        if (DateUtils.compareDate(repayDateTime, stagePlan.getRepayDate()) > 0) {
            return true;
        }
        return false;
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItems(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        plans.stream().forEach(repayStagePlan -> {
            if (trialReq.getStageNoList().contains(repayStagePlan.getStageNo())) {
                balanceItemList.add(buildBalanceItem(repayStagePlan));
            }
        });
        log.info("试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }


//    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemByRealRepay(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
//        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
//        plans.stream().forEach(repayStagePlan -> {
//            //返回有入账金额，且期数大于当期的分期明细
//            if (repayStagePlan.getStageNo() >= trialReq.getStageNoList().get(0) && checkIsRealRepay(repayStagePlan.getRealComponents())) {
//                balanceItemList.add(buildBalanceItem(repayStagePlan));
//            }
//        });
//        log.info("试算获取还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
//        return balanceItemList;
//    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildShrinkBalanceItems(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Integer startPlanNo = null;
        Integer maxStageNo = Collections.max(trialReq.getStageNoList());
        for (RepayPlanStoreResult.RepayPlan plan : plans) {
            if (trialReq.getStageNoList().contains(plan.getStageNo())) {
                if (plan.getExtParam().getString("hkTyp").equals("Y")) {
                    startPlanNo = plan.getStageNo();
                }
                balanceItemList.add(buildBalanceItem(plan));
            }
        }

        if (startPlanNo != null && startPlanNo < maxStageNo) {
            for (int curStageNo = startPlanNo + 1; curStageNo <= maxStageNo; curStageNo++) {
                balanceItemList.add(getInitBalanceItem(curStageNo));
            }
        }
        log.info("试算获取缩期还款成分明细buildBalanceItems：{}", JSONObject.toJSONString(balanceItemList));
        return balanceItemList;
    }

    private CommonRepayTrialResp.BalanceItemPlan buildBalanceItem(RepayPlanStoreResult.RepayPlan plan) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();
        List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();

        plan.getComponents().forEach(component -> {
            currentItems.add(new CommonRepayTrialResp.BalanceItem(component.getType(), component.getAmount()));
        });

        plan.getRealComponents().forEach(realComponent -> {
            balanceItems.add(new CommonRepayTrialResp.BalanceItem(realComponent.getType(), realComponent.getAmount()));
        });

        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(plan.getStageNo())
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .build();
    }

    private CommonRepayTrialResp.BalanceItemPlan getInitBalanceItem(int stage) {

        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0));

        List<CommonRepayTrialResp.BalanceItem> currentItems = Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), 0));

        return CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(stage)
                .balanceItems(balanceItems)
                .currentItems(currentItems)
                .build();
    }

    private List<Integer> getStageNoList(TransLog transLog) {
        List<Integer> stageNoList = new ArrayList<>();
        for (int stageNo = transLog.getBeginStage(); stageNo <= transLog.getEndStage(); stageNo++) {
            stageNoList.add(stageNo);
        }
        return stageNoList;
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemByTrial(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {

        List<CommonRepayTrialResp.BalanceItem> currentItems = buildCurrentItems(trialReq, plans);
        List<CommonRepayTrialResp.BalanceItem> balanceItems = buildCurrentItemsNew(trialReq, plans);
        return Lists.newArrayList(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(trialReq.getStageNoList().get(0))
                .balanceItems(balanceItems)//剩余应还
                .currentItems(currentItems)//应还
                .build());
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemListByRepayInfo(List<RepayPlanStoreResult.RepayPlan> plans, RepayResult repayResult) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemPlanList = new ArrayList<>();
        repayResult.getRepayStagePlanList().stream().forEach(repayInfo -> {
            plans.stream().forEach(plan -> {
                if (repayInfo.getStageNo().equals(plan.getStageNo())) {
                    CommonRepayTrialResp.BalanceItemPlan currentItmes = buildBalanceItem(plan);
                    balanceItemPlanList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
                            .stage(repayInfo.getStageNo())
                            .balanceItems(buildTransInfoBalanceItem(repayInfo))
                            .currentItems(currentItmes.getCurrentItems())
                            .build());
                }
            });
        });
        return balanceItemPlanList;

    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceLastStageItem(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans, List<RepayResult.RepayStagePlan> repayPlans) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = buildTransInfoBalanceItem(trialReq, repayPlans);
//        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItems(trialReq, plans);
        List<CommonRepayTrialResp.BalanceItem> currentItems = buildTransInfoBalanceItem(trialReq, repayPlans);
        ;
//                balanceItemList.stream().filter(plan -> plan.getStage().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
        return Lists.newArrayList(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(trialReq.getStageNoList().get(0))
                .balanceItems(balanceItems)//实还
                .currentItems(currentItems)//应还
//                .currentItems(currentItems.getCurrentItems())// 20220303入账试算 要求应还 和 实还相同
                .build());
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItem(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans, List<RepayResult.RepayStagePlan> repayPlans) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = buildTransInfoBalanceItem(trialReq, repayPlans);
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItems(trialReq, plans);
        CommonRepayTrialResp.BalanceItemPlan currentItems = balanceItemList.stream().filter(plan -> plan.getStage().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
        return Lists.newArrayList(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(trialReq.getStageNoList().get(0))
                .balanceItems(balanceItems)//实还
                .currentItems(currentItems.getCurrentItems())// 应还
                .build());
    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemByTrial(CommonRepayTrialReq trialReq, List<StagePlan> localPlans, List<RepayPlanStoreResult.RepayPlan> zfPlans) {
        return Lists.newArrayList(CommonRepayTrialResp.BalanceItemPlan.builder()
                .stage(trialReq.getStageNoList().get(0))
                .balanceItems(buildPartBalanceItems(trialReq, localPlans, zfPlans))
                .currentItems(buildCurrentItems(trialReq, zfPlans))
                .build());
    }

    private List<CommonRepayTrialResp.BalanceItem> buildCurrentItems(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItems(trialReq, plans);
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = balanceItemList.stream().filter(plan -> plan.getStage().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
        log.info("试算获取应还成分：{}", JSONObject.toJSONString(balanceItemPlan));
        if (balanceItemPlan != null) {
            return balanceItemPlan.getCurrentItems();
        }
        return null;
    }

    private List<CommonRepayTrialResp.BalanceItem> buildCurrentItemsNew(CommonRepayTrialReq trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItems(trialReq, plans);
        CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = balanceItemList.stream().filter(plan -> plan.getStage().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
        log.info("试算获取剩余应还成分：{}", JSONObject.toJSONString(balanceItemPlan));
        if (balanceItemPlan != null) {
            //剩余成分
            int syPrincipal = 0;
            int syFee = 0;
            int syInterest = 0;
            int syEarlySettle = 0;
            int syAmount = 0;
            if (balanceItemPlan != null) {
                List<CommonRepayTrialResp.BalanceItem> currentItems = balanceItemPlan.getCurrentItems();//应还明细
                List<CommonRepayTrialResp.BalanceItem> balanceItems = balanceItemPlan.getBalanceItems();//已还明细
                for (CommonRepayTrialResp.BalanceItem currentItem : currentItems) {
                    for (CommonRepayTrialResp.BalanceItem balanceItem : balanceItems) {
                        if (currentItem.getType().equals(balanceItem.getType())) {
                            if (balanceItem.getType().equals("FEE")) {
                                syFee = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                            if (balanceItem.getType().equals("INTEREST")) {
                                syInterest = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                            if (balanceItem.getType().equals("PRINCIPAL")) {
                                syPrincipal = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                            if (balanceItem.getType().equals("syEarlySettle")) {
                                syEarlySettle = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }
                            if (balanceItem.getType().equals("AMOUNT")) {
                                syAmount = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                        }
                    }
                }
            }
            //本金
            CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), syPrincipal);
            //利息
            CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), syFee);
            //罚息
            CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), syInterest);
            //复利
            CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
            //保费
            CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
            //提前结清手续费
            CommonRepayTrialResp.BalanceItem earlySettelItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), syEarlySettle);
            //未还总额
            CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), syAmount);
            return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, earlySettelItem, amountItem);
        }
        return null;
    }

    private List<CommonRepayTrialResp.BalanceItem> buildPartBalanceItems(CommonRepayTrialReq trialReq, List<StagePlan> localPlans, List<RepayPlanStoreResult.RepayPlan> zfPlans) {
        Integer principal = 0;
        Integer fee = 0;
        Integer interest = 0;


        StagePlan stagePlan = localPlans.stream().filter(plan -> plan.getStageNo().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
        if (stagePlan != null) {
            //剩余成分
            int syPrincipal = stagePlan.getPrincipal();
            int syFee = stagePlan.getInterest();
            int syInterest = stagePlan.getDamageFee();
            List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = buildBalanceItems(trialReq, zfPlans);
            CommonRepayTrialResp.BalanceItemPlan balanceItemPlan = balanceItemList.stream().filter(plan -> plan.getStage().equals(trialReq.getStageNoList().get(0))).findFirst().orElse(null);
            if (balanceItemPlan != null) {
                List<CommonRepayTrialResp.BalanceItem> currentItems = balanceItemPlan.getCurrentItems();//应还明细
                List<CommonRepayTrialResp.BalanceItem> balanceItems = balanceItemPlan.getBalanceItems();//实还明细
                for (CommonRepayTrialResp.BalanceItem currentItem : currentItems) {
                    for (CommonRepayTrialResp.BalanceItem balanceItem : balanceItems) {
                        if (currentItem.getType().equals(balanceItem.getType())) {
                            if (balanceItem.getType().equals("FEE")) {
                                syFee = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                            if (balanceItem.getType().equals("INTEREST")) {
                                syInterest = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                            if (balanceItem.getType().equals("PRINCIPAL")) {
                                syPrincipal = currentItem.getAmount().intValue() - balanceItem.getAmount().intValue();
                            }

                        }
                    }
                }
            }

            int totalAmt = trialReq.getTrialAmount().intValue();
            Map<String, Object> bankMap = configs.getBankProperties().get(trialReq.getBank());
            Integer overdueDay = bankMap.get("overdueDay") == null ? 90 : (Integer) bankMap.get("overdueDay");
            Date currentDate = DateTime.now().minusDays(overdueDay).withTimeAtStartOfDay().toDate();
            if (DateUtils.compareDate(currentDate, stagePlan.getRepayDate()) < 0) {
                //逾期90天以内
                if (totalAmt >= syInterest) {
                    interest = syInterest;
                    totalAmt -= syInterest;
                } else {
                    interest = totalAmt;
                    totalAmt = 0;
                }

                if (totalAmt >= syFee) {
                    fee = syFee;
                    totalAmt -= syFee;
                } else {
                    fee = totalAmt;
                    totalAmt = 0;
                }
                if (totalAmt >= syPrincipal) {
                    principal = syPrincipal;
                    totalAmt -= syPrincipal;
                } else {
                    principal = totalAmt;
                    totalAmt = 0;
                }

            } else {
                //90天以上
                if (totalAmt >= syPrincipal) {
                    principal = syPrincipal;
                    totalAmt -= syPrincipal;
                } else {
                    principal = totalAmt;
                    totalAmt = 0;
                }
                if (totalAmt >= syFee) {
                    fee = syFee;
                    totalAmt -= syFee;
                } else {
                    fee = totalAmt;
                    totalAmt = 0;
                }

                log.info("试算获取应还成分-90天以上totalAmt:{} syInterest：{}", totalAmt, syInterest);
                if (totalAmt >= syInterest) {
                    interest = syInterest;
                    totalAmt -= syInterest;
                } else {
                    interest = totalAmt;
                    totalAmt = 0;
                }
            }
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
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), trialReq.getTrialAmount());
        return Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, amountItem);
    }

    private boolean checkPartRepay(CommonRepayTrialReq trialReq, List<StagePlan> localPlans) {
        return localPlans.stream().filter(stagePlan -> stagePlan.getStageNo().equals(trialReq.getStageNoList().get(0))
                && trialReq.getTrialAmount() < stagePlan.getPrincipal()).count() > 0 ? true : false;
    }

    private RepayTrialResp getRepayTrialInfo(StageOrder stageOrder, CommonRepayTrialReq req) {
        try {
            JSONObject dataJson = new JSONObject();
            dataJson.put("repayType", "04");
            dataJson.putAll(getDataJson(stageOrder));
            RepayTransBo repayTransBo = RepayTransBo.builder()
                    .bank(req.getBank())
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .amount(req.getTrialAmount())
                    .dataJson(dataJson)
                    .build();
            RepayTrialResp repayTrialResp = fundGatewayAdaptor.sendMsg(repayTransBo.getBank(), TransCodeEnum.REPAY_TRIAL, JSONObject.toJSONString(repayTransBo), RepayTrialResp.class);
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

    private List<CommonRepayTrialResp.BalanceItem> buildTransInfoBalanceItem(CommonRepayTrialReq trialReq, List<RepayResult.RepayStagePlan> repayStagePlanList) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList();
        repayStagePlanList.stream().forEach(repayStagePlan -> {
            //本金
            CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getRepaidPrinciple().intValue());
            //利息
            CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getRepaidInterest().intValue());
            //罚息
            CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getRepaidPenalty().intValue());
            //复利
            CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
            //保费
            CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
            //提前结清手续费
            CommonRepayTrialResp.BalanceItem earlySettleFeeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayStagePlan.getRepaidFee() != null ? repayStagePlan.getRepaidFee().intValue() : 0);
            //总额
            CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getRepaidTotalAmt().intValue());
            balanceItems.addAll(Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, earlySettleFeeItem, amountItem));
        });
        return balanceItems;
    }

    private List<CommonRepayTrialResp.BalanceItem> buildTransInfoBalanceItem(RepayResult.RepayStagePlan repayStagePlan) {
        List<CommonRepayTrialResp.BalanceItem> balanceItems = Lists.newArrayList();
        //本金
        CommonRepayTrialResp.BalanceItem principalItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), repayStagePlan.getRepaidPrinciple().intValue());
        //利息
        CommonRepayTrialResp.BalanceItem feeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), repayStagePlan.getRepaidInterest().intValue());
        //罚息
        CommonRepayTrialResp.BalanceItem interestItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), repayStagePlan.getRepaidPenalty().intValue());
        //复利
        CommonRepayTrialResp.BalanceItem compoundItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0);
        //保费
        CommonRepayTrialResp.BalanceItem warrantyItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0);
        //提前结清手续费
        CommonRepayTrialResp.BalanceItem earlySettleFeeItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), repayStagePlan.getRepaidFee() != null ? repayStagePlan.getRepaidFee().intValue() : 0);
        //总额
        CommonRepayTrialResp.BalanceItem amountItem = new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), repayStagePlan.getRepaidTotalAmt().intValue());
        balanceItems.addAll(Lists.newArrayList(principalItem, feeItem, interestItem, compoundItem, warrantyItem, earlySettleFeeItem, amountItem));
        return balanceItems;
    }

//    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByPlan(CommonRepayTrialReq
//                                                                                       trialReq, List<RepayPlanStoreResult.RepayPlan> plans) {
//        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
//        plans.stream().forEach(repayStagePlan -> {
//            if (trialReq.getStageNoList().get(0).equals(repayStagePlan.getStageNo())) {
//                repayStagePlan.getRealComponents().forEach(realComponent -> {
//
//                    balanceItemList.add(CommonRepayTrialResp.BalanceItemPlan.builder()
//                            .stage(repayStagePlan.getStageNo())
//                            .balanceItems(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(realComponent.getType(), realComponent.getAmount()))).build());
//                });
//            }
//        });
//        return balanceItemList;
//    }

    private List<CommonRepayTrialResp.BalanceItemPlan> buildBalanceItemsByTrial(RepayTrialResp repayResult, List<StagePlan> plans, CommonRepayTrialReq trialReq) {
        List<CommonRepayTrialResp.BalanceItemPlan> balanceItemList = Lists.newArrayList();
        Integer minStageNo = Collections.min(trialReq.getStageNoList());
        //拆分金额-倒推
        trialReq.getStageNoList().forEach(
                stageNo -> {
                    for (StagePlan stagePlan : plans) {
                        if (stageNo.equals(stagePlan.getStageNo())) {
                            Integer fee = 0;
                            Integer interest = 0;
                            Integer earlySettleFee = 0;
                            Integer firstAmt = 0;
                            List<CommonRepayTrialResp.BalanceItem> balanceItems = new ArrayList<>();
                            List<CommonRepayTrialResp.BalanceItem> currentItems = new ArrayList<>();
                            if (stageNo.equals(minStageNo)) {
                                fee = repayResult.getInterest().intValue();//利息
                                interest = repayResult.getPenaltyInterest().intValue();//罚金
                                earlySettleFee = repayResult.getEarlySettleFee().intValue();//提前结清手续费
                                firstAmt = stagePlan.getPrincipal() + fee + interest + earlySettleFee;
                                balanceItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), stagePlan.getPrincipal()),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), fee),//利息
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), interest),//罚息
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),//复利
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),//担保费
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), earlySettleFee),//提前结清手续费
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), firstAmt)));//总额

                                currentItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), stagePlan.getPrincipal()),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), fee),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), interest),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.EARLY_SETTLE_FEE.toString(), earlySettleFee),//提前结清手续费
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), firstAmt)));
                            } else {
                                balanceItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), stagePlan.getPrincipal()),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), stagePlan.getPrincipal())));

                                currentItems.addAll(Lists.newArrayList(new CommonRepayTrialResp.BalanceItem(ComponentsEnum.PRINCIPAL.toString(), stagePlan.getPrincipal()),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.FEE.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.INTEREST.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.COMPOUND_INTEREST.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.WARRANTY_FEE.toString(), 0),
                                        new CommonRepayTrialResp.BalanceItem(ComponentsEnum.AMOUNT.toString(), stagePlan.getPrincipal())));
                            }

                            balanceItemList.add(
                                    CommonRepayTrialResp.BalanceItemPlan.builder()
                                            .stage(stageNo)
                                            .balanceItems(balanceItems)
                                            .currentItems(currentItems)
                                            .build()
                            );
                        }
                    }
                }
        );
        return balanceItemList;
    }

//    private Integer getRealRepayInfoTotalAmount(List<RepayPlanStoreResult.RepayPlan> plans, List<Integer> planNoList) {
//        Integer repayAmount = 0;
//        List<Integer> amountList = new ArrayList<>();
//        plans.stream().forEach(
//                repayStagePlan -> {
//                    if (planNoList.contains(repayStagePlan.getStageNo())) {
//                        repayStagePlan.getRealComponents().stream().forEach(planInfo -> {
//                            if (planInfo.getType().equals(ComponentsEnum.AMOUNT.toString())) {
//                                amountList.add(planInfo.getAmount());
//                            }
//                        });
//                    }
//                }
//        );
//
//        if (CollectionUtils.isNotEmpty(amountList)) {
//            repayAmount = amountList.stream().mapToInt((s) -> s).sum();
//        }
//        return repayAmount;
//    }

    private Integer getCurrentRepayInfoTotalAmount(List<RepayPlanStoreResult.RepayPlan> plans, List<Integer> planNoList) {
        Integer repayAmount = 0;
        Integer repayRealAmount = 0;
        List<Integer> amountList = new ArrayList<>();
        List<Integer> amountRealList = new ArrayList<>();
        plans.stream().forEach(
                repayStagePlan -> {
                    if (planNoList.contains(repayStagePlan.getStageNo())) {
                        repayStagePlan.getComponents().stream().forEach(planInfo -> {
                            if (planInfo.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                                amountList.add(planInfo.getAmount());
                            }
                        });
                        repayStagePlan.getRealComponents().stream().forEach(planInfo -> {
                            if (planInfo.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                                amountRealList.add(planInfo.getAmount());
                            }
                        });
                    }
                }
        );

        if (CollectionUtils.isNotEmpty(amountList) && amountList.size() > 0) {
            repayAmount = amountList.stream().mapToInt((s) -> s).sum();
        }
        if (CollectionUtils.isNotEmpty(amountRealList) && amountRealList.size() > 0) {
            repayRealAmount = amountRealList.stream().mapToInt((s) -> s).sum();
        }
        repayAmount = repayAmount - repayRealAmount;
        return repayAmount;
    }

    private Integer getRelRepayAmt(List<CommonRepayTrialResp.BalanceItemPlan> itemPlans) {
        Integer repayAmount = 0;
        List<Integer> amountList = new ArrayList<>();
        itemPlans.stream().forEach(
                balanceItemPlan -> {
                    balanceItemPlan.getBalanceItems().stream().forEach(items -> {
                        if (items.getType().equals(ComponentsEnum.AMOUNT.toString())) {
                            amountList.add(items.getAmount());
                        }
                    });
                }
        );

        if (CollectionUtils.isNotEmpty(amountList) && amountList.size() > 0) {
            repayAmount = amountList.stream().mapToInt((s) -> s).sum();
        }
        return repayAmount;
    }

    private JSONObject getDataJson(StageOrder stageOrder) {
        JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
        if (dataJsonResp != null && dataJsonResp.containsKey(GwParamKeyConstant.DATA_JSON)) {
            return dataJsonResp.getJSONObject(GwParamKeyConstant.DATA_JSON);
        }
        return null;
    }
}
