package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.constant.ReconResultStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingLendTransContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.DateUtils;
import cn.caijiajia.fundcore.util.LocalDateUtils;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.common.util.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款计划同步process
 *
 * @Author wangjingyuan
 * @Date 2019-04-10 19:46
 * @Version 1.0
 **/
@Slf4j
@Component
public class SyncLoanRepayPlanProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;

    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    /**
     * 同步loan还款计划
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();

            List<StagePlanBo> planList = lendForm.getPlanList();

            List<RepayPlanStoreResult.RepayPlan> collect = planList.stream().map(temp -> RepayPlanStoreResult.RepayPlan.builder()
                    .stageNo(temp.getStage())
                    .principal(temp.getPrincipal())
                    .repayDate(getRepayDate(lendTransBo, temp.getStage()))
                    .totalAmount(temp.getPrincipal() + temp.getFee())
                    .interest(temp.getFee())
                    .build()).collect(Collectors.toList());

            if (!CollectionUtils.isEmpty(collect)) {
                stageService.deleteStagePlansByStageOrderNo(lendForm.getStageOrderNo());
                List<StagePlan> stagePlans = buildStagePlans(collect, lendForm.getStageOrderNo());
                stageService.batchInsertStagePlan(stagePlans);

                saveRepayPlan(lendTransBo, stagePlans);

                return createSuccessProcessResult();
            }

            return createPausedProcessResult("试算分期计划为空");
        } catch (Exception e) {
            log.warn("同步还款计划失败，等待重试", e);

            return createPausedProcessResult("同步loan还款计划异常");
        }
    }

    private void saveRepayPlan(LendTransBo lendTransBo, List<StagePlan> stagePlans) {
        ClearingLendTransContext lendTransContext = ClearingLendTransContext.builder()
                .stagePlans(stagePlans)
                .bank(lendTransBo.getLendForm().getBank())
                .stageOrderNo(lendTransBo.getLendForm().getStageOrderNo())
                .loanLifeToken(lendTransBo.getLendForm().getLoanLifeToken())
                .build();

        clearingRepayHandlerFactory.findHandler(ClearingBizType.LEND_SUCCESS).handle(lendTransContext);
    }

    /**
     * 根据数据库表拼装还款计划列表
     *
     * @param repayPlanList
     * @param stageOrderNo
     * @return
     */
    private List<StagePlan> buildStagePlans(List<RepayPlanStoreResult.RepayPlan> repayPlanList,
                                            String stageOrderNo) {
        StageOrder stageOrder = stageService.queryStageOrderByStageOrderNo(stageOrderNo);
        List<StagePlan> stagePlanList = Lists.newArrayList();
        for (RepayPlanStoreResult.RepayPlan repayPlan : repayPlanList) {
            if (repayPlan.getStageNo() == 0) {
                continue;
            }
            StagePlan stagePlan = new StagePlan();
            // 订单编号
            stagePlan.setStageOrderNo(stageOrderNo);
            // 还款计划编号
            stagePlan.setStagePlanNo(genStagePlanNo(stageOrder, repayPlan));
            // 订单ID
            stagePlan.setOrderId(stageOrder.getId());
            // 本期
            stagePlan.setStageNo(repayPlan.getStageNo());
            //总期数
            stagePlan.setTotalStage(stageOrder.getTotalStage());
            //还款日期
            stagePlan.setRepayDate(repayPlan.getRepayDate());
            // 本金
            stagePlan.setPrincipal(repayPlan.getPrincipal());
            // 利息
            stagePlan.setInterest(repayPlan.getInterest());
            // 还款总金额
            stagePlan.setTotalAmount(repayPlan.getTotalAmount());
            //手续费
            stagePlan.setFee(repayPlan.getFee());
            // 罚息
            stagePlan.setDamageFee(repayPlan.getDamageFee());
            //资金方
            stagePlan.setFund(stageOrder.getFund());
            // 还呗还款状态
            stagePlan.setHbStatus(StagePlanStatusEnum.LENDING.toString());
            // 资方还款状态
            stagePlan.setFundStatus(StagePlanStatusEnum.LENDING.toString());
            // 资方借据号
            stagePlan.setLoanReceiptNo(stageOrder.getLoanReceiptNo());
            stagePlan.setBizSerial(stageOrder.getBizSerial());
            stagePlan.setTransSerial(stageOrder.getTransSerial());
            stagePlan.setReconState(ReconResultStatus.UNRECON.toString());
            stagePlan.setAssetId(stageOrder.getAssetId());
            //分期计划表要不要加一个申请号字段，用于对账
            stagePlanList.add(stagePlan);
        }
        return stagePlanList;
    }

    /**
     * 获取订单编号
     *
     * @param stageOrder
     * @param repayPlan
     * @return
     */
    private String genStagePlanNo(StageOrder stageOrder, RepayPlanStoreResult.RepayPlan repayPlan) {
        return new StringBuilder(stageOrder.getStageOrderNo())
                .append(String.format("%02d", stageOrder.getTotalStage()))
                .append(String.format("%02d", repayPlan.getStageNo() - 1))
                .toString();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    private Date getRepayDate(LendTransBo lendTransBo, int stageNo) {
        int day = DateUtils.getDay(lendTransBo.getLendProcess().getLendApplyTime());
        if (day > 28) {
            day = 28;
        }
        LocalDate repayDate = LocalDateUtils.dateToLocalDate(lendTransBo.getLendProcess().getLendApplyTime());
        repayDate = repayDate.withDayOfMonth(day);
        repayDate = repayDate.plusMonths(stageNo);
        return LocalDateUtils.localDateToDate(repayDate);
    }

}
