package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.fundcore.dockingmigration.bo.MigrationFixIncomeContext;
import cn.caijiajia.fundcore.dockingmigration.service.MigrationFixIncomeService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *  @desc  ：迁移补对账job
 *  @auth  ：majc 
 *  @date  ：2023/3/23
 **/
@Slf4j
@JobInfo(jobName = "migrationFixIncomeJob")
public class MigrationFixIncomeJob extends JobExecutor {

    @Autowired
    private MigrationFixIncomeService migrationFixIncomeService;

    @Override
    public JobResult execute(String externalData) {
        try {
            MigrationFixIncomeContext context = JSONObject.toJavaObject(JSONObject.parseObject(externalData), MigrationFixIncomeContext.class);
            DbKeyThreadlocalStore.setBankThreadLocal(context.getBank());
            migrationFixIncomeService.fixIncome(context);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
