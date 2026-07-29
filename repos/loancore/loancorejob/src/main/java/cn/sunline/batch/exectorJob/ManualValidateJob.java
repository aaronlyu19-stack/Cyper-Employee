package cn.sunline.batch.exectorJob;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.base.service.api.comm.loan.proto.DataValidateInfoBo;
import cn.sunline.cls.own.batch.userstatus.TransValidateService;
import cn.sunline.common.KC;
import cn.sunline.common.constant.Constants;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo(jobName = "manualValidateJob")
public class ManualValidateJob extends JobExecutor {
    public Logger log = LoggerFactory.getLogger(getClass());
    private static final String TRANS_EXCEED_STATUS = "exceedStatus";

    private static final String VALIDATE_FREE_COUP= "validateFreeCoup";

    @Autowired
    private TransValidateService transValidateService;

    @Override
    public JobResult execute(String externalData) {

        log.info("数据校验param为,"+"{}", externalData);
        KC.threadLocal.setUserId(Constants.USER_ID);
        KC.threadLocal.setCurrentOrg(Constants.ORG);
        if (StringUtils.isNotBlank(externalData)) {
            DataValidateInfoBo dataValidateInfoBo = transValidateService.praseParam(externalData);
            if(TRANS_EXCEED_STATUS.equals(dataValidateInfoBo.getTransType())){
                transValidateService.sendCutMsg(dataValidateInfoBo.getChannelExceedUids());
            }
            if(VALIDATE_FREE_COUP.equals(dataValidateInfoBo.getTransType())){
                transValidateService.checkFreeCoupon(dataValidateInfoBo.getFreeCoupIds());
            }
        }

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
