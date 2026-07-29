package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 联合贷获取小贷三套账还款计划
 *
 * @author 黄士民
 * @date 2025/5/12 17:36
 */
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_SYNC_REPAY_PLAN)
public class FundStandardOutJointLoanRepayPlanProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        StatusEnum handlerResult = jointLoanService.jointLoanRepayPlanHandler(lendTransBo);
        if (StatusEnum.SUCCESS.equals(handlerResult)) {
            return createSuccessProcessResult();
        }
        return createPausedProcessResult("处理联合贷还款计划未成功，待重试");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
