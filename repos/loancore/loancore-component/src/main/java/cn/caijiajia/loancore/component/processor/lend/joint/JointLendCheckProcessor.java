package cn.caijiajia.loancore.component.processor.lend.joint;

import cn.caijiajia.loancore.common.bean.JointSubLoanInfo;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.lend.LendConfig;
import cn.caijiajia.loancore.component.processor.lend.BaseLendProcessor;
import cn.caijiajia.loancore.component.processor.lend.context.JointLendIncomeContext;
import cn.caijiajia.loancore.dal.dao.domain.AccountConfigDO;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 接口入账校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class JointLendCheckProcessor extends BaseLendProcessor<JointLendIncomeContext> {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(JointLendIncomeContext context) {
        LendConfig lendConfig = context.getLendConfig();
        LoanBO loan = context.getLoan();
        ExceptionUtils.checkArgument(lendConfig.getJointLoanConfig() != null
                && lendConfig.getJointLoanConfig().isJointLoan(), ErrorResponseEnum.LEND_JOINT_LOAN_CONFIG_ERROR);
        ExceptionUtils.checkArgument(CollectionUtils.isNotEmpty(loan.getJointSubLoanInfoList()), ErrorResponseEnum.LEND_JOINT_LOAN_SUB_INFO_ERROR);
        int sumPrin = loan.getJointSubLoanInfoList().stream().mapToInt(JointSubLoanInfo::getPrincipal).sum();
        ExceptionUtils.checkArgument(sumPrin == loan.getWithdrawAmt(), ErrorResponseEnum.LEND_JOINT_LOAN_SUB_INFO_ERROR);

        // 检查信贷账户
        final AccountDTO accountDTO = accountRepositoryProxy.queryAccount(loan.getUid(), loan.getProductCd(), loan.getAssetId(), loan.getChannel());
        ExceptionUtils.checkArgumentWithExtraMsg(accountDTO != null && accountDTO.getAccount() != null, ErrorResponseEnum.ACCOUNT_NOT_EXIST, loan.getUid());
        // 检查信贷账户配置
        final AccountDO account = accountDTO.getAccount();
        final AccountConfigDO accountConfig = accountDTO.getAccountConfig();
        loan.setLoanAcctNo(account.getAccountNo()).setRepaymentDay(account.getPmtDay()).setStmtDay(account.getStmtDay());
        loan.setCustomerNo(account.getCustomerNo());
        // 检查在贷总额
        ExceptionUtils.checkArgument(accountConfig.getLoanPrincipalLimit().compareTo(IntegerUtil.sum(account.getLoanPrincipal(), loan.getWithdrawAmt())) > 0
                , ErrorResponseEnum.LEND_PRINCIPAL_OVER_LIMIT, String.format("在贷总额超限:%s-%s-%s-%s", loan.getUid(), loan.getWithdrawAmt(), account.getLoanPrincipal(), accountConfig.getLoanPrincipalLimit()));
        // 检查借款利率
        ExceptionUtils.checkArgument(accountConfig.getLoanIntRateUpperLimit().compareTo(loan.getInterestRate()) >= 0 && accountConfig.getLoanIntRateLowerLimit().compareTo(loan.getInterestRate()) <= 0
                , ErrorResponseEnum.LEND_RATE_OVER_LIMIT, String.format("借款利率超限:%s-%s-%s-%s", loan.getUid(), loan.getInterestRate(), accountConfig.getLoanIntRateUpperLimit(), accountConfig.getLoanIntRateLowerLimit()));
        // 检查借款年限
        final Integer loanTermLimit = accountConfig.getLoanYearLimit() * 12;
        ExceptionUtils.checkArgument(loanTermLimit.compareTo(loan.getLoanTerm()) >= 0
                , ErrorResponseEnum.LEND_YEAR_OVER_LIMIT, String.format("借款年限超限:%s-%s-%s", loan.getUid(), loan.getLoanTerm(), accountConfig.getLoanYearLimit()));
        // 检查借款期数
        ExceptionUtils.checkArgument(accountConfig.getLoanTermLimit().compareTo(loan.getLoanTerm()) >= 0
                , ErrorResponseEnum.LEND_TERM_OVER_LIMIT, String.format("借款期数超限:%s-%s-%s", loan.getUid(), loan.getLoanTerm(), accountConfig.getLoanTermLimit()));
        return ExecuteStatus.CONTINUE;
    }


}
