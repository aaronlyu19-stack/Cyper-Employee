package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPaySyncChannelAccountInfoInput;
import cn.caijiajia.payment.domain.bo.merchpay.SyncChannelAccountInfoReq;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 同步账户信息(代付)
 */
@Slf4j
@Service
@JobInfo(jobName = "syncChannelAccountInfoJob")
public class SyncChannelAccountInfoJob extends JobExecutor {

    @Autowired
    private IMerchPayService merchPayService;

    @Override
    public JobResult execute(String externalData) {

        SyncChannelAccountInfoReq syncChannelAccountInfoReq = fetchReq(externalData);
        if (Objects.isNull(syncChannelAccountInfoReq)) {
            log.error("syncChannelAccountInfoReq is null");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        List<ThirdPartyChannel> thirdPartyChannelList = syncChannelAccountInfoReq.getThirdPartyChannelList();
        if (CollectionUtils.isEmpty(thirdPartyChannelList)) {
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        thirdPartyChannelList.forEach(thirdPartyChannel -> {
            MerchPaySyncChannelAccountInfoInput merchPaySyncChannelAccountInfoInput = MerchPaySyncChannelAccountInfoInput.builder()
                    .thirdPartyChannel(thirdPartyChannel)
                    .build();
            merchPayService.syncChannelAccountInfo(merchPaySyncChannelAccountInfoInput);
        });
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private SyncChannelAccountInfoReq fetchReq(String externalData) {
        SyncChannelAccountInfoReq req = JSON.parseObject(externalData, SyncChannelAccountInfoReq.class);
        return req;
    }
}
