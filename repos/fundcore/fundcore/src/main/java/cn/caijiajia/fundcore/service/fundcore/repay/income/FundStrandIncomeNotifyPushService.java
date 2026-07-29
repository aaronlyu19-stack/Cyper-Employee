package cn.caijiajia.fundcore.service.fundcore.repay.income;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.*;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.income.detail.IRepayDetailLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.personalized.IncomeNotifyPersonalizedServiceFactory;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.IntegerMathUtil;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.OFFLINE;
import static cn.caijiajia.bankgateway.common.constant.RepayTypeEnum.ONLINE;
import static cn.caijiajia.bankgateway.common.constant.StageOrderStatus.PAY_OFF;

/**
 * 入账通知推送
 *
 * @author liuchenglong
 * @date 2022/01/19/11:58 上午
 */
@Slf4j
@Service
public class FundStrandIncomeNotifyPushService {

    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private List<IRepayDetailLogService> repayDetailLogServices;

    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Autowired
    private LoanIncomeInfoService loanIncomeInfoService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    IncomeNotifyCommonMethodsService commonMethodsService;
    @Autowired
    private IncomeNotifyPersonalizedServiceFactory personalizedServiceFactory;
    @Autowired
    private StandardGrayChecker standardGrayChecker;


    /**
     * incomeNotify 入参，结清标识key值
     */
    private static final String SETTLE = "settle";

    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";
    private static final String DEBT_INCOME_NOTIFY_TEMPLATE = "%s.DEBT.REPAY.INCOME.NOTIFY";


    @Transactional(rollbackFor = Exception.class)
    public void pushIncomeNotify(IncomeNotify incomeNotify, boolean isDebtRepay) {
        // 优先判断业务流是否存在
        if (repayConfigs.getRepayBizkey().containsKey(String.format(INCOME_NOTIFY_TEMPLATE, incomeNotify.getBank()))) {
            incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
            insertTransLog(incomeNotify, isDebtRepay);
            runProcess(incomeNotify, isDebtRepay);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordIncomeLog(IncomeNotify incomeNotify, List<String> checkItems) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<LoanIncomeInfoLog> infoLogList =
                loanIncomeInfoService.queryIncomeLogsByOrderNoAndStageInAndBizSerialOrderByIdDesc(order.getStageOrderNo(),
                        stageNos, incomeNotify.getBizSerial());
        Map<Integer, LoanIncomeInfoLog> infoLogMap =
                infoLogList.stream().collect(Collectors.toMap(LoanIncomeInfoLog::getStage, Function.identity()));
        List<RepayDetailLog> repayDetailLogs =
                repayDetailLogService.queryDetailByOrderNoAndStagesAndSerial(order.getStageOrderNo(), stageNos, incomeNotify.getBizSerial());
        Map<Integer, RepayDetailLog> repayDetailLogMap = repayDetailLogs.stream().collect(Collectors.toMap(RepayDetailLog::getStageNo, Function.identity()));

        List<RepayDetailLog> repayLogs =
                repayDetailLogService.queryRepayDetails(order.getStageOrderNo(), stageNos);
        Map<Integer, List<RepayDetailLog>> repayLogsMap = repayLogs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));


        List<LoanIncomeInfoLog> loanIncomeInfoLogs = Lists.newArrayList();
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<RepayDetailLogWithBLOBs> repayDetailLogList = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            if (!infoLogMap.containsKey(notifyPlan.getStageNo())) {
                loanIncomeInfoLogs.add(buildIncomeLog(incomeNotify, notifyPlan, order));
            }
            if (!repayDetailLogMap.containsKey(notifyPlan.getStageNo())) {
                repayDetailLogList.add(buildRepayDetailLog(incomeNotify, notifyPlan, order));
                // 如果之前存在过部分入账，本次如果结清了或者本息结清了，将前面几次的金额成分添加到本次入账上下文中。
                // 需要配置的场景为，资方已我们对客收费为准的资方
                if (checkItems.contains(RepayCheckEnum.PART_REPAY_MERGE_REPAY_NOTIFY.name()) &&
                        repayLogsMap.containsKey(notifyPlan.getStageNo())
                        && (Objects.equals(notifyPlan.getStatus(), PAY_OFF.name()) || checkItems.contains(RepayCheckEnum.PRINCIPAL_INTEREST_PAY_OFF_PUSH_FUND.name()))) {
                    fillNotifyPlan(notifyPlan, repayLogsMap.get(notifyPlan.getStageNo()));
                }
            }
        }


        // 文件入账的资方需要记录入账信息
        TransLog transLog = personalizedServiceFactory.getFileRepayTransLog(incomeNotify, order);
        insertLogs(loanIncomeInfoLogs, transLog, repayDetailLogList);
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordIncomeLog(IncomeNotify incomeNotify) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<LoanIncomeInfoLog> infoLogList =
                loanIncomeInfoService.queryIncomeLogsByOrderNoAndStageInAndBizSerialOrderByIdDesc(order.getStageOrderNo(),
                        stageNos, incomeNotify.getBizSerial());
        Map<Integer, LoanIncomeInfoLog> infoLogMap =
                infoLogList.stream().collect(Collectors.toMap(LoanIncomeInfoLog::getStage, Function.identity()));
        List<RepayDetailLog> repayDetailLogs =
                repayDetailLogService.queryDetailByOrderNoAndStagesAndSerial(order.getStageOrderNo(), stageNos, incomeNotify.getBizSerial());
        Map<Integer, RepayDetailLog> repayDetailLogMap = repayDetailLogs.stream().collect(Collectors.toMap(RepayDetailLog::getStageNo, Function.identity()));

        List<LoanIncomeInfoLog> loanIncomeInfoLogs = Lists.newArrayList();
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<RepayDetailLogWithBLOBs> repayDetailLogList = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            if (!infoLogMap.containsKey(notifyPlan.getStageNo())) {
                loanIncomeInfoLogs.add(buildIncomeLog(incomeNotify, notifyPlan, order));
            }
            if (!repayDetailLogMap.containsKey(notifyPlan.getStageNo())) {
                repayDetailLogList.add(buildRepayDetailLog(incomeNotify, notifyPlan, order));
            }
        }

        // 文件入账的资方需要记录入账信息
        TransLog transLog = personalizedServiceFactory.getFileRepayTransLog(incomeNotify, order);
        insertLogs(loanIncomeInfoLogs, transLog, repayDetailLogList);
    }

    @Transactional(rollbackFor = Exception.class)
    public void recordIncomeLogToOld(IncomeNotify incomeNotify, List<String> checkItems) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<LoanIncomeInfoLog> infoLogList =
                loanIncomeInfoService.queryIncomeLogsByOrderNoAndStageInAndBizSerialOrderByIdDesc(order.getStageOrderNo(),
                        stageNos, incomeNotify.getBizSerial());
        Map<Integer, LoanIncomeInfoLog> infoLogMap =
                infoLogList.stream().collect(Collectors.toMap(LoanIncomeInfoLog::getStage, Function.identity()));


        List<LoanIncomeInfoLog> loanIncomeInfoLogs = Lists.newArrayList();
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<RepayDetailLogWithBLOBs> repayDetailLogList = new ArrayList<>();
        for (IncomeNotify.NotifyPlan notifyPlan : notifyPlans) {
            if (!infoLogMap.containsKey(notifyPlan.getStageNo())) {
                loanIncomeInfoLogs.add(buildIncomeLog(incomeNotify, notifyPlan, order));
            }
            IRepayDetailLogService repayDetailService = ServiceSupportUtils
                    .getAnalysisService(repayDetailLogServices,
                            BankEnum.valueOf(DbKeyThreadlocalStore.getBankThreadLocal()), null);
            if (repayDetailService != null) {
                 bulidRepayDetailLogList(order,stageNos,incomeNotify,notifyPlan,checkItems,repayDetailLogList);
            }
        }
        // 文件入账的资方需要记录入账信息
        TransLog transLog = personalizedServiceFactory.getFileRepayTransLog(incomeNotify, order);
        insertLogs(loanIncomeInfoLogs, transLog, repayDetailLogList);
    }

    private void bulidRepayDetailLogList(StageOrder order,List<Integer> stageNos,IncomeNotify incomeNotify,
                                    IncomeNotify.NotifyPlan notifyPlan,List<String> checkItems,List<RepayDetailLogWithBLOBs> repayDetailLogList){
        List<RepayDetailLog> repayDetailLogs =
                repayDetailLogService.queryDetailByOrderNoAndStagesAndSerial(order.getStageOrderNo(), stageNos, incomeNotify.getBizSerial());
        Map<Integer, RepayDetailLog> repayDetailLogMap = repayDetailLogs.stream().collect(Collectors.toMap(RepayDetailLog::getStageNo, Function.identity()));

        List<RepayDetailLog> repayLogs =
                repayDetailLogService.queryRepayDetails(order.getStageOrderNo(), stageNos);
        Map<Integer, List<RepayDetailLog>> repayLogsMap = repayLogs.stream().collect(Collectors.groupingBy(RepayDetailLog::getStageNo));

        if (!repayDetailLogMap.containsKey(notifyPlan.getStageNo())) {
            repayDetailLogList.add(buildRepayDetailLog(incomeNotify, notifyPlan, order));
            // 部分还款的场景下，将前面几次的还款查出来，填充一下金额
            if (checkItems.contains(RepayCheckEnum.PART_REPAY_MERGE_REPAY_NOTIFY.name()) &&
                    repayLogsMap.containsKey(notifyPlan.getStageNo())
                    && Objects.equals(notifyPlan.getStatus(), PAY_OFF.name())) {
                fillNotifyPlan(notifyPlan, repayLogsMap.get(notifyPlan.getStageNo()));
            }
        }
    }

    public void fillNotifyPlan(IncomeNotify.NotifyPlan notifyPlan, List<RepayDetailLog> repayDetailLog) {
        repayDetailLog.sort(Comparator.comparing(RepayDetailLog::getCreatedAt).reversed());

        // 如果存在推送资方的记录，这边做下排除
        if (transLogService.getLogByOrderNoAndStageNoRangeAndTransType(repayDetailLog.get(0).getStageOrderNo(), repayDetailLog.get(0).getStageNo(), TransType.INCOME.name()) != null) return;

        notifyPlan.setPrinciple(IntegerMathUtil.add(notifyPlan.getPrinciple(), repayDetailLog.stream().mapToInt(RepayDetailLog::getPrinciple).sum()));
        notifyPlan.setFee(IntegerMathUtil.add(notifyPlan.getFee(), repayDetailLog.stream().mapToInt(RepayDetailLog::getInterest).sum()));
        notifyPlan.setRealRepayAmount(IntegerMathUtil.add(notifyPlan.getRealRepayAmount(), repayDetailLog.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum()));
        notifyPlan.setInterest(IntegerMathUtil.add(notifyPlan.getInterest(), repayDetailLog.stream().mapToInt(RepayDetailLog::getFee).sum()));
        notifyPlan.setWarrantyFee(IntegerMathUtil.add(notifyPlan.getWarrantyFee(), repayDetailLog.stream().mapToInt(RepayDetailLog::getWarrantyFee).sum()));
        notifyPlan.setLateFee(IntegerMathUtil.add(notifyPlan.getLateFee(), repayDetailLog.stream().mapToInt(RepayDetailLog::getLateFee).sum()));
        notifyPlan.setMerchantFee(IntegerMathUtil.add(notifyPlan.getMerchantFee(), repayDetailLog.stream().mapToInt(RepayDetailLog::getMerchantFee).sum()));
        notifyPlan.setPrepaymentFee(IntegerMathUtil.add(notifyPlan.getPrepaymentFee(), repayDetailLog.stream().mapToInt(RepayDetailLog::getPrepaymentFee).sum()));
        notifyPlan.setTotalAmount(IntegerMathUtil.add(notifyPlan.getRealRepayAmount(), repayDetailLog.stream().mapToInt(RepayDetailLog::getRealRepayAmount).sum()));
    }


    public void insertTransLog(IncomeNotify incomeNotify, boolean isDebtRepay) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        TransLog transLog = buildTransLog(incomeNotify, order, isDebtRepay, TransResultStatus.UNKNOWN.name());
        insertLogs(null, transLog, null);
    }

    protected void insertLogs(List<LoanIncomeInfoLog> loanIncomeInfoLogs, TransLog transLog,
                              List<RepayDetailLogWithBLOBs> repayDetailList) {
        if (CollectionUtils.isNotEmpty(loanIncomeInfoLogs)) {
            for (LoanIncomeInfoLog loanIncomeInfoLog : loanIncomeInfoLogs) {
                loanIncomeInfoService.insertSelective(loanIncomeInfoLog);
            }
        }
        if (Objects.nonNull(transLog)) {
            transLogService.insertSelective(transLog);
        }
        if (CollectionUtils.isNotEmpty(repayDetailList)) {
            for (RepayDetailLogWithBLOBs item : repayDetailList) {
                repayDetailLogService.insertSelective(item);
            }
        }
    }

    /**
     * 记录上游系统调用incomeNotify接口记录，不做对账使用
     *
     * @param incomeNotify 入账入参
     * @param order        订单信息
     * @return {@link TransLog} TransLog
     */
    public TransLog buildTransLog(IncomeNotify incomeNotify, StageOrder order, boolean isDebtRepay, String result) {
        TransLog transLog = new TransLog();
        transLog.setCardNo(Objects.isNull(incomeNotify.getCardNo()) ? order.getLendCardNo() : incomeNotify.getCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setTransType(isDebtRepay ? TransType.DEBT_REPAY.name() : TransType.INCOME.toString());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
        transLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
        transLog.setResult(result);
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setRespInfo(JSON.toJSONString(incomeNotify));
        transLog.setAssetId(order.getAssetId());
        transLog.setSubTransType(commonMethodsService.isOnlineByChannel(incomeNotify) ? ONLINE.name() : OFFLINE.name());
        transLog.setCreatedAt(incomeNotify.getRepaymentDate() != null ? incomeNotify.getRepaymentDate() : new Date());
        return transLog;
    }

    private LoanIncomeInfoLog buildIncomeLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        LoanIncomeInfoLog log = new LoanIncomeInfoLog();
        log.setAmount(notifyPlan.getRealRepayAmount());
        log.setBizSeiral(incomeNotify.getBizSerial());
        log.setStage(notifyPlan.getStageNo());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setBank(incomeNotify.getBank());
        log.setDeductChannel(incomeNotify.getDeductChannel());
        log.setAssetId(order.getAssetId());
        return log;
    }

    public RepayDetailLogWithBLOBs buildRepayDetailLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
        log.setIncomeSerial(incomeNotify.getBizSerial());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setStageNo(notifyPlan.getStageNo());
        log.setStagePlanNo(genStagePlanNo(notifyPlan.getStageOrderNo(), order.getTotalStage(), notifyPlan.getStageNo()));
        log.setRepayAmount(notifyPlan.getRealRepayAmount());
        log.setRealRepayAmount(notifyPlan.getRealRepayAmount());
        log.setPrinciple(notifyPlan.getPrinciple());
        log.setInterest(defaultInt(notifyPlan.getFee())); // 期应还利息
        log.setFee(defaultInt(notifyPlan.getInterest())); // 分期应还罚息
        log.setWarrantyFee(defaultInt(notifyPlan.getWarrantyFee())); // 分期应还保费
        log.setLateFee(defaultInt(notifyPlan.getLateFee())); // 分期剩余应还金额
        log.setMerchantFee(defaultInt(notifyPlan.getMerchantFee())); // 还款服务费
        log.setPrepaymentFee(defaultInt(notifyPlan.getPrepaymentFee())); // 还款提前结清手续费
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        // 保存本次请求的分期信息
        log.setRsvTxt1(JSONObject.toJSONString(notifyPlan));
        log.setRsvFee1(personalizedServiceFactory.queryFundSettleTrialAmount(incomeNotify, notifyPlan, order));
        log.setRsvTxt2(personalizedServiceFactory.queryFundRepayInfo(incomeNotify, notifyPlan, order));
        log.setCreatedAt(incomeNotify.getRepaymentDate());
        return log;
    }

    private Integer defaultInt(Integer val) {
        return Optional.ofNullable(val).orElse(0);
    }

    /**
     * 获取订单期数编号
     *
     * @param stageOrderNo 订单号
     * @param totalStage   总期数
     * @param stageNo      当前期数
     * @return 当前订单期数编号
     */
    private String genStagePlanNo(String stageOrderNo, int totalStage, int stageNo) {
        return stageOrderNo +
                String.format("%02d", totalStage) +
                String.format("%02d", stageNo - 1);
    }

    public void runProcess(IncomeNotify incomeNotify, boolean isDebtRepay) {
        log.info("开始进入推送入账流程：{}", JSON.toJSONString(incomeNotify));
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream()
                .map(IncomeNotify.NotifyPlan::getStageNo)
                .collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);
        //排序
        RepayReq repayReq = buildRepayReq(incomeNotify, stagePlans);
        //增加清算交易编号传输
        String settlementSerial="";
        if (StringUtils.isNotBlank(incomeNotify.getExt())) {
            JSONObject extJson = JSON.parseObject(incomeNotify.getExt());
             settlementSerial = (String) extJson.getOrDefault("settlementSerial", "");
        }
        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(incomeNotify.getBizSerial())
                //是否提前结清
                .settle(isSettle(incomeNotify))
                .isMargin(isDebtRepay)
                .bank(incomeNotify.getBank())
                .assetId(stagePlans.get(0).getAssetId())
                .repayReq(repayReq)
                .deductChannel(incomeNotify.getDeductChannel())
                .orderNo(incomeNotify.getStageOrderNo())
                .uid(incomeNotify.getUid())
                .stageNoList(stageNos)
                .bankAmount(incomeNotify.getBankAmount())
                .shuHeAmount(incomeNotify.getShuheAmount())
                .dataJson(new JSONObject().fluentPut("isIncomeNotify", true))
                .online(commonMethodsService.isOnlineByChannel(incomeNotify))
                .repayDate(incomeNotify.getRepaymentDate())
                .thidPartSerial(incomeNotify.getThidPartSerial())
                .settlementSerial(settlementSerial)
                .transType(TransType.INCOME.name())
                .shareGroup(standardGrayChecker.queryShareGroup(stagePlans.get(0).getFund(), stagePlans.get(0).getAssetId()))
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();


        bo.setOnLineRepay(personalizedServiceFactory.isOnlineByChannel(incomeNotify));

        String bsKey = getBsKey(incomeNotify.getBank(), isDebtRepay);
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        if (isDebtRepay) {
            facts.put(DecisionInputConstant.FACT_DEBT_REPAY, YesNoEnum.YES.name());
        }
        bizFlowFactory.createBizFlow(bsKey, incomeNotify.getBizSerial(), facts, bo);
    }

    private String getBsKey(String bank, boolean isDebtRepay) {
        Map<String, String> repayBizkey = repayConfigs.getRepayBizkey();
        String standardIncomeBsKey = repayBizkey.get(String.format(INCOME_NOTIFY_TEMPLATE, bank));
        if (isDebtRepay) {
            String debtBsKey = repayBizkey.get(String.format(DEBT_INCOME_NOTIFY_TEMPLATE, bank));
            return StringUtils.isNotBlank(debtBsKey) ? debtBsKey : standardIncomeBsKey;
        }
        return standardIncomeBsKey;
    }

    private RepayReq buildRepayReq(IncomeNotify incomeNotify, List<StagePlan> stagePlans) {
        return RepayReq.builder()
                .uid(incomeNotify.getUid())
                .orderNo(incomeNotify.getStageOrderNo())
                .stagePlans(buildStagePlans(incomeNotify, stagePlans))
                .bank(incomeNotify.getBank())
                .uid(incomeNotify.getUid())
                .repayTotal(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum())
                .ext(incomeNotify.getExt() != null ? JSON.parseObject(incomeNotify.getExt()) : null)
                .cardNo(Objects.isNull(incomeNotify.getCardNo()) ? stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo()).getLendCardNo() : incomeNotify.getCardNo())
                .repayTypeEnum(commonMethodsService.isOnlineByChannel(incomeNotify) ? ONLINE : OFFLINE)
                .bizSerial(incomeNotify.getBizSerial())
                .earlySettleDamages(getEarlySettleDamages(incomeNotify.getNotifyPlans()))
                .build();
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(IncomeNotify incomeNotify, List<StagePlan> stagePlans) {
        List<RepayReq.StagePlanBo> stagePlanBos = Lists.newArrayList();
        incomeNotify.getNotifyPlans().forEach(notifyPlan -> stagePlanBos.add(RepayReq.StagePlanBo.builder()
                .stageOrderNo(notifyPlan.getStageOrderNo())
                .stage(notifyPlan.getStageNo()) // 期次数
                .totalStage(stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo()).getTotalStage()) //总期数
                .principal(notifyPlan.getPrinciple()) //本金
                .fee(notifyPlan.getFee()) // 利息
                .lateFee(notifyPlan.getLateFee()) // 滞纳金
                .interest(notifyPlan.getInterest()) // 罚息
                .merchantFee(notifyPlan.getMerchantFee()) // 服务费
                .prePaymentFee(notifyPlan.getPrepaymentFee()) // 还款提前结清手续费
                .totalAmount(notifyPlan.getRealRepayAmount()) // 实还总金额
                .stagePlanMode(getRepayPlanMode(notifyPlan).name())
                .interestFree(notifyPlan.getFeeFree()) // 利息减免
                .defaultInterestFree(notifyPlan.getInterestFree()) // 罚息减免
                .penaltyFree(notifyPlan.getPenaltyFree()) // 违约金减免
                // 入账没有服务费概念，核心取得也是保费减免
                .serviceChargeFree(notifyPlan.getWarrantyFeeFree()) // 服务费减免
                .build()));
        return stagePlanBos;
    }

    /**
     * 是否结清
     *
     * @param incomeNotify 入账通知入参
     * @return true-结清，false-非结清
     */
    private Boolean isSettle(IncomeNotify incomeNotify) {
        //是否提前结清
        Boolean settle = Boolean.FALSE;
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSON.parseObject(incomeNotify.getExt());
            settle = (jsonObject.getBoolean(SETTLE) != null && jsonObject.getBoolean(SETTLE)) ? Boolean.TRUE : Boolean.FALSE;
        }
        return settle;
    }

    private int getInterestFee(Integer matchStageNO, List<StagePlan> stagePlans, Integer notifyFee) {
        StagePlan stagePlan = getMatchedStagePlan(matchStageNO, stagePlans);
        return stagePlan.getInterest() == 0 ? 0 : stagePlan.getInterest() - notifyFee;
    }

    private StagePlan getMatchedStagePlan(Integer matchStageNO, List<StagePlan> stagePlans) {
        StagePlan emptyStagePlan = new StagePlan();
        emptyStagePlan.setPrincipal(0);
        emptyStagePlan.setInterest(0);
        emptyStagePlan.setTotalAmount(0);
        return stagePlans.stream().filter(v -> Objects.equals(v.getStageNo(), matchStageNO)).findFirst().orElse(emptyStagePlan);
    }

    private RepayPlanMode getRepayPlanMode(IncomeNotify.NotifyPlan notifyPlan) {
        return notifyPlan.getLeftAmount() == 0 && Objects.equals(notifyPlan.getStatus(), StageOrderStatus.PAY_OFF.name())
                ? RepayPlanMode.REPAY : RepayPlanMode.PART_REPAY;
    }

    private Integer getEarlySettleDamages(List<IncomeNotify.NotifyPlan> notifyPlans) {
        if (notifyPlans.stream().anyMatch(notifyPlan -> notifyPlan.getPrepaymentFee() != null)) {
            return notifyPlans.stream().map(IncomeNotify.NotifyPlan::getPrepaymentFee).findFirst().orElse(0);
        }
        return 0;
    }

}
