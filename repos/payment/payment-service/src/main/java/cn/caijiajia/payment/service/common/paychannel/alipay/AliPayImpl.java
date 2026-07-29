package cn.caijiajia.payment.service.common.paychannel.alipay;

import cn.caijiajia.framework.global.Env;
import cn.caijiajia.framework.util.EnvUtil;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.personas.IPersonasClient;
import cn.caijiajia.payment.client.wrapper.personas.UserInfoReq;
import cn.caijiajia.payment.client.wrapper.personas.UserInfoResp;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.SignContractConfig;
import cn.caijiajia.payment.common.configuration.entity.UserPayConfig;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.ThirdPayParamsForm;
import cn.caijiajia.payment.domain.bo.manage.AliPayProperty;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoInput;
import cn.caijiajia.payment.domain.bo.signcontract.GenerateContractNoOutput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractResultBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayBo;
import cn.caijiajia.payment.domain.bo.userpay.PreUserPayResultBo;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKAppPayBizContentParam;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKUserAgreementBizContentParam;
import cn.caijiajia.payment.domain.bo.userpay.app.alipay.AliPaySDKUserAgreementRequestParam;
import cn.caijiajia.payment.service.common.paychannel.AbstractThirdAppPay;
import cn.caijiajia.payment.service.common.paychannel.alipay.util.AliPaySignUtil;
import cn.caijiajia.payment.service.common.paychannel.nowpay.util.Md5Facade;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.sequence.client.SequenceClient;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * 支付宝sdk支付
 *
 * @date 2021-09-14 15:02
 */
@Slf4j
@Service
public class AliPayImpl extends AbstractThirdAppPay {

    @Autowired
    private IUserPayService aliPayUserPayServiceImpl;

    @Autowired
    private SequenceClient sequenceClient;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private IPersonasClient personasClient;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    /**
     * merch_serial 流水号前缀
     */
    public static final String ALIPAY_MERCH_SERIAL_PRE = "alipay";

    @Override
    public Map<String, String> getPayParams(ThirdPayParamsForm paramsForm) {

        // 根据 transactionType 找对应的service 不同service构建不同的参数
        switch (paramsForm.getTransTypeEnum()) {
            case USER_PAY:
                // 代扣
                return getUserPayAppParam(paramsForm);

            case SIGN_CONTRACT:
                // 签约逻辑
                return getSignContractAppParam(paramsForm);

            default:
                throw new UnsupportedOperationException("获取支付宝SDK参数异常，transactionType=" + paramsForm.getTransTypeEnum().name());
        }
    }

    @Override
    public String buildOutTradeNoPaymentTrans(ThirdPayParamsForm form) {
        return null;
    }

    /**
     * 获取支付宝SDK支付请求参数
     *
     * @param thirdPayParamsForm
     * @return
     */
    private Map<String, String> getUserPayAppParam(ThirdPayParamsForm thirdPayParamsForm) {

        // 构建 PreUserPayBo
        PreUserPayBo preUserPayBo = buildPreUserPayBo(thirdPayParamsForm);

        // 预支付申请
        PreUserPayResultBo preUserPayResultBo = aliPayUserPayServiceImpl.preApply(preUserPayBo);

        if (preUserPayResultBo == null
                || MapUtils.isEmpty(preUserPayResultBo.getAppRequestParamMap())) {
            // 获取app支付请求参数失败
            throw new CjjServerException(ErrorResponseConstants.PAYMENT_BUILD_APP_PARAM_ERROR_CODE, ErrorResponseConstants.PAYMENT_BUILD_APP_PARAM_ERROR_MSG);
        }

        return preUserPayResultBo.getAppRequestParamMap();
    }

    /**
     * 构建 PreUserPayBo
     *
     * @param thirdPayParamsForm
     * @return
     */
    private PreUserPayBo buildPreUserPayBo(ThirdPayParamsForm thirdPayParamsForm) {

        PreUserPayBo preUserPayBo = new PreUserPayBo();
        preUserPayBo.thirdPayParamsForm2PreUserPaySubmitBo(thirdPayParamsForm);
        UserPayConfig.ThirdPartyConfig thirdPartyChannelConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.ALIPAY);
        // 根据 bizCode 判断是否需要关闭分账
        if (thirdPartyChannelConfig != null
                && CollectionUtils.isNotEmpty(thirdPartyChannelConfig.getCloseProfitSharingBizCodeTmp())
                && thirdPartyChannelConfig.getCloseProfitSharingBizCodeTmp().contains(thirdPayParamsForm.getBizCode())) {
            preUserPayBo.setMulShareInfoList(null);
        }

        // 支付渠道编码
        preUserPayBo.setThirdPartyChannel(ThirdPartyChannel.ALIPAY);
        // 业务场景
        preUserPayBo.setRealChannel(ThirdPartyChannel.ALIPAY_SDK);
        // 传给支付渠道交易流水号
        preUserPayBo.setThirdPartyMerchSerial(querySerialNo(thirdPayParamsForm.getEntityTypeEnum()));
        // 商户号
        String merchantId = queryMerchantId(thirdPayParamsForm.getBizCode(), ThirdPartyChannel.ALIPAY);
        preUserPayBo.setThirdPartyMerchId(merchantId);
        // appId
        AliPayProperty aliPayProperty = payChannelConfigGather.safetyAliPayPropertyByMerchantId(merchantId);
        String appId = aliPayProperty.getAppId();
        preUserPayBo.setThirdPartyAppId(appId);
        // 交易申请时间
        preUserPayBo.setPreUserPayApplyTime(new Date());

        // 回调地址
        if (thirdPartyChannelConfig != null) {
            if (!StringUtils.isBlank(thirdPartyChannelConfig.getNotifyUrl())) {
                // 渠道回调url
                preUserPayBo.setThirdPartyNotifyUrl(thirdPartyChannelConfig.getNotifyUrl());
            }
            if (!StringUtils.isBlank(thirdPartyChannelConfig.getReturnUrl())) {
                // 渠道回跳url
                preUserPayBo.setThirdPartyReturnUrl(thirdPartyChannelConfig.getReturnUrl());
            }
        }

        // 用户信息
        String uid = preUserPayBo.getUid();
        if (!StringUtils.isBlank(uid)
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ALIPAY_SDK_SIGN_CONTRACT_USER_PAY_UID, uid)) {
            UserInfoReq userInfoReq = UserInfoReq.builder()
                    .uid(uid)
                    .build();
            List<UserInfoResp> userApplyInfoList = personasClient.getUserApplyInfo(userInfoReq);
            if (!CollectionUtils.isEmpty(userApplyInfoList)) {
                UserInfoResp userInfoResp = userApplyInfoList.get(0);
                if (!Objects.isNull(userInfoResp)
                        && !StringUtils.isBlank(userInfoResp.getIdentificationNo())) {
                    // 身份证号
                    preUserPayBo.setCertificateNo(userInfoResp.getIdentificationNo());
                    preUserPayBo.setCertificateTypeEnum(CertificateType.ID_CARD);
                    // 用户姓名
                    preUserPayBo.setUserNamePersonas(userInfoResp.getName());
                }
            }
        }

        preUserPayBo.setEntityTypeEnum(thirdPayParamsForm.getEntityTypeEnum());
        return preUserPayBo;
    }

    /**
     * 获取支付宝SDK签约请求参数
     *
     * @param thirdPayParamsForm
     * @return
     */
    private Map<String, String> getSignContractAppParam(ThirdPayParamsForm thirdPayParamsForm) {

        // 1.落签约记录及查询签约结果event
        SignContractInput signContractInput = buildSdkSignSignContractInput(thirdPayParamsForm);
        // 保存协议签约记录，及落异步查询签约结果 event
        SignContractResultBo signContractResultBo = signContractService.sdkPreSignContract(signContractInput);
        if (!TransResultStatus.INIT.equals(signContractResultBo.getTransResultStatusEnum())) {
            log.error("AliPay sdk sign pre apply exception bizSerial={}", signContractInput.getBizSerial());
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SDK_SIGN_CONTRACT_PRE_APPLY_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SDK_SIGN_CONTRACT_PRE_APPLY_ERROR.getMsg());
        }

        // 2.构建支付宝 app 支付请求 SDK 参数
        Map<String, String> appRequestParam = Maps.newHashMap();
        try {
            appRequestParam.put("param", buildAliPaySDKSignParam(signContractInput));
        } catch (UnsupportedEncodingException e) {
            log.error("AliPay sdk app pay request param convert exception bizSerial={}", signContractInput.getBizSerial(), e);
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SDK_APP_PAY_REQUEST_PARAM_ENCODE_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SDK_APP_PAY_REQUEST_PARAM_ENCODE_ERROR.getMsg());
        }

        return appRequestParam;
    }

    /**
     * 支付宝 SDK APP支付请求参数组装
     *
     * @param signContractInput
     * @return
     * @throws UnsupportedEncodingException
     */
    private String buildAliPaySDKSignParam(SignContractInput signContractInput) throws UnsupportedEncodingException {
        AliPaySDKUserAgreementRequestParam aliPaySDKUserAgreementRequestParam = new AliPaySDKUserAgreementRequestParam();
        // app_id 支付宝分配给开发者的应用ID
        aliPaySDKUserAgreementRequestParam.setAppId(signContractInput.getThirdPartyAppId());

        // timestamp 发送请求的时间，格式"yyyy-MM-dd HH:mm:ss"
        aliPaySDKUserAgreementRequestParam.setTimestamp(DateFormatUtils.format(signContractInput.getApplyDate(), "yyyy-MM-dd HH:mm:ss"));

        // 支付宝回调地址
        if (!StringUtils.isBlank(signContractInput.getThirdPartyNotifyUrl())) {
            aliPaySDKUserAgreementRequestParam.setNotifyUrl(signContractInput.getThirdPartyNotifyUrl());
        }

        // 回跳url
        if (!StringUtils.isBlank(signContractInput.getThirdPartyReturnUrl())) {
            aliPaySDKUserAgreementRequestParam.setReturnUrl(signContractInput.getThirdPartyReturnUrl());
        }

        // biz_content 请求参数的集合，最大长度不限，除公共参数外所有请求参数都必须放在这个参数中传递，具体参照各产品快速接入文档 (https://opendocs.alipay.com/pre-open/20170601105911096277new/gofmhi)
        AliPaySDKUserAgreementBizContentParam aliPaySDKUserAgreementBizContentParam = buildUserAgreementRequestBizContentParam(signContractInput);
        aliPaySDKUserAgreementRequestParam.setBizContent(JSONObject.toJSONString(aliPaySDKUserAgreementBizContentParam));

        // sdk 请求参数 to string
        Map requestDataMap = JSONObject.parseObject(JSONObject.toJSONString(aliPaySDKUserAgreementRequestParam), Map.class);

        // 待签名串
        String requestDataStr = Md5Facade.assembleToForm(requestDataMap).toString();
        String beforeSign = StringUtils.substring(requestDataStr, 0, requestDataStr.lastIndexOf("&"));
        // 签名
        String sign = sign(beforeSign, aliPaySDKUserAgreementRequestParam);

        // 组装支付请求参数
        String requestDataEncodeStr = Md5Facade.assembleToFormEncode(requestDataMap);
        StringBuilder requestDataSb = new StringBuilder(requestDataEncodeStr);
        requestDataSb.append("sign");
        requestDataSb.append("=");
        requestDataSb.append(URLEncoder.encode(sign, "utf-8"));

        // 支付宝参数使用 url 编码
        return requestDataSb.toString();

    }

    /**
     * SDK独立签约
     *
     * @param signContractInput
     * @return
     */
    private AliPaySDKUserAgreementBizContentParam buildUserAgreementRequestBizContentParam(SignContractInput signContractInput) {

        AliPaySDKUserAgreementBizContentParam aliPaySDKUserAgreementBizContentParam = new AliPaySDKUserAgreementBizContentParam();
        // 独立签约参数：https://opendocs.alipay.com/pre-open/20170601105911096277new/gofmhi
        // 商户签约号
        aliPaySDKUserAgreementBizContentParam.setExternalAgreementNo(signContractInput.getContractNo());

        if (!StringUtils.isBlank(signContractInput.getExternalLogonId())) {
            // 用户在商户网站的登录账号，用于在签约页面展示。如果为空，则不展示
            aliPaySDKUserAgreementBizContentParam.setExternalLogonId(signContractInput.getExternalLogonId());
        }

        if (!StringUtils.isBlank(signContractInput.getCertificateNo())
                && !StringUtils.isBlank(signContractInput.getUserNamePersonas())
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ALIPAY_SDK_SIGN_CONTRACT_UID, signContractInput.getUid())) {
            // 用户身份证号 和 姓名非空
            AliPaySDKUserAgreementBizContentParam.IdentityParams identityParams = new AliPaySDKUserAgreementBizContentParam.IdentityParams();
            identityParams.setCertNo(signContractInput.getCertificateNo());
            identityParams.setUserName(signContractInput.getUserNamePersonas());
            aliPaySDKUserAgreementBizContentParam.setIdentityParams(identityParams);
        }

        return aliPaySDKUserAgreementBizContentParam;
    }

    /**
     * 支付宝签名
     *
     * @param aliPaySDKUserAgreementRequestParam
     * @return
     */
    private String sign(String beforeSign, AliPaySDKUserAgreementRequestParam aliPaySDKUserAgreementRequestParam) {
        UserPayConfig.ThirdPartyConfig aliPayConfig = paymentConfigs.getUserPayConfig().getThirdPartyChannelConfig(ThirdPartyChannel.ALIPAY);
        try {
            return AliPaySignUtil.doSign(beforeSign, aliPaySDKUserAgreementRequestParam.getCharset(), aliPayConfig.getPriKey());
        } catch (Exception e) {
            log.error("sign error aliPaySDKUserAgreementRequestParam={}", aliPaySDKUserAgreementRequestParam, e);
            throw new CjjServerException(ErrorRspCodeEnum.ALIPAY_SIGN_ERROR.getCode(), ErrorRspCodeEnum.ALIPAY_SIGN_ERROR.getMsg());
        }
    }

    /**
     * 查询商户号
     * @param entityTypeEnum 实体类型
     * @return 商户号
     */
    private String querySerialNo(EntityTypeEnum entityTypeEnum) {
        JSONObject sequenceBatchJsonObject = new JSONObject(sequenceClient.getBatchSeqNum(PaymentConstants.ALIPAY_MERCH_SERIAL_SEQ_KEY));
        Date merchDate = sequenceBatchJsonObject.getDate("date");
        Long merchSerial = sequenceBatchJsonObject.getLong("value");
        String serialStr = ALIPAY_MERCH_SERIAL_PRE + DateFormatUtils.format(merchDate, "yyyyMMdd") + String.format("%07d", merchSerial);

        if (EnvUtil.getEnv() != null
                && !Env.prod.equals(EnvUtil.getEnv())) {
            // 非生产流水号加环境编号
            StringBuilder serialStrSB = new StringBuilder(EnvUtil.getEnv().name());
            serialStr = serialStrSB.append(serialStr).toString();
        }
        StringBuilder entityType = new StringBuilder(entityTypeEnum.name());
        return entityType.append("_").append(serialStr).toString();
    }

    private String queryMerchantId(String bizCode, ThirdPartyChannel channel) {
        Pair<PayChannelEnum, BizTypeEnum> pairChannel = payConfigFunctions.parseChannelForUserPay(channel)
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_PAY_CHANNEL_PARSE_FAILED, channel.name()));

        // bizCode，渠道，业务场景 --> 商户号
        return payConfigGather.merchantIdInitialize(bizCode, pairChannel.getLeft(), pairChannel.getRight())
                .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.BIZCODE_MGR_MERCHANT_ID_NOT_FOUND, pairChannel.toString()));
    }

    /**
     * 构建签约方法入参：SignContractInput
     *
     * @param thirdPayParamsForm
     * @return
     */
    private SignContractInput buildSdkSignSignContractInput(ThirdPayParamsForm thirdPayParamsForm) {
        SignContractInput signContractInput = new SignContractInput();
        signContractInput.setBizSerial(thirdPayParamsForm.getBizSerial());
        signContractInput.setUid(thirdPayParamsForm.getUid());
        signContractInput.setThirdPartyChannel(ThirdPartyChannel.ALIPAY);
        signContractInput.setBizCode(thirdPayParamsForm.getBizCode());

        // 查询商户号
        String merchantId = payConfigCommonGather.merchantIdInitialize(signContractInput.getBizCode(), PayChannelEnum.ALIPAY, BizTypeEnum.CONTRACT_CERTIFICATION)
                .orElseThrow(createConfigNotFoundException(signContractInput.getBizCode(), BizTypeEnum.CONTRACT_CERTIFICATION));
        signContractInput.setThirdPartyMerchId(merchantId);
        signContractInput.setApplyDate(new Date());
        signContractInput.setTransactionChannelSource(thirdPayParamsForm.getTransactionChannelSource());
        // appId
        AliPayProperty aliPayProperty = payChannelConfigGather.safetyAliPayPropertyByMerchantId(merchantId);
        String appId = aliPayProperty.getAppId();
        signContractInput.setThirdPartyAppId(appId);
        signContractInput.setFromScene(TransType.SIGN_CONTRACT);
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

        SignContractConfig signContractConfig = paymentConfigs.getSignContractConfig();
        SignContractConfig.ThirdPartyConfig signContractChannelConfig = signContractConfig.getThirdPartyChannelConfig(ThirdPartyChannel.ALIPAY);
        if (!Objects.isNull(signContractChannelConfig)) {
            // 回调url
            signContractInput.setThirdPartyNotifyUrl(signContractChannelConfig.getResultNotifyUrl());
        }

        // 用户信息
        String uid = thirdPayParamsForm.getUid();
        if (!StringUtils.isBlank(uid)
                && paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.ALIPAY_SDK_SIGN_CONTRACT_UID, uid)) {
            UserInfoReq userInfoReq = UserInfoReq.builder()
                    .uid(uid)
                    .build();
            List<UserInfoResp> userApplyInfoList = personasClient.getUserApplyInfo(userInfoReq);
            if (!CollectionUtils.isEmpty(userApplyInfoList)) {
                UserInfoResp userInfoResp = userApplyInfoList.get(0);
                if (!Objects.isNull(userInfoResp)
                        && !StringUtils.isBlank(userInfoResp.getIdentificationNo())) {
                    // 身份证号
                    signContractInput.setCertificateNo(userInfoResp.getIdentificationNo());
                    signContractInput.setCertificateTypeEnum(CertificateType.ID_CARD);
                    // 用户姓名
                    signContractInput.setUserNamePersonas(userInfoResp.getName());
                }
            }
        }
        return signContractInput;
    }

    private Supplier<CjjServerException> createConfigNotFoundException(String bizCode, BizTypeEnum bizType) {
        return () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_BASE_CONFIG_NOT_FOUND, "bizCode:" + bizCode + ", bizType:" + bizType);
    }
}
