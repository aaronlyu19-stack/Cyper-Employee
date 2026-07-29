package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.TryBindCardResult;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.bindcard.CommonBindCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.service.sensorsdata.SensorsDataService;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
public class TryBindCardProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private CommonBindCardService commonBindCardService;

    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private SensorsDataService sensorsDataService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        TryBindCardResult tryBindCardResult = null;
        try {
            tryBindCardResult = commonBindCardService.getTryBindCardResult(tryBindCardReq);
            bindCardBo.setTryBindCardResp(bindCardService.buildTryBindCardResp(context.getBizSerial(),tryBindCardReq, tryBindCardResult));
        } catch (Exception e) {
            log.warn("绑卡申请异常，tryBindCardReq={}，detail={}", JSONObject.toJSONString(tryBindCardReq), e);
            bindCardBo.setTryBindCardResp(bindCardService.buildBindCardFailResp(BindCardErrorEnum.TIME_OUT, BindCardErrorEnum.TIME_OUT.getErrorMsg()));
        }
        if (tryBindCardResult == null || !Objects.equals(StatusEnum.SUCCESS, tryBindCardResult.getStatus())) {
            sensorsDataService.sendTryBindCardFailedMsg(tryBindCardReq, tryBindCardResult);
        }
        return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
    }



    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
