package cn.caijiajia.fundcore.service.pipeline.credit;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;


@Slf4j
public class QihuCreditApplyProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private CreditApplyProcess creditApplyProcess;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        creditApplyProcess.doProcess(processContext, lendTransBo);
        return Optional.ofNullable(lendTransBo.getLendProcess().getCreditResult()).map(creditApplyResult -> {
            if (StatusEnum.SUCCESS == creditApplyResult.getStatus()) {
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.SUCCESS);
                return next();
            } else if (StatusEnum.FAIL == creditApplyResult.getStatus()) {
                processContext.addFact(DecisionInputConstant.FACT_CREDIT_CHECK_STATUS, StatusEnum.FAIL);
                return next();
            }
            return pause();
        }).orElseGet(() -> pause());
    }
}
