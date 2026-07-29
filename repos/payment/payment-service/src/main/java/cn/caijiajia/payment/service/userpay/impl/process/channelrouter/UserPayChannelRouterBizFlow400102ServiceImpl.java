package cn.caijiajia.payment.service.userpay.impl.process.channelrouter;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.OrderInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayChannelRouterContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

/**
 * 策略入参构建
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_USERPAY_CHANNELROUTER_PROCESS_NODE_400102)
public class UserPayChannelRouterBizFlow400102ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public void initFacts(UserPayChannelRouterContext userPayChannelRouterContext, ProcessContext<UserPayContext> processContext) {
        // 策略参数构建
        // 用户信息
        UserInfoBo userInfoBo = userPayChannelRouterContext.getUserInfo();
        fullFactParamUserInfo(userInfoBo, processContext);

        // 银行卡信息
        BankCardInfoBo bankCardInfoBo = userPayChannelRouterContext.getBankCardInfo();
        fullFactParamBankCardInfo(bankCardInfoBo, processContext);

        // 订单信息
        OrderInfoBo orderInfoBo = userPayChannelRouterContext.getOrderInfoBo();
        fullFactParamOrderInfo(orderInfoBo, processContext);

        // 交易信息
        TransInfoBo transInfoBo = userPayChannelRouterContext.getTransInfo();
        fullFactParamTransInfo(transInfoBo, processContext);
    }

    @Override
    public ProcessResult process(UserPayChannelRouterContext userPayChannelRouterContext) {
        return createSuccessProcessResult();
    }

    private void fullFactParamUserInfo(UserInfoBo userInfoBo, ProcessContext<UserPayContext> processContext) {
        processContext.addFact(BizFlowFactConstants.UID, userInfoBo.getUid());
    }

    private void fullFactParamBankCardInfo(BankCardInfoBo bankCardInfoBo, ProcessContext<UserPayContext> processContext) {
        processContext.addFact(BizFlowFactConstants.BANK_NAME, bankCardInfoBo.getBankName());
        processContext.addFact(BizFlowFactConstants.SIGN_CONTRACT_SUCCESS_CHANNEL_LIST, bankCardInfoBo.getSignContractSuccessChannelListFullParam());
        if (!Objects.isNull(bankCardInfoBo.getCardType())) {
            processContext.addFact(BizFlowFactConstants.BANK_CARD_TYPE, bankCardInfoBo.getCardType().name());
        }
    }

    private void fullFactParamOrderInfo(OrderInfoBo orderInfoBo, ProcessContext<UserPayContext> processContext) {
        processContext.addFact(BizFlowFactConstants.ORDER_INFO_STAGE_ORDER_NO, orderInfoBo.getStageOrderNo());
        processContext.addFact(BizFlowFactConstants.ORDER_INFO_BANK, orderInfoBo.getBankId());
        processContext.addFact(BizFlowFactConstants.ORDER_INFO_ASSET, orderInfoBo.getAssetId());
        processContext.addFact(BizFlowFactConstants.ORDER_INFO_API_CHANNEL, orderInfoBo.getOrderChannel());
    }

    private void fullFactParamTransInfo(TransInfoBo transInfoBo, ProcessContext<UserPayContext> processContext) {
        processContext.addFact(BizFlowFactConstants.PAY_AMOUNT, transInfoBo.getAmount());
        processContext.addFact(BizFlowFactConstants.DESIGNATE_CHANNEL_LIST, transInfoBo.getDesignatedChannelList());
    }
}
