package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.obtaindata.SparklingStrategyTransBo;
import cn.caijiajia.fundcore.configuration.CommonConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.AssetIdConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.RepaymentTypeEnum;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.RepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.obtaindata.SparklingStrategyService;
import cn.caijiajia.fundcore.service.fundcore.repay.check.impl.CheckCommonRepayAdvanceService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.adapter.DefaultIncomeNotifyAdapterServiceImpl;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;
import static cn.caijiajia.fundcore.enums.RepayCheckEnum.PUSH_INCOME_AFTER_MARGIN;
import static cn.caijiajia.fundcore.enums.RepayCheckEnum.REPAY_ADVANCE_HOLD;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.ASSET_ID;
import static cn.caijiajia.fundcore.service.standard.constant.StandardProcessConstant.BANK;
import static java.util.stream.Collectors.toList;
import static java.util.stream.Collectors.toMap;

/**
 * 入账通知处理
 *
 * @author liuchenglong
 * @date 2022/01/18/9:45 下午
 */
@Service
@Slf4j
@SupportBank(value = BankEnum.CZBANK, supportBanks = {BankEnum.XYXJ, BankEnum.ZYXJBANK,
        BankEnum.DXALBANK, BankEnum.FMBANK, BankEnum.SNBANK, BankEnum.SHTRUST, BankEnum.SDICTKTRUST,
        BankEnum.SNCFC, BankEnum.LANHAIBANK, BankEnum.HRBANK, BankEnum.CYCFC, BankEnum.BYXJ, BankEnum.ZBBANK,
        BankEnum.XWBANK, BankEnum.ZXBANK, BankEnum.ZXXWDBANK, BankEnum.NJBANK, BankEnum.MSFUND, BankEnum.AJTRUST,
        BankEnum.GMTRUST, BankEnum.ZYXFBANK, BankEnum.ZYXFBANKV4, BankEnum.NCBANK, BankEnum.SPDBANK, BankEnum.PACFC, BankEnum.DYBANK, BankEnum.MEIZHOUBANK,
        BankEnum.RIZHAOBANK, BankEnum.LANZHOUBANK,BankEnum.NYCFC})
public class FundStandardIncomeNotifyServiceImpl implements IncomeNotifyService {

    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private Configs configs;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    protected ClearingRepayService clearingRepayService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private CheckCommonRepayAdvanceService checkCommonRepayAdvanceService;
    @Autowired
    private FundStrandIncomeNotifyPushService fundStrandIncomeNotifyPushService;
    @Autowired
    private List<InComeNotifyAdapterService> inComeNotifyAdapterServices;
    @Autowired
    private SparklingStrategyService sparklingStrategyService;
    @Autowired
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private DefaultIncomeNotifyAdapterServiceImpl defaultIncomeNotifyAdapterService;

    @Autowired
    private CommonConfigs commonConfigs;

    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        try {
            // 如无日志打印，可删除这段service了
            log.info("入账标准化V1, 接到incomeNotify入账消息,{}", JSONObject.toJSONString(incomeNotify));
            Map<String, Map<String, String>> mqMaps = configs.getMqNoPerform();
            if (mqMaps != null && mqMaps.containsKey(incomeNotify.getBank())
                    && "false".equalsIgnoreCase(mqMaps.get(incomeNotify.getBank()).get("incomeNotify"))) {
                return;
            }

            distributedLock.lock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                return;
            }

            if (commonConfigs.getFundRepayNotChangeFundStatus().contains(incomeNotify.getBank())) {
                incomeNotify.setBizSerial(incomeNotify.getBizSerial().concat("-income"));
            }


            incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));

            // 获取sparking还款配置项
            List<String> checkItems = getCheckItems(incomeNotify);

            // 方便测试环境配置
            if (!EnvUtil.isProd() && repayConfigs.getPreRepayCheckConfig().containsKey(incomeNotify.getBank())) {
                checkItems.addAll(repayConfigs.getPreRepayCheckConfig().get(incomeNotify.getBank()));
            }

            /*  只适用本息结清推送资方
                这边会存在的问题
                客户发起1-12结清，走资方扣款失败，兜底扣多期。
                1-3期全部结清，4扣了全部本金和部分利息
                应该推送第一期全部。2-3打hold账标志
                后续客户发起4-12结清，4剩余利息做了减免，4也算结清。
                这个时候应该推2-12结清给资方。
             */
            List<Integer> principleFeePayoff = filterPriIntPayOffPlan(incomeNotify);


            // 更新 stagePlan 和 stageOrder 状态
            List<Integer> markHoldFlagStageNoList = updateStatus(incomeNotify, checkItems, principleFeePayoff);
            // 二清入账通知更新
            clearingIncomeNotify(incomeNotify);
            // 纪录入账信息
            fundStrandIncomeNotifyPushService.recordIncomeLog(incomeNotify, checkItems);

            // ========================== 移除打标hold账的分期 ==========================
            incomeNotify.getNotifyPlans().removeIf(notifyPlan -> markHoldFlagStageNoList.contains(notifyPlan.getStageNo()));


            if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                return;
            }

            StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());


            List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

            List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);

            if (StringUtils.isBlank(incomeNotify.getUid())) {
                incomeNotify.setUid(order.getUid());
            }


            // 本息结清就推送资方
            if (checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND.name())) {
                // 二次过滤
                principleFeePayoff = filterPriIntPayOffPlan(incomeNotify);

                pushPrincipalInterestPayOffToFund(incomeNotify, order, checkItems, principleFeePayoff);
                return;
            }

            // 这边过滤全部结清的分期，防止有部分入账的分期
            List<StagePlan> hbPayOffPlans = filterHbPayOffPlans(stagePlans);

            // 检验是否有未结清的分期
            boolean notifyPlanNotPayOff = calculateIsPayOffPlan(incomeNotify);

            // 资方个性化更新资方状态
            personalizedServiceFactory.updateStagePlanFundStatus(incomeNotify, order);

            // 校验无需推送，直接return
            boolean checkNoNeedPushFund = checkNoNeedPushFund(incomeNotify, stagePlans, stageNos, checkItems, order, notifyPlanNotPayOff);

            // 当入账期次资方已处理时，是否需要推送资方
            boolean checkFundStatus = checkFundStatus(incomeNotify, stagePlans, stageNos, checkItems, order);

            // 更新transLog，通过扩展接口实现
            List<InComeNotifyAdapterService> inComeNotifyAdapterServiceList = ServiceSupportUtils.getServices(inComeNotifyAdapterServices, BankEnum.valueOf(incomeNotify.getBank()));
            if (CollectionUtils.isNotEmpty(inComeNotifyAdapterServiceList)) {
                inComeNotifyAdapterServiceList.get(0).incomeNotifyRunBizFlowBefore(incomeNotify, StatusEnum.SUCCESS);
            } else if (repayConfigs.getStandardBatchDeductNotifyBanks().contains(order.getFund())) {
                InComeNotifyAdapterService analysisService = ServiceSupportUtils.getAnalysisService(inComeNotifyAdapterServices, BankEnum.valueOf(incomeNotify.getBank()), defaultIncomeNotifyAdapterService);
                analysisService.incomeNotifyRunBizFlowBefore(incomeNotify, StatusEnum.SUCCESS);
            }

            // 这边是判断资方已经代偿或者回购结清了，需要推送客户的还款信息
            if (checkFundStatus && checkItems.contains(RepayCheckEnum.DEBT_REPAY.name())) {
                debtRepaySplitRepay(incomeNotify, hbPayOffPlans, checkItems, order);
                return;
            }

            if (checkNoNeedPushFund) {
                return;
            }

            // === 这边只处理还款日之后的逾期还款。并且资方未结清 ===
            // 判断债转前，逾期多期还款推送方式。
            checkFundStatus = checkBeforeDebtMultiOverDueType(incomeNotify, hbPayOffPlans, checkItems, order, checkFundStatus);

            // 这边判断下，上面几步执行完后，还款计划是否为空
            if (checkFundStatus || CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                return;
            }
            pushIncomeNotify(incomeNotify, checkItems, order, stagePlans);

        } finally {
            distributedLock.unlock(incomeNotify.getBank() + ":repayDetail" + incomeNotify.getBizSerial());
        }
    }

    /**
     * 过滤本息结清的分期
     *
     * @param incomeNotify
     * @return
     */
    private List<Integer> filterPriIntPayOffPlan(IncomeNotify incomeNotify) {
        return incomeNotify.getNotifyPlans().stream().filter(notifyPlan ->
                        notifyPlan.getLeftPrinciple() == 0 && notifyPlan.getLeftFee() == 0
                                && (notifyPlan.getPrinciple() > 0 || notifyPlan.getFee() > 0
                                || notifyPlan.getFeeFree() > 0))
                .map(IncomeNotify.NotifyPlan::getStageNo).collect(toList());
    }

    private void pushIncomeNotify(IncomeNotify incomeNotify, List<String> checkItems, StageOrder order, List<StagePlan> stagePlans) {
        // 检查是否提前结清，是否需要将提前还当期的分期合并推送
        checkIsSettleAdvance(incomeNotify, stagePlans, checkItems, order);

        // 还款日结清的逻辑放下面的原因是：如果提前还当期后又结清，还需要判断是否在还款日发生的结清。执行对应的逻辑
        checkDueSettleSplitRepay(incomeNotify, stagePlans, checkItems, order);

        // 开始执行推送
        fundStrandIncomeNotifyPushService.pushIncomeNotify(incomeNotify, false);
    }

    private void pushPrincipalInterestPayOffToFund(IncomeNotify incomeNotify, StageOrder order, List<String> checkItems, List<Integer> principleFeePayoff) {
        if (CollectionUtils.isNotEmpty(principleFeePayoff)) {
            AtomicInteger seqNo = new AtomicInteger(0);

            List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans().stream().filter(notifyPlan -> principleFeePayoff.contains(notifyPlan.getStageNo())).collect(toList());
            // 兼容下面推送的时候，会判断当期是否结清，这边手动设置为已结清
            notifyPlans.forEach(plan -> {
                plan.setStatus(PAY_OFF.name());
                plan.setLeftAmount(0);
            });
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), principleFeePayoff);

            incomeNotify.setNotifyPlans(notifyPlans);

            if (personalizedServiceFactory.isPersonalizedHold(incomeNotify, stagePlans, checkItems)) {
                log.info("{}单独hold账逻辑，无需推送资方入账", order.getStageOrderNo());
                return;
            }

            personalizedServiceFactory.updateStagePlanFundStatus(incomeNotify, order);

            // 这边也是为了防止线下发生了逾期和非逾期一起还的时候，需要拆分推送的逻辑
            checkBeforeDebtMultiOverDueType(incomeNotify, stagePlans, checkItems, order, true);

            if (CollectionUtils.isNotEmpty(incomeNotify.getNotifyPlans()) && CollectionUtils.isNotEmpty(stagePlans)) {
                TransLog transLog = transLogService.selectTransLogByBizSerial(incomeNotify.getBizSerial());
                incomeNotify.setBizSerial(transLog == null ? incomeNotify.getBizSerial() : incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
                pushIncomeNotify(incomeNotify, checkItems, order, stagePlans);
            } else {
                log.info("{}无推送资方的分期", order.getStageOrderNo());
            }
        }

    }

    /**
     * 检查，债转前多期还款的推送方式
     * 两笔分期回购前：逾期 + 逾期一起推送
     * 一个宽限期内，一笔回购前：逾期 + 逾期推送方式
     * (逾期 + 逾期) + 正常还分开推
     *
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @param order
     */
    private boolean checkBeforeDebtMultiOverDueType(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems, StageOrder order, boolean checkFundStatus) {
        AtomicInteger seqNo = new AtomicInteger(0);
        RepayRule ruleConfig = fundConfigService.getRepayRuleConfig(order.getFund(), order.getAssetId());
        // 1.这边将本次结清的分期，客户还款日在应还日之后的并且资方状态未lending的分期过滤出来
        List<StagePlan> allOverDuePlanList = stagePlans.stream().filter(plan -> DateUtils.compareDate(plan.getHbRepaidTime(), plan.getRepayDate()) > 0 && StagePlanStatusEnum.LENDING.name().equals(plan.getFundStatus())).collect(toList());

        if (CollectionUtils.isNotEmpty(allOverDuePlanList)) {
            // 获取宽限期之后，回购之前的订单
            List<StagePlan> claimDayRepayPlan = new ArrayList<>();
            //                fundConfigService.getClaimDayRepayPlan(order.getFund(), order.getAssetId(), allOverDuePlanList, ruleConfig);
            // 2.再过滤一次，将切扣之前还款日之后的订单查出来
            List<StagePlan> overDuePlanList = fundConfigService.getGracePeriodRepayPlan(order.getFund(), order.getAssetId(), allOverDuePlanList, ruleConfig);
            if (allOverDuePlanList.size() != overDuePlanList.size()) {
                // 第一步经过第二部过滤后，剩下的就是切扣天数之后，回购之前的分期
                List<Integer> integers = overDuePlanList.stream().map(StagePlan::getStageNo).collect(toList());
                allOverDuePlanList.removeIf(v -> integers.contains(v.getStageNo()));
                claimDayRepayPlan.addAll(allOverDuePlanList);
            }

            if (!checkItems.contains(RepayCheckEnum.BEFORE_DEBT_MULTI_OVERDUE_MERGE_REPAY.name())) {
                Map<Integer, IncomeNotify.NotifyPlan> integerNotifyPlanMap = incomeNotify.getNotifyPlans().stream().collect(toMap(IncomeNotify.NotifyPlan::getStageNo, Function.identity()));
                // 切扣天数之前，还款日之后的分期不为空，就优先推送
                for (StagePlan stagePlan : overDuePlanList) {
                    IncomeNotify dueSettleNotify = copyIncomeNotify(incomeNotify, stagePlan.getStageNo().equals(stagePlan.getTotalStage()), checkItems.contains(RepayCheckEnum.IN_GRACE_NEED_REPAY_TRIAL.name()));
                    IncomeNotify.NotifyPlan notifyPlan = integerNotifyPlanMap.get(stagePlan.getStageNo());
                    dueSettleNotify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
                    dueSettleNotify.setNotifyPlans(Lists.newArrayList(notifyPlan));
                    fundStrandIncomeNotifyPushService.pushIncomeNotify(dueSettleNotify, false);
                    incomeNotify.getNotifyPlans().removeIf(plan -> plan.getStageNo().equals(stagePlan.getStageNo()));
                }

                for (StagePlan stagePlan : claimDayRepayPlan) {
                    // 这边将既有代偿又有回购模式的资方，代偿的分期不推送资方。
//                    if (!ruleConfig.getCompensatory() && ruleConfig.getRepo()) {
//                        IncomeNotify dueSettleNotify = copyIncomeNotify(incomeNotify, stagePlan.getStageNo().equals(stagePlan.getTotalStage()), checkItems.contains(RepayCheckEnum.IN_CLAIM_NEED_REPAY_TRIAL.name()));
//                        IncomeNotify.NotifyPlan notifyPlan = integerNotifyPlanMap.get(stagePlan.getStageNo());
//                        dueSettleNotify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
//                        dueSettleNotify.setNotifyPlans(Lists.newArrayList(notifyPlan));
//                        fundStrandIncomeNotifyPushService.pushIncomeNotify(dueSettleNotify, false);
//                    }
                    incomeNotify.getNotifyPlans().removeIf(plan -> plan.getStageNo().equals(stagePlan.getStageNo()));
                }
            }
        }

        // 如果上下文中已经发生宽限期之后的了。就提出剔除掉
        if (checkFundStatus && CollectionUtils.isNotEmpty(incomeNotify.getNotifyPlans())) {
            List<Integer> integers = stagePlans.stream().filter(v -> StagePlanStatusEnum.PAY_OFF.name().equals(v.getFundStatus()) || (Objects.nonNull(ruleConfig.getGracePeriod()) && fundConfigService.isMargin(v, ruleConfig.getGracePeriod(), incomeNotify.getRepaymentDate()))).map(StagePlan::getStageNo).collect(toList());
            incomeNotify.getNotifyPlans().removeIf(plan -> integers.contains(plan.getStageNo()));
            checkFundStatus = false;
        }

        return checkFundStatus;

        // 这个合并推送暂时不支持
      /*  else {
            List<Integer> integerList = stagePlans.stream().map(StagePlan::getStageNo).collect(toList());
            IncomeNotify dueSettleNotify = copyIncomeNotify(incomeNotify, Collections.max(integerList).equals(order.getTotalStage()), overdueNeedRepayTrial);
            dueSettleNotify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
            List<IncomeNotify.NotifyPlan> plans = new ArrayList<>();
            integerList.forEach(i -> plans.add(integerNotifyPlanMap.get(i)));
            dueSettleNotify.setNotifyPlans(plans);
            fundStrandIncomeNotifyPushService.pushIncomeNotify(dueSettleNotify, false);
            incomeNotify.getNotifyPlans().removeIf(plan -> integerList.contains(plan.getStageNo()));
        }*/
    }

    /**
     * 这边copy一个incomeNotify
     *
     * @param incomeNotify
     * @param isSettle
     * @return
     */
    private IncomeNotify copyIncomeNotify(IncomeNotify incomeNotify, boolean isSettle, boolean overdueNeedRepayTrial) {
        IncomeNotify dueSettleNotify = new IncomeNotify();
        BeanUtils.copyProperties(incomeNotify, dueSettleNotify);
        // 因为分开推送，首期不能是判断是结清。
        Optional.ofNullable(incomeNotify.getExt()).ifPresent(ext -> {
            JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
            jsonObject.put("settle", isSettle);
            jsonObject.put("overdueNeedRepayTrial", overdueNeedRepayTrial);
            dueSettleNotify.setExt(JSONObject.toJSONString(jsonObject));
        });
        return dueSettleNotify;
    }

    /**
     * 检查是否提前结清，是否需要将提前还当期的分期合并推送
     *
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @param order
     */
    private void checkIsSettleAdvance(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems, StageOrder order) {
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(incomeNotify.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
        // 订单的状态为结清，首期还款日在入账分期首期的还款日之前
        // 入账的分期数量不等于本地lending的总数量。并且配置项包含了合并推送
        if (checkItems.contains(RepayCheckEnum.REPAY_ADVANCE_SETTLE_ADVANCE_MERGE_REPAY.name())
                && checkOrderStatusIsPayOff(order, checkItems, stagePlans)
                && DateUtils.compareDate(incomeNotify.getRepaymentDate(), stagePlans.get(0).getRepayDate()) <= 0
                // 还要校验入账的分期总数不等于lending的分期才添加
                && stagePlans.size() != fundLendingPlan.size()) {

            // 防止上下文没有发生代偿的期次
            Integer gracePeriod = fundConfigService.getGracePeriod(order.getFund(), order.getAssetId());
            fundLendingPlan.removeIf(plan -> PAY_OFF.name().equals(plan.getFundStatus()) || fundConfigService.isMargin(plan, gracePeriod, incomeNotify.getRepaymentDate()));

            List<Integer> integerList = Lists.transform(fundLendingPlan, StagePlan::getStageNo);
            // 优先检查资方状态为lending的首期是否已经有推送资方的记录，
            TransLog transLog = transLogService.getLogByOrderNoAndStageNoAndTransType(incomeNotify.getStageOrderNo(), Collections.min(integerList), TransType.INCOME.name());
            // 没有的话，就添加进去。线下的job已经判断订单表为结清就不会推送
            if (transLog == null) {

                // 将所有的待还的分期的入账记录查出来，重新填充plan
                List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(incomeNotify.getStageOrderNo(), integerList);

                Map<Integer, List<RepayDetailLog>> repayLogsMap = repayDetailLogWithBLOBs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

                List<IncomeNotify.NotifyPlan> notifyPlans = new ArrayList<>();
                for (Map.Entry<Integer, List<RepayDetailLog>> integerListEntry : repayLogsMap.entrySet()) {
                    Integer stageNo = integerListEntry.getKey();
                    List<RepayDetailLog> repayDetailLogs = integerListEntry.getValue();
                    IncomeNotify.NotifyPlan notifyPlan = new IncomeNotify.NotifyPlan();
                    notifyPlan.setStatus(PAY_OFF.name());
                    notifyPlan.setLeftAmount(0);
                    notifyPlan.setStageNo(stageNo);
                    notifyPlan.setStageOrderNo(incomeNotify.getStageOrderNo());

                    fundStrandIncomeNotifyPushService.fillNotifyPlan(notifyPlan, repayDetailLogs);
                    notifyPlans.add(notifyPlan);
                }

                incomeNotify.setNotifyPlans(notifyPlans);

            }
        }
    }

    /**
     * 这边判断是否订单全部结清，有两个逻辑
     * 1.订单表的状态为payoff
     * <p>
     * 2.
     * 会存在1-3本息结清，hb_status为lending的，然后结清4-6，hb_status为payoff的.这个场景下订单表的状态就不是payoff。需要结合hbPreStatus判断是否订单结清
     *
     * @param order
     * @return
     */
    private boolean checkOrderStatusIsPayOff(StageOrder order, List<String> checkItems, List<StagePlan> stagePlans) {
        return PAY_OFF.name().equals(order.getHbStatus())
                || stagePlans.stream().anyMatch(plan -> plan.getStageNo().equals(order.getTotalStage()));
    }

    /**
     * 债转后逾期还款，推送资方方式
     *
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @param order
     */
    private void debtRepaySplitRepay(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems, StageOrder order) {
        AtomicInteger seqNo = new AtomicInteger(0);
        List<StagePlan> debtRepayPlan = fundConfigService.getDebtRepayPlan(order, stagePlans, incomeNotify, checkItems);
        Map<Integer, IncomeNotify.NotifyPlan> integerNotifyPlanMap = incomeNotify.getNotifyPlans().stream().collect(toMap(IncomeNotify.NotifyPlan::getStageNo, Function.identity()));
        Map<Integer, StagePlan> stagePlanMap = debtRepayPlan.stream().collect(toMap(StagePlan::getStageNo, Function.identity()));
        // todo 这边要对大兴做判断。大兴直接走下面合并的流程
        // 判断是债转后逾期多期还款，是否需要拆分推送资方
        if (!checkItems.contains(RepayCheckEnum.DEBT_REPAY_MERGE_REPAY.name()) && !"PACFC".equals(incomeNotify.getBank())) {
            for (Map.Entry<Integer, StagePlan> planEntry : stagePlanMap.entrySet()) {
                IncomeNotify.NotifyPlan notifyPlan = integerNotifyPlanMap.get(planEntry.getKey());
                StagePlan stagePlan = planEntry.getValue();
                IncomeNotify notify = copyIncomeNotify(incomeNotify, stagePlan.getStageNo().equals(stagePlan.getTotalStage()), false);
                notify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
                notify.setNotifyPlans(Lists.newArrayList(notifyPlan));
                fundStrandIncomeNotifyPushService.pushIncomeNotify(notify, true);
                incomeNotify.getNotifyPlans().removeIf(plan -> plan.getStageNo().equals(planEntry.getKey()));
            }
        } else if (!"PACFC".equals(incomeNotify.getBank())) {
            List<Integer> integerList = debtRepayPlan.stream().map(StagePlan::getStageNo).collect(toList());
            IncomeNotify dueSettleNotify = copyIncomeNotify(incomeNotify, Collections.max(integerList).equals(order.getTotalStage()), false);
            dueSettleNotify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
            List<IncomeNotify.NotifyPlan> plans = new ArrayList<>();
            integerList.forEach(i -> plans.add(integerNotifyPlanMap.get(i)));
            dueSettleNotify.setNotifyPlans(plans);
            fundStrandIncomeNotifyPushService.pushIncomeNotify(dueSettleNotify, true);
            incomeNotify.getNotifyPlans().removeIf(plan -> integerList.contains(plan.getStageNo()));
        }

        if (checkItems.contains(PUSH_INCOME_AFTER_MARGIN.name())) {
            // 配置了"代偿or回购后，推送信息流"，则会在上面的逻辑推送满足债转的还款，即只推债转，其余不推
            return;
        }

        if (CollectionUtils.isNotEmpty(incomeNotify.getNotifyPlans())) {
            List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans().stream().filter(v -> Objects.equals(v.getStatus(), PAY_OFF.name())).collect(toList());
            if (CollectionUtils.isNotEmpty(notifyPlans)) {
                List<Integer> integers = notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(toList());
                IncomeNotify notify = copyIncomeNotify(incomeNotify, Collections.max(integers).equals(order.getTotalStage()), false);
                notify.setBizSerial(incomeNotify.getBizSerial() + "_" + seqNo.getAndIncrement());
                notify.setNotifyPlans(notifyPlans);
                fundStrandIncomeNotifyPushService.pushIncomeNotify(notify, false);
            }
        }
    }

    /**
     * 这边是针对还款日提前结清的话，是否需要分两笔推的判断
     *
     * @param incomeNotify
     * @param stagePlans
     * @param checkItems
     * @param order
     */
    private void checkDueSettleSplitRepay(IncomeNotify incomeNotify, List<StagePlan> stagePlans, List<String> checkItems, StageOrder order) {
        // 判断还款日结清推送是否拆分
        if (checkItems.contains(RepayCheckEnum.DUE_SETTLE_SPLIT_REPAY.name()) && incomeNotify.getNotifyPlans().size() > 1 && StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())
                && DateUtils.compareDate(stagePlans.get(0).getHbRepaidTime() != null ? stagePlans.get(0).getHbRepaidTime() : incomeNotify.getRepaymentDate(), stagePlans.get(0).getRepayDate()) == 0) {
            StagePlan firstPlan = stagePlans.get(0);
            Map<Integer, IncomeNotify.NotifyPlan> integerNotifyPlanMap = incomeNotify.getNotifyPlans().stream().collect(toMap(IncomeNotify.NotifyPlan::getStageNo, Function.identity()));
            IncomeNotify notify = copyIncomeNotify(incomeNotify, firstPlan.getStageNo().equals(firstPlan.getTotalStage()), false);
            notify.setBizSerial(incomeNotify.getBizSerial() + "_0");
            notify.setNotifyPlans(Lists.newArrayList(integerNotifyPlanMap.get(firstPlan.getStageNo())));
            fundStrandIncomeNotifyPushService.pushIncomeNotify(notify, false);
            // 移除首期
            incomeNotify.getNotifyPlans().removeIf(plan -> firstPlan.getStageNo().equals(plan.getStageNo()));
        }
    }

    private boolean checkFundStatus(IncomeNotify incomeNotify, List<StagePlan> stagePlans,
                                    List<Integer> stageNos, List<String> checkItems, StageOrder order) {
        if (stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)) {
            log.warn("还款资方结果已处理，不推信息流：{}" + JSONObject.toJSONString(incomeNotify));
            return true;
        }
        String bank = incomeNotify.getBank();
        RepayRule repayRule = fundConfigService.getRepayRuleConfig(bank, order.getAssetId());

        // =============== 满足代偿和回购的，不推送 ==================
        // 切扣天数
        Integer gracePeriod = fundConfigService.getGracePeriod(repayRule, bank, order.getAssetId());
        if (Objects.nonNull(gracePeriod) && stagePlans.stream().anyMatch(v -> fundConfigService.isMargin(v, gracePeriod, incomeNotify.getRepaymentDate()))) {
            log.info("还款入账,代偿不推送信息流{}", JSON.toJSONString(incomeNotify));
            return true;
        }

        // 回购不推信息流
        // 回购天数
        Integer claimDay = fundConfigService.getClaimDay(repayRule, bank, order.getAssetId());
        if (Objects.nonNull(claimDay) && stagePlans.stream().anyMatch(v -> fundConfigService.isMargin(v, claimDay, incomeNotify.getRepaymentDate()))) {
            log.info("还款入账，回购不推送信息流{}", JSON.toJSONString(incomeNotify));
            return true;
        }
        return false;
    }


    private boolean checkNoNeedPushFund(IncomeNotify incomeNotify, List<StagePlan> stagePlans,
                                        List<Integer> stageNos, List<String> checkItems, StageOrder order, boolean notifyPlanNotPayOff) {
        // 校验不要推送信息流的直接返回
        TransLog transLog = transLogService.findTransLogByBizSerial(incomeNotify.getBizSerial());

        if (notifyPlanNotPayOff) {
            log.warn("入账分期计划存在没有PAY_OFF的期次，不推信息流：{}" + JSONObject.toJSONString(incomeNotify));
            return true;
        }

        // 南京银行或富民银行逾期还款需要推送资方
        if ((BankEnum.NJBANK.name().equals(order.getFund()) || BankEnum.FMBANK.name().equals(order.getFund())) && AssetIdConstant.ANY_REPAY_ASSETID_LIST.contains(order.getAssetId())
                && Objects.nonNull(transLog.getTransSerial())
                && RepaymentTypeEnum.OVERDUE_REPAY.name().equals(transLog.getSubTransType())) {
            log.warn("灵活还款逾期还款，存在translog，也需要推信息流：{}", JSONObject.toJSONString(incomeNotify));
            return false;
        }

        if (Objects.nonNull(transLog.getTransSerial())
                && !commonConfigs.getFundRepayNotChangeFundStatus().contains(order.getFund())) {
            log.warn("该入账已存在，不推信息流：{}", JSONObject.toJSONString(incomeNotify));
            return true;
        }

        // =============== 满足提前还当期，hold账的，不推送 ==================
        if (needToHold(checkItems, stagePlans)) {
            log.info("还款入账，提前还当期hold账{}", JSON.toJSONString(incomeNotify));
            return true;
        }

        // ============== 个性化hold账，不推送 ====================
        if (personalizedServiceFactory.isPersonalizedHold(incomeNotify, stagePlans, checkItems)) {
            log.info("还款入账，个性化hold账:{}", JSON.toJSONString(incomeNotify));
            return true;
        }

        return false;
    }

    private boolean calculateIsPayOffPlan(IncomeNotify incomeNotify) {
        return incomeNotify.getNotifyPlans().stream()
                .anyMatch(notifyPlan -> notifyPlan.getLeftAmount() > 0
                        || !Objects.equals(notifyPlan.getStatus(), PAY_OFF.name()));
    }

    protected void clearingIncomeNotify(IncomeNotify incomeNotify) {
        clearingRepayService.repayStatusAdjust(incomeNotify);
    }


    /***
     * 修改stagePlan 和 stageOrder 状态数据
     *
     * @param incomeNotify 入账信息
     */
    public List<Integer> updateStatus(IncomeNotify incomeNotify, List<String> checkItems, List<Integer> principleFeePayoff) {
        List<Integer> markHoldFlagStageNoList = new ArrayList<>();

        StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());

        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        if (CollectionUtils.isEmpty(notifyPlans)) {
            return markHoldFlagStageNoList;
        }
        List<Integer> stageNos = notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        Map<Integer, StagePlan> stagePlanMap = getStagePlanMap(incomeNotify.getStageOrderNo(), stageNos);

        Map<Integer, IncomeNotify.NotifyPlan> notifyPlanMap = notifyPlans.stream().collect(toMap(IncomeNotify.NotifyPlan::getStageNo, Function.identity()));
        // 那总期数的最后一期
        IncomeNotify.NotifyPlan lastNotifyPlan = notifyPlanMap.get(order.getTotalStage());

        // ========================== 1.更新分期 ==========================
        //入账不包含最后一期或者最后一期没有结清
        boolean notContainsLastOrLastLending = lastNotifyPlan == null || StagePlanStatus.LENDING.toString().equals(lastNotifyPlan.getStatus());
        boolean needHoldPlan = checkItems.contains(REPAY_ADVANCE_HOLD.name());
        for (IncomeNotify.NotifyPlan stagePlanBo : notifyPlans) {
            // 入账对应数据库中的stagePlan
            StagePlan stagePlan = stagePlanMap.get(stagePlanBo.getStageNo());
            StagePlan updatePlan = new StagePlan();

            if (Objects.isNull(stagePlan)) {
                continue;
            }

            updatePlan.setId(stagePlan.getId());
            // 提前还当期需hold账，本息结清，并且当期有剩余其他费用未还
            if (needHoldPlan && checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND.name())
                    && principleFeePayoff.contains(stagePlanBo.getStageNo())
                    && !principleFeePayoff.contains(order.getTotalStage())
                    && incomeNotify.getRepaymentDate().before(stagePlan.getRepayDate())
                    && !Objects.equals(stagePlanBo.getStatus(), PAY_OFF.name())) {
                log.info("资方:{},订单号:{},分期:{},本息结清，需hold账", incomeNotify.getBank(), incomeNotify.getStageOrderNo(), stagePlanBo.getStageNo());
                updatePlan.setHbPreStatus(RepayCheckEnum.PRINCIPAL_INTEREST_ADVANCE.name());
                stagePlanService.updateStagePlanSelective(updatePlan);
                markHoldFlagStageNoList.add(stagePlan.getStageNo());
                continue;
            }

            if (Objects.equals(stagePlan.getHbStatus(), PAY_OFF.name())
                    || stagePlanBo.getLeftAmount() > 0
                    || !Objects.equals(stagePlanBo.getStatus(), PAY_OFF.name())) {
                // 存在剩余金额或者未PAY_OFF，跳过
                continue;
            }
            updatePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
            updatePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
            //排除入账不包含最后一起或者最后一期没有结清，并且还款时间在还款日之前的多期还款需要打hold账标志
            if (needHoldPlan && notContainsLastOrLastLending
                    && incomeNotify.getRepaymentDate().before(stagePlan.getRepayDate())) {
                //提前还款，打标后续job推送
                updatePlan.setHbPreStatus(RepayCheckEnum.REPAY_ADVANCE.name());
                markHoldFlagStageNoList.add(stagePlan.getStageNo());
            }
            stagePlanService.updateStagePlanSelective(updatePlan);
        }

        // ========================== 2.更新订单 ==========================

        List<Integer> allStageNos = IntStream.range(1, order.getTotalStage() + 1)
                .boxed().collect(toList());

        IntSummaryStatistics intSummaryStatistics = stageNos.stream().mapToInt(Integer::intValue).summaryStatistics();
        int minStageNo = intSummaryStatistics.getMin();

        if (!Objects.equals(order.getHbStatus(), PAY_OFF.name()) && stagePlanService.isStagePlanHbPayOff(order.getStageOrderNo(), allStageNos)) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            StagePlan updatePlan = new StagePlan();
            updatePlan.setIsSettleUpStart("settle start");
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, order.getStageOrderNo(), minStageNo);
        }

        return markHoldFlagStageNoList;
    }

    private Map<Integer, StagePlan> getStagePlanMap(String stageOrderNo, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stageNos);
        if (CollectionUtils.isEmpty(stagePlans)) {
            return new HashMap<>(16);
        }
        return stagePlans.stream().collect(Collectors.toMap(StagePlan::getStageNo, Function.identity()));
    }

    private List<String> getCheckItems(IncomeNotify incomeNotify) {
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        // 数据输入项，与远程决策有关
        Map<String, Object> factsMap = new HashMap<>(8);
        factsMap.put(BANK, incomeNotify.getBank());
        factsMap.put(ASSET_ID, stageOrder.getAssetId());
        SparklingStrategyOutBo sparklingStrategyOutBo = sparklingStrategyService.obtainSparklingStrategy(
                SparklingStrategyTransBo.build().
                        setBank(incomeNotify.getBank())
                        .setBizSupport(BizSupportEnum.REPAY)
                        .setFacts(factsMap));
        // 获取授信检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList = Optional.ofNullable(sparklingStrategyOutBo)
                .map(SparklingStrategyOutBo::getRepayCheckItems)
                .orElse(null);
        // 获取预还款的检查项
        return CollectionUtils.isEmpty(repayCheckItemList) ? new ArrayList<>() :
                repayCheckItemList.stream()
                        .filter(SparklingStrategyOutBo.RepayCheckItem::isEnableCheck)
                        .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                        .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                        .collect(Collectors.toList());
    }

    private boolean needToHold(List<String> checkItems, List<StagePlan> stagePlans) {
        // 提前还当期，且需要hold账
        return repayAdvanceInCurrentPeriod(stagePlans, checkItems)
                && checkItems.contains(REPAY_ADVANCE_HOLD.name());
    }

    private boolean repayAdvanceInCurrentPeriod(List<StagePlan> stagePlans, List<String> checkItems) {
        if (stagePlans.size() == 1 && stagePlanService.isRepayAdvance(stagePlans.get(0), stagePlans.get(0).getFund())) {
            // 最后一期提前还款当做结清
            return !checkCommonRepayAdvanceService.islastStage(stagePlans)
                    || !checkItems.contains(RepayCheckEnum.LAST_STAGE_REPAY_ADVANCE.toString());
        }
        return false;
    }

    private List<StagePlan> filterHbPayOffPlans(List<StagePlan> stagePlans) {
        return stagePlans.stream().filter(p -> StagePlanStatusEnum.PAY_OFF.name().equals(p.getHbStatus())).collect(toList());
    }

}
