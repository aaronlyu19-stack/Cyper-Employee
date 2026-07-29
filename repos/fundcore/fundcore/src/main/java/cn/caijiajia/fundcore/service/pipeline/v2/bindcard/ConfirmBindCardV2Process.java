package cn.caijiajia.fundcore.service.pipeline.v2.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import cn.caijiajia.loanutil.enums.BankEnum;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 绑卡提交
 *
 * @Author wangjingyuan
 * @Date 2019-10-26
 * @Version 1.0
 */
@Slf4j
@Component
public class ConfirmBindCardV2Process extends AutoNameProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private SensorsDataService sensorsDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        ConfirmBindCardResult result = null;
        try {
            result = commonBindCardService.getConfirmBindCardResult(confirmBindCardReq, vLog);
            bindCardBo.setConfirmBindCardResult(result);
            StatusEnum statusEnum;
            if (BankEnum.FENQILEFUND.name().equals(bindCardBo.getBank())) {
                statusEnum = result != null && StatusEnum.SUCCESS.equals(result.getStatus()) ? StatusEnum.SUCCESS : StatusEnum.FAIL;
            } else {
                statusEnum = result == null ? StatusEnum.PROCESS : result.getStatus();
            }
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, statusEnum);
        } catch (Exception e) {
            log.warn("绑卡提交异常，confirmBindCardReq={}，detail={}", JSONObject.toJSONString(confirmBindCardReq), e);
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.PROCESS);
        }

        if (result == null || !Objects.equals(StatusEnum.SUCCESS, result.getStatus())) {
            sensorsDataService.sendConfirmBindCardFailedMsg(confirmBindCardReq, result);
        }
        return next();
    }

}
