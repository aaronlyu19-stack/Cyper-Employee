package cn.caijiajia.channelcore.openapi.job.msxf;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.service.msxj.file.MsxjSignatureFilePushService;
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
 * 马消签章文件推送
 * @author wuxiaoxing
 * @date 2023/9/4 17:44
 */
@JobInfo
@Slf4j
public class MsxjSignatureFilePushJob extends JobExecutor {
    @Autowired
    private MsxjSignatureFilePushService msxjSignatureFilePushService;

    /**
     * 执行任务的接口方法。
     *
     * @param externalData 外部数据，以JSON字符串形式传入，包含批处理编号和文件类型等信息。
     * @return 执行结果，包含任务执行的状态码和消息。
     */
    @Override
    public JobResult execute(String externalData) {
        // 解析外部传入的JSON字符串，获取其中的批处理编号和文件类型。
        JSONObject jsonObject = JSON.parseObject(externalData);

        // 通过判断批处理编号是否为空，如果为空，则使用当前日期生成批处理编号。
        String batchNo = StringUtils.isNotBlank(jsonObject.getString("batchNo")) ?
                jsonObject.getString("batchNo") : DateFormatUtils.format(new Date(), "yyyyMMdd");

        // 调用文件推送服务，推送文件。其中，batchNo为批处理编号，fileType为文件类型。
        msxjSignatureFilePushService.filePush(batchNo, jsonObject.getString("fileType"), SystemConstant.MSXJ_ROUTENAME);

        // 返回任务执行成功的结果。
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
