package cn.caijiajia.fundcore.service.standard.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.enums.BindCardErrorEnum;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.factory.OperatorDataBaseFactory;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 绑卡申请入口类
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardTryBindCardEntranceProcess extends AbstractStandardBizFlowProcess<BindCardBo> {

    @Autowired
    private BindCardService bindCardService;

    @Autowired
    private OperatorDataBaseFactory operatorDataBaseFactory;

    @Override
    protected ProcessResult doProcessAction(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        operatorDataBaseFactory.findConcreteService(bindCardBo.getBank()).doBeforeTryBindCard(context);
        boolean isNeedTryBindCard = Optional.ofNullable(context.getFacts()).filter(map -> map.containsKey(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD))
                .map(map -> Boolean.parseBoolean(String.valueOf(map.get(DecisionInputConstant.FACT_FUND_STANDARD_RE_TRY_BIND_CARD))))
                .orElse(false);
        boolean isSupportBindCard = Optional.ofNullable(context.getFacts()).filter(map -> map.containsKey(DecisionInputConstant.FACT_FUND_STANDARD_SUPPORT_BIND_CARD_FLAG))
                .map(map -> Boolean.parseBoolean(String.valueOf(map.get(DecisionInputConstant.FACT_FUND_STANDARD_SUPPORT_BIND_CARD_FLAG))))
                .orElse(true);
        if (bindCardService.alreadyBindCard(tryBindCardReq) && !isNeedTryBindCard) {
            bindCardBo.setTryBindCardResp(bindCardService.buildBindCardSuccessResp(false));
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
        } else {
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.FAIL);
        }

        if(isNeedTryBindCard && !isSupportBindCard){
            bindCardBo.setTryBindCardResp(bindCardService.buildBindCardFailResp(BindCardErrorEnum.BANK_INVALID,BindCardErrorEnum.BANK_INVALID.getErrorMsg()));
            context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
