package cn.caijiajia.loancore.repository;

import cn.caijiajia.loancore.common.constant.Constants;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.dal.dao.*;
import cn.caijiajia.loancore.dal.dao.domain.*;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.mapper.AccountMapper;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.function.util.IntegerUtil;
import cn.caijiajia.loancore.repository.dto.AccountDTO;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <pre>
 * 信贷账户相关存储代理
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/19
 */
@Service
public class AccountRepositoryProxy {

    @Autowired
    private DaoFactory daoFactory;

    /**
     * 保存账户配置
     *
     * @param accountDTO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAccountConfig(AccountDTO accountDTO) {
        // 保存或更新账户配置
        AccountConfigDO accountConfig = accountDTO.getAccountConfig();
        final IAccountConfigDao accountConfigDao = daoFactory.getDao(IAccountConfigDao.class);
        final AccountConfigDO currentAccountConfig = accountConfigDao.findAccountConfig(accountConfig.getAccountId());
        if (currentAccountConfig != null) {
            AccountMapper.INSTANCE.updateAccountConfig(accountConfig, currentAccountConfig);
            accountConfigDao.save(currentAccountConfig);
        } else {
            accountConfigDao.save(accountConfig);
        }
        // 保存或更新账户映射
        final IAccountMappingDao accountMappingDao = daoFactory.getDao(IAccountMappingDao.class);
        final List<AccountMappingDO> accountMappingList = accountDTO.getAccountMappingList();
        for (AccountMappingDO accountMapping : accountMappingList) {
            final AccountMappingDO currentAccountMapping = accountMappingDao.findAccountMapping(accountMapping.getProductCd(), accountMapping.getAssetId(), accountMapping.getChannel());
            if (currentAccountMapping != null) {
                AccountMapper.INSTANCE.updateAccountMapping(accountMapping, currentAccountMapping);
                accountMappingDao.save(currentAccountMapping);
            } else {
                accountMappingDao.save(accountMapping);
            }
        }
    }

    /**
     * 保存客户和账户
     *
     * @param accountDO
     * @param customerSummaryDO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAccountAndCustomer(AccountDO accountDO, CustomerSummaryDO customerSummaryDO) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        accountDao.save(accountDO);
        final ICustomerSummaryDao customerSummaryDao = daoFactory.getDao(ICustomerSummaryDao.class);
        customerSummaryDao.save(customerSummaryDO);
    }

    /**
     * 保存账户
     *
     * @param accountDO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveAccount(AccountDO accountDO) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        accountDao.save(accountDO);
    }

    /**
     * 保存客户
     *
     * @param customerSummaryDO
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveCustomer(CustomerSummaryDO customerSummaryDO) {
        final ICustomerSummaryDao customerSummaryDao = daoFactory.getDao(ICustomerSummaryDao.class);
        customerSummaryDao.save(customerSummaryDO);
    }

    /**
     * 根据变化的贷款更新account
     * @param loanList
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateAccountAndCustomer(List<LoanDO> loanList) {
        List<String> uidList = loanList.stream().map(LoanDO::getUid).distinct().collect(Collectors.toList());
        ExceptionUtils.checkArgument(uidList.size() == 1);
        String uid = uidList.get(0);
        List<String> accountNos = loanList.stream().map(LoanDO::getLoanAcctNo).distinct().collect(Collectors.toList());
        accountNos.forEach(accountNo-> statAccount(uid, accountNo));
        List<String> customerNos = loanList.stream().map(LoanDO::getCustId).distinct().collect(Collectors.toList());
        customerNos.forEach(customerNo-> statCustomerSummary(uid, customerNo));
    }

    /**
     * 查询信贷账户
     * 如果匹配不到信贷账户，则抛出异常
     *
     * @param uid       用户id
     * @param productCd 产品
     * @param assetId   资产
     * @param channel   渠道
     * @return 信贷账户
     */
    public AccountDTO queryAccount(String uid, String productCd, String assetId, String channel) {
        final AccountMappingDO accountMapping = queryAccountMapping(productCd, assetId, channel);
        final String accountId = accountMapping.getAccountId();
        // 账户查询
        final AccountDO account = findAccountByAccountId(uid, accountId);
        // 账户配置查询
        final IAccountConfigDao accountConfigDao = daoFactory.getDao(IAccountConfigDao.class);
        final AccountConfigDO accountConfig = accountConfigDao.findAccountConfig(accountId);
        // 构建返回
        return new AccountDTO().setAccount(account).setAccountMappingList(Lists.newArrayList(accountMapping)).setAccountConfig(accountConfig);
    }

    /**
     * 查询客户下全部信贷账户
     *
     * @param uid
     * @param accountId
     * @return
     */
    public AccountDO findAccountByAccountId(String uid, String accountId) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        return accountDao.findAccountByAccountId(uid, accountId);
    }

    /**
     * 查询客户下全部信贷账户
     *
     * @param uid 当前uid
     * @return 信贷账户列表
     */
    public List<AccountDO> findAccountList(String uid) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        return accountDao.findAccountList(uid);
    }



    /**
     * 查询信贷账户映射
     * 如果匹配不到，则以默认规则映射
     * 均匹配不到则抛出异常
     *
     * @param productCd 产品
     * @param assetId   资产
     * @param channel   渠道
     * @return 信贷账户映射
     */
    public AccountMappingDO queryAccountMapping(String productCd, String assetId, String channel) {
        final IAccountMappingDao accountMappingDao = daoFactory.getDao(IAccountMappingDao.class);
        AccountMappingDO accountMapping = accountMappingDao.findAccountMapping(productCd, assetId, channel);
        if  (accountMapping == null) {
            accountMapping = accountMappingDao.findAccountMapping(productCd, Constants.UNCHECK_FLAG, channel);
        }
        if  (accountMapping == null) {
            accountMapping = accountMappingDao.findAccountMapping(productCd, assetId, Constants.UNCHECK_FLAG);
        }
        if  (accountMapping == null) {
            accountMapping = accountMappingDao.findAccountMapping(productCd, Constants.UNCHECK_FLAG, Constants.UNCHECK_FLAG);
        }
        ExceptionUtils.checkArgument(accountMapping != null, ErrorResponseEnum.ACCOUNT_MAPPING_NOT_EXIST);
        return accountMapping;
    }

    /**
     * 查询客户下全部信贷账户
     *
     * @param uid
     * @param customerNo
     * @return
     */
    public List<AccountDO> queryAccountList(String uid, String customerNo) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        return accountDao.findAccountList(uid, customerNo);
    }

    /**
     * 查询指定信贷账户
     *
     * @param uid
     * @param loanAcctNo
     * @return
     */
    public AccountDO queryAccount(String uid, String loanAcctNo) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        return accountDao.findAccountByLoanAcctNo(uid, loanAcctNo);
    }

    /**
     * 查询信贷账户
     *
     * @param uid 用户uid
     * @return 信贷账户
     */
    public List<AccountDO> queryAccountList(String uid) {
        final IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);
        return accountDao.findAccountList(uid);
    }

    /**
     * 查询指定客户汇总信息
     *
     * @param uid
     * @param customerNo
     * @return
     */
    public CustomerSummaryDO queryCustomerSummary(String uid, String customerNo) {
        final ICustomerSummaryDao customerSummaryDao = daoFactory.getDao(ICustomerSummaryDao.class);
        return customerSummaryDao.findCustomerSummaryByCustomerNo(uid, customerNo);
    }

    /**
     * 查询指定客户汇总信息
     *
     * @param uid 用户uid
     * @return 客户信息
     */
    public CustomerSummaryDO queryCustomerSummaryByUid(String uid) {
        final ICustomerSummaryDao customerSummaryDao = daoFactory.getDao(ICustomerSummaryDao.class);
        List<CustomerSummaryDO> customerSummaryList = customerSummaryDao.findCustomerSummaryList(uid);
        if (CollectionUtils.isNotEmpty(customerSummaryList)) {
            return customerSummaryList.get(0);
        }
        return null;
    }

    /**
     * 查询客户号
     *
     * @param uid 用户uid
     * @return 客户号
     */
    public String queryCustomerNoByUid(String uid) {
        CustomerSummaryDO customerSummaryDO = this.queryCustomerSummaryByUid(uid);
        return Optional
                .ofNullable(customerSummaryDO)
                .map(CustomerSummaryDO::getCustomerNo)
                .orElse(null);
    }

    /**
     * 信贷账户统计
     * 统计信贷账户下在贷订单累计
     */
    @Transactional(rollbackFor = Exception.class)
    public void statAccount(String uid, String loanAcctNo) {
        final AccountDO account = this.queryAccount(uid, loanAcctNo);
        ExceptionUtils.checkArgumentWithExtraMsg(account != null, ErrorResponseEnum.ACCOUNT_NOT_EXIST, uid);
        final ITermDao termDao = daoFactory.getDao(ITermDao.class);
        final List<TermDO> termList = termDao.findTermListByAcct(account.getUid(), account.getAccountNo());
//        List<TermDO> noSettleTerms = termList.stream().filter(term -> TermStatus.LEND_STATUS_LIST.contains(term.getTermStatus())).collect(Collectors.toList());
        statAccount(account, termList);
        this.saveAccount(account);
    }

    /**
     *
     * @param account 账户信息
     * @param allTermList  用户【全量】分期数据
     */
    public static void statAccount(AccountDO account, List<TermDO> allTermList) {
        if (CollectionUtils.isNotEmpty(allTermList)) {
            // 在贷本金
            final int loanPrinSum = allTermList.stream().mapToInt(TermDO::getUnpaidPrin).sum();
            account.setLoanPrincipal(loanPrinSum);
            // 逾期天数
            final Integer maxOverdueDays = allTermList.stream().filter(loan -> loan.getOverdueDays() != null).max(Comparator.comparing(TermDO::getOverdueDays)).map(TermDO::getOverdueDays).orElse(IntegerUtil.ZERO);
            account.setOverdueDays(maxOverdueDays);
            final Integer hstMaxOverdueDays = account.getHstMaxOverdueDays();
            if (maxOverdueDays.compareTo(hstMaxOverdueDays) > 0) {
                account.setHstMaxOverdueDays(maxOverdueDays);
            }
            // 逾期阶段
            final OverDueStage hstMaxOverdueStage = account.getHstMaxOverdueStage();
            final OverDueStage maxOverdueStage = allTermList.stream().filter(loan -> loan.getOverdueStage() != null).max(Comparator.comparing(TermDO::getOverdueStage)).map(TermDO::getOverdueStage).orElse(OverDueStage.M0);
            account.setOverdueStage(maxOverdueStage);
            if (maxOverdueStage.getMin() > hstMaxOverdueStage.getMin()) {
                account.setHstMaxOverdueStage(maxOverdueStage);
            }
        }
    }

    /**
     * 账户客户汇总数据更新
     * @param uid   待处理uid
     */
    @Transactional(rollbackFor = Exception.class)
    public void statCustomerAndAccount(String uid) {
        // ~ 统计账户
        List<AccountDO> accountDOS = this.queryAccountList(uid);
        accountDOS.forEach(accountDO -> statAccount(uid, accountDO.getAccountNo()));
        // ~ 统计客户
        statCustomerSummary(uid, null);
    }

    /**
     * 客户信息统计
     * 统计客户下信贷账户累计
     */
    @Transactional(rollbackFor = Exception.class)
    public void statCustomerSummary(String uid, String customerNo) {
        final CustomerSummaryDO customerSummary = this.queryCustomerSummaryByUid(uid);
        // 数据迁移阶段customer_no会变，先不以customer_no作为查询条件
//        final CustomerSummaryDO customerSummary = this.queryCustomerSummary(uid, customerNo);
        ExceptionUtils.checkArgumentWithExtraMsg(customerSummary != null, ErrorResponseEnum.ACCOUNT_CUSTOMER_NOT_EXIST, uid);
        final List<AccountDO> accountList = this.queryAccountList(customerSummary.getUid(), customerSummary.getCustomerNo());
        startCustomerSummary(customerSummary, accountList);
        this.saveCustomer(customerSummary);
    }

    public static void startCustomerSummary(CustomerSummaryDO customerSummary, List<AccountDO> allAccountList) {
        if (CollectionUtils.isNotEmpty(allAccountList)) {
            // 在贷本金
            final int loanPrinSum = allAccountList.stream().mapToInt(AccountDO::getLoanPrincipal).sum();
            customerSummary.setLoanPrincipal(loanPrinSum);
            // 逾期天数
            final Integer maxOverdueDays = allAccountList.stream().max(Comparator.comparing(AccountDO::getOverdueDays)).map(AccountDO::getOverdueDays).orElse(IntegerUtil.ZERO);
            customerSummary.setOverdueDays(maxOverdueDays);
            final Integer hstMaxOverdueDays = customerSummary.getHstMaxOverdueDays();
            if (maxOverdueDays.compareTo(hstMaxOverdueDays) > 0) {
                customerSummary.setHstMaxOverdueDays(maxOverdueDays);
            }
            // 逾期阶段
            final OverDueStage hstMaxOverdueStage = customerSummary.getHstMaxOverdueStage();
            final OverDueStage maxOverdueStage = allAccountList.stream().max(Comparator.comparing(AccountDO::getOverdueStage)).map(AccountDO::getOverdueStage).orElse(OverDueStage.M0);
            customerSummary.setOverdueStage(maxOverdueStage);
            if (maxOverdueStage.getMin() > hstMaxOverdueStage.getMin()) {
                customerSummary.setHstMaxOverdueStage(maxOverdueStage);
            }
        }
    }
}
