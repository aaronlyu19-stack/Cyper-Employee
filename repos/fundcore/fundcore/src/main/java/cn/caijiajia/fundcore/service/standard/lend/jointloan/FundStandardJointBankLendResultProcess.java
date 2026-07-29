package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 处理联合贷联合行子借据，资方放款结果
 * <p>
 * 具体处理步骤如下：
 * 1. 将 stageOrder 表中的记录状态置为失败
 * 2. 在 transLog 表中增加资方放款失败结果记录
 * 3. 将主 transLog 表中的放款记录状态置为失败
 *
 * @author 黄士民
 * @date 2025/5/12 14:40
 */
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_COMPLETE)
public class FundStandardJointBankLendResultProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 执行联合贷联合行子借据资方放款结果处理的核心业务逻辑
     *
     * @param processContext 业务流上下文，包含流程相关的事实和状态信息
     * @param lendTransBo    放款交易业务对象，包含放款相关的表单和处理信息
     * @return 业务流程执行结果
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 调用联合贷服务的子借据资方放款结果处理方法，处理资方子借据放款结果
        jointLoanService.subLoanFundLendResultHandler(lendTransBo);
        // 从放款交易业务对象的放款处理信息中获取放款结果
        QuotaHandleResult lendResult = lendTransBo.getLendProcess().getLendResult();
        // 将联合贷资方放款结果存入业务流上下文的事实信息中
        processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_FUND_LEND_RESULT, lendResult.getStatus().name());

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
