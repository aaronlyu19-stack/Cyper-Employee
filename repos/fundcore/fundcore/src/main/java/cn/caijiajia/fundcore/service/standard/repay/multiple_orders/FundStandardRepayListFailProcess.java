package cn.caijiajia.fundcore.service.standard.repay.multiple_orders;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayListTransBo;
import cn.caijiajia.fundcore.service.fundcore.repay.result.impl.CommonRepayResultService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author huchen
 */
@Slf4j
@Service
public class FundStandardRepayListFailProcess extends AbstractStandardBizFlowProcess<RepayListTransBo> {

    @Autowired
    private CommonRepayResultService repayResultService;

    private static final String FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR = "还款失败处理异常";

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayListTransBo> processContext, RepayListTransBo repayListTransBo) {
        try {
            repayListTransBo.getRepayTransBoList().forEach(repayTransBo -> {
                repayTransBo.setRepayResult(repayListTransBo.getRepayResult());
                // 纪录还款日志
                repayResultService.recordRepayListLog(processContext, repayTransBo);
            });
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR, e);
            return createPausedProcessResult(FUND_STANDARD_REPAY_FAIL_PROCESS_ERROR);
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
