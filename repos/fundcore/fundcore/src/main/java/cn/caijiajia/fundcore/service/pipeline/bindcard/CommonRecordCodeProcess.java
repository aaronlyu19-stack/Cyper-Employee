package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import org.springframework.beans.factory.annotation.Autowired;

public class CommonRecordCodeProcess  extends AutoNameProcess<BindCardBo> {
    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private ValidationLogService validationLogService;
    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> processContext, BindCardBo bindCardBo) {
        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());
        ValidationLog validationLog=new ValidationLog();
        validationLog.setMessage(bindCardBo.getConfirmBindCardReq().getVcode());
        validationLog.setStatus("PROCESSING");
        ConfirmBindCardResult build = ConfirmBindCardResult.builder().status(StatusEnum.SUCCESS).validationLog(validationLog).build();
        bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(processContext.getBizSerial(), build,vLog));
        return next();
    }
}
