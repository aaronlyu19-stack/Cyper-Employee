package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.loancorebatch.datamigrate.DataBatchHandleService;
import cn.caijiajia.loancore.loancorebatch.datamigrate.bo.DataBatchHandleExternalData;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 * 业务表uid为空数据修复任务
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/3/29
 */
@JobInfo(jobName = "dataBatchHandleJob")
public class DataBatchHandleJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private DataBatchHandleService dataBatchHandleService;

    @Override
    public JobResult execute(String externalData) {
        DataBatchHandleExternalData dataBatchHandleExternalData = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, DataBatchHandleExternalData.class))
                .orElse(new DataBatchHandleExternalData());
        Integer shardingTotal = Optional.ofNullable(dataBatchHandleExternalData.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(dataBatchHandleExternalData.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            String info = String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem);
            log.info(info);

            DataBatchHandleExternalData dataBatchHandleExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, DataBatchHandleExternalData.class))
                    .orElse(new DataBatchHandleExternalData());

            dataBatchHandleExternalData.setShardingItem(shardingItem);
            dataBatchHandleExternalData.setShardingTotal(shardingTotal);
            dataBatchHandleService.process(dataBatchHandleExternalData);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
