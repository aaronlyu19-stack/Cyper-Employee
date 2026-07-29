package cn.caijiajia.fundcore.service.repay.compensatory;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.RepayChannelEnum;
import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.constant.TranType;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.process.domain.BfFlowInfoExample;
import cn.caijiajia.bizflow.process.mapper.BfFlowInfoMapper;
import cn.caijiajia.fundcore.bo.condition.StagePlanCondition;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.SendCompensatoryBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.constant.flow.BizFlowConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.enums.clearing.ClearingRepayLabelEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.BankBizDecisionService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BizFlowFactory;
import cn.caijiajia.fundcore.util.BuyBackCutUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author :  MAJC
 * @create :  2022/10/28
 * @Description: 代偿执行模版方法
 */
@Component
@Slf4j
public abstract class AbstractCompensatoryHandler {



    @Autowired
    private Configs configs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BankBizDecisionService bankBizDecisionService;
    @Autowired
    private RepayConfigs repayConfigs;
    @Autowired
    private BizFlowFactory bizFlowFactory;
    @Autowired
    private BfFlowInfoMapper bfFlowInfoMapper;

    @Autowired
    private ClearingRepayService clearingRepayService;

    //哈银老订单代偿日期D+3,job配置参数固定为2
    private static final int HRBBCF_OLD_COMPENSATION_DAYS = 2;
    //哈银新订单代偿日期D+7,job配置参数固定为6（X日起放款的回购订单要在这趟跳过，改走D+50回购）
    private static final int HRBBCF_NEW_COMPENSATION_DAYS = 6;

    public void execute(SendCompensatoryBo sendCompensatoryBo) {
        Date startDt = sendCompensatoryBo.getExecDate();
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        List<StagePlan> marginPlanList = getMarginPlanList(startDt, bank, sendCompensatoryBo.getCompensatoryDay());
        for (StagePlan stagePlan : marginPlanList) {
            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(stagePlan.getStageOrderNo());
            // 哈银代偿分流：D+3趟只代偿老订单，D+7趟跳过X日起放款的回购订单（改走D+50整笔回购）
            if (needSkipHrbbcfCompensatory(order, sendCompensatoryBo.getCompensatoryDay())) {
                continue;
            }
            RepaySuccessInfo successInfo = new RepaySuccessInfo();
            successInfo.setBank(BankEnum.valueOf(bank));
            successInfo.setOrderNo(stagePlan.getStageOrderNo());
            successInfo.setStageList(Lists.newArrayList(stagePlan.getStageNo()));
            successInfo.setUid(order.getUid());
            String bizSerial = stagePlan.getStagePlanNo() + "_repay";
            TransLog transLog = transLogService.selectTransLogByBizSerial(bizSerial);
            if (transLog == null || "FAILED".equals(transLog.getResult())) {
                saveTransLog(bizSerial, order, stagePlan);
                createRepayBizFlowTask(successInfo, stagePlan, bizSerial, stagePlan.getTotalAmount());
                clearingRepayService.markPreActualLabel(stagePlan, ClearingRepayLabelEnum.COMPENSATORY);
            }
        }
    }


    protected List<StagePlan> getMarginPlanList(Date marginDate, String bank, Integer compensatoryDay) {
        DateTime compensateEndDate = new DateTime(marginDate).withTimeAtStartOfDay().minusDays(compensatoryDay);
        List<StagePlan> marginPlanList = new ArrayList<>();
        //添加getMaxCompensateDay的意义在于，扩大查询天数
        for (int i = 0; i <= configs.getMaxCompensateDay(); i++) {
            StagePlanCondition condition = new StagePlanCondition();
            condition.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setHbStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setRepayDate(compensateEndDate.minusDays(i).toDate());
            marginPlanList.addAll(stagePlanService.listByCondition(condition));
            condition = new StagePlanCondition();
            condition.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            condition.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            condition.setRepayDate(compensateEndDate.minusDays(i).toDate());
            condition.setHbRepaidTimeGreaterOrEqual(marginDate);
            marginPlanList.addAll(stagePlanService.listByCondition(condition));
        }
        return marginPlanList;
    }

    private void saveTransLog(String bizSerial, StageOrder order, StagePlan stagePlan) {
        TransLog repayLog = new TransLog();
        repayLog.setTransSerial(UUID.randomUUID().toString());
        repayLog.setBizSerial(bizSerial);
        repayLog.setUid(order.getUid());
        repayLog.setStageOrderNo(stagePlan.getStageOrderNo());
        repayLog.setBeginStage(stagePlan.getStageNo());
        repayLog.setEndStage(stagePlan.getStageNo());
        repayLog.setTransType(TranType.REPAY.toString());
        repayLog.setSubTransType(TranType.OFFLINE_REPAY.toString());
        repayLog.setResult(TransResultStatus.UNKNOWN.toString());
        repayLog.setBank(order.getFund());
        repayLog.setDeductChannel(RepayChannelEnum.PAYMENT.toString());
        repayLog.setAssetId(order.getAssetId());
        transLogService.insertSelective(repayLog);

    }

    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, StagePlan plan, String bizSerial, Integer amount) {

        String bank = repayInfo.getBank().name();
        String bsKey = repayConfigs.getRepayBizkey().get(String.format(BizFlowConstant.INCOME_NOTIFY_TEMPLATE, bank));
        if (Objects.equals(bank, BankEnum.SPDBANK.name())) {
            bsKey = repayConfigs.getRepayBizkey().get(bank);
        }
        StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayInfo.getOrderNo());

        Map<String, Object> facts = bankBizDecisionService.getBankBizDecision(bank);
        List<RepayReq.StagePlanBo> stagePlans = new ArrayList<>();
        RepayReq.StagePlanBo stagePlanBo = RepayReq.StagePlanBo.builder().stageOrderNo(repayInfo.getOrderNo()).totalStage(stageOrder.getTotalStage()).stage(plan.getStageNo()).build();
        stagePlans.add(stagePlanBo);

        // 还款上下文
        RepayTransBo bo = RepayTransBo.builder()
                .bizSerial(bizSerial)
                .bank(bank)
                .assetId(stageOrder.getAssetId())
                .bizSupport(BizSupportEnum.REPAY)
                .repayReq(buildRepayReq(bizSerial, stageOrder, stagePlans))
                .dataJson(new JSONObject())
                .stageNoList(stagePlans.stream().map(RepayReq.StagePlanBo::getStage).collect(Collectors.toList()))
                .loanNo(stageOrder.getLoanReceiptNo())
                .uid(stageOrder.getUid())
                .transType(TransType.INCOME.name())
                .orderNo(stageOrder.getStageOrderNo())
                .amount(amount)
                .isMargin(true)
                .settle(StagePlanStatusEnum.PAY_OFF.name().equals(stageOrder.getHbStatus()))
                .collaborativeEntity(stageOrder.getCollaborativeEntity())
                .build();

        BfFlowInfoExample bfFlowInfoExample = new BfFlowInfoExample();
        bfFlowInfoExample.createCriteria().andBizSerialEqualTo(bizSerial);
        if (bfFlowInfoMapper.countByExample(bfFlowInfoExample) == 0) {
            bizFlowFactory.createBizFlow(bsKey, bizSerial, facts, bo);
        }
    }

    private RepayReq buildRepayReq(String bizSerial,
                                   StageOrder stageOrder,
                                   List<RepayReq.StagePlanBo> stagePlans) {
        return RepayReq.builder()
                .orderNo(stageOrder.getStageOrderNo())
                .repayTypeEnum(RepayTypeEnum.OFFLINE)
                .uid(stageOrder.getUid())
                .stagePlans(stagePlans)
                .bizSerial(bizSerial)
                .cardNo(stageOrder.getLendCardNo())
                .build();
    }


    public boolean ifSupport(SendCompensatoryBo sendCompensatoryBo) {
        return false;
    }

    /**
     * 哈银代偿分流：判断当前订单在本趟代偿是否应跳过（不代偿）。
     * D+3 趟(compensatoryDay=2)：只代偿老订单(切量日 gracePeriodCut 之前)，新订单跳过、改走 D+7；
     * D+7 趟(compensatoryDay=6)：跳过 X 日起放款的回购订单(切量日 buyBackCutDate 起)，改走 D+50 整笔回购。
     * 非哈银 / 其余趟次：不跳过，走原代偿。
     */
    private boolean needSkipHrbbcfCompensatory(StageOrder order, Integer compensatoryDay) {
        if (!BankEnum.HRBBCF.name().equals(order.getFund())) {
            return false;
        }
        if (Objects.equals(compensatoryDay, HRBBCF_OLD_COMPENSATION_DAYS) && !isOldOrder(order)) {
            log.info("哈银新订单跳过D+3代偿，stageOrderNo: {}", order.getStageOrderNo());
            return true;
        }
        if (Objects.equals(compensatoryDay, HRBBCF_NEW_COMPENSATION_DAYS) && BuyBackCutUtil.isBuyBackOrder(configs, order)) {
            log.info("哈银回购订单(X日起)跳过D+7代偿，改走D+50回购，stageOrderNo: {}", order.getStageOrderNo());
            return true;
        }
        return false;
    }

    //判断当前订单是否是代偿日变更前的老订单
    private Boolean isOldOrder(StageOrder order) {
        try {
            Map<String, Object> bankMap = configs.getBankProperties().get(order.getFund());
            String DateStr = bankMap.get("gracePeriodCut").toString();
            Date date = new SimpleDateFormat("yyyyMMdd").parse(DateStr.split(":")[0]);
            return order.getBizDate().before(date);
        } catch (Exception e) {
            log.warn("哈银发起代偿申请判断新老订单配置异常!" + e);
            return false;
        }
    }
}
