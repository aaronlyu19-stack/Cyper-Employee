package cn.caijiajia.fundcore.service.standard.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.RejectPhaseEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.repay.pushcheck.StandPushRepayCheckerType;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.fundcore.service.standard.repay.pushcheck.StandPushRepayCheckHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 上一期还款检查
 *
 * @author liuchenglong
 * @date 2022/01/19/5:54 下午
 */
@Slf4j
@Service
public class FundStandardAblePushRepayCheckProcess extends AbstractStandardBizFlowProcess<RepayTransBo> {

    @Autowired
    private StandPushRepayCheckHandler standPushRepayCheckHandler;
    @Autowired
    private StandGraySwitcher standGraySwitcher;


    @Override
    protected ProcessResult doProcessAction(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            if (Optional.ofNullable(repayTransBo.getIsMargin()).orElse(false)) {
                return createSuccessProcessResult();
            }
            if (!standGraySwitcher.pushRepayCheck(repayTransBo.getBank(),repayTransBo.getUid())) {
                return createSuccessProcessResult();
            }
            StandPushRepayCheckerType standPushRepayCheckerType = standPushRepayCheckHandler.pushRepayCheck(repayTransBo);
            if (standPushRepayCheckerType == null) {
                return createSuccessProcessResult();
            }

            RepayResult repayResult = repayTransBo.getRepayResult() != null ? repayTransBo.getRepayResult() : new RepayResult();
            repayResult.setRetCode(String.valueOf(ErrorResponse.ABLE_PUSH_CHECK_FAILED));
            StringBuilder msg = new StringBuilder(ErrorResponse.ABLE_PUSH_CHECK_FAILED_MSG);
            msg.append(":");
            msg.append(standPushRepayCheckerType.getMsg());
            repayResult.setRetMsg(msg.toString());
            repayResult.setStatus(StatusEnum.FAILED);
            repayTransBo.setRejectPhase(RejectPhaseEnum.REPAY_FAILED_IN.name());
            repayTransBo.setRepayResult(repayResult);
            processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAILED);

        } catch (Exception e) {
            log.warn("FundStandardAblePushRepayCheckProcess,还款推送检查异常：{}", repayTransBo.getBizSerial(), e);
        }

        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
