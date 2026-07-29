package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datacompare.HistoryDataCompareService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 数据比对全量job
 *
 * @author 付晓飞
 * @date 2024/8/17 上午10:33
 */
@JobInfo
public class HistoryDataCompareJob extends JobExecutor {

    @Resource
    private HistoryDataCompareService historyDataCompareService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        String taskCodes = object.getString("taskCodes");
        if (StringUtils.isNotBlank(taskCodes)) {
            List<String> taskCodeList = Arrays.asList(taskCodes.split(","));
            historyDataCompareService.manualSataCompareRetry(taskCodeList);
            return JobResult.success();
        }
        String dataType = object.getString("dataType");
        Integer dataNumber = object.getInteger("dataNumber");
        if (StringUtils.isBlank(dataType) || EnumUtils.getEnum(DataType.class, dataType) == null) {
            return JobResult.fail("dataType is null");
        }
        historyDataCompareService.dataCompare(EnumUtils.getEnum(DataType.class, dataType), dataNumber);
        return JobResult.success();
    }
}
