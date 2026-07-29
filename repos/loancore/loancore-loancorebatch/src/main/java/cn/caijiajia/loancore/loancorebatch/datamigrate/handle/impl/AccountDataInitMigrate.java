package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl;

import cn.caijiajia.loancore.common.type.AccountStatus;
import cn.caijiajia.loancore.common.type.OverDueStage;
import cn.caijiajia.loancore.component.aspect.distributed.DistLock;
import cn.caijiajia.loancore.component.manager.AccountManager;
import cn.caijiajia.loancore.dal.dao.domain.AccountDO;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import cn.caijiajia.loancore.repository.AccountRepositoryProxy;
import cn.caijiajia.loancore.utils.DefaultUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/12/5 6:33 PM
 */
@Component
@Slf4j
public class AccountDataInitMigrate implements IDataHandleService {

    @Autowired
    private AccountRepositoryProxy accountRepositoryProxy;
    @Autowired
    private AccountManager accountManager;

    @Override
    @DistLock(lockKeyPreFix = "migrate:account:", lockKey = "#migrateDetail.uid")
    public void handle(DataMigrateDetailDO migrateDetail) {
        log.info("accountMigrate:" + JSONObject.toJSONString(migrateDetail));
        String uid = migrateDetail.getUid();
        JSONObject jsonObject = JSONObject.parseObject(migrateDetail.getDynamicFields());
        String customerNo = jsonObject.getString("customer_no");
        String accountId = jsonObject.getString("account_id");
        Integer stmtDay= DefaultUtil.strToInteger(jsonObject.getString("stmt_day"));
        Integer pmtDay = DefaultUtil.strToInteger(jsonObject.getString("pmt_dat"));
        Integer defaultTerm = DefaultUtil.strToInteger(jsonObject.getString("default_term"));
        LocalDate openDate = jsonObject.getObject("open_date", LocalDate.class);
        LocalDateTime createdAt = jsonObject.getObject("created_at", LocalDateTime.class);
        LocalDateTime updatedAt = jsonObject.getObject("updated_at", LocalDateTime.class);
        AccountDO account = accountRepositoryProxy.findAccountByAccountId(migrateDetail.getUid(), accountId);
        if (account == null) {
            account = new AccountDO();
            account.setCustomerNo(customerNo);
            account.setUid(uid);
            account.setAccountId(accountId);
            account.setAccountNo(accountManager.buildAccountNo(accountId, customerNo));
            account.setAccountStatus(AccountStatus.N);
            account.setOpenDate(openDate);
            account.setStmtDay(stmtDay);
            account.setPmtDay(pmtDay);
            account.setDefaultTerm(defaultTerm);
            account.setOverdueDays(0);
            account.setLoanPrincipal(0);
            account.setOverdueStage(OverDueStage.M0);
            account.setHstMaxOverdueDays(0);
            account.setHstMaxOverdueStage(OverDueStage.M0);
            account.setCreatedAt(createdAt);
            account.setUpdatedAt(updatedAt);
            accountRepositoryProxy.saveAccount(account);
        } else {
            // 若已存在，更新客户号，授信时间等字段
            account.setCreatedAt(createdAt);
            account.setUpdatedAt(updatedAt);
            account.setOpenDate(openDate);
            account.setCustomerNo(customerNo);
            account.setAccountNo(accountManager.buildAccountNo(accountId, customerNo));
            accountRepositoryProxy.saveAccount(account);
        }
    }
}
