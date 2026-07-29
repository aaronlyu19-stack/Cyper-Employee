package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.payment.RepayByPaymentService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import static cn.caijiajia.fundcore.constant.decision.DecisionInputConstant.FACT_REPAY_STATUS;

/**
 * 通过Payment还款
 *
 * @Author wangjingyuan
 * @Date 2020/6/11 8:02 下午
 * @Version 1.0
 **/
@Slf4j
@Service
public class RepayByPaymentProcess extends AutoNameProcess<RepayTransBo> {

    @Autowired
    private RepayByPaymentService repayByPaymentService;

    /**
     * 通过Payment执行还款
     *
     * @param processContext
     * @param repayTransBo
     * @return
     */
    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            RepayResult repayResult = repayByPaymentService.paymentRepay(repayTransBo.getRepayReq(),
                    Lists.newArrayList(repayTransBo.getSplitAmount()));
            switch (repayResult.getStatus()) {
                case SUCCESS:
                    repayTransBo.setRepayResult(repayResult);
                    processContext.addFact(FACT_REPAY_STATUS, StatusEnum.SUCCESS);
                    break;
                case FAIL:
                    repayTransBo.setRepayResult(repayResult);
                    processContext.addFact(FACT_REPAY_STATUS, StatusEnum.FAIL);
                    break;
                default:
                    processContext.addFact(FACT_REPAY_STATUS, StatusEnum.PROCESS);
                    break;
            }
            return next();
        } catch (Exception e) {
            log.warn("调用payment扣款接口失败", e);
            processContext.addFact(FACT_REPAY_STATUS, StatusEnum.PROCESS);
            return next();
        }
    }
}
