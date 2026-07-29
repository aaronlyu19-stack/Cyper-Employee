package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.enums.TaskSourceEnum;
import cn.caijiajia.customercenter.migration.job.datacompare.DataCompareRetryService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.EnumUtils;

import javax.annotation.Resource;

/**
 * 数据比对重试任务
 *
 * @author 付晓飞
 * @date 2024/8/17 下午4:37
 */
@JobInfo
public class DataCompareRetryJob extends JobExecutor {

    @Resource
    private DataCompareRetryService compareRetryService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        String taskSource = object.getString("taskSource");
        Integer dataNumber = object.getInteger("dataNumber");
        String dataType = object.getString("dataType");
        compareRetryService.incrementDataCompare(dataType, EnumUtils.getEnum(TaskSourceEnum.class, taskSource), dataNumber);
        return JobResult.success();
    }

}