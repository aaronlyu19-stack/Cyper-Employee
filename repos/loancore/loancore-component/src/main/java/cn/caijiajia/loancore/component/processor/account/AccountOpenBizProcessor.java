package cn.caijiajia.loancore.component.processor.account;

import cn.caijiajia.loancore.common.resp.AccountOpenResp;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.manager.AccountManager;
import cn.caijiajia.loancore.component.processor.BaseCommonProcessor;
import cn.caijiajia.loancore.component.bo.account.AccountBO;
import cn.caijiajia.loancore.component.bo.account.AccountConfig;
import cn.caijiajia.loancore.component.processor.account.context.AccountOpenContext;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.domain.CustomerSummaryDO;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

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
public class AccountOpenBizProcessor extends BaseCommonProcessor<AccountOpenContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private AccountManager accountManager;

    @Override
    protected ExecuteStatus doProcess(AccountOpenContext context) {
        final AccountBO accountBO = context.getAccount();
        final AccountConfig accountConfig = context.getAccountConfig();
        final LocalDate businessDate = context.getBusinessDate();
        // 查询信贷账户映射
        final AccountMappingDO accountMappingDO = accountRepositoryProxy.queryAccountMapping(accountBO.getProductCd(), accountBO.getAssetId(), accountBO.getChannel());
        // 执行开户
        final AccountDO accountDO = accountManager.newAccount(accountBO, accountMappingDO, accountConfig, businessDate);
        // 数据迁移阶段customer_no会变，先不以customer_no作为查询条件
//        CustomerSummaryDO customerSummary = accountRepositoryProxy.queryCustomerSummary(accountDO.getUid(), accountDO.getCustomerNo());
        CustomerSummaryDO customerSummary = accountRepositoryProxy.queryCustomerSummaryByUid(accountDO.getUid());
        if (customerSummary == null) {
            customerSummary = accountManager.newCustomerSummary(accountDO);
            accountRepositoryProxy.saveAccountAndCustomer(accountDO, customerSummary);
        } else {
            accountRepositoryProxy.saveAccount(accountDO);
        }
        // 构建返回
        context.setResult(new AccountOpenResp().setAccountNo(accountDO.getAccountNo()));
        return ExecuteStatus.CONTINUE;
    }

}
