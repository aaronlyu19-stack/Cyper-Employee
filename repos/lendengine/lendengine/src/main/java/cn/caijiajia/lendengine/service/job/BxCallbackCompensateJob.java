package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.BXOrderResult;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoadInvoke;
import cn.caijiajia.lendengine.service.impl.function.LendFunctionService;
import cn.caijiajia.lendengine.util.ExceptionUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@JobInfo(jobName = "bxCallbackCompensateJob")
public class BxCallbackCompensateJob extends JobExecutor {

    private static final String ORDER_SUCCESS = "SUCCESS";
    private static final String ORDER_FAILED = "FAILED";
    @Autowired
    private LendFunctionService lendFunctionService;

    @Override
    public JobResult execute(String externalData) {
        BXOrderResult result = JSON.parseObject(externalData, BXOrderResult.class);
        LELog.info(log, () -> LogPayLoadInvoke.of("百信回调补偿job执行", externalData, result));
        if (result == null || !ObjectUtils.anyNotNull(result.getBizSerial(), result.getOrderNo())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PARAM_FORMAT_ERROR, "bizSerial");
        }
        if (!ORDER_SUCCESS.equals(result.getOrderStatus()) && !ORDER_FAILED.equals(result.getOrderStatus())) {
            throw ExceptionUtils.newClientException(ErrorRspCode.PARAM_FORMAT_ERROR, "orderStatus");
        }
        lendFunctionService.updateBxOrderEventStatus(result.getOrderNo(), result.getOrderStatus(), result.getBizSerial());
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
