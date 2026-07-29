package cn.caijiajia.payment.job;

import cn.caijiajia.payment.domain.bo.common.card.SyncBindCardResultParam;
import cn.caijiajia.payment.service.common.card.BindCardFacadeService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 同步绑卡结果
 * @date 2021/11/12
 */
@Slf4j
@Service
@JobInfo(jobName = "syncBindCardResultJob")
public class SyncBindCardResultJob extends JobExecutor {

    @Autowired
    private BindCardFacadeService bindCardFacadeService;

    @Override
    public JobResult execute(String externalData) {

        SyncBindCardResultParam bindCardResultParam = fetchReq(externalData);
        if (Objects.isNull(bindCardResultParam)) {
            log.error("bindCardResultParam is null");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        log.info("syncPaymentTransResultJob execute doSyncResultV2 bindCardResultParam={}", JSONObject.toJSONString(bindCardResultParam));
        bindCardFacadeService.syncBindCardResult(bindCardResultParam);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private SyncBindCardResultParam fetchReq(String externalData) {
        SyncBindCardResultParam req = JSON.parseObject(externalData, SyncBindCardResultParam.class);
        return req;
    }
}
