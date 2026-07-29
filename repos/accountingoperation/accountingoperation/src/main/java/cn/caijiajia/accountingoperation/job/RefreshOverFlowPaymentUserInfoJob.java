package cn.caijiajia.accountingoperation.job;



import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.util.DateUtil;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Date;

@Slf4j
@JobInfo
public class RefreshOverFlowPaymentUserInfoJob extends JobExecutor {


    @Autowired
    private ChargeUpService chargeUpService;


    @Override
    public JobResult execute(String externalData) {
        log.info("刷挂账记录的用户信息开始！{} 参数：{}", DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL), externalData);
        chargeUpService.supplementOverFlowPaymentUserInfo(externalData);
        log.info("刷挂账记录的用户信息结束！{}", DateUtil.convert2Str(new Date(), DateUtil.PATTERN_ALL));
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
