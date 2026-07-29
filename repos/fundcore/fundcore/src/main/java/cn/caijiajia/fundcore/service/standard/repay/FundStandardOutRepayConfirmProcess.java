package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayConfirmResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.pay.IRepayService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Created by huangshimin on 2022-03-30.
 */
@Slf4j
@Service
public class FundStandardOutRepayConfirmProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private IRepayService repayService;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayConfirmResult repayResult = null;
        try {
            repayResult = repayService.repayConfirm(repayTransBo);
        } catch (Exception e) {
            log.warn("还款申请，还款异常,bizSerial={}", repayTransBo.getBizSerial(), e);
        }

        if (repayResult == null || Objects.equals(StatusEnum.PROCESS, repayResult.getStatus())) {
            return createPausedProcessResult("还款确认未成功，等待重试");
        }

        if (Objects.equals(StatusEnum.FAIL, repayResult.getStatus())) {
            RepayResult result = RepayResult.builder()
                    .status(StatusEnum.FAIL)
                    .retMsg(repayResult.getRetMsg())
                    .build();
            repayTransBo.setRepayResult(result);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        }

        repayTransBo.setRepayConfirmResult(repayResult);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}