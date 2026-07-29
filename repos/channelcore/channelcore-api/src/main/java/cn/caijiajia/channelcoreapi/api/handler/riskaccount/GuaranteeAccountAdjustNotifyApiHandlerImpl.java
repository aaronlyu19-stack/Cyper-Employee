package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustNotifyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustNotifyResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.domain.riskaccount.RiskAccountCreditLimitChangeBO.RiskAccountCreditLimitChangeDetailBO;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 融担额度调价结果通知
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Service
public class GuaranteeAccountAdjustNotifyApiHandlerImpl implements IApiHandler<AccountAdjustNotifyReq, AccountAdjustNotifyResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    @Override
    public String method() {
        return Method.GUARANTEE_ACCOUNT_ADJUST_NOTIFY.getMethod();
    }

    @Override
    public AccountAdjustNotifyResp handle(AccountAdjustNotifyReq limitAdjustNotifyReq) {
        final String channel = limitAdjustNotifyReq.getChannel();
        final String bizSerial = limitAdjustNotifyReq.getBizSerial();
        return lockService.lock(String.format(LockKey.LIMIT_ADJUST_NOTIFY_LOCK_KEY, channel, bizSerial)
                , () -> {
                    final AccountAdjustBO accountAdjustBO = RiskAccountMapping.INSTANCE.convertCreditLimitChangeBO(limitAdjustNotifyReq);
                    riskAccountOperationService.updateRiskAccountOperationStatus(accountAdjustBO);
                    return RespUtil.createSuccessResp(new AccountAdjustNotifyResp());
                });
    }

    @Override
    public Class<AccountAdjustNotifyReq> requestClass() {
        return AccountAdjustNotifyReq.class;
    }
}
