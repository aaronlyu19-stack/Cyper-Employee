package cn.caijiajia.payment.service.withdraw.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.context.WithdrawApplyContext;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawTransInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.ITransService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.withdraw.AbstractWithdrawBizFlowService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 提现预处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_WITHDRAW_PROCESS_NODE_400100)
public class WithdrawBizFlow400100ServiceImpl extends AbstractWithdrawBizFlowService {

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ITransService transService;

    @Override
    protected ProcessResult process(WithdrawApplyContext withdrawApplyContext) {
        WithdrawTransInfo withdrawTransInfo = withdrawApplyContext.getWithdrawTransInfo();
        // 1.APPLY -> PREPARE
        PaymentTransInfo record = new PaymentTransInfo();
        record.setResult(TransResultStatus.PREPARE.name());

        if (paymentTransService.updateApplyBizSerialTransTypeSelect(withdrawTransInfo.getBizSerial(), TransType.WITHDRAW, record) <= 0) {
            // 更新失败
            return createPausedProcessResult("APPLY -> PREPARE Failed");
        }
        return createSuccessProcessResult();
    }

}
