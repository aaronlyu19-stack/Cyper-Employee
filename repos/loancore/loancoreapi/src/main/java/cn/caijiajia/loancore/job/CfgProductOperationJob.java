package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.config.bo.CfgProductOperationBO;
import cn.caijiajia.loancore.config.service.CfgProductOperationService;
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
 * 产品配置任务
 */
@JobInfo(jobName = "cfgProductOperationJob")
public class CfgProductOperationJob extends JobExecutor {
    @Autowired
    private CfgProductOperationService productOperationService;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        List<CfgProductOperationBO> cfgProductOperationBOList = Lists.newArrayList();
        if (StringUtils.isNotBlank(externalData)) {
            cfgProductOperationBOList.add(JSON.parseObject(externalData, CfgProductOperationBO.class));
        } else {
            cfgProductOperationBOList.addAll(configs.getLoanProductCfg().stream().map(data -> data.toJavaObject(CfgProductOperationBO.class)).collect(Collectors.toList()));
        }
        for (CfgProductOperationBO cfgProductOperationBO : cfgProductOperationBOList) {
            productOperationService.saveProduct(operationBO(cfgProductOperationBO));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private CfgProductOperationBO operationBO(CfgProductOperationBO productOperationBO) {
        productOperationBO.setChangeNo(SimpleUUIDUtils.generator());
        return productOperationBO;
    }

}
