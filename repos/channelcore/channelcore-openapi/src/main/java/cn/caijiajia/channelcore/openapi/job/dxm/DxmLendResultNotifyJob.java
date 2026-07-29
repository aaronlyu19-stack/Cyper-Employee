package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.openapi.service.dxm.DxmLendService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 放款结果通知job（补偿）
 *
 * @author wuxiaoxing
 * @date 2023/11/22 9:50
 */
@JobInfo
@Slf4j
public class DxmLendResultNotifyJob extends JobExecutor {

    @Autowired
    private DxmLendService dxmLendService;

    @Override
    public JobResult execute(String externalData) {
        //获取需要通知的serial
        JSONObject jsonObject = JSON.parseObject(externalData);
        jsonObject.getJSONArray("serialList").forEach(serial -> {
            //遍历调用结果通知
            dxmLendService.lendResultNotify((String) serial);
        });
        //返回执行成功
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }


}
