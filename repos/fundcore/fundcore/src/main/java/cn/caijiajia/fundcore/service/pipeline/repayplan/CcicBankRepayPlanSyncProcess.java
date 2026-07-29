package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BankPlanStatusEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

/**
 * 大地还款成功后查询实时还款计划接口
 * 1、缩期保持与资方金额利息一致
 * 2、剩余期数归零
 */
@Slf4j
@Component
public class CcicBankRepayPlanSyncProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private StageService stageService;
    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;
    @Autowired
    private CommonService commonService;
    @Autowired
    private DistributedLock distributedLock;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;

    /**
     * 还款计划同步
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            Date currentTime = new Date();
            RepayReq repayReq = repayTransBo.getRepayReq();
            String bank = repayReq.getBank();
            if (commonService.isDarkness(bank)) {
                return createPausedProcessResult(bank + "资方黑暗期，暂停业务");
            }
            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReq.getOrderNo());
            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(stageOrder.getUid()).orderNo(stageOrder.getStageOrderNo()).bank(bank)
                    .applyNo(repayTransBo.getRepayApplyNo()).loanNo(stageOrder.getLoanReceiptNo())
                    .dataJson(repayTransBo.getDataJson()).actualLendDt(stageOrder.getBizDate())
                    .lendForm(LendForm.builder().stageOrderNo(stageOrder.getStageOrderNo()).build())
                    .build();

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            if (StatusEnum.SUCCESS == result.getStatus()) {
                if (repayTransBo.getRepayResult() == null) {
                    List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                    plans.sort(Comparator.comparing(repayPlan -> repayPlan.getStageNo()));
                    result.setPlans(plans);
                    processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.SUCCESS);
                    return createSuccessProcessResult();
                }
                String syncKey = String.format(PLAN_SYNC_PREFIX, repayReq.getOrderNo());
                boolean isLocked = distributedLock.tryLock(syncKey);
                if (isLocked) {
                    try {
                        // 落地还款计划
                        List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                        plans.sort(Comparator.comparing(repayPlan -> repayPlan.getStageNo()));
                        if (!CollectionUtils.isEmpty(plans)) {
                            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayReq.getOrderNo(), repayTransBo.getStageNoList());
                            stagePlans.sort(Comparator.comparing(repayPlan -> repayPlan.getStageNo()));
                            if (plans.size() == stagePlans.size()) {
                                plans.forEach(repayPlan -> {
                                    StagePlan stagePlan = stagePlanService.getStagePlan(repayReq.getOrderNo(), repayPlan.getStageNo());
                                    stagePlan.setActualAmount(repayPlan.getPaidAmount());
                                    //逾期支持部分还款,
                                    if (repayPlan.getCurrentStatus().toString().equals(BankPlanStatusEnum.PAY_OFF.toString())) {
                                        stagePlan.setFundStatus(repayPlan.getCurrentStatus().toString());
                                        stagePlan.setFundRepaidTime(repayTransBo.getRepayDate());
                                        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                        stagePlan.setHbRepaidTime(currentTime);
                                        stagePlan.setInterest(repayPlan.getInterest());
                                        stagePlan.setTotalAmount(repayPlan.getTotalAmount());
                                    } else {
                                        stagePlan.setFundStatus(BankPlanStatusEnum.LENDING.toString());
                                    }
                                    //对于金额组成成分多的全都放这个字段里
                                    if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                                        stagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                                                .components(repayPlan.getComponents())
                                                .realComponents(repayPlan.getRealComponents())
                                                .build()));
                                    }
                                    stagePlanService.updateStagePlanSelective(stagePlan);
                                    boolean fundPayOff = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo())
                                            .stream().filter(payOffPlan -> payOffPlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).count() == 0;
                                    if (fundPayOff) {
                                        StageOrder updateOrder = new StageOrder();
                                        updateOrder.setId(stageOrder.getId());
                                        updateOrder.setSettleUpAt(repayTransBo.getRepayDate());
                                        updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                        updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                        updateOrder.setFundRepayTime(repayTransBo.getRepayDate());
                                        stageOrderService.updateByPrimaryKeySelective(updateOrder);
                                    }
                                });
                            } else {
                                stagePlans.forEach(stagePlan -> {
                                    boolean stagePlanFlag = plans.stream().filter(plan -> plan.getStageNo().equals(stagePlan.getStageNo())).findFirst().isPresent();
                                    if (stagePlanFlag) {
                                        RepayPlanStoreResult.RepayPlan repayPlan = plans.stream().filter(plan -> plan.getStageNo().equals(stagePlan.getStageNo())).findFirst().get();
                                        stagePlan.setActualAmount(repayPlan.getPaidAmount());
                                        stagePlan.setTotalAmount(repayPlan.getTotalAmount());
                                        stagePlan.setPrincipal(repayPlan.getPrincipal());
                                        stagePlan.setInterest(repayPlan.getInterest());
                                        //逾期支持部分还款,
                                        if (repayPlan.getCurrentStatus().toString().equals(BankPlanStatusEnum.PAY_OFF.toString())) {
                                            stagePlan.setFundStatus(repayPlan.getCurrentStatus().toString());
                                            stagePlan.setFundRepaidTime(repayTransBo.getRepayDate());
                                            stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                            stagePlan.setHbRepaidTime(currentTime);
                                        } else {
                                            stagePlan.setFundStatus(BankPlanStatusEnum.LENDING.toString());
                                        }
                                        //对于金额组成成分多的全都放这个字段里
                                        if (CollectionUtils.isNotEmpty(repayPlan.getComponents()) || CollectionUtils.isNotEmpty(repayPlan.getRealComponents())) {
                                            stagePlan.setExtraParam(JSON.toJSONString(RepayPlanStoreResult.RepayPlan.builder()
                                                    .components(repayPlan.getComponents())
                                                    .realComponents(repayPlan.getRealComponents())
                                                    .build()));
                                        }
                                    } else {
                                        stagePlan.setActualAmount(BigDecimal.ZERO.intValue());
                                        stagePlan.setTotalAmount(BigDecimal.ZERO.intValue());
                                        stagePlan.setPrincipal(BigDecimal.ZERO.intValue());
                                        stagePlan.setInterest(BigDecimal.ZERO.intValue());
                                        stagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                        stagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                        stagePlan.setFundRepaidTime(repayTransBo.getRepayDate());
                                        stagePlan.setHbRepaidTime(currentTime);
                                    }
                                    stagePlanService.updateStagePlanSelective(stagePlan);

                                });
                                boolean fundPayOff = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo())
                                        .stream().filter(stagePlan -> stagePlan.getFundStatus().equals(StagePlanStatusEnum.LENDING.toString())).count() == 0;
                                if (fundPayOff) {
                                    StageOrder updateOrder = new StageOrder();
                                    updateOrder.setId(stageOrder.getId());
                                    updateOrder.setSettleUpAt(repayTransBo.getRepayDate());
                                    updateOrder.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                    updateOrder.setFundRepayTime(repayTransBo.getRepayDate());
                                    updateOrder.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                                    stageOrderService.updateByPrimaryKeySelective(updateOrder);
                                }
                            }

                            // 设置输入项，重试查询
                            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.SUCCESS);
                            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                        }
                    } finally {
                        distributedLock.unlock(syncKey);
                    }
                }
                log.warn("{}还款计划返回异常，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
            log.warn("{}未获取到还款计划，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        } catch (Exception e) {
            log.warn("同步还款计划失败，等待重试", e);
            // 设置输入项，重试查询
            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
