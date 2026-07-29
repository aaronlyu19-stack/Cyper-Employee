package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.openapi.service.dxm.file.DxmSignatureFilePushService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/9/4 17:44
 */
@JobInfo
@Slf4j
public class DxmSignatureFilePushJob extends JobExecutor {
    @Autowired
    private DxmSignatureFilePushService dxmSignatureFilePushService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject jsonObject = JSON.parseObject(externalData);
        String batchNo = StringUtils.isNotBlank(jsonObject.getString("batchNo")) ?
                jsonObject.getString("batchNo") : DateFormatUtils.format(new Date(), "yyyyMMdd");
        String fileDate = jsonObject.containsKey("fileDate") ? jsonObject.getString("fileDate") : null;
        dxmSignatureFilePushService.filePush(batchNo, jsonObject.getString("fileType"),fileDate);
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
