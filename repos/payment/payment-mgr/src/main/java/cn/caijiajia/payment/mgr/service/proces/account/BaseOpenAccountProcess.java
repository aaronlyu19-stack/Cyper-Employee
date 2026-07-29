package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.repository.manager.master.IAccountFileRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 开户流程基类
 *
 * @author: wuqingwu
 * @create: 2025/05/20 10:15
 */
@Slf4j
@Component
public abstract class BaseOpenAccountProcess extends BaseBizFlowProcess<OpenAccountContext> {

    @Autowired
    protected IAccountFileRepository accountFileRepository;
    @Autowired
    protected IAccountRepository accountRepository;
    @Autowired
    protected IAccountManagePayGwClient accountManagePayGwClient;


    @Override
    protected ProcessResult doProcess(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        try {
            // 执行节点
            return process(processContext, openAccountContext);
        } catch (Exception ex) {
            // 系统异常
            log.warn("process error:", ex);
            return exceptionResult(openAccountContext, ex);
        }
    }

    protected ProcessResult exceptionResult(OpenAccountContext openAccountContext, Exception ex) {
        AccountDo accountDo = AccountDo.builder().accountStatus(AccountStatus.FAILED).statusDesc(ex.getMessage()).accountId(openAccountContext.getAccountId()).build();
        accountRepository.updateByAccountId(accountDo);
        return createErrorProcessResult(ex.getMessage());
    }

    protected abstract ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext);


}
