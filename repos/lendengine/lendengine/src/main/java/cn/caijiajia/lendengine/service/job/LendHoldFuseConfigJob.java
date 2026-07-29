package cn.caijiajia.lendengine.service.job;

import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import cn.caijiajia.lendengine.service.impl.configcommon.LendHoldFuseAutomaticService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author handian
 * @Date 2022/8/19 16:36
 * @Description:
 */
@JobInfo(jobName = "lendHoldFuseConfigJob")
@Slf4j
public class LendHoldFuseConfigJob extends JobExecutor {

    @Autowired
    private LendHoldFuseAutomaticService mgrConfigCommonService;

    @Override
    public JobResult execute(String externalData) {

        try {
            BizDecisionHoldFuseAutomaticParamResp resp = mgrConfigCommonService.doStrategy();
            LELog.info(log, () -> LogPayLoad.of("处理好的策略输出结果是", resp));
            mgrConfigCommonService.handleStrategyResult(resp);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("lendHoldFuseConfigJob执行异常", null));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
