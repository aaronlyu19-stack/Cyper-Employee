package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.configuration.RepayConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.util.ServiceSupportUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 推送修改后，更改相关状态
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardNotifyUpdateStatusProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {

    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private List<FundStandNotifyUpdateService> fundStandNotifyUpdateServices;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayConfigs repayConfigs;

    @Autowired
    private FundStandNotifyPlanUpdateServiceImpl fundStandNotifyPlanUpdateService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        log.info("更新还款计划及二清处理,{}", JSONObject.toJSONString(notifyResult));
        if (stageOrder == null) {
            log.info("还款明细查询订单失败stageOrder:{}", notifyResult.getLoanNo());
            return createSuccessProcessResult();
        }
        List<FundStandNotifyUpdateService> customerInfoMaintainServiceList = ServiceSupportUtils.getServices(fundStandNotifyUpdateServices, BankEnum.valueOf(stageOrder.getFund()));
        // 更新分期表
        StagePlanExample example = new StagePlanExample();
        boolean repayPlanFlag = true;

        if (repayConfigs.getStandardBatchDeductNotifyBanks().contains(stageOrder.getFund())) {
            fundStandNotifyPlanUpdateService.handleStagePlanAndPayPlan(notifyResult, stageOrder);
            return createSuccessProcessResult();
        }
        if (customerInfoMaintainServiceList != null && !customerInfoMaintainServiceList.isEmpty()) {
            repayPlanFlag = customerInfoMaintainServiceList.get(0).handleStagePlanAndPayPlan(notifyResult, stageOrder);
        } else {
            List<RepayPlanStoreResult.RepayPlan> repayStagePlanList = notifyResult.getRepayPlanList();
            repayStagePlanList.stream().forEach(stagePlan -> {
                example.createCriteria().andStageOrderNoEqualTo(stageOrder.getStageOrderNo()).andStageNoEqualTo(stagePlan.getStageNo())
                        .andFundStatusEqualTo(StagePlanStatusEnum.LENDING.name());
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundRepaidTime(new Date());
                updateStagePlan.setActualAmount(stagePlan.getTotalAmount());

                stagePlanService.updateStagePlanSelective(updateStagePlan, example);
            });
        }
        if (!repayPlanFlag) {
            log.info("FundStandardNotifyUpdateStatusProcess还款计划更新处理失败stageOrder:{}", notifyResult.getLoanNo());
            return createPausedProcessResult("还款计划更新处理失败");
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
