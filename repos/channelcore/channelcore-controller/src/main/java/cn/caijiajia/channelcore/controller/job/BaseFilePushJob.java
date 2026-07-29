package cn.caijiajia.channelcore.controller.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.time.DateFormatUtils;

import java.util.Date;
import java.util.Optional;

/**
 * 基础文件推送作业类。
 * 此类继承自JobExecutor，为具体的文件推送作业提供一个抽象的基础框架。
 * 定义了文件推送的抽象方法，要求子类实现具体推送逻辑。
 *
 * @author wangtaotao
 * @since 2024/6/3
 */
@JobInfo
@Slf4j
public abstract class BaseFilePushJob extends JobExecutor {

    /**
     * 执行作业的主方法。
     * 负责解析外部数据，确定批次号和文件类型，并执行文件推送操作。
     *
     * @param externalData 外部数据，包含批次号和文件类型的JSON字符串。
     * @return 表示作业执行结果的对象。
     */
    @Override
    public JobResult execute(String externalData) {
        try {
            // 设置当前操作的阿里云账号上下文
            AliyunVaultContext.setAccount("bigdata");

            // 解析外部数据JSON字符串，获取批次号和文件类型
            JSONObject jsonObject = JSON.parseObject(externalData);
            // 优先使用JSON中的批次号，若不存在则使用当前日期作为批次号
            String batchNo = Optional.ofNullable(jsonObject.getString("batchNo")).orElse(DateFormatUtils.format(new Date(), "yyyyMMdd"));
            String fileType = jsonObject.getString("fileType");

            // 推送文件到指定的批次
            this.filePush(batchNo, fileType);
        } catch (Exception e) {
            log.error("FilePush error", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            // 无论操作成功或失败，都清除阿里云账号上下文
            AliyunVaultContext.removeAccount();
        }

        // 返回作业执行成功的结果
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 文件推送抽象方法。
     * <p>
     * 此方法定义了一个抽象操作，用于根据指定的批次号和文件类型执行文件推送任务。
     * 子类需实现此方法以提供具体的文件推送逻辑，如上传到远程服务器、发送至消息队列等。
     * </p>
     *
     * @param batchNo  批次号，标识文件所属的批次。
     * @param fileType 文件类型，指示文件的格式或类别，如"CSV", "XML"等。
     * @throws Exception 可能抛出的异常，包括但不限于文件处理或传输过程中的错误。
     */
    public abstract void filePush(String batchNo, String fileType) throws Exception;
}
