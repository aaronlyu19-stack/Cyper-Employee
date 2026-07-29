package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.openapi.service.dxm.file.DxmFilePushService;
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
 * @date 2023/8/13 0:12
 */
@JobInfo
@Slf4j
public class DxmFilePushJob extends JobExecutor {

    @Autowired
    private DxmFilePushService dxmFilePushService;

    private static final String LIMIT = "limit";

    @Override
    public JobResult execute(String externalData) {

        try {
            AliyunVaultContext.setAccount("bigdata");
            JSONObject jsonObject = JSON.parseObject(externalData);
            String batchNo = StringUtils.isNotBlank(jsonObject.getString("batchNo"))?
                    jsonObject.getString("batchNo"): DateFormatUtils.format(new Date(), "yyyyMMdd");
            Integer limit = jsonObject.containsKey(LIMIT)?jsonObject.getInteger(LIMIT):10000;
            dxmFilePushService.filePush(batchNo,jsonObject.getString("fileType"),limit);
        }finally {
            AliyunVaultContext.removeAccount();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
