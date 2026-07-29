package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public class ChangeBindCardV2Process extends AutoNameProcess<BindCardBo> {

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());

        try {
            ConfirmBindCardResult result = commonBindCardService.getChangeBindCardV2Result(confirmBindCardReq, vLog);
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(processContext.getBizSerial(), result, vLog));
            operatorDataBaseFactory.findConcreteService(bindCardBo.getBank()).doAfterBindCardSuccess(processContext);
        } catch (Exception e) {
            log.warn("换卡提交异常，confirmBindCardReq={}，detail={}", JSONObject.toJSONString(confirmBindCardReq), e);
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardFailResp(BindCardErrorEnum.TIME_OUT, BindCardErrorEnum.TIME_OUT.getErrorMsg()));
        }

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }
}
