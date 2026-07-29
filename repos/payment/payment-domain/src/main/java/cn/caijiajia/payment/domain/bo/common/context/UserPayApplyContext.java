package cn.caijiajia.payment.domain.bo.common.context;

import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.TransResultBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitBo;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedList;
import java.util.Objects;

/**
 * @description：代扣业务流上下文
 * @date 2021-08-31
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserPayApplyContext extends UserPayContext {

    /**
     * 渠道，不包含业务类型，比如 ALLINPAY
     */
    private ThirdPartyChannel thirdPartyChannelFullParam;

    /**
     * 当前代收真实渠道，包含业务类型的渠道，比如 ALLINCONTRACTPAY
     */
    private ThirdPartyChannel currentRealChannelFullParam;

    /**
     * 可轮询渠道列表
     */
    private LinkedList<ThirdPartyChannel> loopChannelLinkedListFullParam;

    /**
     * 代收结果
     */
    private TransResultBo resultFullParam;

    /**
     * TransLogInfo to UserPayContext.TransResult
     *
     * @param transLogInfo
     * @return
     */
    public static TransResultBo buildTransLogInfo2TransResult(TransLogInfo transLogInfo) {

        TransResultBo userPayContextTransResult = new TransResultBo();

        userPayContextTransResult.setTransResultStatus(transLogInfo.getResult());
        userPayContextTransResult.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        userPayContextTransResult.setMerchSerial(transLogInfo.getMerchSerial());
        userPayContextTransResult.setMerchId(transLogInfo.getMerchId());
        userPayContextTransResult.setMerchDate(transLogInfo.getMerchDate());
        userPayContextTransResult.setCode(transLogInfo.getCode());
        userPayContextTransResult.setMessage(transLogInfo.getMessage());
        userPayContextTransResult.setHbCode(transLogInfo.getHbCode());
        userPayContextTransResult.setLastThirdPartyChannel(ThirdPartyChannel.valueOf(transLogInfo.getThirdPartyChannel()));
        userPayContextTransResult.setLastRealChannel(transLogInfo.getRealChannel());

        if (!Objects.isNull(transLogInfo.getExtend())) {
            userPayContextTransResult.setExtend(transLogInfo.getExtend());
        }

        return userPayContextTransResult;
    }

    /**
     * TransLogInfo to UserPayContext.TransResult
     *
     * @param transLogInfo
     * @return
     */
    public static TransResultBo buildUnknownTransResult(TransLogInfo transLogInfo) {

        TransResultBo userPayContextTransResult = new TransResultBo();

        userPayContextTransResult.setTransResultStatus(TransResultStatus.UNKNOWN);
        userPayContextTransResult.setThirdPartySerial(transLogInfo.getThirdPartySerial());
        userPayContextTransResult.setMerchSerial(transLogInfo.getMerchSerial());
        userPayContextTransResult.setCode(transLogInfo.getCode());
        userPayContextTransResult.setMessage(transLogInfo.getMessage());
        userPayContextTransResult.setHbCode(transLogInfo.getHbCode());

        return userPayContextTransResult;
    }

    /**
     * UserPaySubmitBo to UserPayContext
     *
     * @param userPaySubmitBo
     * @return
     */
    public static UserPayApplyContext buildUserPaySubmitBo2This(UserPaySubmitBo userPaySubmitBo) {
        UserPayApplyContext userPayContext = new UserPayApplyContext();

        userPayContext.setTransInfo(userPaySubmitBo.getTransInfo());

        userPayContext.setUserInfo(userPaySubmitBo.getUserInfo());

        userPayContext.setBankCardInfo(userPaySubmitBo.getBankCardInfo());

        // userPayForm
        userPayContext.setUserPayForm(userPaySubmitBo.getUserPayForm());

        userPayContext.setPassThroughJson(userPaySubmitBo.getPassThroughJson());

        return userPayContext;
    }
}
