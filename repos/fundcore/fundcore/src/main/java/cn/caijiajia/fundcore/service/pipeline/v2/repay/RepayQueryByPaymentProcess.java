package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.payment.RepayByPaymentService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_REPAY_STATUS;

/**
 * 查询payment扣款结果
 *
 * @Author wangjingyuan
 * @Date 2020/6/11 9:15 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayQueryByPaymentProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayByPaymentService repayByPaymentService;

    /**
     * 查询payment扣款结果
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayByPaymentService.paymentRepayQuery(repayTransBo.getRepayReq());
            switch (repayResult.getStatus()) {
                case SUCCESS:
                    repayTransBo.setRepayResult(repayResult);
                    processContext.addFact(FACT_REPAY_STATUS, StatusEnum.SUCCESS);
                    return next();
                case FAIL:
                    repayTransBo.setRepayResult(repayResult);
                    processContext.addFact(FACT_REPAY_STATUS, StatusEnum.FAIL);
                    return next();
                default:
                    repayResult.setStatus(StatusEnum.PROCESS);
                    return pause("payment扣款结果未明");
            }
        } catch (Exception e) {
            log.warn("查询payment扣款结果异常", e);
            return pause("查询payment扣款结果异常");
        }
    }
}
