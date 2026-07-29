package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.service.fundcore.common.factory.RepayResultHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.repay.result.IRepayResultService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 联合贷小贷入账后资方入账成功process
 *
 * @author huchen
 * @date 2025/07/28
 */
@Component
@Slf4j
public class FundStandardJointLoanFundIncomeSuccessProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private RepayResultHandlerFactory repayResultHandlerFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            // 获取还款结果处理服务
            IRepayResultService repayResultService = repayResultHandlerFactory.getRepayResultService(repayTransBo);
            // 记录translog
            repayResultService.recordJointLoanFundIncomeLog(processContext, repayTransBo);
            return createSuccessProcessResult();
        } catch (Exception e) {
            log.warn("更新资方入账状态失败！bizSerial:[{}]", repayTransBo.getBizSerial(), e);
        }
        return createPausedProcessResult("更新资方入账状态失败！");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
