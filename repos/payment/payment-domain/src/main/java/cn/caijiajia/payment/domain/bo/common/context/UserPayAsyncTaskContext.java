package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.LedgerAccountTransInfoBo;
import lombok.Getter;
import lombok.Setter;

/**
 * @description：代扣异步流程执行上下文
 */
@Getter
@Setter
public class UserPayAsyncTaskContext extends UserPayContext {

    /**
     * 渠道，不包含业务类型，比如 ALLINPAY
     */
    private ThirdPartyChannel thirdPartyChannel;

    /**
     * 当前代收真实渠道，包含业务类型的渠道，比如 ALLINCONTRACTPAY
     */
    private ThirdPartyChannel thirdPartyRealChannel;

    /**
     * 分账信息
     */
    private LedgerAccountTransInfoBo ledgerAccountTransInfoBo;

    /**
     * UserPaySubmitBo to UserPayContext
     *
     * @param userPayApplyContext
     * @return
     */
    public static UserPayAsyncTaskContext buildUserPayApplyContext2This(UserPayApplyContext userPayApplyContext) {
        UserPayAsyncTaskContext userPayContext = new UserPayAsyncTaskContext();

        userPayContext.setTransInfo(userPayApplyContext.getTransInfo());

        userPayContext.setUserInfo(userPayApplyContext.getUserInfo());

        userPayContext.setBankCardInfo(userPayApplyContext.getBankCardInfo());

        userPayContext.setThirdPartyChannel(userPayApplyContext.getThirdPartyChannelFullParam());
        userPayContext.setThirdPartyRealChannel(userPayApplyContext.getCurrentRealChannelFullParam());

        return userPayContext;
    }
}
