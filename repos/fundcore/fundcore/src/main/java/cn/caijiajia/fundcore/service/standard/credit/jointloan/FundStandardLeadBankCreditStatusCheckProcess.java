package cn.caijiajia.fundcore.service.standard.credit.jointloan;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.jointloan.SubLoanReceiptBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.CreditStatusEnum;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 如果小贷的授信走了异步业务流，这边需要校验一下小贷的授信是否已经有了结果
 *
 * @author 黄士民
 * @date 2025/5/9 18:10
 */
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_JOINT_LEAD_BANK_STATUS_CHECK)
public class FundStandardLeadBankCreditStatusCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    // 定义授信完成状态列表，包含成功和拒绝两种状态
    private static final List<String> CREDIT_DONE_STATUS = Lists.newArrayList(CreditStatusEnum.SUCCESS.name(), CreditStatusEnum.DENIED.name());

    /**
     * 执行核心业务逻辑，检查小贷授信是否完成
     *
     * @param processContext 业务流上下文，包含流程相关的事实和状态信息
     * @param lendTransBo    放款交易业务对象，包含放款相关的表单和处理信息
     * @return 业务流程执行结果，可能是暂停或成功
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 从放款交易业务对象中获取放款表单
        LendForm lendForm = lendTransBo.getLendForm();
        SubLoanReceiptBo leadBankBo = lendTransBo.getLendProcess().getLeadBankBo();
        // 调用联合贷服务查询小贷授信信息
        CreditInfo leadCreditInfo = jointLoanService.queryXdCreditInfo(lendForm.getBank(), lendForm.getUid(), leadBankBo.getShareGroup());
        // 若授信信息不存在，或者授信状态不在完成状态列表中
        if (leadCreditInfo == null || !CREDIT_DONE_STATUS.contains(leadCreditInfo.getCreditStatus())
                || StringUtils.isBlank(leadCreditInfo.getCreditNo())) {
            // 返回流程暂停结果，并给出小贷授信未完成的提示信息
            return createPausedProcessResult("小贷授信未完成");
        }

        // 如果返回了授信信息，则将信息存入业务流上下文的数据中
        lendTransBo.getDataJson().put(GwParamKeyConstant.FOCUS_CREDIT_INFO, leadCreditInfo);

        // 将小贷授信结果添加到流程中
        processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_XD_CREDIT_RESULT,
                CreditStatusEnum.SUCCESS.name().equals(leadCreditInfo.getCreditStatus()) ? StatusEnum.SUCCESS : StatusEnum.FAIL);

        // 设置牵头行授信流水号
        lendTransBo.getLendProcess().getLeadBankBo().setCreditApplyNo(leadCreditInfo.getRsv1());
        lendTransBo.getLendProcess().getLeadBankBo().setCreditNo(leadCreditInfo.getCreditNo());

        // 若授信信息存在且状态为完成状态，返回流程成功结果
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
