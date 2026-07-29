package cn.caijiajia.fundcore.service.fundcore.repay.income.xmgj;

import cn.caijiajia.bankgateway.common.bo.IncomeNotify;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.fundcore.annotation.SupportBank;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.*;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.*;
import cn.caijiajia.fundcore.service.fundcore.reconciliation.v2.analysis.impl.xmgj.XmgjCompensatoryReconService;
import cn.caijiajia.fundcore.service.fundcore.repay.income.DefaultIncomeNotifyService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.DateStyle;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@SupportBank(value = BankEnum.XMGJBANK)
public class XmgjIncomeNotifyService extends DefaultIncomeNotifyService {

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
    private TransLogService transLogService;
    @Resource
    private XmgjCompensatoryReconService xmgjCompensatoryReconService;
    @Autowired
    private RepayDetailLogService repayDetailLogService;
    @Resource
    private Configs config;

    private static final String INCOME_NOTIFY_TEMPLATE = "%s.REPAY.INCOME.NOTIFY";

    private static final String GRAY_INCOME_NOTIFY_TEMPLATE = "%s.GRAY.INCOME.NOTIFY";

    @Override
    public void createIncomeNotifyAndRun(IncomeNotify incomeNotify) {
        log.info("厦门国际还款入账{}",JSONObject.toJSONString(incomeNotify));
//        String bsKey = configs.getRepayBizkey().get(incomeNotify.getBank());
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(GRAY_INCOME_NOTIFY_TEMPLATE, incomeNotify.getBank()));
        if (StringUtils.isBlank(bsKey)) {
            bsKey = repayConfigs.getRepayBizkey().get(String.format(INCOME_NOTIFY_TEMPLATE, incomeNotify.getBank()));
        }
        List<Integer> stageNos = incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        //还款校验
        if (check(incomeNotify,stageNos)){
            return;
        }
        //添加本次提前结清前，hold账状态的提前还当期的期次
        checkIsSettleAdvance(incomeNotify,stageNos);
        // 资方业务流输入项
        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(incomeNotify.getBank());
        //排序
        incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
        RepayReq req = RepayReq.builder()
                .uid(incomeNotify.getUid())
                .orderNo(incomeNotify.getStageOrderNo())
                .stagePlans(buildStagePlans(incomeNotify))
                .bank(incomeNotify.getBank())
                .bizSerial(incomeNotify.getBizSerial())
                .uid(incomeNotify.getUid())
                .ext(incomeNotify.getExt()!=null ? JSONObject.parseObject(incomeNotify.getExt()) : null)
                .cardNo(incomeNotify.getCardNo())
                .build();
        //生成还款log，用来与资方对账
        createRepayTransLog(req);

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
                .stageNoList(incomeNotify.getNotifyPlans().stream().map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList()))
                .dataJson(new JSONObject())
                .online(Optional.ofNullable(incomeNotify.getExt()).map(json -> {
                    JSONObject jsonObject = JSONObject.parseObject(json);
                    //不传默认线上还款
                    return jsonObject.getBoolean("online") == null ? Boolean.TRUE : jsonObject.getBoolean("online");
                }).orElse(Boolean.TRUE))
                .transType(TransType.INCOME.name())
                .build();
        bizFlowFactory.runBizFlow(incomeNotify.getBank(),bsKey, incomeNotify.getBizSerial(), facts, bo);
    }

    private List<RepayReq.StagePlanBo> buildStagePlans(IncomeNotify incomeNotify) {
        List<RepayReq.StagePlanBo> stagePlans = Lists.newArrayList();
        incomeNotify.getNotifyPlans().forEach(notifyPlan ->{
            StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlan.getStageOrderNo(), notifyPlan.getStageNo());
            if (stagePlan.getIsMargin()!=null && stagePlan.getIsMargin()){
                log.warn("还款结果已代偿,{}",JSONObject.toJSONString(notifyPlan));
                return;
            }
            if (StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus())){
                log.warn("还款分期已结清,{}",JSONObject.toJSONString(notifyPlan));
                return;
            }
            stagePlans.add(RepayReq.StagePlanBo.builder()
                    .stageOrderNo(notifyPlan.getStageOrderNo())
                    .stage(notifyPlan.getStageNo()) //期次数
                    .totalStage(stageOrderService.getStageOrderByStageOrderNo(incomeNotify.getStageOrderNo()).getTotalStage()) //总期数
                    .principal(notifyPlan.getPrinciple()) //本金
                    .interest(notifyPlan.getInterest()) // 利息
                    .totalAmount(notifyPlan.getTotalAmount()) //应还总金额
                    .build());
        });
        return stagePlans;
    }

    private boolean check(IncomeNotify incomeNotify,List<Integer> stageNos) {
        if (stagePlanService.isStagePlanFundPayOff(incomeNotify.getStageOrderNo(), stageNos)){
            log.warn("还款资方结果已处理：" + JSONObject.toJSONString(incomeNotify));
            return true;
        }
        //降序排列
        stageNos.sort(Comparator.reverseOrder());
        List<IncomeNotify.NotifyPlan> notifyPlans = incomeNotify.getNotifyPlans();
        List<Integer> payOffPlanNoList = notifyPlans.stream().filter(notifyPlan -> StagePlanStatusEnum.PAY_OFF.name().equals(notifyPlan.getStatus())).map(IncomeNotify.NotifyPlan::getStageNo).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(payOffPlanNoList)) {
            log.warn("部分还款，单期未结清，不推送资方信息流：" + JSONObject.toJSONString(incomeNotify));
            return true;
        }
        StagePlan stagePlan = stagePlanService.getStagePlan(notifyPlans.get(0).getStageOrderNo(), stageNos.get(0));
//        if (stagePlan.getIsMargin()!=null && stagePlan.getIsMargin()){
//            log.warn("还款结果已代偿");
//            return true;
//        }
        Date now = new Date();

        if (now.after(DateUtils.addDay(stagePlan.getRepayDate(), getFreeFeeDays(stagePlan) + 1))) {
            //代偿的无需通知资方
            log.warn("还款结果已代偿");
            return true;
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

    /**
     * 厦门国际代偿回购并行，以2024-04-16为切割日，小于2024-04-16的都为代偿，切扣天数为3，大于等于2024-04-16的都为回购，切扣天数为70
     * @param stagePlan
     * @return
     */
    private Integer getFreeFeeDays(StagePlan stagePlan){
        Map<String,Object> buyBackMap = getBuyBackParam(stagePlan.getFund());
        if(buyBackMap.isEmpty()){
            return 3;
        }
        Date buyBackCutDate = DateUtils.stringToDate(buyBackMap.get("buyBackCutDate").toString(), DateStyle.YYYY_MM_DD);//代偿or回购切换日
        if(stagePlan.getCreatedAt().before(buyBackCutDate)){
            return 3;
        }else{
            Integer buyBackDay = Integer.parseInt(buyBackMap.get("buyBackDay").toString());//回购天数
            return buyBackDay;
        }
    }

    private Map<String,Object> getBuyBackParam(String bank) {
        Map<String, Object> bankMap = config.getBankProperties().get(bank);
        if(bankMap != null && bankMap.containsKey("buyBackDay") && bankMap.containsKey("buyBackCutDate")){
            return bankMap;
        }
        return new HashMap<>();
    }
    /**
     * 是否提前结清
     * @param incomeNotify
     * @return
     */
    private boolean isSettle(IncomeNotify incomeNotify){
        //是否提前结清
        Boolean settle = Boolean.FALSE;
        if (incomeNotify.getExt()!=null){
            JSONObject jsonObject = JSONObject.parseObject(incomeNotify.getExt());
            settle =  (jsonObject.getBoolean("settle") != null && jsonObject.getBoolean("settle")) ? Boolean.TRUE :Boolean.FALSE;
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
        log.setInterest(notifyPlan.getInterest());
        log.setFee(notifyPlan.getFee());
        log.setWarrantyFee(notifyPlan.getWarrantyFee());
        log.setLateFee(notifyPlan.getLateFee());
        log.setMerchantFee(notifyPlan.getMerchantFee());
        log.setPrepaymentFee(notifyPlan.getPrepaymentFee());
        log.setFund(order.getFund());
        log.setAssetId(order.getAssetId());
        // 保存本次请求的分期信息
        log.setRsvTxt1(JSONObject.toJSONString(notifyPlan));
        return log;
    }

    /**
     * 记录上游系统调用incomeNotify接口记录，不做对账使用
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
        transLog.setSubTransType(incomeNotify.getBank()+"_"+TransType.INCOME.toString());
        transLog.setBatchNo(incomeNotify.getBizSerial());
        transLog.setStageOrderNo(incomeNotify.getStageOrderNo());
        transLog.setBeginStage(incomeNotify.getNotifyPlans().get(0).getStageNo());
        transLog.setEndStage(incomeNotify.getNotifyPlans().get(incomeNotify.getNotifyPlans().size() - 1).getStageNo());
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
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(repayReq.getBizSerial());
        transLog.setUid(repayReq.getUid());
        transLog.setBatchNo(repayReq.getBizSerial());
        transLog.setBeginStage(repayReq.getStagePlans().get(0).getStage());
        transLog.setEndStage(repayReq.getStagePlans().get(repayReq.getStagePlans().size() - 1).getStage());
        transLog.setStageOrderNo(repayReq.getStagePlans().get(0).getStageOrderNo());
        transLog.setTransType(TranType.REPAY.toString());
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
    /**
     * 检查是否提前结清，是否需要将提前还当期的分期合并推送
     *
     * @param incomeNotify
     * @param stageNos
     */
    private void checkIsSettleAdvance(IncomeNotify incomeNotify, List<Integer> stageNos) {
        StageOrder order = stageOrderService.getStageOrderByStageOrderNoThrowError(incomeNotify.getStageOrderNo());
        List<StagePlan> fundLendingPlan = stagePlanService.getPlansByOrderNoAndFundStatus(incomeNotify.getStageOrderNo(), StagePlanStatusEnum.LENDING.name());
        if(CollectionUtils.isEmpty(fundLendingPlan)){
            return;
        }
        fundLendingPlan = fundLendingPlan.stream().filter(stagePlan -> stagePlan.getStageNo() < Collections.min(stageNos))
                .filter(o->DateUtils.compareDate(incomeNotify.getRepaymentDate(), o.getRepayDate()) <= 0)
                .collect(Collectors.toList());
        if(CollectionUtils.isEmpty(fundLendingPlan)){
            return;
        }
        // 订单的状态为结清，首期还款日在入账分期首期的还款日之前
        // 入账的分期数量不等于本地lending的总数量。并且配置项包含了合并推送
        if (StagePlanStatusEnum.PAY_OFF.name().equals(order.getHbStatus())) {
            fundLendingPlan.forEach(lendingPlan->{
                // 优先检查资方状态为lending的首期是否已经有推送资方的记录，
                TransLog transLog = transLogService.getLogByOrderNoAndStageNoRangeAndTransType(incomeNotify.getStageOrderNo(), lendingPlan.getStageNo(), TransType.REPAY.name());
                // 没有的话，就添加进去。线下的job已经判断订单表为结清就不会推送
                if (transLog == null) {
                    List<RepayDetailLogWithBLOBs> repayDetailLogWithBLOBs = repayDetailLogService.queryRepayDetailsWithBLOBS(incomeNotify.getStageOrderNo(), Lists.newArrayList(lendingPlan.getStageNo()));
                    if (CollectionUtils.isNotEmpty(repayDetailLogWithBLOBs)){
                        repayDetailLogWithBLOBs.sort(Comparator.comparing(RepayDetailLog::getCreatedAt).reversed());
                    }
                    IncomeNotify.NotifyPlan notifyPlan = CollectionUtils.isNotEmpty(repayDetailLogWithBLOBs) ? JSONObject.parseObject(repayDetailLogWithBLOBs.get(0).getRsvTxt1(), IncomeNotify.NotifyPlan.class) : null;
                    Optional.ofNullable(notifyPlan).ifPresent(plan -> incomeNotify.getNotifyPlans().add(plan));
                }
            });
            incomeNotify.getNotifyPlans().sort(Comparator.comparing(IncomeNotify.NotifyPlan::getStageNo));
        }
    }
}
