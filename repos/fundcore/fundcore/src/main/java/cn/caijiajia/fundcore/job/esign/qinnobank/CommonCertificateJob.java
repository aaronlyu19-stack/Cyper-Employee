package cn.caijiajia.fundcore.job.esign.qinnobank;

import cn.caijiajia.fundcore.job.esign.qinnobank.service.ComminProofServiceFactory;
import cn.caijiajia.fundcore.job.esign.qinnobank.service.CommonProofBankDto;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * @ClassName CommonCertificateJob
 * @Description TODO
 * @Author wangweiye
 * @Date 2023/6/7 13:53
 * @Version 1.0
 **/
@Slf4j
@JobInfo(jobName = "commonCertificateJob")
public class CommonCertificateJob extends JobExecutor  {
    @Resource
    ComminProofServiceFactory certServiceFactory;
    
    @Override
    public JobResult execute(String externalData) {
        try{
            CommonProofBankDto certificateDto = JSONObject.toJavaObject(JSONObject.parseObject(externalData), CommonProofBankDto.class);
            log.info("CommonProofIficateJob-externalData={}", JSONObject.toJSON(certificateDto));
            if (StringUtils.isBlank(certificateDto.getBank())) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            DbKeyThreadlocalStore.setBankThreadLocal(certificateDto.getBank());
            certServiceFactory.getCertService(certificateDto.getBank()).execute(certificateDto);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("拉取申请证明失败!", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }



}
