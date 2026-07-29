package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.service.file.OrderTransferFilePushService;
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
 * 订单出让job
 *
 * @author wuxiaoxing
 * @date 2024/10/30 14:46
 */
@Slf4j
@JobInfo
public class OrderTransferJob extends JobExecutor {

    @Autowired
    private OrderTransferFilePushService orderTransferFilePushService;

    /**
     * 执行作业的 方法
     * 该方法负责处理外部数据，将其解析并用于文件传输操作
     * 如果外部数据为空，则记录警告并返回成功结果对象
     * 否则，解析外部数据，设置阿里云金库上下文账户，并调用文件传输服务进行文件传输
     *
     * @param externalData 包含作业参数的字符串，不能为空
     * @return JobResult 表示作业执行结果的对象
     */
    @Override
    public JobResult execute(String externalData) {
        if (StringUtils.isBlank(externalData)) {
            log.warn(">>>OrderTransferJob Job 参数 externalData 不能为空！");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }
        JSONObject exterArgument = JSON.parseObject(externalData);
        try {
            AliyunVaultContext.setAccount("bigdata");
            orderTransferFilePushService.transferFilePush(
                    exterArgument.getString("channel"),
                    exterArgument.containsKey("fileType") ? exterArgument.getString("fileType") : "transferFile",
                    exterArgument.containsKey("batchNo") ? exterArgument.getString("batchNo") : DateFormatUtils.format(new Date(), "yyyyMMdd"),
                    exterArgument.containsKey("dayDiff") ? exterArgument.getInteger("dayDiff") : 0
            );
        } catch (Exception e) {
            log.warn("OrderTransferJob error {}",e.getMessage());
            throw new RuntimeException("OrderTransferJob error", e);
        } finally {
            AliyunVaultContext.removeAccount();
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
