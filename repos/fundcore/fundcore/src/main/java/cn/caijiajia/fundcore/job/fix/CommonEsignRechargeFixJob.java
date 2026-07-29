package cn.caijiajia.fundcore.job.fix;

import cn.caijiajia.fundcore.bo.req.FileOperateReq;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.esign.recharge.ContractRechageFileOperateService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 标准协议回灌补传
 */
@Slf4j
@JobInfo(jobName = "commonEsignRechargeFixJob")
public class CommonEsignRechargeFixJob extends JobExecutor {

    @Autowired
    private ContractRechageFileOperateService contractRechageFileOperateService;

    public JobResult execute(String externalData){
        try {

            if (StringUtils.isBlank(externalData)) {
                log.warn("commonContractAndImageUploadJob-param参数为空");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }

            FileOperateReq fileOperateReq = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FileOperateReq.class);

            log.info("CommonEsignRechargeFixJob-externalData={}", JSONObject.toJSON(fileOperateReq));
            if (StringUtils.isBlank(fileOperateReq.getBank())) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            DbKeyThreadlocalStore.setBankThreadLocal(fileOperateReq.getBank());

            contractRechageFileOperateService.contractRechargeFileOperate(fileOperateReq);

            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
    }
}