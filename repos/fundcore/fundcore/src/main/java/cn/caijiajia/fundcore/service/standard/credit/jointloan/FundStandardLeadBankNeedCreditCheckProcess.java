package cn.caijiajia.fundcore.service.standard.credit.jointloan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.domain.CreditInfo;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 校验牵头行是否需要授信
 * <p>
 * 这里涉及切换数据源的操作，用于在不同银行数据源下进行授信信息的查询和处理
 *
 * @author 黄士民
 * @date 2025/5/9 17:06
 */
@Slf4j
@Service
public class FundStandardLeadBankNeedCreditCheckProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanService jointLoanService;

    /**
     * 执行校验牵头行是否需要授信的核心业务逻辑
     *
     * @param processContext 业务流上下文，包含流程相关的事实和状态信息
     * @param lendTransBo    放款交易业务对象，包含放款相关的表单和处理信息
     * @return 业务流程执行结果
     */
    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        // 从放款交易业务对象中获取放款表单
        LendForm lendForm = lendTransBo.getLendForm();
        // 调用联合贷服务的牵头行授信处理方法，处理牵头行的授信流程
        CreditInfo creditInfo = jointLoanService.leadBankCreditProcess(lendForm, lendTransBo.getLendProcess());
        // 如果返回了授信信息，则将信息存入业务流上下文的数据中
        Optional.ofNullable(creditInfo).ifPresent(c -> lendTransBo.getDataJson().put(GwParamKeyConstant.FOCUS_CREDIT_INFO, c));
        // 返回业务流程成功结果
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
