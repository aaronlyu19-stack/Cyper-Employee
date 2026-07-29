package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.constant.RepayTypeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class RepayCardCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        boolean isOffRepay = RepayTypeEnum.OFFLINE.equals(repayTransBo.getRepayReq().getRepayTypeEnum());
        if (isOffRepay) {
            repayTransBo.getDataJson().put("isOffRepay", true);
            processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        }
        return Optional.ofNullable(validationLogService.querySuccessValidationLog(repayTransBo.getRepayReq().getUid(), repayTransBo.getRepayReq().getCardNo()))
                .map(validationLog -> alreadyBindHandle(processContext, repayTransBo, validationLog)).orElseGet(() -> unBindHandle(processContext, repayTransBo));
    }

    public ProcessResult alreadyBindHandle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo, ValidationLog vLog) {
        if (repayTransBo.getDataJson() == null) {
            repayTransBo.setDataJson(new JSONObject());
        }
        repayTransBo.getDataJson().put("validationLog", vLog);
        repayTransBo.getDataJson().put("userId", vLog.getMessage());
        operatorDataBaseFactory.findConcreteService(repayTransBo.getBank()).doObtainData(processContext);
        processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    public ProcessResult unBindHandle(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        RepayResult result = RepayResult.builder().status(StatusEnum.FAIL)
                .retMsg(ErrorResponse.NOT_FUND_BIND_CARD_MSG)
                .build();
        repayTransBo.setRepayResult(result);
        processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.FAIL);
        processContext.addFact(DecisionInputConstant.FACT_REPAY_STATUS, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
