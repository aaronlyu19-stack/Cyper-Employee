package cn.caijiajia.fundcore.service.fundcore.repay.income.bqdbank;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import cn.caijiajia.fundcore.service.fundcore.repay.income.DefaultIncomeNotifyService;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@SupportBank(value = BankEnum.BQDBANK)
public class BqdbankIncomeNotifyService extends DefaultIncomeNotifyService {

    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private FundConfigService fundConfigService;

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        log.info("{}银行还款入账信息流 = {}", incomeNotify, JSONObject.toJSONString(incomeNotify));
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        //还款校验
        if (check(incomeNotify, stageNos)) {
            return;
        }
        //排序
        incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
        //生成还款log
        createRepayTransLog(incomeNotify);
    }

    private boolean check(IncomeNotify incomeNotify, List<Integer> stageNos) {
        if (stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)) {
            log.warn("还款资方结果已处理：" + JSONObject.toJSONString(incomeNotify));
            return true;
        }
        //降序排列
        stageNos.sort(Comparator.reverseOrder());
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlans.get(0).getStageOrderNo(), stageNos.get(0));

        //代偿的无需通知资方
        if (dontPushAfterCompensation(incomeNotify.getUid(), stagePlan)) {
            log.warn("还款结果已代偿");
            return true;
        }

        Date now = new Date();
        //资方不支持单期提前还款，暂时不发起信息流
        if (now.before(stagePlan.getRepayDate())) {
            if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                log.warn("资方不支持提前还款");
                return true;
            }
        }
        return false;
    }

    private boolean dontPushAfterCompensation(String uid, StagePlan stagePlan) {
        String bank = stagePlan.getFund();
        String assetId = stagePlan.getAssetId();
        Date now = new Date();
        boolean inGray = standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), bank, uid, assetId);
        if (inGray) {
            FundConfigFundRepayRule fundRepayRule = fundConfigService.getFundConfigFundRepayRule(bank, assetId);
            Integer intervalDays = fundConfigService.getIncomePushDeadlineIntervalDays(fundRepayRule, bank, assetId);
            String deadlineTime = fundConfigService.getIncomePushDeadlineTime(fundRepayRule, bank, assetId);
            return fundConfigService.isMargin(stagePlan.getRepayDate(), intervalDays, now, deadlineTime);
        }
        return now.after(DateUtils.addDay(stagePlan.getRepayDate(),
                configs.getFundcoreRepayGracePeriod().get(DbKeyThreadlocalStore.getBankThreadLocal()) + 1));
    }

    @Override
    public RepayDetailLogWithBLOBs buildRepayDetailLog(IncomeNotify incomeNotify, IncomeNotify.NotifyPlan notifyPlan, StageOrder order) {
        RepayDetailLogWithBLOBs log = new RepayDetailLogWithBLOBs();
        log.setIncomeSerial(incomeNotify.getBizSerial());
        log.setStageOrderNo(notifyPlan.getStageOrderNo());
        log.setStageNo(notifyPlan.getStageNo());
        log.setStagePlanNo(notifyPlan.getStageOrderNo());
        log.setRepayAmount(notifyPlan.getRealRepayAmount());
        log.setRealRepayAmount(notifyPlan.getRealRepayAmount());
        log.setPrinciple(notifyPlan.getPrinciple());
        log.setInterest(notifyPlan.getInterest());
        log.setFee(notifyPlan.getFee());
        log.setWarrantyFee(notifyPlan.getWarrantyFee());
        log.setLateFee(notifyPlan.getLateFee());
        log.setMerchantFee(notifyPlan.getMerchantFee());
        log.setPrepaymentFee(notifyPlan.getPrepaymentFee());
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        return log;
    }

    /**
     * 记录上游系统调用incomeNotify接口记录，不做对账使用，仅是入账记录
     *
     * @param incomeNotify
     * @return
     */
    @Override
    public List<TransLog> buildTransLog(IncomeNotify incomeNotify, StageOrder order) {
        List<TransLog> transLogs = Lists.newArrayList();

        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        notifyPlans.sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));

        TransLog transLog = new TransLog();
        transLog.setCardNo(incomeNotify.getCardNo());
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(incomeNotify.getBizSerial());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setSubTransType(incomeNotify.getBank() + "_" + TransType.INCOME.toString());
        transLog.setBatchNo(incomeNotify.getBizSerial());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getStageNo).min().getAsInt());
        transLog.setEndStage(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getStageNo).max().getAsInt());
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(getRealRepayAmount(incomeNotify));
        transLog.setBank(incomeNotify.getBank());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setRespInfo(JSONObject.toJSONString(incomeNotify));
        transLog.setAssetId(order.getAssetId());
        //新增交易流水号
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSONObject.parseObject(incomeNotify.getExt());
            if (jsonObject.containsKey("merchSerial")) {
                String merchSerial = jsonObject.getString("merchSerial");
                //还款流水号
                transLog.setBatchNo(merchSerial);
            }
            if (jsonObject.containsKey("settle")) {
                //备用字段存放是否结清标示
                transLog.setRsv1(jsonObject.getBoolean("settle") != null &&
                        jsonObject.getBoolean("settle") ? "1" : "0");
            }
        }
        transLogs.add(transLog);

        return transLogs;
    }

    /**
     * 将还呗的stagePlan表和stageOrder表更新还呗状态为：payoff
     *
     * @param incomeNotify
     */
    @Override
    public void recordIncomeNotify(IncomeNotify incomeNotify) {
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<Integer> stageNos = notifyPlans.stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);
        if (notifyPlans.size() == 1) {
            StagePlan stagePlan = new StagePlan();
            stagePlan.setId(stagePlans.get(0).getId());
            if (notifyPlans.get(0).getLeftAmount() == 0 && notifyPlans.get(0).getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                stagePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("totalAmount", String.valueOf(new BigDecimal(notifyPlans.get(0).getTotalAmount()).setScale(0, BigDecimal.ROUND_DOWN)));
                jsonObject.put("realRepayAmount", String.valueOf(new BigDecimal(notifyPlans.get(0).getRealRepayAmount()).setScale(0, BigDecimal.ROUND_DOWN)));
                stagePlan.setExtraParam(jsonObject.toJSONString());
                stagePlanService.updateStagePlanSelective(stagePlan);
            }
        } else {
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            notifyPlans.sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
            for (int i = 0; i < notifyPlans.size(); i++) {
                IncomeNotify.NotifyPlan stagePlanBo = notifyPlans.get(i);
                StagePlan stagePlan = stagePlanService.getStagePlan(incomeNotify.getStageOrderNo(), stagePlanBo.getStageNo());
                if (stagePlanBo.getLeftAmount() == 0 && notifyPlans.get(i).getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                    stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                    stagePlan.setHbRepaidTime(incomeNotify.getRepaymentDate());
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("totalAmount", String.valueOf(new BigDecimal(notifyPlans.get(0).getTotalAmount()).setScale(0, BigDecimal.ROUND_DOWN)));
                    jsonObject.put("realRepayAmount", String.valueOf(new BigDecimal(notifyPlans.get(0).getRealRepayAmount()).setScale(0, BigDecimal.ROUND_DOWN)));
                    stagePlan.setExtraParam(jsonObject.toJSONString());
                    stagePlanService.updateStagePlanSelective(stagePlan);
                }
            }
        }

        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo());
        Integer maxStageNo = 0;
        Integer minStageNo = stageOrder.getTotalStage();
        for (Integer stage : stageNos) {
            if (stage > maxStageNo) {
                maxStageNo = stage;
            }
            if (stage < minStageNo) {
                minStageNo = stage;
            }
        }
        long planNum = notifyPlans.stream().filter(notifyPlan -> notifyPlan.getStatus().equals(StageOrderStatus.PAY_OFF.name())).count();
        if (planNum == notifyPlans.size() && maxStageNo.equals(stageOrder.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(stageOrder.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(incomeNotify.getRepaymentDate());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);
            StagePlan updatePlan = new StagePlan();
            updatePlan.setIsSettleUpStart("settle start");
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, stageOrder.getStageOrderNo(), minStageNo);
        }
    }

    public void createRepayTransLog(IncomeNotify incomeNotify) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(incomeNotify.getBizSerial()); //还款第三方扣款流水号
        transLog.setBizSerial(incomeNotify.getBizSerial()); //业务流水号
        transLog.setUid(incomeNotify.getUid());
        transLog.setBatchNo(incomeNotify.getBizSerial());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getStageNo).min().getAsInt());
        transLog.setEndStage(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getStageNo).max().getAsInt());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setTransType(TransType.REPAY.name());
        transLog.setDeductChannel(incomeNotify.getDeductChannel());
        transLog.setSubTransType(incomeNotify.getBank() + "_" + TransType.REPAY.name());
        //新增交易流水号
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSONObject.parseObject(incomeNotify.getExt());
            if (jsonObject.containsKey("merchSerial")) {
                String merchSerial = jsonObject.getString("merchSerial");
                //还款流水号
                transLog.setBatchNo(merchSerial);
            }
            if (jsonObject.containsKey("settle")) {
                //备用字段存放是否结清标示
                transLog.setRsv1(jsonObject.getBoolean("settle") != null &&
                        jsonObject.getBoolean("settle") ? "1" : "0");
            }
        }
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setBank(incomeNotify.getBank());
        transLog.setCardNo(incomeNotify.getCardNo());
        this.transLogService.insertSelective(transLog);
    }
}

