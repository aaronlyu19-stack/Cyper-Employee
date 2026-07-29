package cn.caijiajia.fundcore.service.standard.notify.batch.benefit.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.infrustracture.mq.producer.BankDockingProducer;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.message.BatchDeductProcessControlService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.bo.NotifyResultBo;
import cn.caijiajia.fundcore.service.standard.benefit.assembler.BenefitPlanAmountItemAssemblerFactory;
import cn.caijiajia.repayengine.common.req.RepayApplySubmitReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;

/**
 * @desc ：组装批扣消息通知RE
 * @auth ：majc
 * @date ：2023/5/10
 **/
@Service
@Slf4j
public class FundStandardSendBatchDeductProcess extends AbstractStandardBizFlowProcess<NotifyResultBo> {
    @Autowired
    private BankDockingProducer bankDockingProducer;


    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private BatchDeductProcessControlService processControlService;

    @Autowired
    private BenefitPlanAmountItemAssemblerFactory benefitPlanAmountItemAssemblerFactory;


    public static final String SPLIT_SYMBOL = "-";


    @Override
    protected ProcessResult doProcessAction(ProcessContext<NotifyResultBo> processContext, NotifyResultBo notifyResult) {
        StatusEnum statusResult = processControlService.checkProcessResult(notifyResult);
        if (Objects.equals(statusResult, StatusEnum.UNKNOWN)) {
            return createPausedProcessResult("批扣通知消息发送后，等待核心入账通知");
        }
        String bizSerial = UUID.randomUUID().toString();
        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(notifyResult.getLoanNo());
        RepayApplySubmitReq buildSubmitReq = benefitPlanAmountItemAssemblerFactory.findAssembler(notifyResult).buildSubmitReq(bizSerial, stageOrder, notifyResult);

        if (Objects.equals(statusResult, StatusEnum.SUCCESS)
                || Objects.equals(statusResult, StatusEnum.FAILED)) {
            return createSuccessProcessResult();
        }
        bankDockingProducer.sendBatchDeductNotify(buildSubmitReq);

        processControlService.updateInitToUnknown(notifyResult);
        processControlService.setWaitTime(notifyResult);

        return createPausedProcessResult("消息发送后，等待核心入账通知");
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
