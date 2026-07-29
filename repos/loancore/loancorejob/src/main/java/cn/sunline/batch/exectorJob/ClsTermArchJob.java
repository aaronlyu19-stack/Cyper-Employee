package cn.sunline.batch.exectorJob;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.schedulerplus.client.*;
import cn.sunline.cls.own.batch.loanarch.ClsArchProcessService;
import cn.sunline.cls.own.batch.loanarch.bo.ClsTermArchExternalData;
import com.google.gson.Gson;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

/**
 * <pre>
 * 分期计划归档job
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/5
 */
@JobInfo(jobName = "clsTermArchJob")
public class ClsTermArchJob extends JobExecutor {

    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private ClsArchProcessService clsArchProcessService;

    @Override
    public JobResult execute(String externalData) {
        ClsTermArchExternalData clsTermArchExternalData = Optional.ofNullable(externalData)
                .filter(StringUtils::isNotBlank)
                .map(data -> new Gson().fromJson(data, ClsTermArchExternalData.class))
                .orElse(new ClsTermArchExternalData());
        Integer shardingTotal = Optional.ofNullable(clsTermArchExternalData.getShardingTotal()).orElse(1);
        Integer shardingItem = Optional.ofNullable(clsTermArchExternalData.getShardingItem()).orElse(0);
        ShardingContext shardingContext = ShardingContext.builder().shardingItem(shardingItem).shardingTotal(shardingTotal).build();
        return execute(shardingContext, externalData);
    }

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            // 分片信息
            Integer shardingItem = Optional.ofNullable(shardingContext.getShardingItem()).orElse(0);
            Integer shardingTotal = Optional.ofNullable(shardingContext.getShardingTotal()).orElse(1);
            log.info(String.format("分片总数=%s, 当前分片=%s", shardingTotal, shardingItem));

            ClsTermArchExternalData clsTermArchExternalData = Optional.ofNullable(externalData)
                    .filter(StringUtils::isNotBlank)
                    .map(data -> new Gson().fromJson(data, ClsTermArchExternalData.class))
                    .orElse(new ClsTermArchExternalData());
            clsTermArchExternalData.setShardingItem(shardingItem);
            clsTermArchExternalData.setShardingTotal(shardingTotal);
            clsArchProcessService.processArchTerm(clsTermArchExternalData);
        } catch (Exception e) {
            log.error("发生中断异常", e);
            throw new CjjServerException(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, "发生中断异常" + e.getMessage());
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
