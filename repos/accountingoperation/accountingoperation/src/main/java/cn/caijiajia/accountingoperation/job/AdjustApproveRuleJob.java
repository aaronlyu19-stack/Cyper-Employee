package cn.caijiajia.accountingoperation.job;

import cn.caijiajia.accountingoperation.common.bo.repayreserve.RepayReverseApproveRuleBo;
import cn.caijiajia.accountingoperation.service.repayreserve.AdjustRuleService;
import cn.caijiajia.accountingoperation.util.Checker;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

@JobInfo
public class AdjustApproveRuleJob extends JobExecutor {

    @Autowired
    private AdjustRuleService adjustRuleService;


    @Override
    public JobResult execute(String externalData) {
        Checker.checkArgument(StringUtils.isNotBlank(externalData),"externalData是空");
        RepayReverseApproveRuleBo parse = JSON.parseObject(externalData, RepayReverseApproveRuleBo.class);
        adjustRuleService.saveApproveRule(parse);
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
