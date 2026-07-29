package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawChannelApplyInput;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import cn.caijiajia.payment.service.withdraw.IWithdrawService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 提现申请
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_300100)
public class WithdrawBizFlow300100ServiceImpl extends AbstractWithdrawBizFlowService {

    @Autowired
    private IWithdrawService withdrawService;

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {

        WithdrawChannelApplyInput withdrawChannelApplyInput = new WithdrawChannelApplyInput();
        withdrawChannelApplyInput.setWithdrawTransInfo(withdrawApplyContext.getWithdrawTransInfo());
        withdrawChannelApplyInput.setWithdrawPayeeInfo(withdrawApplyContext.getWithdrawPayeeInfo());
        withdrawChannelApplyInput.setWithdrawPayInfo(withdrawApplyContext.getWithdrawPayInfo());
        withdrawChannelApplyInput.setWithdrawChannelInfo(withdrawApplyContext.getWithdrawChannelInfo());

        withdrawService.applyChannel(withdrawChannelApplyInput);
        return createSuccessProcessResult();
    }
}
