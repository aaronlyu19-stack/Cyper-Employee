package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.config.bo.CfgAccountingOperationBO;
import cn.caijiajia.loancore.config.service.CfgLoanOperationService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账务配置任务
 */
@JobInfo(jobName = "cfgLoanOperationJob")
public class CfgLoanOperationJob extends JobExecutor {
    @Autowired
    private CfgLoanOperationService cfgLoanOperationService;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        List<CfgAccountingOperationBO> cfgAccountingOperationBOList = Lists.newArrayList();
        if (StringUtils.isNotBlank(externalData)) {
            cfgAccountingOperationBOList.add(JSON.parseObject(externalData, CfgAccountingOperationBO.class));
        } else {
            cfgAccountingOperationBOList.addAll(configs.getLoanCfg().stream().map(data -> data.toJavaObject(CfgAccountingOperationBO.class)).collect(Collectors.toList()));
        }
        for (CfgAccountingOperationBO cfgAccountingOperationBO : cfgAccountingOperationBOList) {
            cfgLoanOperationService.save(operationBO(cfgAccountingOperationBO));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private CfgAccountingOperationBO operationBO(CfgAccountingOperationBO cfgAccountingOperationBO) {
        cfgAccountingOperationBO.setChangeNo(SimpleUUIDUtils.generator());
        cfgAccountingOperationBO.setDescription("init");
        return cfgAccountingOperationBO;
    }

}
