package cn.sunline.batch.controller;

import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.sunline.batch.exectorJob.*;
import cn.sunline.batch.exectorJob.ClsLoanArchJob;
import cn.sunline.batch.exectorJob.ClsTermArchJob;
import cn.sunline.batch.exectorJob.ClsTermArchRevertJob;
import cn.sunline.batch.exectorJob.dataclean.DcpLendFailOrderCleanJob;
import cn.sunline.batch.exectorJob.datafix.DataFixJob;
import cn.sunline.batch.exectorJob.datamigrate.*;
import cn.sunline.batch.exectorJob.datarecovery.RecoverClsOrderJob;
import cn.sunline.batch.exectorJob.negotiate.LoanNegotiateRevokeJob;
import cn.sunline.cls.own.batch.tools.PrepareContext;
import cn.sunline.common.DateUtils;
import cn.sunline.common.constant.Constants;
import cn.sunline.common.service.SystemStatusService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.configuration.JobRegistry;
import org.springframework.batch.core.launch.JobLauncher;
import cn.sunline.batch.exectorJob.DdbxTestJob;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.UUID;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/1/20.
 */
@Profile("local")
@RestController
public class TestController {
    Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private ClsLoanArchJob clsLoanArchJob;
    @Autowired
    private ClsTermArchJob clsTermArchJob;
    @Autowired
    private ClsTermArchRevertJob clsTermArchRevertJob;
    @Autowired
    private ClsTermFixJob clsTermFixJob;
    @Autowired
    private DdbxTestJob ddbxTestJob;

    @Autowired
    private JobLauncher jobLauncher;

    @Autowired
    private JobRegistry jobRegistry;

    @Autowired
    private SystemStatusService systemStatusService;

    @Autowired
    private PrepareContext prepareContext;

    @Autowired
    private CutDayTestJob cutDayTestJob;

    @Autowired
    private DataMigrateJob clsDataMigrateJob;
    @Autowired
    private ArchLoanInfoJob archLoanInfoJob;
    @Autowired
    private TnqBillCheckJob tnqBillCheckJob;
    @Autowired
    private DataFixJob dataFixJob;
    @Autowired
    private DataInitJob dataInitJob;
    @Autowired
    private StartJob startJob;
    @Autowired
    private SwitchDate switchDate;
    @Autowired
    private SynchBinLogReconProcessJob synchBinLogReconProcessJob;
    @Autowired
    private LoanNegotiateRevokeJob loanNegotiateRevokeJob;
    @Autowired
    private RecoverClsOrderJob recoverClsOrderJob;
    @Autowired
    private DcpLendFailOrderCleanJob dcpLendFailOrderCleanJob;
    @Autowired
    private SoldPayoffJob soldPayoffJob;
    @Autowired
    private TestCutDayJob testCutDayJob;
    @Autowired
    private LoanLogSyncJob loanLogSyncJob;

    /**
     * 订单出让后结清任务测试
     *
     * @param externalData 任务采纳数
     * @return 任务执行结果
     */
    @PostMapping("/testSoldPayoffJob")
    public JobResult testSoldPayoffJob(@RequestBody String externalData) {
        return soldPayoffJob.execute(externalData);
    }

    @PostMapping("/testClsLoanArchJob")
    public JobResult testClsLoanArchJob(@RequestBody String externalData) {
        return clsLoanArchJob.execute(externalData);
    }

    @PostMapping("/testClsTermArchJob")
    public JobResult testClsTermArchJob(@RequestBody String externalData) {
        return clsTermArchJob.execute(externalData);
    }

    @PostMapping("/testClsTermArchRevertJob")
    public JobResult testClsTermArchRevertJob(@RequestBody String externalData) {
        return clsTermArchRevertJob.execute(externalData);
    }

    @PostMapping("/zyxfbankv5Job")
    public void testZYXFJob(@RequestBody String externalData) throws Exception {

        try {
            MDC.put("traceId", UUID.randomUUID().toString());

            logger.info("testZyxfbankv5Jobb:{}", externalData);
            Date date = systemStatusService.getSystemStatus().getBizDate();
            if (!StringUtils.isEmpty(externalData)) {
                date = DateUtils.parse(externalData, DateUtils.YYYYMMDD);
            }
            prepareContext.prepare(date);

            Job job = jobRegistry.getJob("zyxfbankv5Job");
            Date bizDate = date;//systemStatusService.getSystemStatus().getBizDateTime();
            JobParameters jpb = new JobParametersBuilder().addDate("batch.date", bizDate).addString("org", Constants.ORG)
                    .addString("batch.isEndDateBatch", "N").addLong("batch.seq.id", System.currentTimeMillis()).toJobParameters();
            jobLauncher.run(job, jpb);

        } catch (Exception e) {
            throw new Exception(e);
        } finally {
            prepareContext.clear();
        }

    }

    @PostMapping("/testClsTermFixJob")
    public JobResult testClsTermFixJob(@RequestBody String externalData) {
        return clsTermFixJob.execute(externalData);
    }

    @PostMapping("/ddbxTestJob")
    public JobResult testDdbxTestJob(@RequestBody String externalData) {
        return ddbxTestJob.execute(externalData);
    }

    @PostMapping("/testCutDayTestJob")
    public JobResult testCutDayTestJob(@RequestBody String externalData) {
        return cutDayTestJob.execute(externalData);
    }

    @PostMapping("/testClsDataMigrateJob")
    public JobResult testClsDataMigrateJob(@RequestBody String externalData) {
        return clsDataMigrateJob.execute(externalData);
    }
    @PostMapping("/testArchLoanInfoJobb")
    public JobResult testArchLoanInfoJobb(@RequestBody String externalData) {
        return archLoanInfoJob.execute(externalData);
    }
    @PostMapping("/testTnqBillCheckJob")
    public JobResult testTnqBillCheckJob(@RequestBody String externalData) {
        return tnqBillCheckJob.execute(externalData);
    }

    @PostMapping("/testDataFixJob")
    public JobResult testDataFixJob(@RequestBody String externalData) {
        return dataFixJob.execute(externalData);
    }

    @GetMapping("/testSynchBinLogReconProcessJob")
    public JobResult testSynchBinLogReconProcessJob(@RequestParam("externalData")String externalData) {
        return synchBinLogReconProcessJob.execute(externalData);
    }
    @PostMapping("/testDataInitJob")
    public JobResult testDataInitJob(@RequestBody String externalData) {
        return dataInitJob.execute(externalData);
    }

/*
    @PostMapping("/testCutDayAutoFixJob")
    public JobResult testCutDayAutoFixJob(@RequestBody String externalData) {
        return cutDayAutoFixJob.execute(externalData);
    }*/

    @PostMapping("/testStartJob")
    public JobResult testStartJob(@RequestBody String externalData) {
        return startJob.execute(externalData);
    }

    @GetMapping("/testCutDayJob")
    public JobResult testCutDayJob(@RequestParam("externalData") String externalData) {
        return testCutDayJob.execute(externalData);
    }

    @GetMapping("/testSwitchDate")
    public JobResult testSwitchDate(String externalData) {
        return switchDate.execute(externalData);
    }

    @PostMapping("/testLoanNegotiateRevokeJob")
    public JobResult testLoanNegotiateRevokeJob(@RequestBody String externalData) {
        return loanNegotiateRevokeJob.execute(externalData);
    }

    @GetMapping("/testRecoverClsOrderJob")
    public JobResult recoverClsOrderJob(@RequestParam("externalData")String externalData) {
        return recoverClsOrderJob.execute(externalData);
    }

    /**
     * 测试DcpLendFailOrderCleanJob作业的执行。
     *
     * @param externalData 外部数据，传递给作业执行的额外参数，字符串形式。
     * @return 返回作业执行的结果，包含执行成功与否的信息和可能的执行详情。
     */
    @GetMapping("/testDcpLendFailOrderCleanJob")
    public JobResult testDcpLendFailOrderCleanJob(@RequestParam("externalData")String externalData) {
        return dcpLendFailOrderCleanJob.execute(externalData);
    }

    @GetMapping("/loanLogSyncJob")
    public void testLoanLogSync(){
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(0).shardingTotal(1).build();
        loanLogSyncJob.execute(shardingContext, null);
    }

}


