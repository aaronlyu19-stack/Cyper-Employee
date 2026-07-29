package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelInfo;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawResultQueryOutput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import cn.caijiajia.payment.service.withdraw.IWithdrawService;
import cn.caijiajia.payment.util.PayUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 提现结果查询
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_300101)
public class WithdrawBizFlow300101ServiceImpl extends AbstractWithdrawBizFlowService {

    @Autowired
    private IWithdrawService withdrawService;

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        WithdrawResultQueryInput withdrawResultQueryInput = buildResultQueryReq(withdrawApplyContext);
        WithdrawResultQueryOutput withdrawResultQueryOutput = withdrawService.resultQuery(withdrawResultQueryInput);

        TransResultStatus transResultStatusEnum = withdrawResultQueryOutput.getTransResultStatusEnum();
        if (!PayUtils.isFinalStatus(transResultStatusEnum)) {
            return createPausedProcessResult("结果待查询");
        }

        return createSuccessProcessResult();
    }

    private WithdrawResultQueryInput buildResultQueryReq(WithdrawApplyContext withdrawApplyContext) {

        WithdrawResultQueryInput withdrawResultQueryInput = new WithdrawResultQueryInput();

        WithdrawTransInfo withdrawTransInfo = withdrawApplyContext.getWithdrawTransInfo();
        withdrawResultQueryInput.setBizSerial(withdrawTransInfo.getBizSerial());

        WithdrawChannelInfo withdrawChannelInfo = withdrawApplyContext.getWithdrawChannelInfo();
        withdrawResultQueryInput.setThirdPartyChannel(withdrawChannelInfo.getThirdPartyChannel());

        return withdrawResultQueryInput;
    }
}
