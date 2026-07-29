package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class CheckBindCardProcess extends AutoNameProcess<LendTransBo> {
    private static final String VALIDATION_LOG = "validationLog";

    private static final String USERID = "userId";

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        return Optional.ofNullable(validationLogService.querySuccessValidationLog(lendTransBo.getLendForm()))
                .map(validationLog -> alreadyBindHandle(processContext, lendTransBo, validationLog)).orElseGet(() -> unBindHandle(processContext, lendTransBo));
    }

    public ProcessResult alreadyBindHandle(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo, ValidationLog vLog) {
        lendTransBo.getDataJson().put(VALIDATION_LOG, JSONObject.toJSONString(vLog));
        lendTransBo.getDataJson().put(USERID, vLog.getMessage());
        processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
        return createSuccessProcessResult();
    }

    public ProcessResult unBindHandle(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        QuotaHandleResult result = QuotaHandleResult.builder().status(StatusEnum.FAIL)
                .retMsg(ErrorResponse.NOT_FUND_BIND_CARD_MSG)
                .build();
        lendTransBo.getLendProcess().setLendResult(result);
        processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
