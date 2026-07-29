package cn.caijiajia.fundcore.service.standard.notify.batch.benefit.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.domain.TransLogExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.notify.batch.service.BenefitBatchNotifyService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 推送日志记录
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardNotifyInitTransLogProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private BenefitBatchNotifyService benefitBatchNotifyService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        if (notifyResult == null || StringUtils.isBlank(notifyResult.getLoanNo())) {
            log.warn("还款明细通知结果result:{}", notifyResult);
            return createErrorProcessResult("通知信息为空");
        }

        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        //检查是否已推送
        TransLogExample batchDeductExample = new TransLogExample();
        batchDeductExample.createCriteria().andSerialNoEqualTo(notifyResult.getRepayNo())
                .andStageOrderNoEqualTo(stageOrder.getStageOrderNo())
                .andTransTypeEqualTo(TransType.BATCH_DEDUCT.name())
                .andResultEqualTo(StatusEnum.SUCCESS.name());
        List<TransLog> batchDeductList = transLogService.selectTransLogs(batchDeductExample);
        if (CollectionUtils.isNotEmpty(batchDeductList)) {
            log.warn("还款明细通知已推送：{}", notifyResult.getRepayNo());
            processContext.addFact(DecisionInputConstant.FACT_FUND_STANDARD_NOTIFY_CHECK_RESULT, StatusEnum.FAIL);
            return createSuccessProcessResult();
        }

        benefitBatchNotifyService.recordBatchNotify(notifyResult, processContext.getBizSerial());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
