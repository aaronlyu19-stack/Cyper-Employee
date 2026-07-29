package cn.caijiajia.fundcore.job.offlineRepay;

import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.job.base.BatchHandleTaskExecutor;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.batch.haiercash.HaiercashPushRepayInfoService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.schedulerplus.client.JobInfo;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * Created by huangshimin on 2022-01-01.
 */
@JobInfo
public class HaiercashPushRepayInfoJob extends BatchHandleTaskExecutor {

    @Autowired
    private HaiercashPushRepayInfoService haiercashPushRepayInfoService;
    @Autowired
    private StagePlanService stagePlanService;


    @Override
    protected void handleTaskByDate(Date date) {
        haiercashPushRepayInfoService.execute(date);
    }

    @Override
    protected void handleTaskByOther(String str) {
        String[] split = str.split(",");
        StagePlan plan = stagePlanService.getStagePlanByStage(split[0], Integer.valueOf(split[1]));
        haiercashPushRepayInfoService.newPipelineTask(plan);
    }


    @Override
    protected String analysisDbKey(String externalData) {
        DbKeyThreadlocalStore.setBankThreadLocal(BankEnum.HAIERCASH.toString());
        return externalData;
    }
}
