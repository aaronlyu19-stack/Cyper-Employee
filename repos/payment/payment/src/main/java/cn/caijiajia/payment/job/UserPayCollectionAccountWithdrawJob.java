package cn.caijiajia.payment.job;

import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.domain.bo.withdraw.UserPayCollectionAccountWithdrawInput;
import cn.caijiajia.payment.domain.bo.withdraw.WithdrawApplyJobReq;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * 支付渠道 D-1 提现任务
 */
@Slf4j
@Service
@JobInfo(jobName = "userPayCollectionAccountWithdrawJob")
public class UserPayCollectionAccountWithdrawJob extends JobExecutor {

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Override
    public JobResult execute(String externalData) {

        WithdrawApplyJobReq withdrawApplyJobReq = fetchReq(externalData);
        if (Objects.isNull(withdrawApplyJobReq)) {
            log.error("withdrawApplyJobReq is null");
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }

        UserPayCollectionAccountWithdrawInput userPayCollectionAccountWithdrawInput = UserPayCollectionAccountWithdrawInput.builder()
                .payChannelEnum(withdrawApplyJobReq.getPayChannel())
                .build();
        Date transDate = withdrawApplyJobReq.getTransDate();
        if (Objects.isNull(transDate)) {
            transDate = new Date();
        }
        userPayCollectionAccountWithdrawInput.setTransDate(transDate);
        if(PayChannelEnum.SMBPAYCL.equals(userPayCollectionAccountWithdrawInput.getPayChannelEnum())){
            if(CollectionUtils.isEmpty(withdrawApplyJobReq.getAccountRoles())){
                log.warn("withdrawApplyJobReq:SMBPAYCL渠道提现参数异常,缺少账户角色");
                return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
            }
            userPayServiceImpl.smbAccountWithdraw(userPayCollectionAccountWithdrawInput.getPayChannelEnum(),withdrawApplyJobReq.getAccountRoles());
        }else {
            userPayServiceImpl.userPayCollectionAccountWithdraw(userPayCollectionAccountWithdrawInput);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private WithdrawApplyJobReq fetchReq(String externalData) {
        WithdrawApplyJobReq req = JSON.parseObject(externalData, WithdrawApplyJobReq.class);
        return req;
    }
}
