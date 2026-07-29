package cn.caijiajia.fundcore.dockingmigration.job;

import cn.caijiajia.fundcore.dockingmigration.bo.RefreshPlanContext;
import cn.caijiajia.fundcore.dockingmigration.service.RefreshPlanService;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Created by huangshimin on 2023-06-07.
 */
@JobInfo
public class RefreshLocalPlanJob extends JobExecutor {

    @Autowired
    private RefreshPlanService refreshPlanService;

    @Override
    public JobResult execute(String externalData) {
        try {
            RefreshPlanContext context = JSONObject.toJavaObject(JSONObject.parseObject(externalData), RefreshPlanContext.class);
            DbKeyThreadlocalStore.setBankThreadLocal(context.getBank());
            refreshPlanService.refreshPlan(context);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
