package cn.caijiajia.fundcore.service.pipeline.postloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.service.fundcore.batch.xwyh.XwyhUploadPostLoanStatusService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UploadPostLoanDataProcess extends AutoNameProcess<AssistPlanBo> {

    @Autowired
    private XwyhUploadPostLoanStatusService xwyhUploadPostLoanStatusService;

    @Override
    protected ProcessResult doProcess(ProcessContext<AssistPlanBo> processContext, AssistPlanBo assistPlanBo) {
        if (xwyhUploadPostLoanStatusService.checkTaskFinish(assistPlanBo.getDate())) {
            xwyhUploadPostLoanStatusService.handleUploadPostLoanDataTask(assistPlanBo.getDate());
            return createSuccessProcessResult();
        } else {
            return createPausedProcessResult("获取核心的分期任务还未完成");
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
