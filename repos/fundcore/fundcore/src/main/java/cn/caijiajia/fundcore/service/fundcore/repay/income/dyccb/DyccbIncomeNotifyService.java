package cn.caijiajia.fundcore.service.fundcore.repay.income.dyccb;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.RepayDetailLogWithBLOBs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.DefaultIncomeNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.RepayTypeEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@SupportBank(value = BankEnum.DYCCB)
public class DyccbIncomeNotifyService extends DefaultIncomeNotifyService {

    @Resource
    private BizFlowFactory bizFlowFactory;
    @Resource
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Resource
    private Configs configs;

    private ThreadLocal<Date> date = new ThreadLocal<>();

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        date.set(JSONObject.parseObject(incomeNotify.getExt()).getDate("payFinishTime"));
        log.info("东营银行还款入账{}", JSONObject.toJSONString(incomeNotify));

        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        //还款校验
        if (check(incomeNotify, stageNos)) {
            return;
        }
        //排序
        incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
        if (isSettle(incomeNotify)) {
            int feeDays = 0;
            Map<String, Integer> freeFeeDays = configs.getFundcoreRepayGracePeriod();
            if (MapUtils.isNotEmpty(freeFeeDays) && freeFeeDays.get(incomeNotify.getBank()) != null) {
                feeDays = freeFeeDays.get(incomeNotify.getBank());
            }
            List<StagePlan> stagePlanList = stagePlanService.getStagePlans(incomeNotify.getStageOrderNo(), stageNos);
            //查找payFinishTime大于等于还款日数据
            StagePlan stagePlan = stagePlanList.stream().filter(plan -> DateUtils.compareDate(date
                    .get(), plan.getRepayDate()) >= 0).findAny().orElse(null);
            if (stagePlan != null) {
                IncomeNotify.NotifyPlan plan = incomeNotify.getNotifyPlans().stream().filter(notifyPlan -> stagePlan != null && notifyPlan.getStageNo().equals(stagePlan.getStageNo())).findAny().orElse(null);
                if (plan != null) {
                    boolean remove = incomeNotify.getNotifyPlans().remove(plan);
                    if (!remove) {
                        List<IncomeNotify.NotifyPlan> newNotifyPlan = incomeNotify.getNotifyPlans().stream().filter(notifyPlan -> !notifyPlan.getStageNo().equals(plan.getStageNo())).collect(Collectors.toList());
                        incomeNotify.setNotifyPlans(newNotifyPlan);
                    }
                }
                if (DateUtils.compareDate(date.get(), DateUtils.addDay(stagePlan.getRepayDate(), feeDays)) > 0) {
                    log.info("当前订单存在代偿数据:{}", stagePlan.getStagePlanNo());
                    if (CollectionUtils.isEmpty(incomeNotify.getNotifyPlans())) {
                        return;
                    }
                } else {
                    incomeNotify.setNotifyPlans(Lists.newArrayList(plan));
                    incomeNotify.setBizSerial(String.join("_", incomeNotify.getStageOrderNo(), plan.getStageNo().toString(), "overdue"));
                }
            }
        }
        runProcess(incomeNotify);
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(IncomeNotify incomeNotify) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        if (isSettle(incomeNotify)) {
            List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
            StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlans.get(0).getStageOrderNo(), stageNos.get(0));
            StagePlan lastStagePlan = stagePlanService.getLastStagePlan(stagePlan);
            Date now = date.get();
            if (lastStagePlan != null && now.before(lastStagePlan.getRepayDate())) {
                if (lastStagePlan.getHbStatus().equals(StagePlanStatus.PAY_OFF.toString()) && lastStagePlan.getFundStatus().equals(StagePlanStatus.LENDING.toString())) {
                    stagePlans.add(RepayReq.StagePlanBo.builder()
                            .stageOrderNo(incomeNotify.getStageOrderNo())
                            .stage(lastStagePlan.getStageNo()) //期次数
                            .totalStage(stagePlan.getTotalStage()) //总期数
                            .principal(lastStagePlan.getPrincipal()) //本金
                            .interest(lastStagePlan.getFee()) // 利息
                            .fee(lastStagePlan.getInterest())
                            .totalAmount(lastStagePlan.getTotalAmount()) //应还总金额
                            .build());
                }
            }
        }
        incomeNotify.getNotifyPlans().forEach(notifyPlan -> {
            StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())) {
                return;
            }
            stagePlans.add(RepayReq.StagePlanBo.builder()
                    .stageOrderNo(notifyPlan.getStageOrderNo())
                    .stage(notifyPlan.getStageNo()) //期次数
                    .totalStage(stagePlan.getTotalStage()) //总期数
                    .principal(notifyPlan.getPrinciple()) //本金
                    .interest(notifyPlan.getFee()) // 利息
                    .fee(notifyPlan.getInterest())
                    .totalAmount(notifyPlan.getTotalAmount()) //应还总金额
                    .build());
        });
        return stagePlans;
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
        if (notifyPlans.get(0).getLeftAmount() == 0 && notifyPlans.get(0).getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
            Date now = date.get();
            int feeDays = 0;
            //校验宽限期内数据还款方式
            //1、RE给过来的所有「线上」都要推送不考虑成功时间
            //2、RE给过来的所有「线下」考虑成功时间<=D+2则需要推送
            if (!Optional.ofNullable(incomeNotify.getExt()).map(json -> { JSONObject jsonObject = JSONObject.parseObject(json);
                //不传默认线上还款
                return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online") && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare")));
            }).orElse(Boolean.TRUE)) {
                Map<String, Integer> freeFeeDays = configs.getFundcoreRepayGracePeriod();
                if (MapUtils.isNotEmpty(freeFeeDays) && freeFeeDays.get(incomeNotify.getBank()) != null) {
                    feeDays = freeFeeDays.get(incomeNotify.getBank());
                }
                Date repayTime = JSONObject.parseObject(incomeNotify.getExt()).getDate("payFinishTime");
                if (DateUtils.compareDate(repayTime, DateUtils.addDay(stagePlan.getRepayDate(), feeDays)) > 0 && !stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                    //代偿的无需通知资方
                    log.warn("当前订单代偿");
                    return true;
                }
            }
            if (now.before(stagePlan.getRepayDate())) {
                if (!stagePlan.getTotalStage().equals(stagePlan.getStageNo())) {
                    //资方不支持提前还款，暂时不发起信息流
                    log.warn("资方不支持提前还款");
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    /**
     * 是否提前结清
     *
     * @param incomeNotify
     * @return
     */
    private boolean isSettle(IncomeNotify incomeNotify) {
        //是否提前结清
        Boolean settle = Boolean.FALSE;
        if (incomeNotify.getExt() != null) {
            JSONObject jsonObject = JSONObject.parseObject(incomeNotify.getExt());
            settle = (jsonObject.getBoolean("settle") != null && jsonObject.getBoolean("settle")) ? Boolean.TRUE : Boolean.FALSE;
        }
        return settle;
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
        log.setInterest(notifyPlan.getFee());
        log.setFee(notifyPlan.getInterest());
        log.setWarrantyFee(notifyPlan.getWarrantyFee());
        log.setLateFee(notifyPlan.getLateFee());
        log.setMerchantFee(notifyPlan.getMerchantFee());
        log.setPrepaymentFee(notifyPlan.getPrepaymentFee());
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        return log;
    }

    /**
     * 记录上游系统调用incomeNotify接口记录，不做对账使用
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
        transLog.setTransSerial(incomeNotify.getBizSerial());
        transLog.setBizSerial(UUID.randomUUID().toString());
        transLog.setTransType(TransType.INCOME.toString());
        transLog.setBatchNo(incomeNotify.getBizSerial());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
        transLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
        transLog.setResult(TransResultStatus.SUCCESS.toString());
        transLog.setUid(incomeNotify.getUid());
        transLog.setAmount(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum());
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
            if (jsonObject.containsKey("payFinishTime")) {
                transLog.setMerchDate(jsonObject.getDate("payFinishTime"));
            }
            transLog.setSubTransType(((jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online"))
                    && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare"))) ? RepayTypeEnum.ONLINE.name() : RepayTypeEnum.OFFLINE.name());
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
            StagePlan stagePlan = stagePlans.get(0);
            if (notifyPlans.get(0).getLeftAmount() == 0 && notifyPlans.get(0).getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                stagePlan.setHbRepaidTime(new Date());
                stagePlanService.updateStagePlanSelective(stagePlan);
            }
        } else {
            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            notifyPlans.sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
            for (Integer i = 0; i < notifyPlans.size(); i++) {
                IncomeNotify.NotifyPlan stagePlanBo = notifyPlans.get(i);
                StagePlan stagePlan = stagePlanService.getStagePlan(incomeNotify.getStageOrderNo(), stagePlanBo.getStageNo());
                if (stagePlanBo.getLeftAmount() == 0
                        && notifyPlans.get(i).getStatus().equals(StageOrderStatus.PAY_OFF.name())) {
                    stagePlan.setHbStatus(StagePlanStatus.PAY_OFF.toString());
                    stagePlan.setHbRepaidTime(new Date());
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

    public void createRepayTransLog(RepayReq repayReq) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(repayReq.getBizSerial());
        transLog.setBizSerial(UUID.randomUUID().toString());
        transLog.setUid(repayReq.getUid());
        transLog.setBatchNo(repayReq.getBizSerial());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(repayReq.getStagePlans().size() - 1).getStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setTransType(TranType.REPAY.toString());
        transLog.setAmount(repayReq.getRepayTotal());
        transLog.setSubTransType(repayReq.getBank() + "_" + TranType.REPAY.toString());
        //新增交易流水号
        if (repayReq.getExt() != null) {
            if (repayReq.getExt().containsKey("merchSerial")) {
                String merchSerial = repayReq.getExt().getString("merchSerial");
                //还款流水号
                transLog.setBatchNo(merchSerial);
            }
            if (repayReq.getExt().containsKey("settle")) {
                //备用字段存放是否结清标示
                transLog.setRsv1(repayReq.getExt().getBoolean("settle") != null &&
                        repayReq.getExt().getBoolean("settle") ? "1" : "0");
            }
        }
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(repayReq.getBank());
        transLog.setCardNo(repayReq.getCardNo());
        this.transLogService.insertSelective(transLog);
    }

    public void runProcess(IncomeNotify incomeNotify) {
        String bsKey = repayConfigs.getRepayBizkey().get(incomeNotify.getBank());
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        List<RepayReq.StagePlanBo> stagePlanBos = buildStagePlans(incomeNotify);
        if (CollectionUtils.isEmpty(stagePlanBos)) {
            log.warn("入账通知异常，无可用分期更新,{}", JSONObject.toJSONString(incomeNotify));
            return;
        }
        RepayReq req = RepayReq.builder()
                .uid(incomeNotify.getUid())
                .orderNo(incomeNotify.getStageOrderNo())
                .stagePlans(stagePlanBos)
                .bank(incomeNotify.getBank())
                .bizSerial(incomeNotify.getBizSerial())
                .uid(incomeNotify.getUid())
                .repayTotal(incomeNotify.getNotifyPlans().stream().mapToInt(IncomeNotify.NotifyPlan::getRealRepayAmount).sum())
                .ext(incomeNotify.getExt() != null ? JSONObject.parseObject(incomeNotify.getExt()) : null)
                .cardNo(incomeNotify.getCardNo())
                .build();


        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder().bizSupport(BizSupportEnum.REPAY)
                .bizSerial(incomeNotify.getBizSerial())
                //是否提前结清
                .settle(isSettle(incomeNotify))
                .isMargin(Boolean.FALSE)
                .bank(incomeNotify.getBank())
                .assetId(stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo()).getAssetId())
                .repayReq(req)
                .deductChannel(incomeNotify.getDeductChannel())
                .orderNo(incomeNotify.getStageOrderNo())
                .uid(incomeNotify.getUid())
                .stageNoList(stagePlanBos.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .repayDate(date.get())
                .dataJson(new JSONObject())
                .online(Optional.ofNullable(incomeNotify.getExt()).map(json -> {
                    JSONObject jsonObject = JSONObject.parseObject(json);
                    //不传默认线上还款
                    return (jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online") && (jsonObject.getBoolean("multiShare") == null ? Boolean.TRUE : jsonObject.getBoolean("multiShare")));
                }).orElse(Boolean.TRUE))
                .build();
        bizFlowFactory.runBizFlow(incomeNotify.getBank(), bsKey, incomeNotify.getBizSerial(), facts, bo);
    }
}
