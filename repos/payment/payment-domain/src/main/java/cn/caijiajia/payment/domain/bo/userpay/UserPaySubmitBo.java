package cn.caijiajia.payment.domain.bo.userpay;

import cn.caijiajia.payment.common.constant.ShareCodeEnum;
import cn.caijiajia.payment.common.constant.UserPayFormExtendParamKeys;
import cn.caijiajia.payment.common.constant.UserPayPassThroughKeys;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.common.BankCardInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransInfoBo;
import cn.caijiajia.payment.domain.bo.common.UserInfoBo;
import cn.caijiajia.payment.domain.bo.common.context.UserPayApplyContext;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * 代扣提交请求
 *
 * @date 2021-08-31 10:29
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPaySubmitBo {

    /**
     * 请求表单
     */
    @NotNull(message = "userPayForm")
    private UserPayForm userPayForm;

    /**
     * 交易信息
     */
    @NotNull(message = "transInfo")
    private TransInfoBo transInfo;

    /**
     * 用户信息
     */
    @NotNull(message = "userInfo")
    private UserInfoBo userInfo;

    @NotNull(message = "bankCardInfo")
    private BankCardInfoBo bankCardInfo;

    /**
     * 代收渠道信息
     */
    private ChannelInfoBo channelInfoBoFullParam;

    /**
     * 扩展参数 key 集合{@link UserPayFormExtendParamKeys}
     */
    private JSONObject extend;

    /**
     * 请求参数透传到 支付渠道 key 集合{@link UserPayPassThroughKeys}
     */
    private JSONObject passThroughJson;

    /**
     * UserPayForm to UserPaySubmitBo
     * @param userPayForm
     * @return
     */
     public static UserPaySubmitBo buildUserPayForm2This(UserPayForm userPayForm, AsyncFlag asyncFlag) {
        UserPaySubmitBo userPaySubmitBo = new UserPaySubmitBo();
        userPaySubmitBo.setUserPayForm(userPayForm);

        // 交易信息
        TransInfoBo transInfoBo = new TransInfoBo();
        transInfoBo.setAsyncFlag(asyncFlag);
        transInfoBo.setBizSerial(userPayForm.getBizSerial());
        transInfoBo.setBizCode(userPayForm.getBizCode());
        transInfoBo.setAmount(userPayForm.getAmount());
        transInfoBo.setLifeToken(userPayForm.getRepayLifeToken());
        List<MulShareInfo> mulShareInfos = userPayForm.getMulShareInfos();
        transInfoBo.setMulShareInfoList(mulShareInfos);
        List<Integer> shareAmountList = userPayForm.getShareAmounts();
        if (!CollectionUtils.isEmpty(shareAmountList)) {
            MulShareInfo mulShareInfo = MulShareInfo.builder()
                    .shareCode(ShareCodeEnum.BANK.name())
                    .shareAmount(shareAmountList.get(0))
                    .build();
            transInfoBo.setMulShareInfoList(Lists.newArrayList(mulShareInfo));
        }

        transInfoBo.setTransactionChannelSource(userPayForm.getTransactionChannelSource());
        // 外部指定要使用的渠道
        transInfoBo.setDesignatedChannelEnum(userPayForm.getDesignatedChannelEnum());
        transInfoBo.setRepayScene(userPayForm.getRepayScene());
        transInfoBo.setEntityTypeEnum(userPayForm.getEntityTypeEnum());
        userPaySubmitBo.setTransInfo(transInfoBo);

        // 用户信息
        UserInfoBo userInfoBo = new UserInfoBo();
        userInfoBo.setUid(userPayForm.getUid());
        userInfoBo.setName(userPayForm.getName());
        userInfoBo.setCertificateNo(userPayForm.getCertificateNo());
        userInfoBo.setCertificateType(userPayForm.getCertificateType());
        userPaySubmitBo.setUserInfo(userInfoBo);

        // 银行卡信息
        BankCardInfoBo bankCardInfoBo = new BankCardInfoBo();
        bankCardInfoBo.setCardNo(userPayForm.getCardNo());
        bankCardInfoBo.setCardType(userPayForm.getCardType());
        bankCardInfoBo.setUserPaySignContractInfoBos(userPayForm.getUserPaySignContractInfoBos());
        bankCardInfoBo.setMobileFullParam(userPayForm.getBankCardReservedMobile());
        userPaySubmitBo.setBankCardInfo(bankCardInfoBo);

        // 透传参数
         JSONObject passThroughJson = new JSONObject();
         JSONObject extend = userPayForm.getExtend();
         if (!Objects.isNull(extend)) {
             String userPayAuthCode = extend.getString(UserPayFormExtendParamKeys.USER_PAY_AUTH_CODE);
             if (!StringUtils.isBlank(userPayAuthCode)) {
                 // 使用场景：翼支付代扣（代扣会当作代扣授权码传给翼支付），由 repayengine 透传过来
                 passThroughJson.put(UserPayPassThroughKeys.USER_PAY_AUTH_CODE, userPayAuthCode);
             }
         }
         userPaySubmitBo.setPassThroughJson(passThroughJson);

         return userPaySubmitBo;
    }

    public static UserPayChannelSubmitBo userPayContext2This(UserPayApplyContext userPayApplyContext) {

        UserPayChannelSubmitBo userPayChannelSubmitBo = new UserPayChannelSubmitBo();

        // 交易信息
        userPayChannelSubmitBo.setTransInfo(userPayApplyContext.getTransInfo());

        // 用户信息
        userPayChannelSubmitBo.setUserInfo(userPayApplyContext.getUserInfo());

        // 银行卡信息
        userPayChannelSubmitBo.setBankCardInfo(userPayApplyContext.getBankCardInfo());

        // 当前代收渠道信息
        ChannelInfoBo channelInfoBo = new ChannelInfoBo();
        channelInfoBo.setThirdPartyChannelFullParam(userPayApplyContext.getThirdPartyChannelFullParam());
        channelInfoBo.setRealChannelFullParam(userPayApplyContext.getCurrentRealChannelFullParam());
        PayRouterResultBo routerResultBo = userPayApplyContext.getPayRouterResultFullParam();
        BigDecimal hbCost = routerResultBo.getChannelCostInfoMap().getOrDefault(userPayApplyContext.getCurrentRealChannelFullParam().name(), new BigDecimal("0"));
        channelInfoBo.setHbCost(hbCost);
        userPayChannelSubmitBo.setChannelInfoBoFullParam(channelInfoBo);

        // 请求参数透传到 支付渠道
        userPayChannelSubmitBo.setPassThroughJson(userPayApplyContext.getPassThroughJson());
        return userPayChannelSubmitBo;
    }
}
