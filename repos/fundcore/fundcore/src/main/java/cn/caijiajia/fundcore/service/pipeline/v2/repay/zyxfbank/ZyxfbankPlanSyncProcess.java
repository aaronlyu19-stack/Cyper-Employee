package cn.caijiajia.fundcore.service.pipeline.v2.repay.zyxfbank;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepaySuccessContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.impl.ZyxfbankRepayLogService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.ZyxfbankOrderQueryService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
public class ZyxfbankPlanSyncProcess extends AutoNameProcess<RepayResult> {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private ZyxfbankOrderQueryService zyxfbankOrderQueryService;
    @Autowired
    private ZyxfbankRepayLogService zyxfbankRepayLogService;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayResult> processContext, RepayResult result) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(result.getLoanNo());
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", result.getLoanNo());
            return createSuccessProcessResult();
        }

        try {
            //同步资方还款计划
            sysUpdateStagePlan(stageOrder);

            RepayTransBo repayTransBo = new RepayTransBo();
            repayTransBo.setBank(stageOrder.getFund());
            repayTransBo.setOrderNo(stageOrder.getStageOrderNo());
            repayTransBo.setBizSerial(processContext.getBizSerial());
            repayTransBo.setAssetId(stageOrder.getAssetId());
            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_SUCCESS).handle(ClearingRepaySuccessContext.builder().repayTransBo(repayTransBo).build());
        } catch (Exception e) {
            log.warn(String.format("还款计划%s同步异常", stageOrder.getStageOrderNo()), e);
            return createPausedProcessResult("还款计划同步异常");
        }
        return createSuccessProcessResult();
    }

    private void sysUpdateStagePlan(StageOrder stageOrder) {
        List<StagePlan> stagePlans = stagePlanService.getStagePlanByStageOrderNo(stageOrder.getStageOrderNo());
        RepayPlanStoreResult stagePlansResult = zyxfbankOrderQueryService.getRepayPlanStoreResult(stageOrder);
        if (stagePlansResult != null
                && StatusEnum.SUCCESS == stagePlansResult.getStatus()
                && CollectionUtils.isNotEmpty(stagePlansResult.getPlans())) {
            List<Integer> zyxfPlanNos = Lists.transform(stagePlansResult.getPlans(), RepayPlanStoreResult.RepayPlan::getStageNo);
            boolean isSettle = zyxfbankRepayLogService.checkFundIsSettle(stagePlansResult.getPlans());
            stagePlans.forEach(stagePlan -> {
                        if (zyxfPlanNos.contains(stagePlan.getStageNo())) {
                            zyxfbankRepayLogService.sysStagePlan(stageOrder, stagePlansResult.getPlans(), stagePlan, isSettle);
                        } else {
                            //缩期处理
                            zyxfbankRepayLogService.sysStagePlan(stageOrder, stagePlan, isSettle);
                        }
                    }
            );
        }
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
