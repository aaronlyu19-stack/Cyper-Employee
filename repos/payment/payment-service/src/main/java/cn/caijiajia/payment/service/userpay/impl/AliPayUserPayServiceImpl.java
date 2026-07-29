package cn.caijiajia.payment.service.userpay.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.wrapper.paygw.PreUserPayPayGwResponse;
import cn.caijiajia.payment.common.configuration.entity.SignContractConfig;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoInput;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.QuerySignContractResultInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKAppPayBizContentParam;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKMergePayBizContentParam;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKPayRequestParam;
import cn.caijiajia.payment.service.common.paychannel.alipay.util.AliPaySignUtil;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import cn.caijiajia.payment.service.userpay.AbstractUserPayService;
import cn.caijiajia.payment.util.AmountUtil;
import cn.caijiajia.payment.util.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.apache.http.util.Args;
import org.assertj.core.util.Lists;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description 支付宝代扣
 * @date 2021-09-07
 */
@Slf4j
@Service
public class AliPayUserPayServiceImpl extends AbstractUserPayService {

    /**
     * alipay.trade.merge.precreate (统一收单合并支付预创建接口)
     * https://opendocs.alipay.com/pre-apis/00a70g
     */
    public static final String ALIPAY_APP_PRE_APPLY_PARAM_COMMON_METHOD = "alipay.trade.app.merge.pay";

    /**
     * alipay.trade.app.pay（app 支付接口 2.0）
     * https://opendocs.alipay.com/open/028xr7
     */
    public static final String ALIPAY_APP_PAY_PARAM_COMMON_METHOD = "alipay.trade.app.pay";

    public static final String ALIPAY_APP_PRE_APPLY_PARAM_COMMON_CHARSET_UTF8 = "utf-8";

    public static final String ALIPAY_APP_PRE_APPLY_PARAM_COMMON_SIGN_TYPE_RSA2 = "RSA2";

    public static final String ALIPAY_APP_PRE_APPLY_PARAM_COMMON_VERSION = "1.0";

    /**
     * 根据支付机构响应结果构建
     * 合并支付就alipay.trade.merge.precreate + alipay.trade.app.merge.pay
     *
     * @param preUserPayApplyGateWayResponse
     * @param preUserPayBo
     * @return
     */
    @Override
    protected PreUserPayResultBo buildPreUserPayResultFromPayChannel(PreUserPayPayGwResponse preUserPayApplyGateWayResponse, PreUserPayBo preUserPayBo) {
        String preOrderNo = preUserPayApplyGateWayResponse.getPreOrderNo();
        // 支付宝预创建订单号不能为空
        Args.notBlank(preOrderNo, "preOrderNo");

        PreUserPayResultBo preUserPayResultBo = buildAppRequestParam(preUserPayApplyGateWayResponse, preUserPayBo);
        return preUserPayResultBo;
    }

    /**
     * 根据请求参数构建 - 和支付机构无交互
     * alipay.trade.app.pay
     *
     * @param preUserPayBo
     * @return
     */
    @Override
    protected PreUserPayResultBo buildPreUserPayResult(PreUserPayBo preUserPayBo) {
        // 支付宝 app 支付请求 SDK 参数
        Map<String, String> appRequestParam = Maps.newHashMap();

        try {
            appRequestParam.put("param", buildAliPaySDKAppPayParam(preUserPayBo));
        } catch (UnsupportedEncodingException e) {
            log.error("AliPay sdk app pay request param convert exception bizSerial={}", preUserPayBo.getBizSerial(), e);
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SDK_APP_PAY_REQUEST_PARAM_ENCODE_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SDK_APP_PAY_REQUEST_PARAM_ENCODE_ERROR.getMsg());
        }

        // 关单时使用
        // 流水号
        appRequestParam.put("bizSerial", preUserPayBo.getBizSerial());
        // 交易类型
        appRequestParam.put("transType", TransType.USER_PAY.name());
        // 交易创建时间
        String createdAtStr = DateUtil.dateToString(preUserPayBo.getPreUserPayApplyTime(), DateUtil.ALL);
        appRequestParam.put("createdAt", createdAtStr);
        return PreUserPayResultBo.builder()
                .appRequestParamMap(appRequestParam)
                .build();
    }

    /**
     * 需要调用支付机构预创建订单接口
     *  true：合并支付接口：分账方 > 1 且 每方金额 > 0
     *  false：app支付接口：分账方 = 1
     *
     * @param preUserPayBo
     * @return
     */
    @Override
    protected boolean needPreCreate4PayChannel(PreUserPayBo preUserPayBo) {
        return false;
    }

    /**
     * 构建支付宝支付请求报文
     *
     * @return
     */
    private PreUserPayResultBo buildAppRequestParam(PreUserPayPayGwResponse userPayPreApplyGateWayResponse, PreUserPayBo preUserPayBo) {

        // 支付宝合并支付请求 SDK 参数
        Map<String, String> appRequestParam = Maps.newHashMap();

        try {
            appRequestParam.put("param", buildAliPaySDKMergePayParam(preUserPayBo, userPayPreApplyGateWayResponse));
        } catch (UnsupportedEncodingException e) {
            log.error("AliPay sdk merge pay request param convert exception bizSerial={}", preUserPayBo.getBizSerial(), e);
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SDK_MERGE_PAY_REQUEST_PARAM_ENCODE_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SDK_MERGE_PAY_REQUEST_PARAM_ENCODE_ERROR.getMsg());
        }

        // 关单时使用
        // 流水号
        appRequestParam.put("bizSerial", preUserPayBo.getBizSerial());
        // 交易类型
        appRequestParam.put("transType", TransType.USER_PAY.name());
        // 交易创建时间
        String createdAtStr = DateUtil.dateToString(preUserPayBo.getPreUserPayApplyTime(), DateUtil.ALL);
        appRequestParam.put("createdAt", createdAtStr);
        return PreUserPayResultBo.builder()
                .appRequestParamMap(appRequestParam)
                .build();
    }

    /**
     * 支付宝 SDK 合并支付请求参数组装
     *
     * @param preUserPayBo
     * @param userPayPreApplyGateWayResponse
     * @return
     * @throws UnsupportedEncodingException
     */
    private String buildAliPaySDKMergePayParam(PreUserPayBo preUserPayBo, PreUserPayPayGwResponse userPayPreApplyGateWayResponse) throws UnsupportedEncodingException {
        AliPaySDKPayRequestParam aliPayRequestParam = new AliPaySDKPayRequestParam();
        // app_id 支付宝分配给开发者的应用ID
        aliPayRequestParam.setAppId(preUserPayBo.getThirdPartyAppId());
        // method 接口名称
        aliPayRequestParam.setMethod(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_METHOD);
        // charset 请求使用的编码格式，如utf-8,gbk,gb2312等，utf-8
        aliPayRequestParam.setCharset(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_CHARSET_UTF8);
        // sign_type 商户生成签名字符串所使用的签名算法类型，目前支持RSA2和RSA，推荐使用RSA2
        aliPayRequestParam.setSignType(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_SIGN_TYPE_RSA2);
        // timestamp 发送请求的时间，格式"yyyy-MM-dd HH:mm:ss"
        aliPayRequestParam.setTimestamp(DateFormatUtils.format(preUserPayBo.getPreUserPayApplyTime(), "yyyy-MM-dd HH:mm:ss"));
        // version 调用的接口版本，固定为：1.0
        aliPayRequestParam.setVersion(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_VERSION);

        // biz_content 请求参数的集合，最大长度不限，除公共参数外所有请求参数都必须放在这个参数中传递，具体参照各产品快速接入文档
        AliPaySDKMergePayBizContentParam aliPayAppSubmitRequestBizContentParam = buildMergePayRequestBizContentParam(userPayPreApplyGateWayResponse);
        aliPayRequestParam.setBizContent(JSONObject.toJSONString(aliPayAppSubmitRequestBizContentParam));

        // sdk 请求参数 to string
        Map requestDataMap = JSONObject.parseObject(JSONObject.toJSONString(aliPayRequestParam), Map.class);

        // 待签名串
        String requestDataStr = Md5Facade.assembleToForm(requestDataMap).toString();
        String beforeSign = StringUtils.substring(requestDataStr, 0, requestDataStr.lastIndexOf("&"));
        // 签名
        String sign = sign(beforeSign, aliPayRequestParam);

        // 组装支付请求参数
        String requestDataEncodeStr = Md5Facade.assembleToFormEncode(requestDataMap);
        StringBuilder requestDataSb = new StringBuilder(requestDataEncodeStr);
        requestDataSb.append("sign");
        requestDataSb.append("=");
        requestDataSb.append(URLEncoder.encode(sign, ALIPAY_APP_PRE_APPLY_PARAM_COMMON_CHARSET_UTF8));

        // 支付宝参数使用 url 编码
        return requestDataSb.toString();

    }

    /**
     * 支付宝 SDK APP支付请求参数组装
     *
     * @param preUserPayBo
     * @return
     * @throws UnsupportedEncodingException
     */
    private String buildAliPaySDKAppPayParam(PreUserPayBo preUserPayBo) throws UnsupportedEncodingException {
        AliPaySDKPayRequestParam aliPayRequestParam = new AliPaySDKPayRequestParam();
        // app_id 支付宝分配给开发者的应用ID
        aliPayRequestParam.setAppId(preUserPayBo.getThirdPartyAppId());
        // method 接口名称
        aliPayRequestParam.setMethod(ALIPAY_APP_PAY_PARAM_COMMON_METHOD);
        // charset 请求使用的编码格式，如utf-8,gbk,gb2312等，utf-8
        aliPayRequestParam.setCharset(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_CHARSET_UTF8);
        // sign_type 商户生成签名字符串所使用的签名算法类型，目前支持RSA2和RSA，推荐使用RSA2
        aliPayRequestParam.setSignType(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_SIGN_TYPE_RSA2);
        // timestamp 发送请求的时间，格式"yyyy-MM-dd HH:mm:ss"
        aliPayRequestParam.setTimestamp(DateFormatUtils.format(preUserPayBo.getPreUserPayApplyTime(), "yyyy-MM-dd HH:mm:ss"));
        // version 调用的接口版本，固定为：1.0
        aliPayRequestParam.setVersion(ALIPAY_APP_PRE_APPLY_PARAM_COMMON_VERSION);

        // 回跳url
        if (!StringUtils.isBlank(preUserPayBo.getThirdPartyReturnUrl())) {
            aliPayRequestParam.setReturnUrl(preUserPayBo.getThirdPartyReturnUrl());
        }

        // 支付宝回调地址
        if (!StringUtils.isBlank(preUserPayBo.getThirdPartyNotifyUrl())) {
            aliPayRequestParam.setNotifyUrl(preUserPayBo.getThirdPartyNotifyUrl());
        }

        // biz_content 请求参数的集合，最大长度不限，除公共参数外所有请求参数都必须放在这个参数中传递，具体参照各产品快速接入文档
        AliPaySDKAppPayBizContentParam aliPayAppSubmitRequestBizContentParam = buildAppPayRequestBizContentParam(preUserPayBo);
        aliPayRequestParam.setBizContent(JSONObject.toJSONString(aliPayAppSubmitRequestBizContentParam));

        // sdk 请求参数 to string
        Map requestDataMap = JSONObject.parseObject(JSONObject.toJSONString(aliPayRequestParam), Map.class);

        // 待签名串
        String requestDataStr = Md5Facade.assembleToForm(requestDataMap).toString();
        String beforeSign = StringUtils.substring(requestDataStr, 0, requestDataStr.lastIndexOf("&"));
        // 签名
        String sign = sign(beforeSign, aliPayRequestParam);

        // 组装支付请求参数
        String requestDataEncodeStr = Md5Facade.assembleToFormEncode(requestDataMap);
        StringBuilder requestDataSb = new StringBuilder(requestDataEncodeStr);
        requestDataSb.append("sign");
        requestDataSb.append("=");
        requestDataSb.append(URLEncoder.encode(sign, ALIPAY_APP_PRE_APPLY_PARAM_COMMON_CHARSET_UTF8));

        // 支付宝参数使用 url 编码
        return requestDataSb.toString();

    }

    /**
     * 支付宝签名
     *
     * @param aliPayRequestParam
     * @return
     */
    private String sign(String beforeSign, AliPaySDKPayRequestParam aliPayRequestParam) {
        UserPayConfig.ThirdPartyConfig aliPayConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.ALIPAY);
        try {
            return AliPaySignUtil.doSign(beforeSign, aliPayRequestParam.getCharset(), aliPayConfig.getPriKey());
        } catch (Exception e) {
            log.error("sign error aliPayRequestParam={}", aliPayRequestParam, e);
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SIGN_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SIGN_ERROR.getMsg());
        }
    }

    /**
     * sdk 合并支付业务参数
     *
     * @param preUserPayGateWayResponse
     * @return
     */
    private AliPaySDKMergePayBizContentParam buildMergePayRequestBizContentParam(PreUserPayPayGwResponse preUserPayGateWayResponse) {
        AliPaySDKMergePayBizContentParam aliPayAppSubmitRequestParam = new AliPaySDKMergePayBizContentParam();
        // 预下单号 通过 alipay.trade.merge.precreate(统一收单合并支付预创建接口)返回。
        aliPayAppSubmitRequestParam.setPreOrderNo(preUserPayGateWayResponse.getPreOrderNo());
        return aliPayAppSubmitRequestParam;
    }

    /**
     * app 支付业务参数
     *
     * @param preUserPayBo
     * @return
     */
    private AliPaySDKAppPayBizContentParam buildAppPayRequestBizContentParam(PreUserPayBo preUserPayBo) {
        AliPaySDKAppPayBizContentParam aliPaySDKAppPayBizContentParam = new AliPaySDKAppPayBizContentParam();
        // 预下单号 通过 alipay.trade.merge.precreate(统一收单合并支付预创建接口)返回。
        aliPaySDKAppPayBizContentParam.setOutTradeNo(preUserPayBo.getThirdPartyMerchSerial());
        aliPaySDKAppPayBizContentParam.setTotalAmount(AmountUtil.fenStr2Yuan(String.valueOf(preUserPayBo.getAmount())).toString());
        aliPaySDKAppPayBizContentParam.setSubject(preUserPayBo.getSubject());

        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(preUserPayBo.getThirdPartyChannel());
        if (thirdPartyChannelConfig.getTimeoutTimeInterval() > 0) {
            aliPaySDKAppPayBizContentParam.setTimeoutExpress(thirdPartyChannelConfig.getTimeoutTimeInterval() + "m");

            // 绝对时间
            Date timeExpireDate = DateUtils.addMinutes(preUserPayBo.getPreUserPayApplyTime(), thirdPartyChannelConfig.getTimeoutTimeInterval());
            String timeExpireStr = DateFormatUtils.format(timeExpireDate, DateUtil.ALL);
            aliPaySDKAppPayBizContentParam.setTimeExpire(timeExpireStr);
        }

        if (CollectionUtils.isEmpty(preUserPayBo.getMulShareInfoList())) {
            // 特殊逻辑，和AliPayImpl.java:168 根据配置将分账信息更新为null配合使用，配置内的bizCode（即使用支付宝购买会员） 内只需要构建必填参数
            return aliPaySDKAppPayBizContentParam;
        }

        aliPaySDKAppPayBizContentParam.setProductCode(AliPaySDKAppPayBizContentParam.PRODUCT_CODE_QUICK_MSECURITY_PAY);
        AliPaySDKAppPayBizContentParam.SettleInfo settleInfo = new AliPaySDKAppPayBizContentParam.SettleInfo();
        AliPaySDKAppPayBizContentParam.SettleDetailInfo settleDetailInfo = new AliPaySDKAppPayBizContentParam.SettleDetailInfo();
        // 支付宝分账金额 > 0
        List<MulShareInfo> appMulShareInfoList = preUserPayBo.getMulShareInfoList()
                .stream()
                .filter(mulShareInfo -> mulShareInfo.getShareAmount() > 0)
                .collect(Collectors.toList());
        MulShareInfo mulShareInfo = appMulShareInfoList.get(0);
        settleDetailInfo.setAmount(AmountUtil.fenStr2Yuan(String.valueOf(mulShareInfo.getShareAmount())).toString());
        settleDetailInfo.setTransInType(AliPaySDKAppPayBizContentParam.TRAND_TYPE_DEFAULT_SETTLE);
        List<AliPaySDKAppPayBizContentParam.SettleDetailInfo> settleDetailInfos = Lists.newArrayList(settleDetailInfo);
        settleInfo.setSettleDetailInfos(settleDetailInfos);
        aliPaySDKAppPayBizContentParam.setSettleInfo(settleInfo);

        AliPaySDKAppPayBizContentParam.SubMerchant subMerchant = new AliPaySDKAppPayBizContentParam.SubMerchant();
        subMerchant.setMerchantId(mulShareInfo.getMerchantId());
        aliPaySDKAppPayBizContentParam.setSubMerchant(subMerchant);

        AliPaySDKAppPayBizContentParam.ExtendParams extendParams = new AliPaySDKAppPayBizContentParam.ExtendParams();
        extendParams.setOrigTotalAmount(AmountUtil.fenStr2Yuan(String.valueOf(preUserPayBo.getAmount())).toString());
        extendParams.setBankMemo(preUserPayBo.getSubject());

        if (!StringUtils.isBlank(preUserPayBo.getCertificateNo())
                && !StringUtils.isBlank(preUserPayBo.getUserNamePersonas())
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ALIPAY_SDK_SIGN_CONTRACT_USER_PAY_UID, preUserPayBo.getUid())) {
            AliPaySDKAppPayBizContentParam.ExtUserInfo extUserInfo = new AliPaySDKAppPayBizContentParam.ExtUserInfo();
            extUserInfo.setCertNo(preUserPayBo.getCertificateNo());
            extUserInfo.setCertType(AliPaySDKAppPayBizContentParam.EXTUSERINFO_CERTTYPE_CONST_IDENTITY_CARD);
            extUserInfo.setName(preUserPayBo.getUserNamePersonas());
            extUserInfo.setNeedCheckInfo(AliPaySDKAppPayBizContentParam.EXTUSERINFO_NEEDCHECKINFO_CONST_T);
            aliPaySDKAppPayBizContentParam.setExtUserInfo(extUserInfo);
        }


        // todo: 待后续功能全量开放，可将 if 分支中逻辑 copy 到外面并将开关 clean
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.ALIPAY_SDK_PAY_SIGN_CONTRACT, preUserPayBo.getUid())) {

            // 需要重复签约限定条件
            SignContractInfoBo signContractInfoBo = signContractService.getUidCardNoChannelStatus(EntityTypeEnum.SH, preUserPayBo.getUid(), null, ThirdPartyChannel.ALIPAY, TransResultStatus.SUCCESS);
            if (!Objects.isNull(signContractInfoBo)) {
                // 存在签约成功记录
                // 支付渠道查询签约结果
                QuerySignContractResultInput querySignContractResultInput = QuerySignContractResultInput.builder()
                        .thirdPartyChannel(signContractInfoBo.getThirdPartyChannel())
                        .thirdPartyMerchId(signContractInfoBo.getThirdPartyMerchId())
                        .thirdPartyMerchSerial(signContractInfoBo.getThirdPartyMerchSerial())
                        .signContractNoLog(signContractInfoBo.getSignContractNoLog())
                        .orderNo(signContractInfoBo.getOrderNo())
                        .build();
                SignContractResultBo signContractResultBo = signContractService.resultQueryChannel(querySignContractResultInput, true);
                if (!Objects.isNull(signContractResultBo)
                        && TransResultStatus.SUCCESS.equals(signContractResultBo.getTransResultStatusEnum())) {
                    // 签约成功，不需要重复签约
                    return aliPaySDKAppPayBizContentParam;
                }
            }

            SignContractInput signContractInput = SignContractInput.buildPreUserPayBo2This(preUserPayBo);
            // 协议签约结果回调
            SignContractConfig signContractConfig = paymentConfigs.getSignContractConfig();
            signContractInput.setBizCode(signContractConfig.getBizCode());
            // 协议号
            GenerateContractNoInput generateContractNoInput = GenerateContractNoInput.builder()
                    .payChannelEnum(PayChannelEnum.ALIPAY)
                    .build();
            GenerateContractNoOutput generateContractNoOutput = signContractService.generateContractNo(generateContractNoInput);
            signContractInput.setContractNo(generateContractNoOutput.getContractNo());
            // 个人签约产品码
            signContractInput.setPersonalProductCode(AliPaySDKAppPayBizContentParam.AgreementSignParams.PERSONAL_PRODUCT_CODE_GENERAL_WITHHOLDING_P);
            // 协议签约场景
            signContractInput.setSignScene(AliPaySDKAppPayBizContentParam.AgreementSignParams.SIGN_SCENE_INDUSTRY_DIGITAL_MEDIA);
            // 保存协议签约记录，及落异步查询签约结果 event
            SignContractResultBo signContractResultBo = signContractService.sdkPreSignContract(signContractInput);
            if (TransResultStatus.INIT.equals(signContractResultBo.getTransResultStatusEnum())) {
                // 保存协议签约记录，及落异步查询签约结果 event 成功

                // 添加支付宝SDK支付并签约场景签约需要的参数
                AliPaySDKAppPayBizContentParam.AgreementSignParams agreementSignParams = new AliPaySDKAppPayBizContentParam.AgreementSignParams();
                agreementSignParams.setPersonalProductCode(AliPaySDKAppPayBizContentParam.AgreementSignParams.PERSONAL_PRODUCT_CODE_GENERAL_WITHHOLDING_P);
                agreementSignParams.setSignScene(AliPaySDKAppPayBizContentParam.AgreementSignParams.SIGN_SCENE_INDUSTRY_DIGITAL_MEDIA);

                AliPaySDKAppPayBizContentParam.AccessParams accessParams = new AliPaySDKAppPayBizContentParam.AccessParams();
                accessParams.setChannel(AliPaySDKAppPayBizContentParam.AgreementSignParams.ACCESS_PARAMS_CHANNEL_ALIPAYAPP);
                agreementSignParams.setAccessParams(accessParams);

                agreementSignParams.setExternalAgreementNo(generateContractNoOutput.getContractNo());
                SignContractConfig.ThirdPartyConfig signContractChannelConfig = signContractConfig.getThirdPartyChannelConfig(ThirdPartyChannel.ALIPAY);
                agreementSignParams.setSignNotifyUrl(signContractChannelConfig.getResultNotifyUrl());

                aliPaySDKAppPayBizContentParam.setAgreementSignParams(agreementSignParams);
            }
        }

        return aliPaySDKAppPayBizContentParam;
    }

}
