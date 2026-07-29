package cn.caijiajia.accountingoperation.job;


import cn.caijiajia.accountingoperation.service.meta.MetaJobUtils;
import cn.caijiajia.accountingoperation.service.meta.MetaRepayReverseService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class RepayReverseJob extends JobExecutor {

    @Autowired
    private MetaRepayReverseService reverseService;

    @Override
    public JobResult execute(String externalData) {
        return MetaJobUtils.execute(externalData, reverseService);
    }
}
