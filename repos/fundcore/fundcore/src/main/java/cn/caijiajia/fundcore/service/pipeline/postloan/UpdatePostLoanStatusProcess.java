package cn.caijiajia.fundcore.service.pipeline.postloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.reconciliation.AssistPlanBo;
import cn.caijiajia.fundcore.domain.PostLoanStatus;
import cn.caijiajia.fundcore.domain.PostLoanStatusExample;
import cn.caijiajia.fundcore.mapper.PostLoanStatusMapper;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Created by zhanghao on 2019/8/27.
 */
@Service
public class UpdatePostLoanStatusProcess extends AutoNameProcess<AssistPlanBo> {
    @Autowired
    private PostLoanStatusMapper postLoanStatusMapper;

    @Override
    protected ProcessResult doProcess(ProcessContext<AssistPlanBo> processContext, AssistPlanBo assistPlanBo) {
        PostLoanStatusExample postLoanStatusExample = new PostLoanStatusExample();
        postLoanStatusExample.createCriteria().andStageOrderNoEqualTo(assistPlanBo.getStageOrderNo()).andStageNoIn(assistPlanBo.getStageNo());
        PostLoanStatus updatePostLoanStatus = new PostLoanStatus();
        updatePostLoanStatus.setFlag(true);
        updatePostLoanStatus.setReportDate(assistPlanBo.getDate());
        postLoanStatusMapper.updateByExampleSelective(updatePostLoanStatus, postLoanStatusExample);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
