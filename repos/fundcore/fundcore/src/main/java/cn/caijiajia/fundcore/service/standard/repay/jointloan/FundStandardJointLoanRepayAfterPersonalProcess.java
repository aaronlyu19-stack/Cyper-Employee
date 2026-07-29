package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.jointloan.JointLoanTradePersonalFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 联合贷还款后个性化流程
 *
 * @author huchen
 * @date 2025/07/28
 */
@Slf4j
@Component
public class FundStandardJointLoanRepayAfterPersonalProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    @Autowired
    private JointLoanTradePersonalFactory jointLoanTradePersonalFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        jointLoanTradePersonalFactory.findConcreteService(repayTransBo.getBank()).doJointLoanRepaySuccessAfter(processContext);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
