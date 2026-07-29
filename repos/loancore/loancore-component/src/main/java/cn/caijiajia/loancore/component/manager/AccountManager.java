package cn.caijiajia.loancore.component.manager;

import cn.caijiajia.loancore.common.type.AccountStatus;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.Indicator;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.config.ProductConfig;
import cn.caijiajia.loancore.component.mapper.AccountBoMapper;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.function.account.AccountFunction;
import cn.caijiajia.loancore.function.bo.StmtRepayDay;
import cn.caijiajia.loancore.function.bo.input.CalcStmtDate;
import cn.caijiajia.loancore.function.util.ObjectUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * <pre>
 * 信贷账户管理器
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/9/3
 */
@Component
public class AccountManager {

    @Autowired
    private ProductConfig productConfig;

    /**
     * 新建信贷账户
     *
     * @param account
     * @param accountMapping
     * @return
     */
    public AccountDO newAccount(AccountBO account, AccountMappingDO accountMapping, AccountConfig accountConfig, LocalDate businessDate) {
        AccountDO accountDO = new AccountDO();
        accountDO.setUid(account.getUid());
        accountDO.setCustomerNo(account.getCustomerNo());
        accountDO.setAccountId(accountMapping.getAccountId());
        accountDO.setAccountNo(buildAccountNo(accountMapping.getAccountId(), account.getCustomerNo()));
        accountDO.setAccountStatus(AccountStatus.N);
        accountDO.setOpenDate(businessDate);
        accountDO.setOverdueStage(OverDueStage.M0);
        accountDO.setHstMaxOverdueStage(OverDueStage.M0);
        accountDO.setOverdueDays(0);
        accountDO.setHstMaxOverdueDays(0);
        accountDO.setLoanPrincipal(0);
        accountDO.setDefaultTerm(account.getDefaultTerm());
        // 计算账单日还款日
        if (Indicator.isTrue(accountConfig.getStmt())) {
            CalcStmtDate calcStmtDate = AccountBoMapper.INSTANCE.convertCalcStmtDate(accountConfig, businessDate);
            final StmtRepayDay stmtRepayDay = AccountFunction.calcStmtDate(calcStmtDate);
            accountDO.setStmtDay(stmtRepayDay.getStmtDay());
            accountDO.setPmtDay(stmtRepayDay.getPmtDay());
        }
        return accountDO;
    }

    public String buildAccountNo(String accountId,String customerNo) {
        final String accountNoSuffix = ObjectUtil.getWithoutNull(productConfig.getAccountNoSuffix().get(accountId), ErrorResponseEnum.ACCOUNT_SUFFIX_CONFIG_NOT_EXIST);
        return customerNo + accountNoSuffix;
    }

    /**
     * 新建信贷账户
     *
     * @param accountDO
     * @return
     */
    public CustomerSummaryDO newCustomerSummary(AccountDO accountDO) {
        CustomerSummaryDO customerSummaryDO = new CustomerSummaryDO();
        customerSummaryDO.setUid(accountDO.getUid());
        customerSummaryDO.setCustomerNo(accountDO.getCustomerNo());
        customerSummaryDO.setOverdueStage(accountDO.getOverdueStage());
        customerSummaryDO.setHstMaxOverdueStage(accountDO.getHstMaxOverdueStage());
        customerSummaryDO.setOverdueDays(accountDO.getOverdueDays());
        customerSummaryDO.setHstMaxOverdueDays(accountDO.getHstMaxOverdueDays());
        customerSummaryDO.setLoanPrincipal(accountDO.getLoanPrincipal());
        return customerSummaryDO;
    }
}
