package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.IAccountDao;
import cn.caijiajia.loancore.dal.dao.ILoanDao;
import cn.caijiajia.loancore.dal.dao.ITermDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanDO;
import cn.caijiajia.loancore.dal.dao.domain.TermDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 修复账户信息
 *
 * @description: ZHXFixAccountNo
 * @author: zfl
 * @create: 2025-12-04 10:53
 **/
@Slf4j
@Service
public class ZHXFixAccountNo implements IDataHandleService {

    private static final String OLD_ACCOUNT_ID = "CREDIT_GURANTEE";
    private static final String NEW_ACCOUNT_ID = "CREDIT_GUARANTEE";

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;

    @Autowired
    private DaoFactory daoFactory;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        log.info("ZHXFixAccountNo:{}", JSONObject.toJSONString(dataMigrateDetail));
        String uid = dataMigrateDetail.getUid();

        List<AccountDO> accountList = accountRepositoryProxy.findAccountList(uid);
        List<AccountDO> accountDOS = accountList.stream()
                .filter(account -> Lists.newArrayList(OLD_ACCOUNT_ID, NEW_ACCOUNT_ID).contains(account.getAccountId()))
                .collect(Collectors.toList());

        if (CollectionUtils.isEmpty(accountDOS)) {
            log.info("未找到需要修复的账户数据, uid:{}", uid);
            return;
        }

        IAccountDao accountDao = daoFactory.getDao(IAccountDao.class);

        // 处理账户数据
        if (accountDOS.size() == 2) {
            // 如果有两条数据，删除accountId为CREDIT_GURANTEE的数据
            // 将accountId为CREDIT_GUARANTEE的customer_no的后三位替换为003
            handleTwoAccounts(accountDOS, accountDao, uid);
        } else if (accountDOS.size() == 1) {
            // 如果只有一条数据，将accountId更改为CREDIT_GUARANTEE
            // 并将customer_no的后三位替换为003
            handleOneAccount(accountDOS.get(0), accountDao, uid);
        } else {
            log.warn("账户数据异常，数量大于2, uid:{}, size:{}", uid, accountDOS.size());
        }

        // 修复cls_loan和cls_term���的product_cd和product_sub_cd
        fixLoanAndTermProductInfo(uid);

        log.info("ZHXFixAccountNo完成, uid:{}", uid);
    }

    /**
     * 处理两条账户数据的情况
     */
    private void handleTwoAccounts(List<AccountDO> accountDOS, IAccountDao accountDao, String uid) {
        AccountDO oldAccount = null;
        AccountDO newAccount = null;

        for (AccountDO account : accountDOS) {
            if (OLD_ACCOUNT_ID.equals(account.getAccountId())) {
                oldAccount = account;
            } else if (NEW_ACCOUNT_ID.equals(account.getAccountId())) {
                newAccount = account;
            }
        }

        // 删除旧账户（CREDIT_GURANTEE）
        if (oldAccount != null) {
            // 注意：这里需要实际的删除方法，如果DAO没有提供删除方法，需要使用其他方式
            log.info("准备删除旧账户, uid:{}, accountId:{}, accountNo:{}",
                    uid, oldAccount.getAccountId(), oldAccount.getAccountNo());
            // 如果需要删除，可以通过设置状态或调用删除方法
            accountDao.deleteAccount(oldAccount); // 根据实际API调整
        }

        // 修改新账户的customer_no后三位为003
        if (newAccount != null) {
            String accountNo = newAccount.getAccountNo();
            if (accountNo != null && accountNo.length() >= 3) {
                String newAccountNo = accountNo.substring(0, accountNo.length() - 3) + "003";
                newAccount.setAccountNo(newAccountNo);
                accountDao.save(newAccount);
                log.info("修改新账户account_no, uid:{}, accountNo:{}, newAccountNo:{}",
                        uid, accountNo, newAccountNo);
            }
        }
    }

    /**
     * 处理一条账户数据的情况
     */
    private void handleOneAccount(AccountDO account, IAccountDao accountDao, String uid) {
        // 将accountId更改为CREDIT_GUARANTEE
        account.setAccountId(NEW_ACCOUNT_ID);

        // 将customer_no的后三位替换为003
        String accountNo = account.getAccountNo();
        if (accountNo != null && accountNo.length() >= 3) {
            String newAccountNo = accountNo.substring(0, accountNo.length() - 3) + "003";
            account.setAccountNo(newAccountNo);
            log.info("修改账户信息, uid:{}, accountId:{}->{}, newAccountNo:{}->{}",
                    uid, OLD_ACCOUNT_ID, NEW_ACCOUNT_ID, accountNo, newAccountNo);
        }

        accountDao.save(account);
    }

    /**
     * 修复cls_loan和cls_term表的product_cd和product_sub_cd
     */
    private void fixLoanAndTermProductInfo(String uid) {
        ILoanDao loanDao = daoFactory.getDao(ILoanDao.class);
        ITermDao termDao = daoFactory.getDao(ITermDao.class);

        // 查询并修复cls_loan表
        List<LoanDO> loanList = loanDao.findLoanList(uid);
        if (CollectionUtils.isNotEmpty(loanList)) {
            List<LoanDO> loansToUpdate = loanList.stream()
                    .filter(loan -> OLD_ACCOUNT_ID.equals(loan.getProductCd()) || NEW_ACCOUNT_ID.equals(loan.getProductCd()))
                    .collect(Collectors.toList());

            for (LoanDO loan : loansToUpdate) {
                loan.setProductCd(NEW_ACCOUNT_ID);
                String productSubCd = loan.getProductSubCd().replace(OLD_ACCOUNT_ID, NEW_ACCOUNT_ID);
                loan.setProductSubCd(productSubCd);
                log.info("修改loan产品信息, uid:{}, billNo:{}, loanTerm:{}, productSubCd:{}",
                        uid, loan.getBillNo(), loan.getLoanTerm(), productSubCd);
            }

            if (!loansToUpdate.isEmpty()) {
                loanDao.saveAll(loansToUpdate);
                log.info("批量更新cls_loan表完成, uid:{}, 更新记录数:{}", uid, loansToUpdate.size());
            }
        }

        // 查询并修复cls_term表
        List<TermDO> termList = termDao.findTermList(uid);
        if (CollectionUtils.isNotEmpty(termList)) {
            List<TermDO> termsToUpdate = termList.stream()
                    .filter(term -> OLD_ACCOUNT_ID.equals(term.getProductCd()) || NEW_ACCOUNT_ID.equals(term.getProductCd()))
                    .collect(Collectors.toList());

            for (TermDO term : termsToUpdate) {
                term.setProductCd(NEW_ACCOUNT_ID);
                // 对于term，我们需要从对应的loan获取loanTerm
                String productSubCd = term.getProductSubCd().replace(OLD_ACCOUNT_ID, NEW_ACCOUNT_ID);
                term.setProductSubCd(productSubCd);
                log.info("修改term产品信息, uid:{}, termId:{}, billNo:{},productSubCd:{}",
                        uid, term.getTermId(), term.getBillNo(), productSubCd);
            }

            if (!termsToUpdate.isEmpty()) {
                termDao.saveAll(termsToUpdate);
                log.info("批量更新cls_term表完成, uid:{}, 更新记录数:{}", uid, termsToUpdate.size());
            }
        }
    }
}
