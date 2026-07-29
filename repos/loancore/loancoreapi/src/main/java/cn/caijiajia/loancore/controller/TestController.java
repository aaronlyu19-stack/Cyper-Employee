package cn.caijiajia.loancore.controller;

import cn.caijiajia.loancore.common.type.TaskStatus;
import cn.caijiajia.loancore.component.manager.LedgerManager;
import cn.caijiajia.loancore.component.service.LoanSyncService;
import cn.caijiajia.loancore.dal.dao.ILedgerSeqDao;
import cn.caijiajia.loancore.dal.dao.ILoanLogSyncTaskDao;
import cn.caijiajia.loancore.dal.dao.domain.AccountMappingDO;
import cn.caijiajia.loancore.dal.dao.domain.LedgerSeqDO;
import cn.caijiajia.loancore.dal.dao.domain.LoanLogSyncTaskDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.ZHXAccountMappingDaoImpl;
import cn.caijiajia.loancore.job.*;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;

/**
 * <pre>
 * 测试相关接口
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/13
 */
@Profile("local")
@RestController
public class TestController {

    @Autowired
    private CfgParameterOperationJob cfgParameterOperationJob;
    @Autowired
    private CfgLoanOperationJob cfgAccountingOperationJob;
    @Autowired
    private CfgProductOperationJob cfgProductOperationJob;
    @Autowired
    private LoanCodeConfigJob loanCodeConfigJob;
    @Autowired
    private AccountConfigJob accountConfigJob;
    @Autowired
    private SystemStatusJob systemStatusJob;
    @Autowired
    private StartJob startJob;
    @Autowired
    private LoanRechargeJob loanRechargeJob;
    @Autowired
    private CertificateSyncJob certificateSyncJob;
    @Autowired
    private LoanRechargeRetryJob loanRechargeRetryJob;
    @Autowired
    private DaoFactory daoFactory;
    @Autowired
    @Qualifier("lcBatchTaskExecutor")
    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private SyncLoanCodeJob syncLoanCodeJob;
    @Autowired
    private SyncLoanEventJob syncLoanEventJob;
    @Autowired
    private SyncSubLoanEventJob syncSubLoanEventJob;
    @Autowired
    private TestStartJob testStartJob;
    @Autowired
    private DataMigrateJob dataMigrateJob;
    @Autowired
    private DataBatchHandleJob dataBatchHandleJob;
    @Autowired
    private ZHXAccountMappingDaoImpl zhxAccountMappingDao;
    @Autowired
    private LedgerManager ledgerManager;
    @Autowired
    private ReverseJob reverseJob;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;
    @Autowired
    private LoanSyncService loanSyncService;
    @Autowired
    private ILoanLogSyncTaskDao loanLogSyncTaskDao;

    /**
     * syncLoanCodeJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/syncLoanCodeJob", produces = "application/json;charset=UTF-8")
    public JobResult syncLoanCodeJob(@RequestBody String externalData) {
        return syncLoanCodeJob.execute(externalData);
    }

    /**
     * syncLoanEventJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/syncLoanEventJob", produces = "application/json;charset=UTF-8")
    public JobResult syncLoanEventJob(@RequestBody String externalData) {
        return syncLoanEventJob.execute(externalData);
    }

    /**
     * syncSubLoanEventJobDs0
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/syncSubLoanEventJob", produces = "application/json;charset=UTF-8")
    public JobResult syncSubLoanEventJobDs0(@RequestBody String externalData) {
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingItem(1)
                .shardingTotal(2)
                .build();
        return syncSubLoanEventJob.execute(shardingContext, externalData);
    }

    /**
     * cfgParameterOperationJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/cfgParameterOperationJob", produces = "application/json;charset=UTF-8")
    public JobResult cfgParameterOperationJob(@RequestBody String externalData) {
        return cfgParameterOperationJob.execute(externalData);
    }

    /**
     * cfgAccountingOperationJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/cfgAccountingOperationJob", produces = "application/json;charset=UTF-8")
    public JobResult cfgAccountingOperationJob(@RequestBody String externalData) {
        return cfgAccountingOperationJob.execute(externalData);
    }

    /**
     * cfgProductOperationJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/cfgProductOperationJob", produces = "application/json;charset=UTF-8")
    public JobResult cfgProductOperationJob(@RequestBody String externalData) {
        return cfgProductOperationJob.execute(externalData);
    }

    /**
     * dataMigrateJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/dataMigrateJob", produces = "application/json;charset=UTF-8")
    public JobResult dataMigrateJob(@RequestBody String externalData) {
        return dataMigrateJob.execute(externalData);
    }

    /**
     * dataBatchHandleJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/dataBatchHandleJob", produces = "application/json;charset=UTF-8")
    public JobResult dataBatchHandleJob(@RequestBody String externalData) {
        return dataBatchHandleJob.execute(externalData);
    }

    /**
     * loanCodeConfigJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/loanCodeConfigJob", produces = "application/json;charset=UTF-8")
    public JobResult loanCodeConfigJob(@RequestBody String externalData) {
        return loanCodeConfigJob.execute(externalData);
    }

    /**
     * accountConfigJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @PostMapping(value = "/test/accountConfigJob", produces = "application/json;charset=UTF-8")
    public JobResult accountConfigJob(@RequestBody String externalData) {
        return accountConfigJob.execute(externalData);
    }

    /**
     * systemStatusJob
     *
     * @param externalData externalData
     * @return JobResult
     */
    @GetMapping(value = "/test/systemStatusJob", produces = "application/json;charset=UTF-8")
    public JobResult systemStatusJob(@RequestParam(value = "externalData", required = false) String externalData) {
        return systemStatusJob.execute(externalData);
    }

    /**
     * dailyCuttingJob
     *
     * @param externalData externalData
     */
    @GetMapping(value = "/test/dailyCuttingJob", produces = "application/json;charset=UTF-8")
    public void dailyCuttingJob(@RequestParam("externalData") String externalData) {
        for (int i = 0; i < 3; i++) {
            ShardingContext shardingContext = ShardingContext.builder()
                    .shardingItem(i)
                    .build();
            taskExecutor.execute(() -> startJob.execute(shardingContext, externalData));
        }
    }

    /**
     * loanRechargeRetryJob
     *
     * @param externalData externalData
     */
    @PostMapping(value = "/test/loanRechargeRetryJob", produces = "application/json;charset=UTF-8")
    public void loanRechargeRetryJob(@RequestBody String externalData) {
        loanRechargeRetryJob.execute(externalData);
    }

    /**
     * testStartJob
     *
     * @param externalData externalData
     */
    @GetMapping(value = "/test/testStartJob", produces = "application/json;charset=UTF-8")
    public void testStartJob(@RequestParam("externalData") String externalData) {
        testStartJob.execute(externalData);
    }


    /**
     * testRechargeJob
     *
     * @param externalData externalData
     */
    @GetMapping(value = "/test/testRechargeJob", produces = "application/json;charset=UTF-8")
    public void testRechargeJob(@RequestParam("externalData") String externalData) {
        for (int i = 0; i < 3; i++) {
            ShardingContext shardingContext = ShardingContext.builder()
                    .shardingItem(i)
                    .build();
            taskExecutor.execute(() -> loanRechargeJob.execute(shardingContext, externalData));
        }
    }

    /**
     * testRechargeJob
     *
     * @param externalData externalData
     */
    @GetMapping(value = "/test/certificateSyncJob", produces = "application/json;charset=UTF-8")
    public void certificateSyncJob(@RequestParam("externalData") String externalData) {
        ShardingContext shardingContext = ShardingContext.builder()
                .shardingItem(0)
                .shardingTotal(1)
                .build();
        certificateSyncJob.execute(shardingContext, externalData);
    }

    /**
     * testBatchSave
     */
    @GetMapping(value = "/test/testBatchSave", produces = "application/json;charset=UTF-8")
    public void testBatchSave() {
        String json = "[{\"accountId\":\"TEST\",\"product_cd\":\"TEST\",\"created_by\":\"AUTO_SYS\",\"updated_by\":\"AUTO_SYS\",\"jpa_version\":0},{\"accountId\":\"TEST1\",\"product_cd\":\"TEST1\",\"channel\":\"TEST1\",\"created_by\":\"AUTO_SYS\",\"updated_by\":\"AUTO_SYS\",\"jpa_version\":0}]";
        List<AccountMappingDO> accountMappingDOS = JSON.parseArray(json, AccountMappingDO.class);
        zhxAccountMappingDao.save(accountMappingDOS);
    }

    /**
     * testBatchUpdate
     */
    @GetMapping(value = "/test/testBatchUpdate", produces = "application/json;charset=UTF-8")
    public void testBatchUpdate() {
        AccountMappingDO accountMapping = zhxAccountMappingDao.findAccountMapping("TEST", null, null);
        accountMapping.setAccountId("TEST3");
        zhxAccountMappingDao.update(accountMapping);
        AccountMappingDO accountMapping1 = zhxAccountMappingDao.findAccountMapping("TEST1", null, null);
        accountMapping1.setAccountId("TEST4");
        zhxAccountMappingDao.update(accountMapping1);
        List<AccountMappingDO> accountMappingDOS = Lists.newArrayList(accountMapping, accountMapping1);
        zhxAccountMappingDao.update(accountMappingDOS);
    }

    /**
     * nextLedgerManager
     *
     * @param uid    uid
     * @param billNo billNo
     */
    @GetMapping(value = "/test/nextLedgerManager", produces = "application/json;charset=UTF-8")
    public void nextLedgerManager(@RequestParam("uid") String uid, @RequestParam("billNo") String billNo) {
        LedgerSeqDO nextLedgerSeq = ledgerManager.getNextLedgerSeq(uid, billNo);
        ILedgerSeqDao ledgerSeqDao = daoFactory.getDao(ILedgerSeqDao.class);
        ledgerSeqDao.save(nextLedgerSeq);
    }

    @GetMapping(value = "/test/queryLoanCodeConfigMap", produces = "application/json;charset=UTF-8")
    public void queryLoanCodeConfigMap() {
        loanCodeRepositoryProxy.queryLoanCodeConfigMap();
    }

    /**
     * loanRechargeRetryJob
     *
     * @param externalData externalData
     */
    @PostMapping(value = "/test/reverseJob", produces = "application/json;charset=UTF-8")
    public void reverseJob(@RequestBody String externalData) {
        reverseJob.execute(externalData);
    }


        @GetMapping(value = "/test/loanLogIncome", produces = "application/json;charset=UTF-8")
    public void loanLogIncome(@RequestParam("uid") String uid, @RequestParam("billNo") String billNo) {
        List<LoanLogSyncTaskDO> tasks = loanLogSyncTaskDao.findAllByUidAndBillNo(uid, billNo,
                Lists.newArrayList(TaskStatus.FAILED.name(),
                        TaskStatus.RETRY.name(), TaskStatus.INIT.name()));
        tasks.stream()
                .sorted(Comparator.comparing(LoanLogSyncTaskDO::getShEventId))
                .forEach(task -> loanSyncService.handleLoanSyncTask(task));
    }
}
