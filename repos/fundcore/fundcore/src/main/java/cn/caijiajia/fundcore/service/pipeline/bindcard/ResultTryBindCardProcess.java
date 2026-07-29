package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

public class ResultTryBindCardProcess extends AutoNameProcess<BindCardBo> {
    @Autowired
    private BindCardService bindCardService;
    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        bindCardBo.setTryBindCardResp(bindCardService.buildBindCardSuccessResp(false));
        processContext.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
        return next();
    }
}
