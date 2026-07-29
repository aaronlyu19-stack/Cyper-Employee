package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.job.datarepair.DataRepairService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 对数差异数据修复job
 *
 * @author 黄昊
 * @date 2024/9/13 1:46 PM
 */
@JobInfo
public class DataRepairJob extends JobExecutor {

    @Resource
    private DataRepairService dataRepairService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        Integer dataNumber = object.getInteger("dataNumber");
        String dataType = object.getString("dataType");
        List<Integer> dataCompareResultIds = StringUtils.isNotBlank(object.getString("dataCompareResultId")) ? Arrays.stream(object.getString("dataCompareResultId").split(",")).map(Integer::parseInt).collect(Collectors.toList()) : new ArrayList<>();
        dataRepairService.dataRepair(dataType, dataNumber, dataCompareResultIds);
        return JobResult.success();
    }
}
