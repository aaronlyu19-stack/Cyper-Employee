package cn.caijiajia.fundcore.service.fundcore.repay.income.syxj;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.mapper.TransLogMapper;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;
import static java.util.stream.Collectors.toList;

@Slf4j
@Service
@SupportBank(value = BankEnum.SYXJ)
public class SyxjIncomeNotifyService implements IncomeNotifyService {
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Resource
    private TransLogMapper transLogMapper;
    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;
    @Autowired
    private CommonService commonService;
    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;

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
            distributedLock.lock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                log.warn("接收到入账失败消息 请求参数={}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());
            if (StringUtils.isBlank(incomeNotify.getUid())) {
                incomeNotify.setUid(order.getUid());
            }

            TransLogExample transLogExample = new TransLogExample();
            TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                    .andBizSerialEqualTo(TransType.INCOME.name() + incomeNotify.getBizSerial())
                    .andTransTypeEqualTo(TransType.INCOME.name());
            if (transLogService.getCommonSwitch()) {
                criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            if (transLogMapper.countByExample(transLogExample) > 0) {
                log.warn("该入账已存在：{}", JSONObject.toJSONString(incomeNotify));
                return;
            }
            //入账记录
            operatorDataBaseFactory.findConcreteService(incomeNotify.getBank()).doAfterIncomeNotify(incomeNotify);

            // 二清入账通知更新
            clearingIncomeNotify(incomeNotify);

            if (PAY_OFF.name().equals(order.getFundStatus()) || !checkIsNeedNotify(incomeNotify, order)) {
                log.info("{} not incomeNotify!", incomeNotify.getStageOrderNo());
                return;
            }

            runProcess(incomeNotify);

        } finally {
            distributedLock.unlock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
        }
    }

    protected void clearingIncomeNotify(IncomeNotify incomeNotify) {
        clearingRepayService.repayStatusAdjust(incomeNotify);
    }

    public void runProcess(IncomeNotify incomeNotify) {
        Map<String, Object> bankMap = configs.getBankProperties().get(incomeNotify.getBank());
        String bsKey = bankMap.get("offLineBskey").toString();
        JSONObject dataJson = new JSONObject();
        dataJson.put("repayBizType", TransType.INCOME.name());
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        boolean onLine = Optional.ofNullable(incomeNotify.getExt()).map(json -> {
            JSONObject jsonObject = JSONObject.parseObject(json);
            return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online")) && incomeNotify.getDeductChannel().equals(BankEnum.SYXJ.name());
        }).orElse(Boolean.TRUE);
        List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(incomeNotify, order);
        String newBizSerial = TransType.INCOME.name() + incomeNotify.getBizSerial();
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
                    .repayApplyNo(getRepayApplyNo(incomeNotify))
                    .build();
            bizFlowFactory.runBizFlow(incomeNotify.getBank(), bsKey, newBizSerial, facts, bo);
        }
    }

    private String getRepayApplyNo(IncomeNotify incomeNotify) {
        TransLogExample transLogExample = new TransLogExample();
        TransLogExample.Criteria criteria = transLogExample.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                .andBizSerialEqualTo(incomeNotify.getBizSerial())
                .andTransTypeEqualTo(TransType.REPAY.name());
        if (transLogService.getCommonSwitch()) {
            criteria.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
        }
        List<TransLog> transLogs = transLogMapper.selectByExample(transLogExample);
        if (CollectionUtils.isNotEmpty(transLogs)) {
            TransLog transLog = transLogs.get(0);
            return transLog.getSerialNo();
        }

        // 如果transLog为空，判断bizSerial是否是拼接的，截取调最后1位，根据bizSerial查询
        String lastStr = incomeNotify.getBizSerial().substring(incomeNotify.getBizSerial().lastIndexOf("-") + 1);
        if (lastStr.length() < 2) {
            TransLogExample transLogExample1 = new TransLogExample();
            TransLogExample.Criteria criteria1 = transLogExample1.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo())
                    .andBizSerialEqualTo(incomeNotify.getBizSerial().substring(0, incomeNotify.getBizSerial().lastIndexOf("-")))
                    .andTransTypeEqualTo(TransType.REPAY.name());
            if (transLogService.getCommonSwitch()) {
                criteria1.andBankEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
            }
            List<TransLog> transLogInfos = transLogMapper.selectByExample(transLogExample1);
            if (CollectionUtils.isNotEmpty(transLogInfos)) {
                TransLog transLog = transLogInfos.get(0);
                return transLog.getSerialNo();
            }
        }


        return "";
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(IncomeNotify incomeNotify, StageOrder order) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        Integer gracePeriod = fundConfigService.getGracePeriod(order.getFund(), order.getAssetId());
        incomeNotify.getNotifyPlans().forEach(notifyPlan -> {
            if (!checkIsFilter(incomeNotify, notifyPlan, order, gracePeriod)) {
                stagePlans.add(RepayReq.StagePlanBo.builder()
                        .stageOrderNo(notifyPlan.getStageOrderNo())
                        .stage(notifyPlan.getStageNo()) //期次数
                        .totalStage(order.getTotalStage()) //总期数
                        .principal(notifyPlan.getPrinciple()) //本金
                        .interest(notifyPlan.getInterest()) // 利息
                        .totalAmount(notifyPlan.getRealRepayAmount()) //还款总金额
                        .build());
            }
        });
        return stagePlans;
    }

    /**
     * 检查单期无需推送通知
     *
     * @param incomeNotify
     * @return
     */
    private boolean checkIsNeedNotify(IncomeNotify incomeNotify, StageOrder order) {
        boolean isSettle = isSettle(incomeNotify, order);

        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);

        mergeSettleAdvance(incomeNotify, stagePlans, isSettle, order);

        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);

            if (checkIsSettleAdvance(notifyPlan) && !isSettle) {
                log.info("syxjIncomeNotify-checkIsNeedNotify，orderNo:{} 当期提前还款不推送入账通知!", incomeNotify.getStageOrderNo());
                return false;
            }

           //SYXJ切换双担保后，非本息结清不推送资方
            List<Integer> principleFeePayoff = filterPriIntPayOffPlan(incomeNotify);
            if (!CollectionUtils.isNotEmpty(principleFeePayoff)) {
                log.info("syxjIncomeNotify-checkIsNeedNotify，orderNo:{} 非本息结清不推送入账通知!", incomeNotify.getStageOrderNo());
                return false;
            }

        }



        return true;
    }

    public void mergeSettleAdvance(IncomeNotify incomeNotify, List<StagePlan> stagePlans, boolean isSettle, StageOrder order) {
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(incomeNotify.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
        if (CollectionUtils.isNotEmpty(fundLendingPlan) && isSettle && stagePlans.size() != fundLendingPlan.size()) {
            fundLendingPlan.removeIf(plan -> PAY_OFF.name().equals(plan.getFundStatus()) || DateUtils.compareDate(new Date(), plan.getRepayDate()) >= 0);

            List<Integer> integerList = Lists.transform(fundLendingPlan, StagePlan::getStageNo);
            // 优先检查资方状态为lending的首期是否已经有推送资方的记录，
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoAndTransType(incomeNotify.getStageOrderNo(), Collections.min(integerList), TransType.INCOME.name());
            // 没有的话，就添加进去。线下的job已经判断订单表为结清就不会推送
            // 将所有的待还的分期的入账记录查出来，重新填充plan
            List<RepayDetailLog> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetails(incomeNotify.getStageOrderNo(), integerList);

            if (transLog == null && CollectionUtils.isNotEmpty(repayDetailLogWithBLOBs)) {
                Map<Integer, List<RepayDetailLog>> repayLogsMap = repayDetailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

                List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
                for (Map.Entry<Integer, List<RepayDetailLog>> integerListEntry : repayLogsMap.entrySet()) {
                    List<RepayDetailLog> repayDetailLogs = integerListEntry.getValue();
                    IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
                    notifyPlan.setStatus(PAY_OFF.name());
                    notifyPlan.setLeftAmount(0);
                    notifyPlan.setStageNo(integerListEntry.getKey());
                    notifyPlan.setStageOrderNo(incomeNotify.getStageOrderNo());
                    int principle = repayDetailLogs.stream().mapToInt(RepayDetailLog::getPrinciple).sum();
                    int interest = repayDetailLogs.stream().mapToInt(RepayDetailLog::getInterest).sum();
                    notifyPlan.setPrinciple(principle);
                    notifyPlan.setInterest(interest);
                    notifyPlan.setRealRepayAmount(interest + principle);
                    notifyPlan.setTotalAmount(interest + principle);
                    notifyPlans.add(notifyPlan);
                }

                incomeNotify.setNotifyPlans(notifyPlans);

            }
        }
    }

    /**
     * 过滤掉逾期，结清中存在黑暗期，多期中存在提前还款的分期
     *
     * @param incomeNotify
     * @param notifyPlan
     * @param order
     * @return
     */
    private boolean checkIsFilter(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order, Integer gracePeriod) {
        if (isMulti(incomeNotify, order)) {
            if (checkIsSettleAdvance(notifyPlan)) {
                log.info("syxjIncomeNotify-checkIsFilter，orderNo:{} 当期提前还款过滤!", incomeNotify.getStageOrderNo());
                return true;
            }
        }

        if (checkIsOverDue(notifyPlan, incomeNotify.getRepaymentDate(), gracePeriod)) {
            log.info("syxjIncomeNotify-checkIsFilter，orderNo:{} 当期已逾期过滤!", incomeNotify.getStageOrderNo());
            return true;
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

    private boolean checkIsOverDue(IncomeNotify.NotifyPlan notifyPlan, Date repaymentDate, Integer gracePeriod) {
        StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
        if (DateUtils.compareDate(new DateTime(stagePlan.getRepayDate()).plusDays(gracePeriod).toDate(), repaymentDate) < 0) {
            return true;
        }
        return false;
    }

    private boolean checkIsPartRepay(IncomeNotify incomeNotify) {
        if (incomeNotify.getNotifyPlans().size() == 1) {
            IncomeNotify.NotifyPlan notifyPlan = incomeNotify.getNotifyPlans().get(0);
            if (StagePlanStatusEnum.LENDING.toString().equals(notifyPlan.getStatus())) {
                return true;
            }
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

    /**
     * 过滤本息结清的分期
     *
     * @param incomeNotify
     * @return
     */
    private List<Integer> filterPriIntPayOffPlan(IncomeNotify incomeNotify) {
        return incomeNotify.getNotifyPlans().stream().filter(notifyPlan ->
                        (notifyPlan.getLeftPrinciple() == null || notifyPlan.getLeftPrinciple() == 0) && (notifyPlan.getLeftFee() == null || notifyPlan.getLeftFee() == 0)
                                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                                || notifyPlan.getFeeFree() > 0))
                .map(IncomeNotify.NotifyPlan::getStageNo).collect(toList());
    }
}
