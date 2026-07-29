package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;


/**
 * 还款失败后暂停一段时间重新走还款流程
 */
@Slf4j
@Service
public class RepayFailPausedProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private BfFlowService bfFlowService;

    @Autowired
    protected Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> context, RepayTransBo repayTransBo) {

        try {

            Map<String, Integer> failPausedMinute = configs.getRepayFailPausedMinute();

            Integer pausedMinute = Optional.ofNullable(failPausedMinute.get(repayTransBo.getBank())).orElse(failPausedMinute.get("DEFAULT"));

            //还款失败后暂停一段时间
            if (!bfFlowService.checkCurrentProcessExecuteTime(context.getBizSerial(), getName(), context.getFacts(), pausedMinute)) {
                return createPausedProcessResult("还款失败，等待重试");
            }

        } catch (Exception e) {
            log.warn("{}还款失败后暂停异常",repayTransBo.getBank(),e);
            return createPausedProcessResult("Failed to repay and then try again");
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
