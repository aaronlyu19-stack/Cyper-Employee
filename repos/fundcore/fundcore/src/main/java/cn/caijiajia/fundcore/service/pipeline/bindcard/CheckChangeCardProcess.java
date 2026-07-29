package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
public class CheckChangeCardProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {

        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();

        List<ValidationLog> validationLogs = validationLogService.getAllSuccessCardByUid(confirmBindCardReq.getUid());
        if (CollectionUtils.isNotEmpty(validationLogs)) {
            validationLogs.stream().filter(validationLog -> !validationLog.getCardNo().equals(confirmBindCardReq.getCardNo())).findFirst()
                    .ifPresent(vlog -> processContext.addFact(DecisionInputConstant.FACT_CHECK_NEED_CHANGE_CARD, StatusEnum.SUCCESS)
            );
        }
        return next();
    }
}
