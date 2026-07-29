package cn.caijiajia.fundcore.service.standard.repay.jointloan;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 联合贷还款后通知资方入账申请process
 *
 * @author huchen
 * @date 2025/07/29
 */
@Component
@Slf4j
public class FundStandardJointLoanFundIncomeApplyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {
    @Autowired
    private RedisSerivce redisSerivce;
    @Autowired
    private IRepayService repayService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String pausedKey = redisSerivce.setBizFlowPausedTime(repayTransBo.getRepayPausedRedisKey(),
                    repayTransBo.getBank(), processContext.getBizSerial(), BizSupportEnum.REPAY.name());
            repayTransBo.setRepayPausedRedisKey(pausedKey);
            // 联合贷通知资方入账申请
            RepayResult repayResult = repayService.jointLoanFundIncomeApply(repayTransBo);
            repayTransBo.setRepayResult(repayResult);
        } catch (Exception e) {
            log.warn("联合贷通知资方入账申请失败！", e);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
