package cn.caijiajia.user.job.base;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public abstract class AbstractJobExecutor<T, P extends JobConfig> extends JobExecutor {

    @Autowired
    private JobExecuteTemplate<T> jobExecuteTemplate;

    /**
     * 分片JOB执行方法
     * @param shardingContext
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 初始化参数
            P jobConfig = initJobConfig(shardingContext, externalData);
            log.info("{} JobConfig : {}" , getJobName(), JSON.toJSONString(jobConfig));

            executeBefore(jobConfig);
            JobResult result = execute(jobConfig);
            executeAfter(jobConfig);
            return result;
        } catch (Exception e) {
            handleException(e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, String.format("执行错误：%s", e.getMessage()));
        }
    }

    /**
     * 初始化JobConfig
     * @param shardingContext
     * @param externalData
     * @return
     */
    private P initJobConfig(ShardingContext shardingContext, String externalData) {
        P jobConfig = JSON.parseObject(externalData, getJobConfigType());
        if (Objects.nonNull(shardingContext)){
            jobConfig.setShardingTotal(ObjectUtils.defaultIfNull(shardingContext.getShardingTotal(), 1));
            jobConfig.setShardingItem(ObjectUtils.defaultIfNull(shardingContext.getShardingItem(), 0));
        }
        if (jobConfig.getLimitCount() > 600000){
            throw new CjjServerException(9999, "数据包太大");
        }
        return jobConfig;
    }

    /**
     * 非分片JOB执行方法
     * @param externalData
     * @return
     */
    @Override
    public JobResult execute(String externalData) {
        return this.execute((ShardingContext) null, externalData);
    }

    /**
     * 获取任务
     * @param jobConfig
     * @return
     */
    protected List<T> getTasks(P jobConfig) {
        return Collections.emptyList();
    }

    /**
     * 获取任务
     * @param allTasks
     * @param jobConfig
     * @return
     */
    protected List<T> getShardingTasks(List<T> allTasks, P jobConfig) {
        // 分片处理
        if (jobConfig.getShardingTotal() <= 1){
            return allTasks;
        }
        return allTasks.stream()
                .filter(r -> hash(r) % jobConfig.getShardingTotal() == 0)
                .collect(Collectors.toList());
    }

    /**
     * 处理任务
     * @param t
     * @return
     */
    protected boolean handleTask(T t){
        return true;
    }


    /**
     * executeBefore
     * @param jobConfig
     */
    protected void executeBefore(P jobConfig) {
        checkConfig(jobConfig);
    }

    /**
     * executeAfter
     * @param jobConfig
     */
    protected void executeAfter(P jobConfig) {

    }

    /**
     * handleException
     * @param e
     */
    protected void handleException(Exception e) {
        log.error(String.format("%s 执行错误", getJobName()), e);
    }

    /**
     * 检查参数
     * @param jobConfig
     */
    protected void checkConfig(P jobConfig) {
        // 检查参数
    }

    /**
     * 执行模板
     * @param jobConfig
     * @return
     */
    protected JobResult execute(P jobConfig) {
        List<T> allTasks = getTasks(jobConfig);
        jobExecuteTemplate.asyncExecute(getJobName(), () -> getShardingTasks(allTasks, jobConfig),
                this::handleTask, jobConfig.getConcurrentSize());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 获取Job名称
     * @return
     */
    protected String getJobName() {
        JobInfo jobInfo = getClass().getDeclaredAnnotation(JobInfo.class);
        if (Objects.nonNull(jobInfo)){
            return StringUtils.defaultIfBlank(jobInfo.jobName(), getClass().getSimpleName());
        }
        return getClass().getSimpleName();
    }

    /**
     * 获取外部参数类型
     * @return
     */
    private Class<P> getJobConfigType() {
        ResolvableType resolvableType = ResolvableType.forClass(getClass()).getSuperType();
        ResolvableType[] types = resolvableType.getGenerics();
        if (types.length < 2){
            return (Class<P>) JobConfig.class;
        }
        Class<?> paramClass = types[1].resolve();
        if (Objects.equals(paramClass, Object.class)){
            paramClass = JobConfig.class;
        }
        return (Class<P>) paramClass;
    }

    /**
     * hash函数
     * @param key
     * @return
     */
    private int hash(Object key) {
        if (Objects.isNull(key)){
            return 0;
        }
        int h = key.hashCode();
        return h ^ (h >>> 16);
    }
}
