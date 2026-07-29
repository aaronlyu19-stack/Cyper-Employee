package cn.caijiajia.fundcore.service.pipeline.bindcard.srcb;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.bo.TryBindCardResp;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.bank.SrcbCheckBindCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class SrcbOutCheckBindCardProcess extends AutoNameProcess<BindCardBo> {

    @Autowired
    private SrcbCheckBindCardService srcbCheckBindCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        try {
            if (!srcbCheckBindCardService.userStatusCheck(context.getBizSerial(), tryBindCardReq)) {
                context.addFact(DecisionInputConstant.FACT_USER_ABLE_TRY_BIND_CARD, "FALSE");
                bindCardBo.setTryBindCardResp(buildBindCardFailResp());
            }
        } catch (Exception e) {
            log.warn("预绑卡用户校验异常，tryBindCardReq={}，detail={}", JSONObject.toJSONString(tryBindCardReq), e);
            context.addFact(DecisionInputConstant.FACT_USER_ABLE_TRY_BIND_CARD, "FALSE");
            bindCardBo.setTryBindCardResp(buildBindCardFailResp());
        }
        return createSuccessProcessResult();
    }

    private TryBindCardResp buildBindCardFailResp() {
        return TryBindCardResp.builder()
                .status(TransResultStatus.FAILED.toString())
                .sendVcode(false)
                .code(BindCardErrorEnum.USER_STATUS_UNABLE.toString())
                .message(BindCardErrorEnum.USER_STATUS_UNABLE.getErrorMsg())
                .build();
    }


    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
