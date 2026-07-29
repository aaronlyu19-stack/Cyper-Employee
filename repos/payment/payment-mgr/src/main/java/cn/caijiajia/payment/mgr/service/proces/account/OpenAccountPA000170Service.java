package cn.caijiajia.payment.mgr.service.proces.account;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.common.constant.BizFlowMgrConstants;
import cn.caijiajia.payment.common.enums.AccountStatus;
import cn.caijiajia.payment.domain.bo.common.context.OpenAccountContext;
import cn.caijiajia.payment.domain.dto.account.AccountDo;
import cn.caijiajia.payment.mgr.service.account.AccountManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 二次开户成功后处理
 * 同步资料信息
 *
 * @author: wuqingwu
 * @create: 2025/05/20 11:01
 */
@Service(BizFlowMgrConstants.OPEN_ACCOUNT_PROCESS_PA000170)
public class OpenAccountPA000170Service extends BaseOpenAccountProcess{

    @Autowired
    private AccountManageService accountManageService;


    @Override
    protected ProcessResult process(ProcessContext<OpenAccountContext> processContext, OpenAccountContext openAccountContext) {
        AccountDo accountDo = accountRepository.getByAccountId(openAccountContext.getAccountId());
        //失败不处理
        if(AccountStatus.FAILED.equals(accountDo.getAccountStatus())){
            return createSuccessProcessResult();
        }
        //非正常状态校验
        if(!AccountStatus.SUCCESS.equals(accountDo.getAccountStatus())){
            return createPausedProcessResult("账户状态异常");
        }
        accountManageService.refreshSecondAccountInfo(accountDo);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "二次开户成功后处理";
    }

    @Override
    protected ProcessResult exceptionResult(OpenAccountContext openAccountContext, Exception ex) {
        return createPausedProcessResult(ex.getMessage());
    }
}
