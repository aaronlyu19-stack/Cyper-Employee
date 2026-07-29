package cn.caijiajia.fundcore.service.fundcore.repay.income.zafr;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.exception.CommonExceptionFactory;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.IObtainDataService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.InComeNotifyAdapterService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.MoneyUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(value = BankEnum.ZAFR)
public class ZafrIncomeNotifyService implements IncomeNotifyService {
    private static List<String> repayTypeList = Lists.newArrayList("REPAY", "OFFLINE_REPAY", "BATCH_DEDUCT");
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private IObtainDataService obtainDataService;
    @Autowired
    private List<InComeNotifyAdapterService> inComeNotifyAdapterServices;

    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        try {
            log.info("接到incomeNotify入账消息,{}", JSONObject.toJSONString(incomeNotify));
            Map<String, Map<String, String>> mqMaps = configs.getMqNoPerform();
            if (mqMaps != null && mqMaps.containsKey(incomeNotify.getBank())
                    && "false".equalsIgnoreCase(mqMaps.get(incomeNotify.getBank()).get("incomeNotify"))) {
                log.info("当前资方{}取消执行IncomeNotify", incomeNotify.getBank());
                return;
            }
            // 更新transLog，通过扩展接口实现
            List<InComeNotifyAdapterService> inComeNotifyAdapterServiceList = ServiceSupportUtils.getServices(inComeNotifyAdapterServices, BankEnum.valueOf(incomeNotify.getBank()));
            if (CollectionUtils.isNotEmpty(inComeNotifyAdapterServiceList)) {
                inComeNotifyAdapterServiceList.get(0).incomeNotifyRunBizFlowBefore(incomeNotify, StatusEnum.SUCCESS);
            }
            boolean onLine = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
                JSONObject jsonObject = JSONObject.parseObject(json);
                return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online")) && incomeNotify.getDeductChannel().equals(BankEnum.ZAFR.name());
            }).orElse(Boolean.TRUE);

            if (onLine) {
                log.warn("接收到入线上不推送 请求参数={}", JSONObject.toJSONString(incomeNotify));
                return;
            }

            distributedLock.lock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                log.warn("接收到入账失败消息 请求参数={}", JSONObject.toJSONString(incomeNotify));
                return;
            }

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            if (StringUtils.isBlank(incomeNotify.getUid())) {
                incomeNotify.setUid(order.getUid());
            }

            TransLogExample transLogExample = new TransLogExample();
            TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                    .andBizSerialEqualTo(incomeNotify.getBizSerial())
                    .andTransTypeEqualTo(TransType.OFFLINE_REPAY.name());
            if (transLogService.getCommonSwitch()) {
                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            if (transLogService.countByExample(transLogExample) > 0) {
                log.warn("该入账已存在：{}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            //入账记录
            operatorDataBaseFactory.findConcreteService(incomeNotify.getBank()).doAfterIncomeNotify(incomeNotify);
            if (!checkIsNeedNotify(incomeNotify)) {
                log.info("{} not incomeNotify!", incomeNotify.getStageOrderNo());
                return;
            }

            runProcess(incomeNotify);

        } finally {
            distributedLock.unlock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
        }
    }

    public void runProcess(IncomeNotify incomeNotify) {
        Map<String, Object> bankMap = configs.getBankProperties().get(incomeNotify.getBank());
        String bsKey = bankMap.get("offLineBskey").toString();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(incomeNotify, order);
        JSONObject dataJson = buildDataJson(incomeNotify, stagePlanBos, order);
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        boolean onLine = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
            JSONObject jsonObject = JSONObject.parseObject(json);
            return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online")) && incomeNotify.getDeductChannel().equals(BankEnum.ZAFR.name());
        }).orElse(Boolean.TRUE);

        String newBizSerial = incomeNotify.getBizSerial();
        if (CollectionUtils.isNotEmpty(stagePlanBos)) {
            RepayReq req = RepayReq.builder()
                    .uid(incomeNotify.getUid())
                    .orderNo(incomeNotify.getStageOrderNo())
                    .stagePlans(stagePlanBos)
                    .bank(incomeNotify.getBank())
                    .bizSerial(newBizSerial)
                    .uid(incomeNotify.getUid())
                    .repayTotal(stagePlanBos.stream().mapToInt(RepayReq.StagePlanBo::getTotalAmount).sum())
                    .ext(incomeNotify.getExt() != null ? JSONObject.parseObject(incomeNotify.getExt()) : null)
                    .cardNo(incomeNotify.getCardNo())
                    .build();


            // 还款上下文
            RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                    .bizSerial(incomeNotify.getBizSerial())
                    //是否提前结清
                    .settle(isSettle(incomeNotify, order))
                    .isMargin(Boolean.FALSE)
                    .bank(incomeNotify.getBank())
                    .assetId(order.getAssetId())
                    .repayReq(req)
                    .deductChannel(incomeNotify.getDeductChannel())
                    .orderNo(incomeNotify.getStageOrderNo())
                    .uid(incomeNotify.getUid())
                    .stageNoList(stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                    .repayDate(incomeNotify.getRepaymentDate())
                    .dataJson(dataJson)
                    .online(onLine)
                    .build();
            bizFlowFactory.runBizFlow(incomeNotify.getBank(), bsKey, newBizSerial, facts, bo);
        }
    }

    private JSONObject buildDataJson(IncomeNotify incomeNotify, List<RepayReq.StagePlanBo> stagePlanBos, StageOrder order) {
        JSONObject dataJson = new JSONObject();
        JSONArray repayInfoList = new JSONArray();
        String repayType = "4";
        RepayPlanStoreResult repayPlanStoreResult = getRepayPlanStoreResult(order);
        if (repayPlanStoreResult != null) {
            List<RepayPlanStoreResult.RepayPlan> planList = repayPlanStoreResult.getPlans();
            //4-逾期还款 7-部分还款 11-减免还款
            for (RepayReq.StagePlanBo notifyPlan : stagePlanBos) {
                for (RepayPlanStoreResult.RepayPlan repayPlan : planList) {
                    if (repayPlan.getStageNo().equals(notifyPlan.getStage())) {
                        JSONObject repayInfoJson = new JSONObject();
                        Integer deductionPrincipal = 0;
                        Integer deductionCharge = 0;
                        Integer deductionInterest = 0;
                        Integer deductionPenalty = 0;
                        Integer settleType;
                        boolean currentPartSettle = isCurrentPartSettle(incomeNotify);
                        if (isPartRepay(incomeNotify) || currentPartSettle) {
                            repayType = currentPartSettle ? "4" : "7";
                            settleType = currentPartSettle ? 2 : 1;
                        } else {
                            settleType = 2;
                            if (repayPlan.getPrincipal() > notifyPlan.getPrincipal()) {
                                deductionPrincipal = repayPlan.getPrincipal() - notifyPlan.getPrincipal();
                            }

                            if (repayPlan.getWarrantyFee() > notifyPlan.getPrePaymentFee()) {
                                deductionCharge = repayPlan.getWarrantyFee() - notifyPlan.getPrePaymentFee();
                            }

                            if (repayPlan.getInterest() > notifyPlan.getInterest()) {
                                deductionInterest = repayPlan.getInterest() - notifyPlan.getInterest();
                            }

                            if (repayPlan.getDamageFee() > notifyPlan.getFee()) {
                                deductionPenalty = repayPlan.getDamageFee() - notifyPlan.getFee();
                            }

                            if (deductionPrincipal > 0 || deductionCharge > 0 || deductionInterest > 0 || deductionPenalty > 0) {
                                repayType = "11";
                            }
                        }

                        //本金
                        repayInfoJson.put("principal", MoneyUtil.fen2Yuan(repayPlan.getPrincipal()));
                        //应收本金
                        repayInfoJson.put("needPrincipal", MoneyUtil.fen2Yuan(notifyPlan.getPrincipal()));
                        //本金减免
                        repayInfoJson.put("deductionPrincipal", MoneyUtil.fen2Yuan(deductionPrincipal));
                        //服务费
                        repayInfoJson.put("charge", MoneyUtil.fen2Yuan(repayPlan.getWarrantyFee()));
                        //应收手续费;
                        repayInfoJson.put("needCharge", MoneyUtil.fen2Yuan(notifyPlan.getPrePaymentFee()));
                        //减免服务费
                        repayInfoJson.put("deductionCharge", MoneyUtil.fen2Yuan(deductionCharge));
                        //利息
                        repayInfoJson.put("interest", MoneyUtil.fen2Yuan(repayPlan.getInterest()));
                        //应收利息
                        repayInfoJson.put("needInterest", MoneyUtil.fen2Yuan(notifyPlan.getInterest()));
                        //减免利息
                        repayInfoJson.put("deductionInterest", MoneyUtil.fen2Yuan(deductionInterest));
                        //罚息
                        repayInfoJson.put("penalty", MoneyUtil.fen2Yuan(repayPlan.getDamageFee()));
                        //应收罚息
                        repayInfoJson.put("needPenalty", MoneyUtil.fen2Yuan(notifyPlan.getFee()));
                        //减免罚息
                        repayInfoJson.put("deductionPenalty", MoneyUtil.fen2Yuan(deductionPenalty));
                        //当期期数
                        repayInfoJson.put("installmentNo", notifyPlan.getStage());
                        //结清类型 1-单期还款计划部分结清 2-单期还款计划全额结清
                        repayInfoJson.put("settleType", settleType);
                        repayInfoList.add(repayInfoJson);
                    }
                }

            }
        }
        dataJson.put("repayInfoList", repayInfoList);
        dataJson.put("repayType", repayType);
        return dataJson;
    }

    private boolean isCurrentPartSettle(IncomeNotify incomeNotify) {
        if (!isPartRepay(incomeNotify)) {
            if (incomeNotify.getNotifyPlans().size() == 1) {
                TransLogExample transLogExample = new TransLogExample();
                transLogExample.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                        .andBeginStageEqualTo(incomeNotify.getNotifyPlans().get(0).getStageNo())
                        .andEndStageEqualTo(incomeNotify.getNotifyPlans().get(0).getStageNo())
                        .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                        .andTransTypeIn(repayTypeList)
                        .andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());

                if (transLogService.countByExample(transLogExample) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(IncomeNotify incomeNotify, StageOrder order) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        incomeNotify.getNotifyPlans().forEach(notifyPlan -> {
            if (!checkIsFilter(incomeNotify, notifyPlan, order)) {
                stagePlans.add(RepayReq.StagePlanBo.builder()
                        .stageOrderNo(notifyPlan.getStageOrderNo())
                        .stage(notifyPlan.getStageNo()) //期次数
                        .totalStage(order.getTotalStage()) //总期数
                        .principal(notifyPlan.getPrinciple()) //本金
                        .interest(notifyPlan.getFee()) // 利息
                        .fee(notifyPlan.getInterest()) // 罚息
                        .prePaymentFee(notifyPlan.getWarrantyFee()) // 保费
                        .totalAmount(notifyPlan.getRealRepayAmount()) //还款总金额
                        .build());
            }
        });
        return stagePlans;
    }

    /**
     * 检查单期提前还款无需推送通知
     *
     * @param incomeNotify
     * @return
     */
    private boolean checkIsNeedNotify(IncomeNotify incomeNotify) {
        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            boolean isSettle = isSettle(incomeNotify, order);
            if (checkIsSettleAdvance(notifyPlan) && !isSettle) {
                log.info("syxjIncomeNotify-checkIsNeedNotify，orderNo:{} 当期提前还款不推送入账通知!", incomeNotify.getStageOrderNo());
                return false;
            }
        }
        return true;
    }

    /**
     * 过滤掉多期中存在提前还款的分期
     *
     * @param incomeNotify
     * @param notifyPlan
     * @param order
     * @return
     */
    private boolean checkIsFilter(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        if (isMulti(incomeNotify, order)) {
            if (checkIsSettleAdvance(notifyPlan)) {
                log.info("ZafrIncomeNotify-checkIsFilter，orderNo:{} 当期提前还款过滤!", incomeNotify.getStageOrderNo());
                return true;
            }
        }
        return false;
    }

    private boolean checkIsSettleAdvance(IncomeNotify.NotifyPlan notifyPlan) {
        StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
        if (DateUtils.compareDate(stagePlan.getRepayDate(), stagePlan.getHbRepaidTime()) > 0) {
            return true;
        }
        return false;
    }

    /**
     * 是否提前结清
     *
     * @param incomeNotify
     * @return
     */
    private boolean isSettle(IncomeNotify incomeNotify, StageOrder order) {
        List<Integer> planNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
        if ((planNos.size() > 1 && order.getTotalStage().equals(Collections.max(planNos)))
                || (planNos.size() == 1 && order.getTotalStage().equals(Collections.max(planNos)) && checkIsSettleAdvance(incomeNotify.getNotifyPlans().get(0)))) {
            return Boolean.TRUE;

        }
        return Boolean.FALSE;
    }

    private boolean isMulti(IncomeNotify incomeNotify, StageOrder order) {
        List<Integer> planNos = Lists.transform(incomeNotify.getNotifyPlans(), IncomeNotify.NotifyPlan::getStageNo);
        if (planNos.size() > 1 && !order.getTotalStage().equals(Collections.max(planNos))) {
            return Boolean.TRUE;

        }
        return Boolean.FALSE;
    }

    private boolean isPartRepay(IncomeNotify incomeNotify) {
        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);
            if (StagePlanStatusEnum.LENDING.toString().equals(notifyPlan.getStatus())) {
                return true;
            }
        }
        return false;
    }

    public RepayPlanStoreResult getRepayPlanStoreResult(StageOrder stageOrder) {
        try {
            JSONObject reqJson = new JSONObject();
            JSONObject dataJsonResp = obtainDataService.obtainDate(stageOrder.getFund(), ObtainTypeEnum.REPAY_PLAN, stageOrder);
            if (dataJsonResp == null) {
                dataJsonResp = new JSONObject();
            }
            dataJsonResp.put(GwParamKeyConstant.APPLY_NO, stageOrder.getTransSerial());
            reqJson.put(GwParamKeyConstant.UID, stageOrder.getUid());
            reqJson.put(GwParamKeyConstant.DATA, dataJsonResp);
            RepayPlanStoreResult repayPlanStoreResult = fundGatewayAdaptor.sendMsg(stageOrder.getFund(), TransCodeEnum.REPAY_PLAN_QUERY,
                    JSONObject.toJSONString(reqJson), RepayPlanStoreResult.class);
            if (repayPlanStoreResult.getStatus() == StatusEnum.SUCCESS && org.apache.commons.collections4.CollectionUtils.isNotEmpty(repayPlanStoreResult.getPlans())) {
                return repayPlanStoreResult;
            }
            log.info("bank={}, 还款计划返回失败, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo());
            return null;
        } catch (Exception e) {
            log.warn("bank={}, 还款计划返回异常, stageOrderNo={},", stageOrder.getFund(), stageOrder.getStageOrderNo(), e);
            throw CommonExceptionFactory.systemException;
        }
    }

}
