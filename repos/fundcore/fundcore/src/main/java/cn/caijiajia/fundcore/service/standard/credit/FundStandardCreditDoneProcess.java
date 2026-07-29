package cn.caijiajia.fundcore.service.standard.credit;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.BizFlowFactsConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 授信完成
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.CREDIT_COMPLETE)
public class FundStandardCreditDoneProcess extends AbstractStandardBizFlowProcess<LendTransBo> {


    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo context) {
        //  以下两个输入项，组成一个授信前
        Map<String, Object> facts = processContext.getFacts();
        facts.put(BizFlowFactsConstants.ACTION_PHASE_KEY, BizSupportEnum.CREDIT);
        facts.put(BizFlowFactsConstants.TIME_PHASE_KEY, BizFlowFactsConstants.AFTER);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
