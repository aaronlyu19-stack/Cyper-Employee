package cn.caijiajia.fundcore.job.clearing;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanBo;
import cn.caijiajia.fundcore.bo.clearing.FixRepayPlanContext;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fixrepayplan.RepayPlanFixerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @desc ：修复 还款计划 根据场景
 * @auth ：majc
 * @date ：2023/4/17
 **/
@Slf4j
@JobInfo(jobName = "fixRepayPlanBySceneJob")
public class FixRepayPlanBySceneJob extends JobExecutor {

    @Autowired
    private RepayPlanFixerFactory repayPlanFixerFactory;
    @Autowired
    private BfFlowService bfFlowService;
    @Override
    public JobResult execute(String externalData) {
        try {
            String[] split = externalData.split(",");
            if (split.length == 2) {
                DbKeyThreadlocalStore.setBankThreadLocal(split[0]);
                BfFlowInfo bfFlowInfo = bfFlowService.queryBfFlow(split[1], null);
                String requestParam = bfFlowInfo.getRequestParam();
                log.info("修复事件,{},{}",split[1], Base64.encode(requestParam));
                return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
            }

            FixRepayPlanBo fixRepayPlanBo = JSONObject.toJavaObject(JSONObject.parseObject(externalData), FixRepayPlanBo.class);
            DbKeyThreadlocalStore.setBankThreadLocal(fixRepayPlanBo.getBank());
            FixRepayPlanContext context = new FixRepayPlanContext();
            BeanUtils.copyProperties(fixRepayPlanBo, context);
            context.setBizData(fixRepayPlanBo);
            repayPlanFixerFactory.findFixer(context).fix(context);
        } catch (Exception e) {
            return new JobResult(JobCodeMessages.EXECUTE_JOB_ERROR_CODE, JobCodeMessages.FAIL_MESSAGE);
        } finally {
            DbKeyThreadlocalStore.clearBankThreadLocal();
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}
