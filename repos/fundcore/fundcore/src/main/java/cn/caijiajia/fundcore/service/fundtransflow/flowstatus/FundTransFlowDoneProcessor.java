package cn.caijiajia.fundcore.service.fundtransflow.flowstatus;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.FundTransFlowContext;
import cn.caijiajia.fundcore.domain.FundRequestRecord;
import cn.caijiajia.fundcore.enums.fundtransflow.FundTransFLowStatusEnum;
import org.springframework.stereotype.Component;

/**
 * @desc ：对资交易流程 : 处理完成
 * @auth ：majc
 * @date ：2024/2/29
 **/
@Component
public class FundTransFlowDoneProcessor extends AbstractFundTransFlowProcessor {
    @Override
    public ProcessResult processBefore(FundTransFlowContext context) {
        return null;
    }

    @Override
    public void processAfter(FundTransFlowContext context) {
        exceptionHandler(() -> {
            String bizSerial = context.getBizSerial();
            FundRequestRecord fundRequestRecord = fundRequestRecordService.getFundRequestRecord(bizSerial, context.getBizType());
            if (fundRequestRecord == null) {
                return;
            }
            FundRequestRecord changeFlow = new FundRequestRecord();
            changeFlow.setId(fundRequestRecord.getId());
            changeFlow.setStatus(FundTransFLowStatusEnum.DONE.name());
            fundRequestRecordService.updateRequestRecord(changeFlow);
        });
    }

    @Override
    public FundTransFLowStatusEnum fundTransFlowStatus() {
        return FundTransFLowStatusEnum.DONE;
    }

}
