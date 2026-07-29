package cn.caijiajia.channelcore.openapi.job.dxm;

import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.openapi.entity.dxm.DxmRepayQueryResponse;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2023/11/22 9:50
 */
@JobInfo
@Slf4j
public class DxmRepayResultNotifyJob extends JobExecutor {

    @Autowired
    private DxmRepayService dxmRepayService;

    @Override
    public JobResult execute(String externalData) {
        dxmRepayService.repayResultNotify(SystemConstant.DXM_ROUTENAME, JSON.parseObject(externalData, DxmRepayQueryResponse.class));
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }


}
