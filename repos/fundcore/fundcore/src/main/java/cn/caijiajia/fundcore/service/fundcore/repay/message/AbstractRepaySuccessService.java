package cn.caijiajia.fundcore.service.fundcore.repay.message;

import cn.caijiajia.bankgateway.common.bo.RepaySuccessInfo;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.repayadjust.ClearingRepayService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.support.BfFlowSupportService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 还款成功处理
 *
 * @Author wangjingyuan
 * @Date 2019-08-20 15:27
 * @Version 1.0
 **/
@Slf4j
public abstract class AbstractRepaySuccessService {
    @Autowired
    private BfFlowSupportService bfFlowSupportService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    protected TransLogService transLogService;
    @Autowired
    private ClearingRepayService clearingRepayService;

    /**
     * 执行还款成功消息处理
     *
     * @param repaySuccessInfo
     */
    @Transactional(propagation = Propagation.REQUIRED, rollbackFor = Exception.class)
    public void handleRepaySuccessInfo(RepaySuccessInfo repaySuccessInfo) {
        StageOrder order = stageOrderService.getStageOrderWithBLOBsByOrderNo(repaySuccessInfo.getOrderNo());
        StagePlan updateStagePlan = new StagePlan();
        updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
        updateStagePlan.setHbRepaidTime(repaySuccessInfo.getRepayTime());
        stagePlanService.updatePlanByOrderNoAndStageNoList(updateStagePlan, repaySuccessInfo.getOrderNo(), repaySuccessInfo.getStageList());

        // 订单结清
        doOrderPayOff(repaySuccessInfo, order);
        // 还款计划结清后续
        doAfterStagePlanPayOff(repaySuccessInfo);
        // 二清还款计划操作
        doClearingRepayPlan(repaySuccessInfo);
    }

    /**
     * 订单结清
     *
     * @param repaySuccessInfo
     * @param order
     */
    protected void doOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {
        Integer maxStageNo = 0;
        Integer minStageNo = order.getTotalStage();
        for (Integer stage : repaySuccessInfo.getStageList()) {
            if (stage > maxStageNo) {
                maxStageNo = stage;
            }
            if (stage < minStageNo) {
                minStageNo = stage;
            }
        }
        // 订单结清
        if (maxStageNo.equals(order.getTotalStage())) {
            StageOrder updateOrder = new StageOrder();
            updateOrder.setId(order.getId());
            updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
            updateOrder.setSettleUpAt(repaySuccessInfo.getRepayTime());
            stageOrderService.updateByPrimaryKeySelective(updateOrder);


            StagePlan updatePlan = new StagePlan();
            updatePlan.setIsSettleUpStart("settle start");
            stagePlanService.updatePlanByOrderNoAndStageNo(updatePlan, order.getStageOrderNo(), minStageNo);
            // 订单结清后续处理
            doAfterOrderPayOff(repaySuccessInfo, order);
        }
    }

    /**
     * 订单结清后续处理
     *
     * @param repaySuccessInfo
     * @param order
     */
    protected void doAfterOrderPayOff(RepaySuccessInfo repaySuccessInfo, StageOrder order) {

    }

    /**
     * 还款计划结清
     *
     * @param repaySuccessInfo
     */
    protected void doAfterStagePlanPayOff(RepaySuccessInfo repaySuccessInfo) {

    }


    protected void doClearingRepayPlan(RepaySuccessInfo repaySuccessInfo) {
        // 二清还款信息变更
        clearingRepayService.handleRepaySuccessInfo(repaySuccessInfo);
    }

    /**
     * 创建决策流
     *
     * @param repayInfo
     * @param stagePlanList
     */
    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList, String bizSerial) {
        createRepayBizFlowTask(repayInfo, stagePlanList, bizSerial, null, null);
    }


    /**
     * 创建决策流
     *
     * @param repayInfo
     * @param stagePlanList
     * @param bizSerial
     * @param amount
     * @param isSettleAdvance
     */
    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, List<StagePlan> stagePlanList,
                                          String bizSerial, Integer amount, Boolean isSettleAdvance) {
        createRepayBizFlowTask(repayInfo, null, stagePlanList, bizSerial, amount, isSettleAdvance, null);
    }

    protected void createRepayBizFlowTask(RepaySuccessInfo repayInfo, StageOrder stageOrder, List<StagePlan> stagePlanList,
                                          String bizSerial, Integer amount, Boolean isSettleAdvance, Map<String, Integer> resultMap) {
        bfFlowSupportService.createRepayBizFlowTask(repayInfo, stageOrder, stagePlanList, bizSerial, amount, isSettleAdvance, resultMap);
    }

    public void createTransLog(StageOrder stageOrder, List<StagePlan> stagePlans, String bizSerial, String transType) {
        TransLog transLog = new TransLog();
        transLog.setTransSerial(UUID.randomUUID().toString());
        transLog.setBizSerial(bizSerial);
        transLog.setUid(stageOrder.getUid());
        if (stagePlans.size() == 1) {
            transLog.setBeginStage(stagePlans.get(0).getStageNo());
            transLog.setEndStage(stagePlans.get(0).getStageNo());
        } else {
            transLog.setBeginStage(stagePlans.get(0).getStageNo());
            transLog.setEndStage(stagePlans.get(stagePlans.size() - 1).getStageNo());
        }
        transLog.setStageOrderNo(stageOrder.getStageOrderNo());
        transLog.setTransType(transType);
        transLog.setSubTransType(transType);
        transLog.setResult(TransResultStatus.UNKNOWN.toString());
        transLog.setBank(DbKeyThreadlocalStore.getBankThreadLocal());
        transLog.setAssetId(stageOrder.getAssetId());
        this.transLogService.insertSelective(transLog);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createTransLogAndBizFlowTask(RepaySuccessInfo repayInfo, StageOrder stageOrder, List<StagePlan> stagePlanList,
                                             String bizSerial, Integer amount, Boolean isSettleAdvance, Map<String, Integer> resultMap, String transType) {
        createTransLog(stageOrder, stagePlanList, bizSerial, transType);
        createRepayBizFlowTask(repayInfo, stageOrder, stagePlanList, bizSerial, amount, isSettleAdvance, resultMap);
    }
}
