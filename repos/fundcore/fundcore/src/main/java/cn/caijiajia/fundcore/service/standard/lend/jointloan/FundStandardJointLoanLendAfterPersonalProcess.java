package cn.caijiajia.fundcore.service.standard.lend.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.service.fundcore.jointloan.JointLoanTradePersonalFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 联合贷放款后个性化流程
 *
 * @author huchen
 * @date 2025/07/28
 */
@Component
@Slf4j
public class FundStandardJointLoanLendAfterPersonalProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Autowired
    private JointLoanTradePersonalFactory jointLoanTradePersonalFactory;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        jointLoanTradePersonalFactory.findConcreteService(lendTransBo.getBank()).doJointLoanLendAfter(processContext);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
