package cn.sunline.job;

import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.sunline.cls.base.facility.common.BaseTxService;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.service.api.datarecovery.LoanReIncomeDetail;
import cn.sunline.cls.base.service.api.datarecovery.LoanReIncomeReq;
import cn.sunline.cls.own.service.datarecovery.LoanReIncomeService;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;


/**
 * <pre>
 * 借款重新入账,修复分期信息
 * </pre>
 * Created by wangtaotao on 2020/8/12.
 */
@JobInfo(jobName = "loanReIncomeJob")
public class LoanReIncomeJob extends JobExecutor {
    public Logger log = LoggerFactory.getLogger(getClass());

    @Autowired
    private LoanReIncomeService loanReIncomeService;
    @Autowired
    private BaseTxService baseTxService;
    @Autowired
    private LoanCoreAppConfig loanCoreAppConfig;

    @Override
    public JobResult execute(String externalData) {
        try {
            log.info("借款重新入账param为:{}", externalData);
            if (StringUtils.isNotBlank(externalData)) {
                LoanReIncomeReq loanReIncomeReq = JSONObject.parseObject(externalData, LoanReIncomeReq.class);
                if (CollectionUtils.isNotEmpty(loanCoreAppConfig.getLoanReIncomeOrder())) {
                    loanReIncomeReq.setReIncomeDetails(loanCoreAppConfig.getLoanReIncomeOrder());
                }
                log.info("getLoanReIncomeOrder:{}", loanCoreAppConfig.getLoanReIncomeOrder());
                if (loanReIncomeReq != null && CollectionUtils.isNotEmpty(loanReIncomeReq.getReIncomeDetails())) {
                    loanReIncomeReq.getReIncomeDetails().forEach(detail -> {
                        if (loanReIncomeReq.isTrialFlag()) {
                            loanReIncomeService.trialAndIncomeWithOrder(detail, loanReIncomeReq.isTrialFlag(), loanReIncomeReq.isQueryBank());
                        } else {
                            try {
                                baseTxService.accept(detail, (String billNo)->
                                        loanReIncomeService.trialAndIncomeWithOrder(billNo, loanReIncomeReq.isTrialFlag(), loanReIncomeReq.isQueryBank()));
                            } catch (Exception e) {
                                log.error(String.format("LoanReIncomeJob execute error by billNo %s",detail), e);
                            }
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("借款重新入账异常", e);
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
