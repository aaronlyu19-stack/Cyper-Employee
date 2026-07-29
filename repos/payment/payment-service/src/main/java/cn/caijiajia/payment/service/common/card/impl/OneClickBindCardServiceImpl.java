package cn.caijiajia.payment.service.common.card.impl;

import cn.caijiajia.payment.client.feign.paygw.IBindCardPayGwClient;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardParamsRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardParamsResponse;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSignResultRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSignResultResponse;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSupportBanksRequest;
import cn.caijiajia.payment.client.wrapper.paygw.BindCardSupportBanksResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.DictCodeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.SignCardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.BizResponseCodeEnum;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackRequest;
import cn.caijiajia.payment.domain.bo.common.card.BindCardCallBackResponse;
import cn.caijiajia.payment.domain.bo.common.card.BindCardParamsInputBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardParamsOutputBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardSignResultBo;
import cn.caijiajia.payment.domain.bo.common.card.BindCardSupportBanksBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.common.IDictService;
import cn.caijiajia.payment.service.common.IPaymentTransService;
import cn.caijiajia.payment.service.common.card.IBindCardService;
import cn.caijiajia.payment.service.common.factory.BindCardServiceFactory;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * 一键绑卡业务类
 *
 * @version 1.0.0
 * @date 2021/11/4
 */
@Service
@Slf4j
public class OneClickBindCardServiceImpl implements IBindCardService {


    @Autowired
    private IBindCardPayGwClient bindCardPayGwClient;

    @Autowired
    private BindCardServiceFactory bindCardServiceFactory;

    @Autowired
    private IPaymentTransService paymentTransService;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IDictService dictService;


    private static final String SUPPORT_BANK_LIST_ERROR = "oneClickBind supportBankList submit payGw error," +
            "payChannel:{}";
    private static final String SIGN_PARAMS_ERROR = "oneClickBind signParams submit payGw error:{}";
    private static final String SIGN_RESULT_ERROR = "oneClickBind signResult submit payGw error,merchSerial:{}";
    private static final String CALL_BACK_SIGN_RESULT_ERROR = "handle callBackSignResult error：{}";
    private static final String SIGN_RESULT_BIZ_TYPE = "signResult";


    @Override
    public BindCardSupportBanksBo getBindCardBankList(PayChannelEnum payChannel, Map<String, Object> extInfo) {
        BindCardSupportBanksRequest.ThirdChannelForm thirdChannelForm = new BindCardSupportBanksRequest.ThirdChannelForm();
        thirdChannelForm.setMerchId(bindCardServiceFactory.getMerchId(BizCodeEnum.CCREPAY, payChannel, BizTypeEnum.CONTRACT_CERTIFICATION));
        BindCardSupportBanksRequest bankListRequest = new BindCardSupportBanksRequest();
        bankListRequest.setThirdChannelForm(thirdChannelForm);
        bankListRequest.setBizTypeEnumV2(BizTypeEnumV2.ONE_CLICK_BIND_SUPPORT_BANK_LIST);
        bankListRequest.setThirdPartyChannel(bindCardServiceFactory.getThirdPartyChannel(payChannel, 1));
        try {
            BindCardSupportBanksResponse gateWayResp = bindCardPayGwClient.getBindCardBankList(bankListRequest);
            if (gateWayResp != null) {
                BindCardSupportBanksBo bankListBo = new BindCardSupportBanksBo();
                bankListBo.setCode(gateWayResp.getCode());
                bankListBo.setMessage(gateWayResp.getMessage());
                bankListBo.setBindCardBankInfoList(gateWayResp.getBindCardBankInfoList());
                return bankListBo;
            }
        } catch (Exception e) {
            log.warn(SUPPORT_BANK_LIST_ERROR, payChannel, e);
        }
        return null;
    }

    @Override
    public BindCardParamsOutputBo getAppSignParams(PayChannelEnum payChannel, BindCardParamsInputBo bindCardParamsInputBo) {
        // 初始化签约绑卡请求数据
        String merchId = bindCardServiceFactory.getMerchId(BizCodeEnum.CCREPAY, payChannel, BizTypeEnum.CONTRACT_CERTIFICATION);
        bindCardParamsInputBo.setMerchId(merchId);
        PaymentTransInfo paymentTransInfo = initSignContractPaymentTrans(payChannel, bindCardParamsInputBo);

        // 调用渠道方获取签约请求参数
        BindCardParamsOutputBo appSignParams = getAppSignParamsFromPayGw(payChannel, bindCardParamsInputBo,
                paymentTransInfo.getThirdPartyMerchSerial());

        // 将获取签约请求结果状态记录下来并返回
        if (appSignParams == null) {
            appSignParams = new BindCardParamsOutputBo();
            appSignParams.setSubmitStatus(TransResultStatus.FAILED.name());
            appSignParams.setCode(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getCode());
            appSignParams.setMessage(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getMessage());
            paymentTransInfo.setResult(TransResultStatus.FAILED.name());
            paymentTransInfo.setThirdPartyMessage(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getMessage());
            paymentTransInfo.setThirdPartyCode(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getCode());
        } else {
            String result = TransResultStatus.SUCCESS.name().equals(appSignParams.getSubmitStatus()) ?
                    TransResultStatus.UNKNOWN.name() : appSignParams.getSubmitStatus();
            if (StringUtils.isBlank(result)) {
                result = TransResultStatus.UNKNOWN.name();
            }
            paymentTransInfo.setResult(result);
            paymentTransInfo.setThirdPartyMessage(appSignParams.getMessage());
            paymentTransInfo.setThirdPartyCode(appSignParams.getCode());
            paymentTransInfo.setThirdPartySerial(appSignParams.getThirdPartySerial());
        }
        appSignParams.setOrderNo(paymentTransInfo.getOrderNo());
        appSignParams.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        return appSignParams;
    }

    @Override
    public BindCardSignResultBo getBindCardSignResult(PayChannelEnum payChannel, String uid, String bizSerial) {

        // 查询申请绑卡的记录
        PaymentTransInfo paymentTransInfoFromDB = paymentTransService.getByBizSerialTransType(bizSerial, TransType.SIGN_CONTRACT);

        if (paymentTransInfoFromDB == null) {
            // 查不到时直接返回
            BindCardSignResultBo bindCardSignResult = new BindCardSignResultBo();
            bindCardSignResult.setCode(BizResponseCodeEnum.NOT_FOUND_TRANS_LOG.getCode());
            bindCardSignResult.setMessage(BizResponseCodeEnum.NOT_FOUND_TRANS_LOG.getMessage());
            bindCardSignResult.setStatus(TransResultStatus.NOT_FOUND.name());
            return bindCardSignResult;
        }

        // 调用支付网关查询渠道方的签约结果
        String bankCode = paymentTransInfoFromDB.getExtend().getBankCode();
        String thirdPartyMerchSerial = paymentTransInfoFromDB.getThirdPartyMerchSerial();
        BindCardSignResultBo bindCardSignResult = getBindCardSignResultFromPayGw(payChannel, bankCode, thirdPartyMerchSerial);

        if (bindCardSignResult == null) {
            // 支付网关未返回内容时也直接返回
            bindCardSignResult = new BindCardSignResultBo();
            bindCardSignResult.setOrderNo(paymentTransInfoFromDB.getOrderNo());
            bindCardSignResult.setCode(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getCode());
            bindCardSignResult.setMessage(BizResponseCodeEnum.PAY_GW_NOT_RESPONSE.getMessage());
            bindCardSignResult.setStatus(TransResultStatus.UNKNOWN.name());
            return bindCardSignResult;
        }

        bindCardSignResult.setOrderNo(paymentTransInfoFromDB.getOrderNo());
        return bindCardSignResult;
    }

    @Override
    public BindCardCallBackResponse bindCardCallBack(PayChannelEnum payChannelEnum, BindCardCallBackRequest callBackRequest) {
        // 查询申请绑卡的记录
        PaymentTransInfo paymentTransInfoFromDB =
                paymentTransService.getByMerchSerialChannelTransType(callBackRequest.getThirdPartyMerchSerial(), callBackRequest.getThirdPartyChannel(), TransType.SIGN_CONTRACT);

        BindCardCallBackResponse bindCardCallBackResponse = new BindCardCallBackResponse();
        if (paymentTransInfoFromDB == null) {
            // 查不到时直接返回
            bindCardCallBackResponse.initCallBackNotFound(BizResponseCodeEnum.NOT_FOUND_TRANS_LOG.getMessage());
            return bindCardCallBackResponse;
        }

        // 包装回调通知结果
        JSONObject extend = callBackRequest.getExtend();
        BindCardSignResultBo bindCardSignResult = JSON.parseObject(extend.toJSONString(),
                BindCardSignResultBo.class);
        // 根据字典获取hbCode
        DictCodeEnum dictCodeEnum = DictCodeEnum.getDictItemCode(bindCardSignResult.getBindType(),
                bindCardSignResult.getPayChannel(), SIGN_RESULT_BIZ_TYPE);
        bindCardSignResult.setHbCode(dictService.getHbCode(dictCodeEnum, bindCardSignResult.getCode()));

        if(StringUtils.isBlank(bindCardSignResult.getStatus())){
            bindCardSignResult.setStatus(callBackRequest.getThirdPartyResult().name());
        }
        TransResultStatus transResultStatus = EnumUtils.getEnum(TransResultStatus.class, bindCardSignResult.getStatus());
        if (transResultStatus != null) {
            bindCardCallBackResponse.initCallBackSuccess(TransResultStatus.SUCCESS.name());
        }else{
            bindCardCallBackResponse.initCallBackFailed(TransResultStatus.FAILED.name());
        }

        bindCardCallBackResponse.setOrderNo(paymentTransInfoFromDB.getOrderNo());
        bindCardCallBackResponse.setBindCardSignResult(bindCardSignResult);
        return bindCardCallBackResponse;
    }

    /**
     * 通过支付网关获取签约绑卡参数
     *
     * @param payChannel            渠道
     * @param bindCardParamsInputBo 基本参数
     * @param thirdPartyMerchSerial 外部交易流水号
     * @return 绑卡发起的参数
     */
    private BindCardParamsOutputBo getAppSignParamsFromPayGw(PayChannelEnum payChannel,
                                                             BindCardParamsInputBo bindCardParamsInputBo, String thirdPartyMerchSerial) {
        BindCardParamsRequest.ThirdChannelForm thirdChannelForm = new BindCardParamsRequest.ThirdChannelForm();
        thirdChannelForm.setMerchId(bindCardParamsInputBo.getMerchId());
        thirdChannelForm.setThirdPartyMerchSerial(thirdPartyMerchSerial);
        thirdChannelForm.setUserName(bindCardParamsInputBo.getUserName());
        thirdChannelForm.setMobile(bindCardParamsInputBo.getBankMobile());
        thirdChannelForm.setCertificateType(bindCardParamsInputBo.getCertificateType());
        thirdChannelForm.setCertificateNo(bindCardParamsInputBo.getCertificateNo());
        thirdChannelForm.setCardType(bindCardParamsInputBo.getCardType());
        thirdChannelForm.setBankCode(bindCardParamsInputBo.getBankCode());
        thirdChannelForm.setReturnUrl(paymentConfigs.getBindCardConfig().getReturnUrl(bindCardParamsInputBo.getBindType(), payChannel));
        thirdChannelForm.setPageUrl(bindCardParamsInputBo.getPageUrl());

        BindCardParamsRequest paramsRequest = new BindCardParamsRequest();
        paramsRequest.setThirdChannelForm(thirdChannelForm);
        paramsRequest.setBizTypeEnumV2(BizTypeEnumV2.ONE_CLICK_BIND_SIGN_PARAMS);
        paramsRequest.setThirdPartyChannel(bindCardServiceFactory.getThirdPartyChannel(payChannel, 1));
        try {
            BindCardParamsResponse gateWayResp = bindCardPayGwClient.getAppSignParams(paramsRequest);
            if (gateWayResp != null) {
                BindCardParamsOutputBo paramsOutputBo = modelMapper.map(gateWayResp, BindCardParamsOutputBo.class);
                paramsOutputBo.setSubmitStatus(gateWayResp.getStatus());
                return paramsOutputBo;
            }
        } catch (Exception e) {
            log.warn(SIGN_PARAMS_ERROR, JSON.toJSONString(bindCardParamsInputBo), e);
        }
        return null;
    }


    /**
     * 通过支付网关获取签约卡结果
     *
     * @param payChannel            支付渠道
     * @param bankCode              发卡行code
     * @param thirdPartyMerchSerial 和渠道方交易流水号
     * @return 签约结果
     */
    private BindCardSignResultBo getBindCardSignResultFromPayGw(PayChannelEnum payChannel, String bankCode,
                                                                String thirdPartyMerchSerial) {
        BindCardSignResultRequest.ThirdChannelForm thirdChannelForm = new BindCardSignResultRequest.ThirdChannelForm();
        thirdChannelForm.setMerchId(bindCardServiceFactory.getMerchId(BizCodeEnum.CCREPAY, payChannel, BizTypeEnum.CONTRACT_CERTIFICATION));
        thirdChannelForm.setBankCode(bankCode);
        thirdChannelForm.setThirdPartyMerchSerial(thirdPartyMerchSerial);
        BindCardSignResultRequest signResultRequest = new BindCardSignResultRequest();
        signResultRequest.setThirdChannelForm(thirdChannelForm);
        signResultRequest.setBizTypeEnumV2(BizTypeEnumV2.ONE_CLICK_BIND_SIGN_RESULT);
        signResultRequest.setThirdPartyChannel(bindCardServiceFactory.getThirdPartyChannel(payChannel, 1));
        try {
            BindCardSignResultResponse gateWayResp = bindCardPayGwClient.getBindCardSignResult(signResultRequest);
            if (gateWayResp != null) {
                return modelMapper.map(gateWayResp, BindCardSignResultBo.class);
            }
        } catch (Exception e) {
            log.warn(SIGN_RESULT_ERROR, thirdPartyMerchSerial, e);
        }
        return null;
    }

    /**
     * 申请协议绑卡时初始化记录
     *
     * @param payChannel    支付渠道
     * @param paramsInputBo 请求入参
     * @return 初始化的数据
     */
    private PaymentTransInfo initSignContractPaymentTrans(PayChannelEnum payChannel,
                                                          BindCardParamsInputBo paramsInputBo) {
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(validationSequenceService.getValidationSerialNo());
        paymentTransBo.setTransType(TransType.SIGN_CONTRACT.name());
        paymentTransBo.setBizSerial(paramsInputBo.getBizSerial());
        paymentTransBo.setThirdPartyMerchSerial(validationSequenceService.getValidationSerialNo(BizCodeEnum.CCREPAY.name().toLowerCase()));
        paymentTransBo.setUid(paramsInputBo.getUid());
        paymentTransBo.setName(paramsInputBo.getUserName());
        paymentTransBo.setMobile(paramsInputBo.getBankMobile());
        paymentTransBo.setCertificateType(paramsInputBo.getCertificateType());
        paymentTransBo.setCertificateNo(paramsInputBo.getCertificateNo());
        paymentTransBo.setCardType(paramsInputBo.getCardType());
        paymentTransBo.setBizCode(BizCodeEnum.CCREPAY.name());
        paymentTransBo.setResult(TransResultStatus.INIT.name());
        paymentTransBo.setThirdPartyMerchId(paramsInputBo.getMerchId());
        paymentTransBo.setRealChannel(bindCardServiceFactory.getThirdPartyChannel(payChannel, 1));
        paymentTransBo.setThirdPartyChannel(bindCardServiceFactory.getValidationChannel(payChannel, 0).name());
        paymentTransBo.setChannelList(bindCardServiceFactory.getValidationChannel(payChannel, 1).name());
        // 交易记录扩展参数
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        extend.setBindType(SignCardTypeEnum.ONE_CLICK_BIND.name());
        extend.setPayChannel(payChannel);
        extend.setBankCode(paramsInputBo.getBankCode());
        // 协议签约扩展参数
        PaymentTransInfo.SignContractNoLog signContractNoLogExtend = new PaymentTransInfo.SignContractNoLog();
        signContractNoLogExtend.setPreTransSerial(paymentTransBo.getOrderNo());
        signContractNoLogExtend.setChannelFlag((byte) 1);
        extend.setSignContractNoLog(signContractNoLogExtend);
        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
        paymentTransBo.setAmount(0L);
        paymentTransService.initSignContractLog(paymentTransBo);
        return paymentTransBo;
    }

}
