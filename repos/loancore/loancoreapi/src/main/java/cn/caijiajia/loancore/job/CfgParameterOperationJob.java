package cn.caijiajia.loancore.job;

import cn.caijiajia.loancore.common.util.SimpleUUIDUtils;
import cn.caijiajia.loancore.component.config.Configs;
import cn.caijiajia.loancore.config.bo.CfgParameterOperationBO;
import cn.caijiajia.loancore.config.service.CfgParameterOperationService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 参数片配置任务
 */
@JobInfo(jobName = "cfgParameterOperationJob")
public class CfgParameterOperationJob extends JobExecutor {
    @Autowired
    private CfgParameterOperationService parameterOperationService;
    @Autowired
    private Configs configs;

    @Override
    public JobResult execute(String externalData) {
        List<JSONObject> jsonObjectList = Lists.newArrayList();
        if (StringUtils.isNotBlank(externalData)) {
            jsonObjectList.add(JSON.parseObject(externalData));
        } else {
            jsonObjectList.addAll(configs.getLoanParameterCfg());
        }
        for (JSONObject jsonObject : jsonObjectList) {
            parameterOperationService.saveParameter(operationBO(jsonObject));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private CfgParameterOperationBO operationBO(JSONObject jsonObject) {
        final CfgParameterOperationBO parameterOperationBO = jsonObject.toJavaObject(CfgParameterOperationBO.class);
        parameterOperationBO.setParameterAttribute(jsonObject.getJSONObject("parameterAttribute").toJavaObject(parameterOperationBO.getParameterType().getClazz()));
        parameterOperationBO.setChangeNo(SimpleUUIDUtils.generator());
        return parameterOperationBO;
    }
}
