package cn.caijiajia.fundcore.job.fileprocessor;

import cn.caijiajia.fundcore.bo.fileprocessor.FileProcessBo;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fileprocessor.FileProcessHandler;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 *  @desc  ：通用 文件加工器
 *  @auth  ：majc 
 *  @date  ：2023/8/18
 **/
@Slf4j
@JobInfo(jobName = "commFileProcessorJob")
public class CommFileProcessorJob extends JobExecutor {

    @Autowired
    private FileProcessHandler fileProcessHandler;

    @Override
    public JobResult execute(String externalData) {
        FileProcessBo fileProcessBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FileProcessBo.class);
        try {
            DbKeyThreadlocalStore.setBankThreadLocal(fileProcessBo.getBank());
            fileProcessHandler.hand(fileProcessBo);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.warn("文件加工器JOB执行异常,{}", externalData, e);
            DbKeyThreadlocalStore.clearBankThreadLocal();
            throw e;
        }

    }
}
