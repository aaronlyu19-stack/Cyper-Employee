package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.ConfirmBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.ConfirmBindCardResult;
import cn.caijiajia.fundcore.domain.ValidationLog;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
public class ConfirmBindCardProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private ValidationLogService validationLogService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Autowired
    private SensorsDataService sensorsDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {

        ConfirmBindCardReq confirmBindCardReq = bindCardBo.getConfirmBindCardReq();
        ValidationLog vLog = validationLogService.queryValidationLog(confirmBindCardReq.getUid(), confirmBindCardReq.getCardNo());

        ConfirmBindCardResult result = null;
        try {
            result = commonBindCardService.getConfirmBindCardResult(confirmBindCardReq, vLog);
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardResp(context.getBizSerial(),result, vLog));
            operatorDataBaseFactory.findConcreteService(DbKeyThreadlocalStore.getBankThreadLocal()).doAfterBindCardSuccess(context);
        } catch (Exception e) {
            log.warn("绑卡提交异常，confirmBindCardReq={}，detail={}", JSONObject.toJSONString(confirmBindCardReq), e);
            bindCardBo.setConfirmBindCardResp(bindCardService.buildConfirmBindCardFailResp(BindCardErrorEnum.TIME_OUT, BindCardErrorEnum.TIME_OUT.getErrorMsg()));
        }

        if (result == null || !Objects.equals(StatusEnum.SUCCESS, result.getStatus())) {
            sensorsDataService.sendConfirmBindCardFailedMsg(confirmBindCardReq, result);
        }

        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
