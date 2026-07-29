package cn.caijiajia.fundcore.service.pipeline.postloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.stereotype.Service;

/**
 * 该process什么也不处理，是为了某一个process隔多长时间处理一次任务（主要用于查询耗时，非紧急任务的执行）
 * 建议放在业务流的第一个步骤执行
 */

@Service
public class AssistIntervalTimeHandleTaskProcess extends AutoNameProcess<AssistPlanBo> {
    @Override
    protected ProcessResult doProcess(ProcessContext<AssistPlanBo> processContext, AssistPlanBo assistPlanBo) {
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
