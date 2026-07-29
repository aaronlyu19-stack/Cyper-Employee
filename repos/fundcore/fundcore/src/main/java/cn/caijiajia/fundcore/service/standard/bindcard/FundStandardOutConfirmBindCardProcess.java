package cn.caijiajia.fundcore.service.standard.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.bo.common.NeedConfirmBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.check.factory.CheckNeedConfirmBindCardFactory;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 绑卡确认
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardOutConfirmBindCardProcess extends AbstractStandardBizFlowProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private SensorsDataService sensorsDataService;
    @Autowired
    private CheckNeedConfirmBindCardFactory checkNeedConfirmBindCardFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        ConfirmBindCardResult result = null;
        NeedConfirmBindCardResult needConfirmBindCardRes = checkNeedConfirmBindCardFactory.checkNeedConfirmBindCard(confirmBindCardReq);
        if (!needConfirmBindCardRes.isNeedConfirmBindCard()) {
            result = ConfirmBindCardResult.builder().status(StatusEnum.FAILED).retMsg(needConfirmBindCardRes.getRetMsg()).build();
            bindCardBo.setConfirmBindCardResult(result);
            return createSuccessProcessResult();
        }
        try {
            result = commonBindCardService.getConfirmBindCardResult(confirmBindCardReq, vLog);
            bindCardBo.setConfirmBindCardResult(result);
            StatusEnum statusEnum = result == null ? StatusEnum.PROCESS : result.getStatus();
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, statusEnum);
        } catch (Exception e) {
            log.warn("绑卡提交异常，confirmBindCardReq={}，detail={}", JSONObject.toJSONString(confirmBindCardReq), e);
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.PROCESS);
        }

        if (result == null || !Objects.equals(StatusEnum.SUCCESS, result.getStatus())) {
            sensorsDataService.sendConfirmBindCardFailedMsg(confirmBindCardReq, result);
        }

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
