package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.channelcore.service.common.datafix.IApiDataFixService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.Map;


/**
 * <pre>
 * API通用数据修复任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "channelCommonFixJob")
public class ApiCommonFixJob extends JobExecutor {

    private static final String FIX_BY_JOB = "JOB";
    private static final String FIX_BY_DP = "DP";

    @Autowired
    @Qualifier("dataFixServiceMap")
    private Map<String, IApiDataFixService> dataFixServiceMap;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiCommonFixJob executing...externalData:{}", externalData);
        final String fixType = JSON.parseObject(externalData).getString("fixType");
        final IApiDataFixService apiDataFixService = dataFixServiceMap.get(fixType);
        if (apiDataFixService == null) {
            log.warn("apiDataFixService is null ignore by fixType {}", fixType);
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        final String fixBy = JSON.parseObject(externalData).getString("fixBy");
        // 直接job传参执行
        if (FIX_BY_JOB.equals(fixBy)) {
            apiDataFixService.fixByJob(externalData);
        }
        // 读取dp数据批量执行
        if (FIX_BY_DP.equals(fixBy)) {
            apiDataFixService.fixByDp(externalData);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
