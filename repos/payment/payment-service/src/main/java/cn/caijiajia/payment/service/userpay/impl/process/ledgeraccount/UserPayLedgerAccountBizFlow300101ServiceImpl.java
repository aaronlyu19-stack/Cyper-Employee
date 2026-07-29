package cn.caijiajia.payment.service.userpay.impl.process.ledgeraccount;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.domain.bo.common.LedgerAccountTransInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayAsyncTaskContext;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountResultQueryInput;
import cn.caijiajia.payment.domain.bo.userpay.LedgerAccountResultQueryOut;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *代收分账结果查询
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_300101)
public class UserPayLedgerAccountBizFlow300101ServiceImpl extends AbstractUserPayBizFlowService {

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Override
    public ProcessResult process(UserPayAsyncTaskContext userPayAsyncTaskContext) {

        try {

            LedgerAccountResultQueryOut ledgerAccountResultQueryOut = transResultUnknown(userPayAsyncTaskContext);

            if (!TransResultStatus.SUCCESS.equals(ledgerAccountResultQueryOut.getLedgerResult())) {
                return createPausedProcessResult("状态待查询");
            }

        } catch (Exception e) {
            log.warn(BizFlowConstants.PROCESS_USER_PAY_LEDGER_ACCOUNT_PROCESS_NODE_300101 + " execute error", e);
            return createPausedProcessResult("执行异常");
        }

        return createSuccessProcessResult();
    }

    /**
     * 处理 unknown 状态交易
     *
     * @param userPayAsyncTaskContext
     * @return
     */
    private LedgerAccountResultQueryOut transResultUnknown(UserPayAsyncTaskContext userPayAsyncTaskContext) {

        // 1.构建查询请求参数
        LedgerAccountResultQueryInput ledgerAccountResultQueryInput = new LedgerAccountResultQueryInput();
        LedgerAccountTransInfoBo ledgerAccountTransInfoBo = userPayAsyncTaskContext.getLedgerAccountTransInfoBo();
        ledgerAccountResultQueryInput.setUserPayTransSerial(ledgerAccountTransInfoBo.getUserPayTransSerialFullParam());
        ledgerAccountResultQueryInput.setLedgerMerchSerial(ledgerAccountTransInfoBo.getLedgerMerchSerialFullParam());
        ledgerAccountResultQueryInput.setThirdPartyChannel(userPayAsyncTaskContext.getThirdPartyChannel());
        ledgerAccountResultQueryInput.setThirdPartyRealChannel(userPayAsyncTaskContext.getThirdPartyRealChannel());
        TransInfoBo transInfoBo = userPayAsyncTaskContext.getTransInfo();
        EntityTypeEnum entityTypeEnum = transInfoBo != null ? transInfoBo.getEntityTypeEnum() : null;
        ledgerAccountResultQueryInput.setEntityTypeEnum(entityTypeEnum);

        // 2.查询
        LedgerAccountResultQueryOut ledgerAccountResultQueryOut = userPayServiceImpl.ledgerAccountResultQuery(ledgerAccountResultQueryInput);

        return ledgerAccountResultQueryOut;
    }

}
