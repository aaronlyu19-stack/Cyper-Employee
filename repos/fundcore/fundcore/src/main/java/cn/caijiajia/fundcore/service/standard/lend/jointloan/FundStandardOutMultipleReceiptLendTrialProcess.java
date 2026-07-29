package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 多借据放款试算，调用合作方放款试算接口
 *
 * @author 黄士民
 * @date 2025/5/12 10:13
 */
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_JOINT_LEAD_BANK_TRAIL)
public class FundStandardOutMultipleReceiptLendTrialProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 执行多借据放款试算的核心处理逻辑
     *
     * @param processContext 流程上下文，包含流程执行的相关信息
     * @param lendTransBo    放款交易业务对象，包含放款相关的业务数据
     * @return 流程执行结果，包含执行状态等信息
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 从放款交易业务对象中获取放款表单
        LendForm lendForm = lendTransBo.getLendForm();
        // 调用联合贷款服务的放款试算方法，获取试算结果状态
        StatusEnum result = jointLoanService.jointLoanLendTrial(lendForm, lendTransBo.getLendProcess(), lendTransBo.getDataJson());
        // 如果试算结果为失败
        if (StatusEnum.FAIL == result) {
            // 调用联合贷款服务构建放款失败结果
            QuotaHandleResult handleResult = jointLoanService.buildLendFailureResult(lendForm, "多借据试算失败");
            // 将放款失败结果设置到放款流程中
            lendTransBo.getLendProcess().setLendResult(handleResult);
        }

        // 如果试算结果为处理中
        if (StatusEnum.PROCESS == result) {
            // 创建暂停的流程结果，提示小贷试算异常，待重试
            return createPausedProcessResult("小贷试算异常，待重试");
        }

        // 将放款试算结果放入流程上下文的事实数据中
        processContext.getFacts().put(DecisionInputConstant.LEND_TRIAL_RESULT, result);
        // 创建成功的流程结果
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
