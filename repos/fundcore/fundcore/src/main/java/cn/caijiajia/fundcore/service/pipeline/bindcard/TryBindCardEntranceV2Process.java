package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bankgateway.common.constant.msxf.SceneType;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.YesNoEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
public class TryBindCardEntranceV2Process extends AutoNameProcess<BindCardBo> {

    @Autowired
    private BindCardService bindCardService;

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();
        String scene = Optional.ofNullable(tryBindCardReq.getExtParam())
                .map(bindCard -> {
                    if (bindCard.containsKey("scene")) {
                        return bindCard.get("scene").toString();
                    } else {
                        return null;
                    }
                }).orElse(null);

        if(scene != null && SceneType.LEND.name().equals(scene)){
            context.addFact(DecisionInputConstant.FACT_CHECK_LEND_BIND_CARD, YesNoEnum.YES);
        }else{
            context.addFact(DecisionInputConstant.FACT_CHECK_LEND_BIND_CARD, YesNoEnum.NO);
        }

        //还款且绑过卡需调用资方是否发送验证码接口
        if (scene != null && SceneType.REPAY.name().equals(scene) && bindCardService.alreadyBindCard(tryBindCardReq)) {
            context.addFact(DecisionInputConstant.FACT_CHECK_REPAY_BIND_CARD, YesNoEnum.YES);
        } else {
            context.addFact(DecisionInputConstant.FACT_CHECK_REPAY_BIND_CARD, YesNoEnum.NO);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
