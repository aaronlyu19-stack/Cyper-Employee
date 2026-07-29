package cn.caijiajia.payment.service.common.factory;

import cn.caijiajia.payment.service.common.decision.impl.ChannelSupportBankNameListDecisionService;
import cn.caijiajia.payment.service.common.decision.impl.ContractSignChannelRouterDecisionService;
import cn.caijiajia.payment.service.common.decision.impl.PayChannelRouterDecisionService;
import cn.caijiajia.payment.service.common.decision.impl.ReSignContractDecisionService;
import cn.caijiajia.payment.service.common.decision.impl.ValidationCardRouterDecisionService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * DecisionServiceFactory
 *
 * @author kancy
 * @date 2020/11/11 0:28
 */
@RequiredArgsConstructor
@Component
public class DecisionServiceFactory {

    @Autowired
    private ValidationCardRouterDecisionService validationCardRouterDecisionService;

    @Autowired
    private PayChannelRouterDecisionService payChannelRouterDecisionService;

    @Autowired
    private ContractSignChannelRouterDecisionService contractSignChannelRouterDecisionService;

    @Autowired
    private ChannelSupportBankNameListDecisionService channelSupportBankNameListDecisionService;

    @Autowired
    private ReSignContractDecisionService reSignContractDecisionService;

    /**
     * 获取验卡路由决策服务
     * @return
     */
    public ValidationCardRouterDecisionService getValidationCardRouterDecisionService(){
        return validationCardRouterDecisionService;
    }
    /**
     * 获取支付路由决策服务
     * @return
     */
    public PayChannelRouterDecisionService getPayChannelRouterDecisionService(){
        return payChannelRouterDecisionService;
    }

    /**
     * 获取协议签约路由决策服务
     * @return
     */
    public ContractSignChannelRouterDecisionService getContractSignChannelRouterDecisionService(){
        return contractSignChannelRouterDecisionService;
    }
    /**
     * 获取渠道支持的银行名称列表决策服务
     * @return
     */
    public ChannelSupportBankNameListDecisionService getChannelSupportBankNameListDecisionService(){
        return channelSupportBankNameListDecisionService;
    }

    /**
     * 获取协议签约重新签约决策服务
     *
     * @return 预签约决策服务
     */
    public ReSignContractDecisionService getReSignContractDecisionService() {
        return reSignContractDecisionService;
    }

}
