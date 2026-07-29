package cn.sunline.batch.exectorJob;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.own.batch.loanarch.ClsArchProcessService;
import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchRevertExternalData;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 * 分期计划归档数据回滚job
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
@JobInfo(jobName = "clsTermArchRevertJob")
public class ClsTermArchRevertJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private ClsArchProcessService clsArchProcessService;

    @Override
    public JobResult execute(String externalData) {
        try {
            // 分片信息
            ClsTermArchRevertExternalData clsTermArchRevertExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, ClsTermArchRevertExternalData.class))
                    .orElse(new ClsTermArchRevertExternalData());
            clsArchProcessService.processArchTermRevert(clsTermArchRevertExternalData);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
