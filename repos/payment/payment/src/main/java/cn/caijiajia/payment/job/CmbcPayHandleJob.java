package cn.caijiajia.payment.job;

import cn.caijiajia.payment.service.cmbc.CmbcPayRateLimitHandle;
import cn.caijiajia.payment.service.cmbc.bo.CmbcPayRateLimitHandleReq;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 处理cmbc代付 及代付查询
 */
@Slf4j
@JobInfo(jobName = "cmbcPayHandleJob")
public class CmbcPayHandleJob extends JobExecutor {

    @Autowired
    private CmbcPayRateLimitHandle cmbcPayRateLimitHandle;

    @Autowired
    private PayPropertyValidator validator;

    @Override
    public JobResult execute(String externalData) {

        CmbcPayRateLimitHandleReq cmbcPayRateLimitHandleReq = fetchReq(externalData);
        validator.validate(cmbcPayRateLimitHandleReq);

        switch (cmbcPayRateLimitHandleReq.getTransResultStatus()) {
            case INIT:
                // 还款申请
                cmbcPayRateLimitHandle.doPayApply(cmbcPayRateLimitHandleReq);
                break;

            case UNKNOWN:
                // 还款查询
                cmbcPayRateLimitHandle.doPayQuery(cmbcPayRateLimitHandleReq);
                break;

            default:
                throw new UnsupportedOperationException("不支持当前业务类型, cmbcPayRateLimitHandleReq=" + JSONObject.toJSONString(cmbcPayRateLimitHandleReq));
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private CmbcPayRateLimitHandleReq fetchReq(String externalData) {
        CmbcPayRateLimitHandleReq req = JSON.parseObject(externalData, CmbcPayRateLimitHandleReq.class);
        return req;
    }
}
