package cn.caijiajia.lendengine.util;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.Map;

@Slf4j
public class BizFlowImproperTest {

    @Test
    public void test() {
        BizFlowImproperTest test = new BizFlowImproperTest();
        test.execute("{\"onceExecuteTimes\":1,\"dataExecuteTimes\":1,\"maximumRunningTimes\":30}");
    }

    public JobResult execute(String externalData) {
        Map<String, Object> params = externalDataParse(externalData);
        Date dataStartTime = (Date) params.get("dataStartTime");
        Date dataEndTime = (Date) params.get("dataEndTime");
        Integer onceExecuteTimes = (Integer) params.get("onceExecuteTimes");
        Calendar nowTime = Calendar.getInstance();
        nowTime.setTime(dataStartTime);
        while (nowTime.getTime().before(dataEndTime)) {
            Date updateDataStartTime = nowTime.getTime();
            nowTime.add(Calendar.MINUTE, onceExecuteTimes);
            Date updateDataEndTime = nowTime.getTime();
            //如果区间时间不够，使用最后时间
            if (updateDataEndTime.after(dataEndTime)) {
                updateDataEndTime = dataEndTime;
            }
            log.info("开始时间:{}，结束时间:{}", updateDataStartTime, updateDataEndTime);
            //bizFlowEngineService.updateLabelExceptionBizFlow(updateDataStartTime, updateDataEndTime);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 外部参数解析
     *
     * @param externalData 外部参数
     * @return
     */
    Map<String, Object> externalDataParse(String externalData) {
        Map<String, Object> params = Maps.newHashMap();
        //业务参数默认值设置
        //任务处于running状态最长时间（分钟）
        params.put("maximumRunningTimes", 60);
        //任务处理时间区间（分钟）
        params.put("dataExecuteTimes", 60 * 24);
        //每批次执行（分钟）
        params.put("onceExecuteTimes", 10);

        if (StringUtils.isNotBlank(externalData)) {
            //json参数
            if (externalData.startsWith("{")) {
                Map<String, Object> jobParams = JSON.parseObject(externalData, Map.class);
                params.putAll(jobParams);
                //传了开始时间和结束时间，直接处理这个时间段的数据
                if (params.get("dataStartTime") != null && params.get("dataEndTime") != null) {
                    try {
                        params.put("dataStartTime", DateUtils.parseDate((String) params.get("dataStartTime"), "yyyy-MM-dd HH:mm:ss"));
                        params.put("dataEndTime", DateUtils.parseDate((String) params.get("dataEndTime"), "yyyy-MM-dd HH:mm:ss"));
                        return params;
                    } catch (Exception e) {
                        log.info("日期参数错误", e);
                    }
                }
            } else {
                params.put("maximumRunningTimes", Integer.valueOf(externalData));
            }
        }
        //计算开始时间和时间
        Calendar nowTime = Calendar.getInstance();
        nowTime.add(Calendar.MINUTE, -(Integer) params.get("maximumRunningTimes"));
        Date dataEndTime = nowTime.getTime();
        nowTime.add(Calendar.MINUTE, -(Integer) params.get("dataExecuteTimes"));
        Date dataStartTime = nowTime.getTime();
        params.put("dataStartTime", dataStartTime);
        params.put("dataEndTime", dataEndTime);
        return params;
    }
}
