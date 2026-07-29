package cn.caijiajia.fundcore.job.reconV2;

import cn.caijiajia.fundcore.bo.reconv2.ReconInitiatorDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.recon.reconV2.FundStandardFileRecordService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author liuhai
 * @Date : 2022/7/27
 */
@Slf4j
@JobInfo(jobName = "fundStandardFileRecordJob")
public class FundStandardFileRecordJob extends JobExecutor {
    @Autowired
    private FundStandardFileRecordService fundStandardFileRecordService;

    @Override
    public JobResult execute(String json) {
        try {
            ReconInitiatorDto reconInitiatorDto = JSONObject.toJavaObject(JSONObject.parseObject(json), ReconInitiatorDto.class);
            DbKeyThreadlocalStore.setBankThreadLocal(reconInitiatorDto.getBank());
            fundStandardFileRecordService.recon(reconInitiatorDto);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("文件对账解析发生异常!");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}
