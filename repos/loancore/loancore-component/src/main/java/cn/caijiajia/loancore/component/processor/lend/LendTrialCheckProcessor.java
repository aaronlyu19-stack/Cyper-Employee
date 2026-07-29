package cn.caijiajia.loancore.component.processor.lend;

import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.processor.lend.context.LendTrialContext;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 借款试算校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class LendTrialCheckProcessor extends BaseLendProcessor<LendTrialContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(LendTrialContext context) {
        final LoanBO loan = context.getLoan();
        // 检查信贷账户
        final AccountDTO accountDTO = accountRepositoryProxy.queryAccount(loan.getUid(), loan.getProductCd(), loan.getAssetId(), loan.getChannel());
        ExceptionUtils.checkArgumentWithExtraMsg(accountDTO != null && accountDTO.getAccount() != null, ErrorResponseEnum.ACCOUNT_NOT_EXIST, loan.getUid() );
        // 检查信贷账户配置
        final AccountDO account = accountDTO.getAccount();
        loan.setLoanAcctNo(account.getAccountNo()).setRepaymentDay(account.getPmtDay()).setStmtDay(account.getStmtDay());
        return ExecuteStatus.CONTINUE;
    }


}
