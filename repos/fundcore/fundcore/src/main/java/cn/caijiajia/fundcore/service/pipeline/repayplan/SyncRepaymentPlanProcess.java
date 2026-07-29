package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.SequenceUtil;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款计划推送至资方
 */
@Slf4j
@Component
public class SyncRepaymentPlanProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;

    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;

    @Autowired
    private ConfigsService configsService;

    @Autowired
    private SequenceUtil sequenceUtil;
    @Autowired
    private StageOrderService stageOrderService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        String bank = lendForm.getBank();
        try {

            StageOrder order = stageOrderService.getStageOrderByStageOrderNo(lendForm.getStageOrderNo());
            // 如果放款没有成功，不用上传还款计划
            if (!StagePlanStatusEnum.LENDING.name().equals(order.getHbStatus())) {
                log.info("{}订单状态未成功，无需上传还款计划", order.getStageOrderNo());
                return createSuccessProcessResult();
            }

            if (StringUtils.isBlank(lendTransBo.getContractNo())) {
                String contractNo = sequenceUtil.getSeqNo(lendTransBo.getLendForm().getBank(), BizSupportEnum.FILE_TRANSFER);
                lendTransBo.setContractNo(contractNo);
            }
            List<StagePlan> stagePlanList = stageService.queryStagePlansByStageOrderNo(lendForm.getStageOrderNo());
            if (CollectionUtils.isEmpty(stagePlanList)) {
                return createPausedProcessResult("暂未收到核心还款计划");
            }

            if (BankEnum.SHTRUST.name().equals(lendForm.getBank())
                    && !configsService.useLoanCorePlan(order.getFund(), order.getAssetId())) {
                return createSuccessProcessResult();
            }

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.syncRepaymentPlan(stagePlanList, lendTransBo);
            if (result == null || result.getStatus() != StatusEnum.SUCCESS) {
                return createPausedProcessResult("推送还款计划至资方失败");
            }
        } catch (Exception e) {
            log.warn("推送还款计划至资方失败", e);
            return createPausedProcessResult("推送还款计划至资方失败");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
