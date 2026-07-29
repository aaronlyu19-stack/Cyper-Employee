package cn.caijiajia.fundcore.service.standard.notify.batch;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.repay.BenefitDuePlanChangeBo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.service.BenefitUpdateDueItemsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 分润类资方保存应还成分
 *
 * @author yuboyang
 * @date 2023/3/6
 */
@Service
@Slf4j
public class FundStandardBenefitUpdateDueItemsProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private BenefitUpdateDueItemsService benefitUpdateDueItemsService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResultBo) {
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResultBo.getLoanNo());
        List<BenefitDuePlanChangeBo> benefitDuePlanChangeBoList = benefitUpdateDueItemsService.getChangeList(notifyResultBo.getRepayPlanList(), stageOrder);
        if (CollectionUtils.isEmpty(benefitDuePlanChangeBoList)) {
            log.info("bank={},查询还款计划为空{}", notifyResultBo.getBank(), notifyResultBo);
            return createPausedProcessResult("查询还款计划为空,请继续查询");
        }
        benefitDuePlanChangeBoList.forEach(bo -> benefitUpdateDueItemsService.changeDueItems(bo, stageOrder));
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
