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
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 绑卡查询Process
 *
 * @Author wangjingyuan
 * @Date 2019-10-26
 * @Version 1.0
 */
@Slf4j
@Component
public class BindCardQueryV2Process extends AutoNameProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;
    @Autowired
    private ValidationLogService validationLogService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        try {
            ConfirmBindCardResult result = commonBindCardService.queryBindCardResult(confirmBindCardReq, vLog);
            if (result == null) {
                return createPausedProcessResult("未获取到返回结果");
            }
            bindCardBo.setConfirmBindCardResult(result);
            if (StatusEnum.SUCCESS.equals(result.getStatus()) || StatusEnum.FAIL.equals(result.getStatus())) {
                StatusEnum statusEnum = result.getStatus();
                context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, statusEnum);
                return createSuccessProcessResult();
            }
            return createPausedProcessResult(result.getRetMsg());
        } catch (Exception e) {
            log.warn("绑卡提交异常，confirmBindCardReq={}，detail={}", JSONObject.toJSONString(confirmBindCardReq), e);
            return createPausedProcessResult("绑卡提交异常");
        }
    }
}
