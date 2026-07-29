package cn.caijiajia.customercenter.migration.job;

import cn.caijiajia.customercenter.migration.enums.DataType;
import cn.caijiajia.customercenter.migration.job.datasyn.HistoryDataSynService;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * 历史数据同步执行 job
 *
 * @author 付晓飞
 * @date 2024/6/20 7:36 下午
 */
@JobInfo
@Slf4j
public class HistoryDataSynJob extends JobExecutor {

    @Resource
    private HistoryDataSynService historyDataSynService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject object = JSON.parseObject(externalData);
        String dataType = object.getString("dataType");
        Integer dataNumber = object.getInteger("dataNumber");
        if (StringUtils.isBlank(dataType) || EnumUtils.getEnum(DataType.class, dataType) == null) {
            return JobResult.fail("dataType is null");
        }
        historyDataSynService.dataSyn(EnumUtils.getEnum(DataType.class, dataType), dataNumber);
        return JobResult.success();
    }
}
