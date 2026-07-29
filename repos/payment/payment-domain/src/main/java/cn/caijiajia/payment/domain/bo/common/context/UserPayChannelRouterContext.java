package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.OrderInfoBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.userpay.GetUserPayToolInfoInput;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * @description：代扣业务流上下文
 * @date 2021-08-31
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserPayChannelRouterContext extends UserPayContext {

    /**
     * 订单信息
     */
    private OrderInfoBo orderInfoBo;

    public static UserPayChannelRouterContext buildPreUserPayInput2This(GetUserPayToolInfoInput getUserPayToolInfoInput) {
        UserPayChannelRouterContext userPayChannelRouterContext = new UserPayChannelRouterContext();

        UserInfoBo userInfoBo = new UserInfoBo();
        userInfoBo.setUid(getUserPayToolInfoInput.getUid());
        userInfoBo.setName(getUserPayToolInfoInput.getUserName());
        userPayChannelRouterContext.setUserInfo(userInfoBo);

        BankCardInfoBo bankCardInfo = new BankCardInfoBo();
        bankCardInfo.setBankName(getUserPayToolInfoInput.getBankName());
        bankCardInfo.setCardNo(getUserPayToolInfoInput.getCardNo());
        bankCardInfo.setCardType(getUserPayToolInfoInput.getCardTypeEnum());
        userPayChannelRouterContext.setBankCardInfo(bankCardInfo);

        OrderInfoBo orderInfoBo = new OrderInfoBo();
        orderInfoBo.setAssetId(getUserPayToolInfoInput.getAssetId());
        orderInfoBo.setBankId(getUserPayToolInfoInput.getBankId());
        orderInfoBo.setStageOrderNo(getUserPayToolInfoInput.getStageOrderNo());
        orderInfoBo.setOrderChannel(getUserPayToolInfoInput.getOrderChannel());
        userPayChannelRouterContext.setOrderInfoBo(orderInfoBo);

        TransInfoBo transInfoBo = new TransInfoBo();
        transInfoBo.setAmount(getUserPayToolInfoInput.getAmount());
        transInfoBo.setDesignatedChannelList(getUserPayToolInfoInput.getSupportPayChannelList());
        userPayChannelRouterContext.setTransInfo(transInfoBo);
        return userPayChannelRouterContext;
    }


    /**
     * 构建策略请求参数
     *
     * @param from 原始参数
     * @return 策略请求参数
     */
    public static UserPayChannelRouterContext buildPreUserPayInput2This(ThirdPayParamsForm from) {
        UserPayChannelRouterContext userPayChannelRouterContext = new UserPayChannelRouterContext();

        UserInfoBo userInfoBo = new UserInfoBo();
        userInfoBo.setUid(from.getUid());
        userInfoBo.setOs(ParameterThreadLocal.getOs());
        userPayChannelRouterContext.setUserInfo(userInfoBo);
        return userPayChannelRouterContext;
    }
}
