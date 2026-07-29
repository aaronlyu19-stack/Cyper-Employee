package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.CreditBasicConfigModule;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 用于校验资金配置中心，联合贷的配置信息不能为空
 *
 * @author 黄士民
 * @date 2025/5/9 17:56
 */
@Service
public class FundStandardJointLoanCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 执行联合贷配置校验的核心业务逻辑
     *
     * @param processContext 业务流上下文，包含流程相关的事实和状态信息
     * @param lendTransBo    放款交易业务对象，包含放款相关的表单和处理信息
     * @return 业务流程执行结果
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 从放款交易业务对象中获取放款请求数据
        LendForm lendForm = lendTransBo.getLendForm();

        // 获取联合贷基础配置
        FundConfigBasicConfig lendConfig = jointLoanService.getJointLoanBasicConfig(lendForm.getBank(), lendForm.getAssetId());
        // 调用联合贷服务校验联合贷配置信息
        StatusEnum result = jointLoanService.jointLoanConfig(lendForm, lendConfig, lendTransBo.getLendProcess());
        if (StatusEnum.FAIL == result) {
            // 若校验失败，构建放款失败结果
            QuotaHandleResult lendResult = jointLoanService.buildLendFailureResult(lendForm, "联合贷配置信息异常");
            // 将放款失败结果设置到放款处理信息中
            lendTransBo.getLendProcess().setLendResult(lendResult);

            // 将联合贷校验失败结果存入业务流上下文的事实信息中
            processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_CHECK_RESULT, StatusEnum.FAIL.name());
            // 标准流程放款失败
            processContext.getFacts().put(DecisionInputConstant.FACT_LEND_STATUS, StatusEnum.FAIL.name());
            // 返回业务流程成功结果，尽管放款失败，但流程执行成功
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        }

        // 设置联合贷当前出资方
        lendTransBo.getLendProcess().setJointLoanCurBank(lendConfig.getPartnerBasicConfigModule().getJointBank());

        // 若校验通过，将联合贷校验成功结果存入业务流上下文的信息中
        processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_CHECK_RESULT, StatusEnum.SUCCESS.name());

        // 根据放款表单中的银行和资产ID获取联合贷放款配置信息
        FundConfigLendConfig jointLoanLendConfig = jointLoanService.getJointLoanLendConfig(lendForm.getBank(), lendForm.getAssetId());
        // 从联合贷放款配置信息中获取授信基础配置模块
        CreditBasicConfigModule creditBasicConfigModule = jointLoanLendConfig.getCreditBasicConfigModule();
        // 将联合贷资方授信规则存入业务流上下文的事实信息中
        processContext.getFacts().put(DecisionInputConstant.JOINT_LOAN_FUND_CREDIT_RULES, BooleanUtils.isTrue(creditBasicConfigModule.getNeedCredit()) ? YesNoEnum.YES.name() : "NONE");

        // 返回业务流程成功结果
        return createSuccessProcessResult();
    }

    /**
     * 获取当前流程的名称，使用类的简单名称
     *
     * @return 当前流程的名称
     */
    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
