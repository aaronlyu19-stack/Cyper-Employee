package cn.caijiajia.fundcore.service.standard.repay.bank.spd;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.repay.spdbank.SpdBankRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 还款申请处理
 *
 * @author liuchenglong
 * @date 2021/12/29 下午5:00
 */
@Slf4j
@Service
public class FundStandardOutSpdRepayNotifyProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private SpdBankRepayService spdBankRepayService;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = spdBankRepayService.buildRepayResultNotify(repayTransBo);
            if (StatusEnum.SUCCESS.equals(repayResult.getStatus())) {
                return createSuccessProcessResult();
            }
            return createPausedProcessResult("还款通知结果异常");

        } catch (Exception e) {
            log.warn("还款通知异常，还款异常,bizSerial={}", repayTransBo.getBizSerial(), e);
            return createPausedProcessResult("Failed to check repayment result");

        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
