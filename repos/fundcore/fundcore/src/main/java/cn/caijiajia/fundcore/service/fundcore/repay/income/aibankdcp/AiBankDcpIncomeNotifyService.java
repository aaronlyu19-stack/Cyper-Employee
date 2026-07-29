package cn.caijiajia.fundcore.service.fundcore.repay.income.aibankdcp;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.resp.IncomeNotifyDetailResp;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.repay.SubTransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.common.impl.AibankdcpOperatorDataBaseService;
import cn.caijiajia.fundcore.service.fundcore.income.PreCheckIncomeNotifyService;
import cn.caijiajia.fundcore.service.fundcore.refund.AibankdcpRefundService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.IncomeNotifyService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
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

/**
 * 百信DCP退货流程处理
 */
@Slf4j
@Service
@SupportBank(value = BankEnum.AIBANKDCP)
public class AiBankDcpIncomeNotifyService extends AibankdcpRefundService implements IncomeNotifyService {
    @Resource
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;

    @Resource
    private TransLogService transLogService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private PreCheckIncomeNotifyService preCheckIncomeNotifyService;

    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;

    @Autowired
    private RepayDetailLogService repayDetailLogService;

    @Autowired
    protected ClearingRepayService clearingRepayService;

    @Autowired
    private Configs configs;

    @Autowired
    private AibankdcpOperatorDataBaseService operatorDataBaseService;
    private static final String AFTER_LOAN = "AFTER_LOAN";

    private static final String REPAY_DETAIL = ":repayDetail:";

    private static final String DCP_FULL = "DCP_FULL";

    private static final String SEPARATOR = "-";


    /**
     * 1.check检查，提前结清或传期数已还款，不在处理；
     * 2.记录退货信息、入账信息，更新相应表;
     * 3.抽出需推送的还款数据，走还款流程（部分退货，部分还款不推送）；
     * 注意：当期结清需要拆两笔推送，在还款流程处理；
     */
    @Override
    public void incomeNotify(IncomeNotify incomeNotify) {
        log.info("{}接到incomeNotify入账消息,{}", incomeNotify.getBank(), JSON.toJSONString(incomeNotify));
        JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
        jsonObject.put("multiShare", false);
        incomeNotify.setExt(JSON.toJSONString(jsonObject));
        // 是否已处理 或者在处理中
        if (preCheckIncomeNotifyService.checkInfoFinished(incomeNotify)) {
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            TransLogExample transLogExample = new TransLogExample();
            transLogExample.createCriteria().andStageOrderNoEqualTo(incomeNotify.getStageOrderNo());
            List<TransLog> transLogs = transLogService.selectTransLogsWithBlobs(transLogExample);
            boolean isRefunded = transLogs.stream().anyMatch(
                    transLog -> (TransType.REFUND.name().equals(transLog.getTransType()) || SubTransType.REFUND.name().equals(transLog.getSubTransType()))
                            && StatusEnum.SUCCESS.name().equals(transLog.getResult()));
            if (isRefunded) {
                recordIncomeNotify(incomeNotify, stageOrder);
            }
            log.info("已接收到入账信息，无需再次处理={}", JSON.toJSONString(incomeNotify.getNotifyPlans()));
            return;
        }
        if (preCheckIncomeNotifyService.checkIsProcessing(incomeNotify)) {
            log.info("已接收到入账信息，无需再次处理={}", JSON.toJSONString(incomeNotify.getNotifyPlans()));
            return;
        }
        // 是否退货
        if (isRefund(incomeNotify)) {
            refund(incomeNotify);
            return;
        }

        // 判断是否是灰度内
        JSONObject extJSONObject = JSON.parseObject(incomeNotify.getExt());
        boolean dcpGrayScale = operatorDataBaseService.isDCPGrayScale(incomeNotify.getBank(), extJSONObject);
        Map<String, List<String>> bankAssetIdList = configs.getBankAssetidList();
        boolean isFull = bankAssetIdList.containsKey(DCP_FULL) && bankAssetIdList.get(DCP_FULL).contains(incomeNotify.getBank());
        if (dcpGrayScale || isFull) {
            dcpIncomeNotifyNew(incomeNotify);
        } else {
            dcpIncomeNotifyOld(incomeNotify);
        }
    }

    private boolean repayToBankImmediately(IncomeNotify incomeNotify, int totalStage) {
        //结清
        if (isSettleUp(incomeNotify, totalStage)) {
            return true;
        }
        //包含逾期，正常还款
        List<Integer> stages = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = this.stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stages);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            return stagePlans.stream().anyMatch(x -> x.getFundStatus().equals(StagePlanStatus.LENDING.name())
                    && DateUtils.compareDate(incomeNotify.getRepaymentDate(), x.getRepayDate()) >= 0);
        }
        return false;
    }

    private boolean repayToBankImmediatelyNew(IncomeNotify incomeNotify, boolean settleUp) {
        //结清
        if (settleUp) {
            return true;
        }
        List<Integer> needRemoveStageNos = new ArrayList<>();
        // 未结清 多期还款 或者 未来期次 还款 hold账
        for (IncomeNotify.NotifyPlan notifyPlan : incomeNotify.getNotifyPlans()) {
            StagePlan plan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
            List<RepayDetailLogWithBLOBs> currentDetailLogs = repayDetailLogService.queryRepayDetailsWithBLOBS(notifyPlan.getStageOrderNo(), Arrays.asList(notifyPlan.getStageNo()), incomeNotify.getBizSerial());
            // 跨期还款 直接打hold标
            if (preCheckIncomeNotifyService.checkIsTemporalRepayAdvance(plan, incomeNotify)) {
                RepayDetailLogWithBLOBs currentDetailLog = currentDetailLogs.get(0);
                currentDetailLog.setRsvTxt1(IncomeNotifyDetailResp.IncomeStatus.HOLD.name());
                repayDetailLogService.updateDetailLogByBizSerialAndStageNoAndOrderNo(currentDetailLog, incomeNotify.getBizSerial(), notifyPlan.getStageNo(), notifyPlan.getStageOrderNo());
                needRemoveStageNos.add(notifyPlan.getStageNo());
                continue;
            }
            // 多次的部分还款 需要hold账 需校验金额
            if (preCheckIncomeNotifyService.checkIsPartNotifyPlan(incomeNotify, notifyPlan)) {
                needRemoveStageNos.add(notifyPlan.getStageNo());
            }
        }
        // 过滤需要hold账的
        incomeNotify.setNotifyPlans(Lists.newArrayList(incomeNotify.getNotifyPlans().stream()
                .filter(notifyPlan -> !needRemoveStageNos.contains(notifyPlan.getStageNo())).collect(Collectors.toList())));
        if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
            log.info("过滤后无需要推送的数据");
            return false;
        }
        //包含逾期，正常还款、提前还当期 不包含跨期还款
        List<Integer> stages = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = this.stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stages);
        if (CollectionUtils.isNotEmpty(stagePlans)) {
            return stagePlans.stream().anyMatch(x -> x.getFundStatus().equals(StagePlanStatus.LENDING.name()));
        }
        return false;
    }

    private List<StagePlan> recordTransLogInfo(IncomeNotify incomeNotify, int totalStage) {

        //结清
        List<StagePlan> unRepayList = null;
        if (isSettleUp(incomeNotify, totalStage)) {
            unRepayList = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());

            unRepayList = unRepayList.stream()
                    .filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus())
                            && StagePlanStatus.PAY_OFF.name().equals(x.getHbStatus()))
                    .sorted(Comparator.comparing(StagePlan::getStageNo))
                    .collect(Collectors.toList());
        } else {//非结清
            List<Integer> stages = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

            unRepayList = this.stagePlanService.getStagePlansWithBlobs(incomeNotify.getStageOrderNo(), stages).stream()
                    .filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus())
                            && StagePlanStatus.PAY_OFF.name().equals(x.getHbStatus()))
                    .sorted(Comparator.comparing(StagePlan::getStageNo))
                    .collect(Collectors.toList());
            unRepayList = filterMultipleStage(unRepayList, incomeNotify);
        }
        //过滤处理中数据
        unRepayList = unRepayList.stream().filter(x -> !checkIsProcessing(x)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(unRepayList)) {
            log.info("本次请求过滤后无待还订单，stageOrderNo:{},", incomeNotify.getStageOrderNo());
            return Collections.emptyList();
        }

        TransLog transLog = buildTransLog(incomeNotify, TransType.INCOME.name(), unRepayList.get(0).getStageNo(), unRepayList.get(unRepayList.size() - 1).getStageNo(), StatusEnum.UNKNOWN.name(), incomeNotify.getRepaymentDate());
        transLogService.insertTransLog(transLog);
        return unRepayList;
    }

    /**
     * 过滤正常还多期订单
     *
     * @param unRepayList
     * @param incomeNotify
     * @return
     */
    private List<StagePlan> filterMultipleStage(List<StagePlan> unRepayList, IncomeNotify incomeNotify) {
        List<StagePlan> stagePlanList = new ArrayList<>();
        List<StagePlan> collect = new ArrayList<>();
        if (CollectionUtils.isEmpty(unRepayList)) {
            return stagePlanList;
        }
        StagePlan minPlan = unRepayList.get(0);
        collect.add(minPlan);
        // 是否还款日结清 只留下还款日那一期
        if (stagePlanService.isDueRepay(collect)) {
            Integer minStageNo = minPlan.getStageNo();
            incomeNotify.setNotifyPlans(incomeNotify.getNotifyPlans().stream()
                    .filter(stagePlan -> Objects.equals(stagePlan.getStageNo(), minStageNo)).collect(Collectors.toList()));
            stagePlanList.add(minPlan);
        }
        return CollectionUtils.isNotEmpty(stagePlanList) ? stagePlanList : unRepayList;
    }

    private List<StagePlan> recordTransLogInfoNew(IncomeNotify incomeNotify, boolean isSettle) {

        //结清
        List<StagePlan> unRepayList = null;
        if (isSettle) {
            unRepayList = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());

            unRepayList = unRepayList.stream()
                    .filter(x -> (StagePlanStatus.LENDING.name().equals(x.getFundStatus())
                            && StagePlanStatus.LENDING.name().equals(x.getHbStatus())) ||
                            (StagePlanStatus.LENDING.name().equals(x.getFundStatus())
                                    && StagePlanStatus.PAY_OFF.name().equals(x.getHbStatus())))
                    .sorted(Comparator.comparing(StagePlan::getStageNo))
                    .collect(Collectors.toList());
        } else {
            //非结清
            List<Integer> stages = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());

            unRepayList = this.stagePlanService.getStagePlansWithBlobs(incomeNotify.getStageOrderNo(), stages).stream()
                    .filter(x -> StagePlanStatus.LENDING.name().equals(x.getFundStatus())
                            && StagePlanStatus.LENDING.name().equals(x.getHbStatus()))
                    .sorted(Comparator.comparing(StagePlan::getStageNo))
                    .collect(Collectors.toList());
        }

        //过滤处理中数据
        unRepayList = unRepayList.stream().filter(x -> !checkIsProcessing(x)).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(unRepayList)) {
            log.info("本次请求过滤后无待还订单，stageOrderNo:{},", incomeNotify.getStageOrderNo());
            return Collections.emptyList();
        }

        TransLog transLog = buildTransLog(incomeNotify, TransType.INCOME.name(), unRepayList.get(0).getStageNo(), unRepayList.get(unRepayList.size() - 1).getStageNo(), StatusEnum.UNKNOWN.name(), incomeNotify.getRepaymentDate());
        transLogService.insertTransLog(transLog);
        return unRepayList;
    }


    private boolean isSettleUp(IncomeNotify incomeNotify, int totalStage) {
        if (isLoanCoreSettleUp(incomeNotify)) {
            return true;
        }
        Integer maxStage = Optional.ofNullable(incomeNotify.getNotifyPlans().stream()
                .max(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo)).get().getStageNo()).orElse(0);
        IncomeNotify.NotifyPlan maxNotifyPlan = incomeNotify.getNotifyPlans().stream()
                .filter(notifyPlan -> Objects.equals(notifyPlan.getStageNo(), maxStage)).findFirst().get();
        return totalStage == maxStage && StagePlanStatus.PAY_OFF.name().equals(maxNotifyPlan.getStatus());
    }

    private void recordOrderInfo(IncomeNotify incomeNotify) {
        List<StagePlan> stagePlans = null;
        //如果核心订单状态已结清，则更新全部期数
        if (isLoanCoreSettleUp(incomeNotify)) {
            stagePlans = this.stagePlanService.getStagePlanByStageOrderNo(incomeNotify.getStageOrderNo());
        } else {
            // 过滤部分还款分期
            stagePlans = this.stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(),
                    incomeNotify.getNotifyPlans().stream().filter(notifyplan -> StagePlanStatus.PAY_OFF.name().equalsIgnoreCase(notifyplan.getStatus()))
                            .map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()));

        }
        //更新还款计划，只更新已结清期数
        stagePlans.stream().filter(x -> StagePlanStatus.LENDING.name().equals(x.getHbStatus()))
                .forEach(x -> updateStagePlanHbPayOff(x.getStageOrderNo(), x.getStageNo(), incomeNotify.getRepaymentDate(), true));
    }

    private boolean isLoanCoreSettleUp(IncomeNotify incomeNotify) {
        if (StringUtils.isNotBlank(incomeNotify.getExt())) {
            JSONObject ext = JSON.parseObject(incomeNotify.getExt());
            if (StagePlanStatus.PAY_OFF.name().equals(ext.getString("orderStatus"))) {
                return true;
            }
        }
        return false;
    }

    public void recordIncomeNotify(IncomeNotify incomeNotify, StageOrder stageOrder) {
        //更新LoanIncomeInfoLog
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = getLoanIncomeInfos(incomeNotify, stageOrder);
        for (LoanIncomeInfoLog loanIncomeInfoLog : loanIncomeInfoLogs) {
            loanIncomeInfoService.insertSelective(loanIncomeInfoLog);
        }

        //更新repayDetailItem
        List<RepayDetailLogWithBLOBs> repayDetailLogs = getRepayDetailLogs(incomeNotify, stageOrder);
        for (RepayDetailLogWithBLOBs repayDetailLog : repayDetailLogs) {
            repayDetailLogService.insertSelective(repayDetailLog);
        }
    }

    private List<RepayDetailLogWithBLOBs> getRepayDetailLogs(IncomeNotify incomeNotify, StageOrder stageOrder) {
        List<RepayDetailLogWithBLOBs> repayDetailLogs = Lists.newArrayList();
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            List<RepayDetailLog> detailLogs = repayDetailLogService.queryDetailByOrderNoAndStageAndSerial(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo(), incomeNotify.getBizSerial());
            if (CollectionUtils.isEmpty(detailLogs)) {
                repayDetailLogs.add(buildRepayDetailLog(incomeNotify.getBizSerial(), notifyPlan, stageOrder));
            }
        }
        return repayDetailLogs;
    }

    private List<LoanIncomeInfoLog> getLoanIncomeInfos(IncomeNotify incomeNotify, StageOrder stageOrder) {
        List<LoanIncomeInfoLog> loanIncomeInfoLogs = Lists.newArrayList();
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            LoanIncomeInfoLog infoLog = loanIncomeInfoService.queryIncomeInfoByOrderNoAndStageNoAndBizSerial(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo(), incomeNotify.getBizSerial());
            if (infoLog == null) {
                loanIncomeInfoLogs.add(buildIncomeLog(incomeNotify, notifyPlan, stageOrder));
            }
        }
        return loanIncomeInfoLogs;
    }


    public RepayDetailLogWithBLOBs buildRepayDetailLog(String bizSerail, IncomeNotify.NotifyPlan notifyPlan, StageOrder stageOrder) {
        RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
        log.setIncomeSerial(bizSerail);
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setStageNo(notifyPlan.getStageNo());
        log.setStagePlanNo(notifyPlan.getStageOrderNo());
        log.setRepayAmount(notifyPlan.getRealRepayAmount());
        log.setRealRepayAmount(notifyPlan.getRealRepayAmount());
        log.setPrinciple(notifyPlan.getPrinciple());
        log.setInterest(notifyPlan.getFee());
        log.setFee(notifyPlan.getInterest());
        log.setWarrantyFee(notifyPlan.getWarrantyFee());
        log.setLateFee(notifyPlan.getLateFee());
        log.setMerchantFee(notifyPlan.getMerchantFee());
        log.setPrepaymentFee(notifyPlan.getPrepaymentFee());
        log.setFund(stageOrder.getFund());
        log.setAssetId(stageOrder.getAssetId());
        return log;
    }

    private LoanIncomeInfoLog buildIncomeLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder stageOrder) {
        LoanIncomeInfoLog log = new LoanIncomeInfoLog();
        log.setAmount(notifyPlan.getRealRepayAmount());
        log.setBizSeiral(incomeNotify.getBizSerial());
        log.setStage(notifyPlan.getStageNo());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setBank(incomeNotify.getBank());
        log.setDeductChannel(incomeNotify.getDeductChannel());
        log.setBankAmount(incomeNotify.getBankAmount());
        log.setShuheAmount(incomeNotify.getShuheAmount());
        log.setMerchSerial(incomeNotify.getBizSerial().substring(0, incomeNotify.getBizSerial().lastIndexOf("-")));
        log.setAssetId(stageOrder.getAssetId());
        return log;
    }

    /**
     * 当前订单是否被回购
     *
     * @param stageOrderNo 订单号
     * @param stageNos     期数
     * @return true：回购
     */
    private boolean isCurrentStageOrderBuyBack(String stageOrderNo, List<Integer> stageNos) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(stageOrderNo, stageNos);
        // 1.已进行还款对账，那么还款对账打标后分期状态的isMargin字段的值为1，表明该笔订单已经被回购
        long marginCount = stagePlans.stream()
                .filter(stagePlan -> stagePlan.getIsMargin() != null && stagePlan.getIsMargin())
                .count();
        if (marginCount >= 1) {
            return true;
        }

        // 2.未进行还款对账，那么就判断当前订单未还分期中,最小的待还分期的repayDate+回购日是否在当前时间之前
        Integer buyBackDay = repayConfigs.getBuyBackPeriod().get(DbKeyThreadlocalStore.getBankThreadLocal());
        buyBackDay = buyBackDay == null ? 50 : buyBackDay;
        List<StagePlan> allStagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrderNo);
        StagePlan firstStagePlan = allStagePlans.stream()
                .filter(stagePlan -> StagePlanStatusEnum.LENDING.name().equals(stagePlan.getFundStatus()))
                .min(Comparator.comparing(StagePlan::getStageNo))
                .orElse(null);
        if (Optional.ofNullable(firstStagePlan).isPresent()) {
            Date repayDate = firstStagePlan.getRepayDate();
            return new DateTime().isAfter(new DateTime(repayDate).plusDays(buyBackDay));
        }
        return false;
    }


    private void dcpIncomeNotifyNew(IncomeNotify incomeNotify) {
        distributedLock.lock(incomeNotify.getBank() + REPAY_DETAIL + incomeNotify.getBizSerial() + SEPARATOR + incomeNotify.getStageOrderNo());
        try {
            // 条件 ：
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
            String accountingStage = incomeNotify.getAccountingStage();
            List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
            // 第二次 进来 核心已入账  只更新 hb_status (部分还款 核心入账 需要剔除 不更新状态)
            if ((StringUtils.isEmpty(accountingStage) || AFTER_LOAN.equals(accountingStage))) {
                log.warn("核心已入账,对资已处理,不推信息流，只改hb状态：{}", JSON.toJSONString(incomeNotify));
                //更新还款计划表
                recordOrderInfo(incomeNotify);
                // 二清入账通知更新
                clearingRepayService.repayStatusAdjust(incomeNotify);
                // 存量部分还款的数据 仍需推送
                if (!stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)
                        || !preCheckIncomeNotifyService.checkIsFundSettle(incomeNotify, stageOrder)) {
                    // 第一次已记录 第二次不记录
                    // 校验推送数据
                    if (isCurrentStageOrderBuyBack(incomeNotify.getStageOrderNo(), incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()))) {
                        log.info("该笔订单已满足回购条件，不再推送资方，{},", JSON.toJSONString(incomeNotify));
                        return;
                    }
                    if (isPartRepay(incomeNotify)) {
                        log.info("该笔订单是部分还款，不推送资方，{},", JSON.toJSONString(incomeNotify));
                        return;
                    }
                    checkAndPushIncome(incomeNotify, stageOrder);
                }
                return;
            }
            // 第一次 进来 记录入账信息
            recordIncomeNotify(incomeNotify, stageOrder);
            // 校验还款
            if (!preCheckIncomeNotifyService.preCheck(incomeNotify)) {
                return;
            }
            boolean isSettle = preCheckIncomeNotifyService.isSettleUpBeforeLoan(incomeNotify, stageOrder.getTotalStage());
            if (repayToBankImmediatelyNew(incomeNotify, isSettle)) {
                //记录需要立即推送还款信息给资方的数据，包括结清，正常还款，提前还当期，逾期还款 （校验是否要合并推送）
                List<StagePlan> stagePlans = recordTransLogInfoNew(incomeNotify, isSettle);
                JSONObject dataJson = new JSONObject();
                dataJson.put("accountingStage", accountingStage);
                createRepayBizFlowTask(incomeNotify.getBank(), stagePlans, stageOrder, incomeNotify.getBizSerial() + SEPARATOR + incomeNotify.getStageOrderNo(), isSettleUp(incomeNotify, stageOrder.getTotalStage()), dataJson);
            }

        } finally {
            distributedLock.unlock(incomeNotify.getBank() + REPAY_DETAIL + incomeNotify.getBizSerial() + SEPARATOR + incomeNotify.getStageOrderNo());
        }
    }

    private void dcpIncomeNotifyOld(IncomeNotify incomeNotify) {
        distributedLock.lock(incomeNotify.getBank() + REPAY_DETAIL + incomeNotify.getBizSerial());
        try {
            if (isPartRepay(incomeNotify)) {
                log.info("本次请求属于部分还款，aibankdcp不支持部分还款，{}", JSON.toJSONString(incomeNotify));
                return;
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());

            List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
            //更新还款计划表
            recordOrderInfo(incomeNotify);
            //更新入账信息
            recordIncomeNotify(incomeNotify, stageOrder);
            // 二清入账通知更新
            clearingRepayService.repayStatusAdjust(incomeNotify);

            //是否回购
            if (isCurrentStageOrderBuyBack(incomeNotify.getStageOrderNo(), incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()))) {
                log.info("该笔订单已满足回购条件，不再推送资方，{},", JSON.toJSONString(incomeNotify));
                return;
            }
            if (stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)) {
                log.warn("还款资方结果已处理，不推信息流：{}", JSON.toJSONString(incomeNotify));
                return;
            }
            checkAndPushIncome(incomeNotify, stageOrder);

        } catch (Exception e) {
            log.warn("批量入账处理异常，req:{},", JSON.toJSONString(incomeNotify), e);
        } finally {
            distributedLock.unlock(incomeNotify.getBank() + REPAY_DETAIL + incomeNotify.getBizSerial());
        }
    }

    /**
     * 还款列表中可能存在既有结清的分期，也有未结清的分期，需要按期处理,在此不处理
     */
    public boolean isPartRepay(IncomeNotify incomeNotify) {
        return incomeNotify.getNotifyPlans().size() == 1
                && (!StagePlanStatus.PAY_OFF.name().equalsIgnoreCase(incomeNotify.getNotifyPlans().get(0).getStatus()));
    }

    /**
     * 过滤需要推送的数据 创建业务流推送
     *
     * @param incomeNotify
     * @param stageOrder
     */
    public void checkAndPushIncome(IncomeNotify incomeNotify, StageOrder stageOrder) {
        if (repayToBankImmediately(incomeNotify, stageOrder.getTotalStage())) {

            //记录需要立即推送还款信息给资方的数据，包括结清，正常还款，逾期还款
            List<StagePlan> stagePlans = recordTransLogInfo(incomeNotify, stageOrder.getTotalStage());

            if (CollectionUtils.isEmpty(stagePlans)) {
                return;
            }
            createRepayBizFlowTask(incomeNotify.getBank(), stagePlans, stageOrder, incomeNotify.getBizSerial(), isSettleUp(incomeNotify, stageOrder.getTotalStage()), null);
        }
    }

}
