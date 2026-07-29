package cn.caijiajia.fundcore.job.fix.contract;

import cn.caijiajia.fundcore.bo.contract.FixContractDpBo;
import cn.caijiajia.fundcore.service.fundcore.contract.fix.FixContractByDpService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo(jobName = "FixContractByDpJob")
public class FixContractByDpJob extends JobExecutor {

    @Autowired
    private FixContractByDpService fixContractByDpService;

    @Override
    public JobResult execute(String externalData) {
        FixContractDpBo fixContractDpBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FixContractDpBo.class);
        fixContractByDpService.fixContract(fixContractDpBo);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
