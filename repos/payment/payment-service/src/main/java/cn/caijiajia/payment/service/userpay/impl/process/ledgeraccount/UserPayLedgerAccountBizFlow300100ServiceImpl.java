package cn.caijiajia.payment.service.userpay.impl.process.ledgeraccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.LedgerAccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountInput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountOut;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *代收分账申请
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_300100)
public class UserPayLedgerAccountBizFlow300100ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Override
    public ProcessResult process(UserPayAsyncTaskContext userPayAsyncTaskContext) {

        // 组装分账请求参数
        LedgerAccountInput ledgerAccountInput = buildLedgerAccountInput(userPayAsyncTaskContext);

        // 分账申请
        LedgerAccountOut ledgerAccountOut = userPayServiceImpl.ledgerAccountAsync(ledgerAccountInput);

        // 分账结果信息同步到上下文
        refreshUserPayAsyncTaskContext(ledgerAccountOut, userPayAsyncTaskContext);

        if (TransResultStatus.FAILED.equals(ledgerAccountOut.getLedgerResult())) {
            return createErrorProcessResult("分账失败");
        }

        return createSuccessProcessResult();
    }

    private LedgerAccountInput buildLedgerAccountInput(UserPayAsyncTaskContext userPayAsyncTaskContext) {
        LedgerAccountInput ledgerAccountInput = new LedgerAccountInput();

        LedgerAccountTransInfoBo ledgerAccountTransInfoBo = userPayAsyncTaskContext.getLedgerAccountTransInfoBo();
        ledgerAccountInput.setUserPayBizSerial(ledgerAccountTransInfoBo.getUserPayBizSerial());
        ledgerAccountInput.setUserPayChannel(userPayAsyncTaskContext.getThirdPartyChannel());
        ledgerAccountInput.setUserPayRealChannel(userPayAsyncTaskContext.getThirdPartyRealChannel());
        ledgerAccountInput.setShareInfoList(ledgerAccountTransInfoBo.getMulShareInfoList());
        TransInfoBo transInfoBo = userPayAsyncTaskContext.getTransInfo();
        EntityTypeEnum entityTypeEnum = transInfoBo.getEntityTypeEnum() != null ? transInfoBo.getEntityTypeEnum() : null;
        ledgerAccountInput.setEntityTypeEnum(entityTypeEnum);

        return ledgerAccountInput;
    }

    private void refreshUserPayAsyncTaskContext(LedgerAccountOut ledgerAccountOut, UserPayAsyncTaskContext userPayAsyncTaskContext) {
        // refresh LedgerAccountTransInfoBo
        LedgerAccountTransInfoBo ledgerAccountTransInfoBo = userPayAsyncTaskContext.getLedgerAccountTransInfoBo();
        ledgerAccountTransInfoBo.setUserPayTransSerialFullParam(ledgerAccountOut.getUserPayTransSerial());
        ledgerAccountTransInfoBo.setLedgerMerchSerialFullParam(ledgerAccountOut.getLedgerMerchSerial());
        userPayAsyncTaskContext.setLedgerAccountTransInfoBo(ledgerAccountTransInfoBo);
    }
}
