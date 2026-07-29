package cn.caijiajia.loancore.component.processor.account;

import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.processor.account.context.AccountOpenContext;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 开户入账幂等检查组件
 * 检查是否已开户,如果重复构建幂等响应
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class AccountOpenIdempotentProcessor extends BaseCommonProcessor<AccountOpenContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(AccountOpenContext context) {
        final AccountBO account = context.getAccount();
        final AccountDTO accountDTO = accountRepositoryProxy.queryAccount(account.getUid(), account.getProductCd(), account.getAssetId(), account.getChannel());
        if (accountDTO.getAccount() != null) {
            context.setResult(new AccountOpenResp().setAccountNo(accountDTO.getAccount().getAccountNo()));
            return ExecuteStatus.STOP;
        }
        return ExecuteStatus.CONTINUE;
    }

}
