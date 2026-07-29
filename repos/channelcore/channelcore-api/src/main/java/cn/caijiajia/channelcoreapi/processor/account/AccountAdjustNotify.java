package cn.caijiajia.channelcoreapi.processor.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.channelcoreapi.constants.riskaccount.AccountAdjustStatus;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.processor.BaseProcess;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 调额调价通知渠道
 *
 * @author wangtaotao
 * @date 2024/12/25 10:57
 */
@Service
public class AccountAdjustNotify extends BaseProcess<AccountAdjustContext> {

    @Autowired
    private RiskAccountOperationService riskAccountOperationService;

    /**
     * 1.调额调价通知渠道
     * 2.保存调额调价记录
     *
     * @param processContext       业务流上下文
     * @param accountAdjustContext 撞库上下文
     * @return ProcessResult
     */
    @Override
    public ProcessResult process(ProcessContext<AccountAdjustContext> processContext, AccountAdjustContext accountAdjustContext) {
        // 基本参数校验
        final AccountAdjustBO accountAdjustBO = accountAdjustContext.getAccountAdjustBO();
        ValidateUtil.validate(accountAdjustBO);

        // 通知渠道调额调价
        riskAccountOperationService.accountAdjustApply(accountAdjustBO);

        return createSuccessProcessResult();
    }

    @Override
    protected void handException(ProcessContext<AccountAdjustContext> processContext, AccountAdjustContext bizData, Exception exception) {

    }

    @Override
    public String getName() {
        return "调额调价通知渠道";
    }
}
