package cn.caijiajia.payment.service.userpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.context.UserPayContext;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.constant.BizFlowFactConstants;
import cn.caijiajia.payment.service.userpay.AbstractUserPayBizFlowService;

import java.util.Objects;

/**
 * 代扣策略前置处理
 * 1.组装调用 sparking 策略需要的参数
 */
@PaymentProcess(value = BizFlowConstants.PROCESS_USER_PAY_PROCESS_NODE_400109)
public class UserPayBizFlow400109ServiceImpl extends AbstractUserPayBizFlowService {

    @Override
    public void initFacts(UserPayApplyContext userPayApplyContext, ProcessContext<UserPayContext> processContext) {
        // 策略参数构建

        UserInfoBo userInfoBo = userPayApplyContext.getUserInfo();
        processContext.addFact(BizFlowFactConstants.UID, userInfoBo.getUid());

        BankCardInfoBo bankCardInfoBo = userPayApplyContext.getBankCardInfo();
        processContext.addFact(BizFlowFactConstants.BANK_NAME, bankCardInfoBo.getBankNameFullParam());
        processContext.addFact(BizFlowFactConstants.CARD_ID, bankCardInfoBo.getCardIdFullParam());
        if (!Objects.isNull(bankCardInfoBo.getCardType())) {
            processContext.addFact(BizFlowFactConstants.BANK_CARD_TYPE, bankCardInfoBo.getCardType().name());
        }

        TransInfoBo transInfoBo = userPayApplyContext.getTransInfo();
        // 传入sparking金额单位为：元
        processContext.addFact(BizFlowFactConstants.PAY_AMOUNT, Objects.isNull(transInfoBo.getAmount()) ? -1 : transInfoBo.getAmount() / 100D);
        processContext.addFact(BizFlowFactConstants.BIZ_CODE, transInfoBo.getBizCode());
        processContext.addFact(BizFlowFactConstants.REPAY_SCENE, transInfoBo.getRepayScene());

        if (!Objects.isNull(transInfoBo.getDesignatedChannelEnum())) {
            // 外部指定交易渠道
            processContext.addFact(BizFlowFactConstants.DESIGNATED_CHANNEL, transInfoBo.getDesignatedChannelEnum().name());
        }
    }

    @Override
    public ProcessResult process(UserPayApplyContext userPayApplyContext) {
        return createSuccessProcessResult();
    }

}
