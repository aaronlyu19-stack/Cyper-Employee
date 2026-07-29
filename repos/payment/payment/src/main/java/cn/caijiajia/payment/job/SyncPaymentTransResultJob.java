package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.service.synctransresult.SyncPaymentTransResultService;
import cn.caijiajia.payment.service.synctransresult.bo.SyncTransResultReq;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 同步交易状态（信用卡还款、对公打款、对公提现、代付）
 * @author GengZhuozhuo
 * @date 2020-02-27
 */
@Slf4j
@Service
@JobInfo(jobName = "syncPaymentTransResultJob")
public class SyncPaymentTransResultJob extends JobExecutor {

    @Autowired
    private SyncPaymentTransResultService syncPaymentTransResultService;

    @Override
    public JobResult execute(String externalData) {

        SyncTransResultReq syncTransResultReq = fetchReq(externalData);
        if (Objects.isNull(syncTransResultReq)) {
            log.error("syncTransResultReq is null");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        syncPaymentTransResultService.doSyncResultV2(syncTransResultReq);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private SyncTransResultReq fetchReq(String externalData) {
        SyncTransResultReq req = JSON.parseObject(externalData, SyncTransResultReq.class);
        return req;
    }
}
