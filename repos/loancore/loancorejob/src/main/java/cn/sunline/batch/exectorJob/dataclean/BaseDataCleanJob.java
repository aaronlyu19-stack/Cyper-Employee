package cn.sunline.batch.exectorJob.dataclean;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import cn.sunline.cls.own.batch.dataclean.vo.DataCleanExternalData;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

/**
 * <pre>
 * 历史数据清理基类模版
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/5/29
 */
public abstract class BaseDataCleanJob extends JobExecutor {

    /**
     * 初始化日志记录器，使用SLF4J框架记录当前类的日志信息。
     * 这行代码会在类实例化时创建一个Logger对象，该对象与当前类相关联，
     * 用于在类的方法中记录日志，包括调试、信息、警告和错误等日志级别。
     */
    public Logger log = LoggerFactory.getLogger(getClass());

    /**
     * 执行数据清洗作业的主方法。
     * <p>
     * 根据传入的外部数据字符串，解析并构建数据清洗的外部数据对象，进一步根据这个对象配置的分片信息，
     * 创建分片上下文，并最终执行数据清洗任务。
     * </p>
     *
     * @param externalData 外部传入的数据，用于解析成数据清洗的配置数据。
     * @return 返回数据清洗作业的执行结果。
     */
    @Override
    public JobResult execute(String externalData) {
        DataCleanExternalData dataCleanExternalData = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, DataCleanExternalData.class))
                .orElse(new DataCleanExternalData());
        Integer shardingTotal = Optional.ofNullable(dataCleanExternalData.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(dataCleanExternalData.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }


    /**
     * 执行作业的函数。
     *
     * @param shardingContext 分片上下文，包含分片信息。
     * @param externalData    外部传入的数据，可用于作业执行。
     * @return JobResult 作业执行结果，包含执行状态和消息。
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            String info = String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem);
            log.info(info);

            DataCleanExternalData dataCleanExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, DataCleanExternalData.class))
                    .orElse(new DataCleanExternalData());
            dataCleanExternalData.setShardingItem(shardingItem);
            dataCleanExternalData.setShardingTotal(shardingTotal);
            // 执行数据清理逻辑
            this.processDataClean(dataCleanExternalData);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 处理数据清理逻辑。
     * 子类必须实现此方法以提供具体的数据清理操作。
     *
     * @param dataCleanExternalData 包含分片信息和可能的外部数据，用于数据清理操作。
     */
    protected abstract void processDataClean(DataCleanExternalData dataCleanExternalData);
}
