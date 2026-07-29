package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datasyn.IncrementDataSynService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.schedulerplus.client.ShardingContext;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;

import javax.annotation.Resource;

/**
 * 历史数据同步执行 job
 *
 * @author 付晓飞
 * @date 2024/6/20 7:36 下午
 */
@JobInfo
@Slf4j
public class IncrementDataSynJob extends JobExecutor {

    @Resource
    private IncrementDataSynService incrementDataSynService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        String taskSource = object.getString("taskSource");
        Integer dataNumber = object.getInteger("dataNumber");
        String dataType = object.getString("dataType");
        boolean order = object.getBooleanValue("order");
        incrementDataSynService.incrementDataSyn(dataType, EnumUtils.getEnum(TaskSourceEnum.class, taskSource),
                shardingContext.getShardingItem(), shardingContext.getShardingTotal(), dataNumber, order);
        return JobResult.success();
    }

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        String taskSource = object.getString("taskSource");
        Integer dataNumber = object.getInteger("dataNumber");
        String dataType = object.getString("dataType");
        boolean order = object.getBooleanValue("order");
        incrementDataSynService.incrementDataSyn(dataType, EnumUtils.getEnum(TaskSourceEnum.class, taskSource),
                0, 1, dataNumber, order);
        return JobResult.success();
    }
}
