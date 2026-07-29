package cn.sunline.batch.exectorJob;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import cn.sunline.cls.own.batch.datafix.ClsTermDataFixService;
import cn.sunline.cls.base.facility.datafix.constants.TermFixType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 分期修数表
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/8/24
 */
@JobInfo(jobName = "clsTermFixJob")
public class ClsTermFixJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private ClsTermDataFixService clsTermDataFixService;

    @Override
    public JobResult execute(String externalData) {
        try {
            TermFixType termFixType = TermFixType.valueFrom(externalData);
            if (termFixType != null) {
                clsTermDataFixService.fixData(termFixType.name());
            }
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
    }
}
