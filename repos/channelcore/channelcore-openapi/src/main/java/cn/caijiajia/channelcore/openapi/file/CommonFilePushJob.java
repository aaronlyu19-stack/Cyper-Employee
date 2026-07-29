package cn.caijiajia.channelcore.openapi.file;

import cn.caijiajia.channelcore.service.difference.file.IFilePushService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * 通用对账文件推送
 * @author wangtaotao
 */
@Slf4j
@JobInfo(jobName = "commonFilePushJob")
public class CommonFilePushJob extends JobExecutor {

    private static final String DATE_FORMAT_PATTERN = "yyyyMMdd";
    @Autowired
    private IFilePushService filePushService;
    @Autowired
    private FilePushSftpPipeline filePushSftpPipeline;

    @Override
    public JobResult execute(String externalData) {
        JSONObject exterArgument = new JSONObject();
        if (StringUtils.isNotBlank(externalData)) {
            log.info(">>>Job 参数:{}", externalData);
            exterArgument = ObjectUtils.defaultIfNull(JSONObject.parseObject(externalData), new JSONObject());
        }
        try {
            String batchNo = (exterArgument != null && StringUtils.isNotBlank(exterArgument.getString("batchNo"))) ?
                    exterArgument.getString("batchNo") : DateFormatUtils.format(new Date(), DATE_FORMAT_PATTERN);
            final String channel = exterArgument.getString("channel");
            final String sync = exterArgument.getString("sync");
            final String fileType = exterArgument.getString("fileType");
            if (StringUtils.isBlank(channel)) {
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "externalData channel is empty");
            }
            filePushService.readTradeBatchFile(batchNo, channel, sync, filePushSftpPipeline, fileType);
        } catch (Exception e) {
            log.error("FilePushJob execute error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
