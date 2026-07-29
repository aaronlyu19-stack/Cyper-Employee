package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.service.job.bo.DataCleanByDpDto;
import cn.caijiajia.lendengine.service.transdata.DataCleanByDpService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 业务数据清洗job
 * 通过dp数据进行清洗业务数据
 *
 * @author 张能华
 * @date 2025/8/7 16:57
 */
@JobInfo(jobName = "dataCleanByDpJob")
@Slf4j
public class DataCleanByDpJob  extends JobExecutor {



    @Autowired
    private DataCleanByDpService dataCleanByDpService;

    /**
     * 业务数据清洗j
     *
     * @param param job参数：支持指定分区与表信息、 表信息必填
     * @return JobResult
     */
    @Override
    public JobResult execute(String param) {
        try {
            log.info("开始执行dataCleanByDpJob");
            DataCleanByDpDto dataCleanByDpDto = JSON.parseObject(param, DataCleanByDpDto.class);
            //校验参数、类型必填
            if (!dataCleanByDpDto.checkParams()){
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "参数异常");
            }
            //参数初始化
            dataCleanByDpDto.paramInit();
            dataCleanByDpService.executeDataCleanByDp(dataCleanByDpDto.getDs(),dataCleanByDpDto.getDateType());
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("execute dataCleanByDpJob fail", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
    }




}
