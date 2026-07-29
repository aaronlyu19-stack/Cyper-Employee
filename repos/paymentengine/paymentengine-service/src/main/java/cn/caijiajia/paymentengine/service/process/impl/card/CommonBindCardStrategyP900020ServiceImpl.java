package cn.caijiajia.paymentengine.service.process.impl.card;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.common.constant.BizFlowConstants;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.common.enums.TransChannelEnum;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardApplyBo;
import cn.caijiajia.paymentengine.domain.bo.card.BindDefaultCardBo;
import cn.caijiajia.paymentengine.domain.context.BindCardApplyContext;
import cn.caijiajia.paymentengine.domain.context.BindDefaultCardContext;
import cn.caijiajia.paymentengine.domain.context.Context;
import cn.caijiajia.paymentengine.service.constants.RouteFactConstants;
import cn.caijiajia.paymentengine.service.process.annotation.Process;
import cn.caijiajia.paymentengine.service.process.impl.AbstractBizFlowServiceImpl;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import cn.caijiajia.paymentengine.util.RouteConvertUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

/**
 * @description: 策略输出项处理
 * @author: wuqingwu
 * @create: 2021/12/01 15:40
 */
@Slf4j
@Process(BizFlowConstants.COMMON_BIND_CARD_STRATEGY_NODE_P900020)
public class CommonBindCardStrategyP900020ServiceImpl extends AbstractBizFlowServiceImpl {

    @Autowired
    private PaymentengineConfigs configs;
    @Override
    public String getName() {
        return BizFlowConstants.COMMON_BIND_CARD_STRATEGY_NODE_P900020;
    }

    @Override
    public void initFacts(ProcessContext<Context> processContext) {
        Map<String, Object> facts = processContext.getFacts();
        //绑卡策略出参
        if(processContext.getRequestParam() instanceof BindCardApplyContext){
            BindCardApplyContext bindCardApplyContext = (BindCardApplyContext) processContext.getRequestParam();
            BindCardApplyBo bindCardApplyBo = bindCardApplyContext.getBindCardApplyBo();
            if(!StringUtils.equals(CommonConst.ACCEPT, RouteConvertUtils.parseFact(facts.get(RouteFactConstants.BIND_CARD_DECISION_RESULT)))){
                if(!configs.getChannelErrorByBottomSwitch()){
                    bindCardApplyContext.setHbCode(HBCode.STRATEGY_REJECT_ERROR.getCode());
                    throw PEExceptionUtils.newServerException(HBCode.STRATEGY_REJECT_ERROR);
                }
                Map<String, Object> bottomConfigMap = configs.getBindCardChannelBottomConfig();
                bindCardApplyBo.setPaymentDefaultCard(RouteConvertUtils.toBoolean(bottomConfigMap.get(RouteFactConstants.BIND_CARD_IS_PAYMENT_DEFAULT_CARD)));
                bindCardApplyBo.setDockingDefaultCard(RouteConvertUtils.toBoolean(bottomConfigMap.get(RouteFactConstants.BIND_CARD_IS_DOCKING_DEFAULT_CARD)));
                bindCardApplyBo.setTransChannel(TransChannelEnum.valueOf(RouteConvertUtils.toStr(bottomConfigMap.get(RouteFactConstants.BIND_CARD_BIND_CARD_TRANS_CHANNEL))));
                return;
            }
            bindCardApplyBo.setPaymentDefaultCard(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.BIND_CARD_IS_PAYMENT_DEFAULT_CARD)));
            bindCardApplyBo.setTransChannel(TransChannelEnum.valueOf(RouteConvertUtils.parseFact(facts.get(RouteFactConstants.BIND_CARD_BIND_CARD_TRANS_CHANNEL))));
            bindCardApplyBo.setDockingDefaultCard(RouteConvertUtils.toBoolean(facts.get(RouteFactConstants.BIND_CARD_IS_DOCKING_DEFAULT_CARD)));
            return;
        }
        //设置默认卡策略出参
        if(processContext.getRequestParam() instanceof BindDefaultCardContext){
            BindDefaultCardContext bindDefaultCardContext = (BindDefaultCardContext) processContext.getRequestParam();
            if(!StringUtils.equals(CommonConst.ACCEPT, RouteConvertUtils.parseFact(facts.get(RouteFactConstants.BIND_CARD_DECISION_RESULT)))
                || StringUtils.isBlank(RouteConvertUtils.parseFact(facts.get(RouteFactConstants.BIND_CARD_BIND_CARD_TRANS_CHANNEL)))){
                bindDefaultCardContext.setHbCode(HBCode.STRATEGY_REJECT_ERROR.getCode());
                throw PEExceptionUtils.newServerException(HBCode.STRATEGY_REJECT_ERROR);
            }
            bindDefaultCardContext.getBindDefaultCardBo().setTransChannel(TransChannelEnum.valueOf(RouteConvertUtils.parseFact(facts.get(RouteFactConstants.BIND_CARD_BIND_CARD_TRANS_CHANNEL))));
        }
    }


    @Override
    public ProcessResult process(Context context) {
        return createSuccessProcessResult();
    }
}