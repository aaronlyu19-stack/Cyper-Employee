package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.client.feign.paygw.IAccountManagePayGwClient;
import cn.caijiajia.payment.domain.bo.common.context.UpdateAccountContext;
import cn.caijiajia.payment.mgr.service.payconfig.BizCodeService;
import cn.caijiajia.payment.repository.manager.master.IAccountDetailRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountLogRepository;
import cn.caijiajia.payment.repository.manager.master.IAccountRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 更新账户流程
 *
 * @author: wuqingwu
 * @create: 2025/08/27 13:52
 */
@Slf4j
@Component
public abstract class BaseUpdateAccountProcess extends BaseBizFlowProcess<UpdateAccountContext> {

    @Autowired
    protected IAccountLogRepository accountLogRepository;
    @Autowired
    protected IAccountDetailRepository accountDetailRepository;
    @Autowired
    protected BizCodeService bizCodeService;
    @Autowired
    protected IAccountRepository accountRepository;
    @Autowired
    protected IAccountManagePayGwClient accountManagePayGwClient;

    @Override
    protected ProcessResult doProcess(ProcessContext<UpdateAccountContext> processContext, UpdateAccountContext updateAccountContext) {
        try {
            // 执行节点
            return process(processContext, updateAccountContext);
        } catch (Exception ex) {
            // 系统异常
            log.warn("process error:", ex);
            return exceptionResult(updateAccountContext, ex);
        }
    }

    protected ProcessResult exceptionResult(UpdateAccountContext updateAccountContext, Exception ex) {
        return createErrorProcessResult(ex.getMessage());
    }

    protected abstract ProcessResult process(ProcessContext<UpdateAccountContext> processContext, UpdateAccountContext updateAccountContext);


}
