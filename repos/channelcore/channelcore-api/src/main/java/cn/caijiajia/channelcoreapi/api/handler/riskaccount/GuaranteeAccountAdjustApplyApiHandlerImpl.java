package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.IApiHandler;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustApplyReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustApplyResp;
import cn.caijiajia.channelcoreapi.constants.LockKey;
import cn.caijiajia.channelcoreapi.constants.Method;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustType;
import cn.caijiajia.channelcoreapi.convertor.RiskAccountMapping;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.service.common.LockService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.RespUtil;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 融担额度调价结果申请
 *
 * @author wangtaotao
 * @date 2025/10/01 16:37
 */
@Service
public class GuaranteeAccountAdjustApplyApiHandlerImpl implements IApiHandler<AccountAdjustApplyReq, AccountAdjustApplyResp> {

    @Autowired
    private LockService lockService;
    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    @Override
    public String method() {
        return Method.GUARANTEE_ACCOUNT_ADJUST_APPLY.getMethod();
    }

    @Override
    public AccountAdjustApplyResp handle(AccountAdjustApplyReq accountAdjustApplyReq) {
        // 基础参数校验
        if (AccountAdjustType.creditLimitChangeIndicator(accountAdjustApplyReq.getAdjustType())) {
            ValidateUtil.checkArgument(accountAdjustApplyReq.getCreditLimit() != null && accountAdjustApplyReq.getCreditLimit() > 0, ResponseEnum.PARAM_ERROR, "额度必须大于0");
            ValidateUtil.checkArgument(accountAdjustApplyReq.getBeforeCreditLimit() != null && accountAdjustApplyReq.getBeforeCreditLimit() > 0, ResponseEnum.PARAM_ERROR, "额度必须大于0");
        }
        if (AccountAdjustType.pricingChangeIndicator(accountAdjustApplyReq.getAdjustType())) {
            ValidateUtil.checkArgument(accountAdjustApplyReq.getAnnualFeeRate() != null && accountAdjustApplyReq.getAnnualFeeRate().compareTo(BigDecimal.ZERO) > 0, ResponseEnum.PARAM_ERROR, "费率必须大于0");
            ValidateUtil.checkArgument(accountAdjustApplyReq.getBeforeAnnualFeeRate() != null && accountAdjustApplyReq.getBeforeAnnualFeeRate().compareTo(BigDecimal.ZERO) > 0, ResponseEnum.PARAM_ERROR, "费率必须大于0");
        }
        final String channel = accountAdjustApplyReq.getChannel();
        final String adjustSerial = accountAdjustApplyReq.getAdjustSerial();
        return lockService.lock(String.format(LockKey.LIMIT_ADJUST_APPLY_LOCK_KEY, channel, adjustSerial)
                , () -> {
                    final AccountAdjustBO accountAdjustBO = RiskAccountMapping.INSTANCE.convertCreditLimitChangeBO(accountAdjustApplyReq);
                    riskAccountOperationService.riskAccountAdjustApply(accountAdjustBO);
                    return RespUtil.createResp(accountAdjustBO.getCode().getCode(),  accountAdjustBO.getMsg(), new AccountAdjustApplyResp().setAdjustStatus(accountAdjustBO.getAdjustStatus()));
                });
    }

    @Override
    public Class<AccountAdjustApplyReq> requestClass() {
        return AccountAdjustApplyReq.class;
    }
}
