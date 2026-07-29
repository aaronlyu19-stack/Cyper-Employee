package cn.caijiajia.channelcore.difference.yqg.job;

import cn.caijiajia.channelcore.difference.yqg.service.YqgNotifyService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 洋钱罐回调通知修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "yqgNotifyFixJob")
public class YqgNotifyFixJob extends JobExecutor {

    @Autowired
    private YqgNotifyService yqgNotifyService;

    @Override
    public JobResult execute(String externalData) {
        log.info("yqgNotifyFixJob executing...externalData:{}", externalData);
        final String operateType = JSON.parseObject(externalData).getString("operateType");
        final String egressAlias = JSON.parseObject(externalData).getString("egressAlias");
        final String functionCode = JSON.parseObject(externalData).getString("functionCode");
        final String appId = JSON.parseObject(externalData).getString("appId");
        final String request = JSON.parseObject(externalData).getString("request");
        if ("notifyEgress".equals(operateType)) {
            yqgNotifyService.notifyEgress(egressAlias, functionCode, appId, request);
        }
        if ("downloadPicEgress".equals(operateType)) {
            yqgNotifyService.downloadPicEgress(egressAlias, functionCode, appId, request);
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
