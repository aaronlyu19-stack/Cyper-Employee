package cn.caijiajia.feecalculator.job;

import cn.caijiajia.feecalculator.domain.bo.context.VerifyTrialBo;
import cn.caijiajia.feecalculator.service.VerifyTrialService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class VerifyTrialJob extends JobExecutor {

    @Autowired
    private VerifyTrialService verifyTrialService;

    /*
    {
        "trialType": "",
        "data": [{}]
    }
     */

    @Override
    public JobResult execute(String externalData) {
        verifyTrialService.verify(JSONObject.parseObject(externalData, VerifyTrialBo.class));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
