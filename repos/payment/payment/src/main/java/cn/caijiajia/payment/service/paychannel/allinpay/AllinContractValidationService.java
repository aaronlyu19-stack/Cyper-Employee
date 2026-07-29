package cn.caijiajia.payment.service.paychannel.allinpay;

import cn.caijiajia.allinpay.bo.AllinpayInfo;
import cn.caijiajia.allinpay.bo.AllinpayRequestBo;
import cn.caijiajia.allinpay.constant.AllinpayConstant;
import cn.caijiajia.allinpay.constant.TrxCodeEnum;
import cn.caijiajia.allinpay.service.AllinpayService;
import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.bo.allinpay.AllinFagrcretResp;
import cn.caijiajia.payment.bo.allinpay.AllinInfoResp;
import cn.caijiajia.payment.bo.allinpay.ContractSignBo;
import cn.caijiajia.payment.bo.allinpay.ContractSignResp;
import cn.caijiajia.payment.bo.allinpay.ContractSignSmsBo;
import cn.caijiajia.payment.bo.allinpay.ContractSignSmsResp;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.ValidationCodeEnum;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.global.bo.CardVerifyFourElements;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.validation.AbstractContractValidationService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.service.validation.verifycard.service.VerifyCardCommonAssemble;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.util.PayLog;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;

/**
 * @author LiLinZhi
 * @date 2018-06-19 上午10:32
 */
@Slf4j
@Service
public class AllinContractValidationService extends AbstractContractValidationService implements IValidattion {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private AllinpayService allinpayService;

    @Autowired
    private AllinPayTransService allinPayTransService;

    @Autowired
    private VerifyCardCommonAssemble legacyAssemble;

    @Override
    public ValidationChannel getChannel() {
        return ValidationChannel.ALLINPAY;
    }

    @Override
    public ValidationChannel getRealChannel() {
        return ValidationChannel.ALLINCONTRACTPAY;
    }

    /**
     * 协议预绑卡
     */
    @Override
    public ValidationResult preContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        String bizCode = StringUtils.isNotBlank(form.getBizCode()) ? form.getBizCode() : BizCodeEnum.CCREPAY.toString();
        AllinpayRequestBo requestBaseBo = allinPayTransService.allInPayConfigBound(bizCode, BizTypeEnum.CONTRACT_CERTIFICATION);
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        buildSignRequestBo(requestBaseBo, legacyAssemble.buildFourElements(form), form.getVerfCode(), TrxCodeEnum.CONTRACT_SIGN_SMS, extend.getSignContractNoLog().getPreTransSerial(), null);

        String merchantId = requestBaseBo.getMerchantId();
        paymentTransBo.setThirdPartyMerchId(merchantId);
        PAY_LOG.info(LogPayLoad.of("通联协议支付解密请求", requestBaseBo), form.getUid());
        Map<String, Object> response = callAllin(requestBaseBo);
        PAY_LOG.info(LogPayLoad.of("通联协议支付解密响应", response), form.getUid());
        ContractSignSmsResp signSmsResp = null;
        if (response != null) {
            signSmsResp = JSON.parseObject(JSON.toJSONString(response), ContractSignSmsResp.class);
        }

        return convertPreSignResult(signSmsResp, form);
    }

    private ValidationResult convertPreSignResult(ContractSignSmsResp signSmsResp, CardValidationRequestForm form) {
        String code = null;
        String message = null;
        ValidationResultEnum validationResult;
        if (signSmsResp != null) {
            if (AllinpayConstant.SUCCESS_CODE.equals(signSmsResp.getInfo().getRetCode())
                    && AllinpayConstant.SUCCESS_CODE.equals(signSmsResp.getFagrcRet().getRetCode())) {
                validationResult = ValidationResultEnum.SUCCESS;
            } else {
                validationResult = ValidationResultEnum.FAILED;
                ValidationResult convertResult = convertCodeAndMessage(signSmsResp.getInfo(), signSmsResp.getFagrcRet());
                message = convertResult.getMessage();
                code = convertResult.getStatusOriginal();
            }
        } else {
            log.error("通联协议预绑卡返回信息为空. form:{}", JSON.toJSONString(form));
            validationResult = ValidationResultEnum.FAILED;
            message = ErrorResponseConstants.VALIDATION_ERROR_MSG;
            code = ValidationCodeEnum.VALID_ERROR.getCode().toString();
        }

        String thirdReturnInfo = (signSmsResp != null) ? JSON.toJSONString(signSmsResp.getFagrcRet()) : null;
        return ValidationResult.builder()
                .status(validationResult)
                .statusOriginal(code)
                .message(message)
                .thirdPartyResult(thirdReturnInfo)
                .build();
    }

    private ValidationResult convertCodeAndMessage(AllinInfoResp infoResp, AllinFagrcretResp fagrcretResp) {
        ValidationResult result = new ValidationResult();
        if (fagrcretResp != null) {
            if (StringUtils.isNotBlank(fagrcretResp.getRetCode())) {
                result.setStatusOriginal(fagrcretResp.getRetCode());
            }
            if (StringUtils.isNotBlank(fagrcretResp.getErrMsg())) {
                result.setMessage(fagrcretResp.getErrMsg());
            }
        }

        if (StringUtils.isBlank(result.getStatusOriginal())) {
            result.setStatusOriginal(infoResp.getRetCode());
        }
        if (StringUtils.isBlank(result.getMessage())) {
            result.setMessage(infoResp.getErrMsg());
        }

        String errorCode = infoResp.getRetCode();
        if (!CollectionUtils.isEmpty(configs.getAllinContractErrorCodes()) && configs.getAllinContractErrorCodes().contains(errorCode)) {
            log.error("通联协议验卡异常.info:{}, fag:{}", JSON.toJSONString(infoResp), JSON.toJSONString(fagrcretResp));
        }

        return result;
    }

    /**
     * 协议确认绑卡,订单表
     */
    @Override
    public ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form, PaymentTransInfo paymentTransBo) {
        AllinpayRequestBo requestBaseBo = allinPayTransService.allInPayConfigByMerchantId(BizTypeEnum.CONTRACT_CERTIFICATION, paymentTransBo.getThirdPartyMerchId());
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();
        buildSignRequestBo(requestBaseBo, legacyAssemble.buildFourElements(form), form.getVerfCode(), TrxCodeEnum.CONTRACT_SIGN, signContractNoLog.getResumeTransSerial(), signContractNoLog.getPreTransSerial());

        String merchantId = requestBaseBo.getMerchantId();
        paymentTransBo.setThirdPartyMerchId(merchantId);

        Map<String, Object> response = callAllin(requestBaseBo);
        ContractSignResp signResp = null;
        if (response != null) {
            signResp = JSON.parseObject(JSON.toJSONString(response), ContractSignResp.class);
        }

        return convertSignResult(signResp, form);
    }

    private ValidationResult convertSignResult(ContractSignResp signResp, CardValidationRequestForm form) {
        Integer code = null;
        String originalCode = null;
        String message = null;
        String contractNo = null;
        ValidationResultEnum validationResult;
        if (signResp != null) {
            if (AllinpayConstant.SUCCESS_CODE.equals(signResp.getInfo().getRetCode())
                    && AllinpayConstant.SUCCESS_CODE.equals(signResp.getFagrcRet().getRetCode())) {
                validationResult = ValidationResultEnum.SUCCESS;
                contractNo = signResp.getFagrcRet().getAgrmNo();
            } else {
                validationResult = ValidationResultEnum.FAILED;
                ValidationResult convertResult = convertCodeAndMessage(signResp.getInfo(), signResp.getFagrcRet());
                message = convertResult.getMessage();
                originalCode = convertResult.getStatusOriginal();
            }
        } else {
            log.error("通联协议预绑卡返回信息为空. form:{}", JSON.toJSONString(form));
            validationResult = ValidationResultEnum.FAILED;
            message = ErrorResponseConstants.VALIDATION_ERROR_MSG;
            code = ValidationCodeEnum.VALID_ERROR.getCode();
            originalCode = code.toString();
        }

        if (!CollectionUtils.isEmpty(configs.getAllinContractVcodeErrorCodes())
                && configs.getAllinContractVcodeErrorCodes().contains(originalCode)) {
            code = ValidationCodeEnum.VCODE_ERROR.getCode();
            originalCode = code.toString();
        }
        String thirdReturnInfo = (signResp != null) ? JSON.toJSONString(signResp.getFagrcRet()) : null;

        return ValidationResult.builder()
                .code(code)
                .status(validationResult)
                .statusOriginal(originalCode)
                .message(message)
                .contractNo(contractNo)
                .thirdPartyResult(thirdReturnInfo)
                .build();
    }

    private Map<String, Object> callAllin(AllinpayRequestBo requestBaseBo) {
        Map<String, Object> response;
        try {
            response = allinpayService.callContract(requestBaseBo);
        } catch (CjjException e) {
            throw e;
        } catch (Exception e) {
            throw new CjjServerException(ErrorResponseConstants.ALLIN_CERTIFICATION_ERROR_CODE,
                    ErrorResponseConstants.ALLIN_CERTIFICATION_ERROR_MSG, e);
        }
        return response;
    }

    private void buildSignRequestBo(AllinpayRequestBo requestBaseBo, CardVerifyFourElements form, String verifyCode,
                                    TrxCodeEnum transType, String reqSeqNo, String originReqSeqNo) {
        String merchantId = requestBaseBo.getMerchantId();
        AllinpayInfo info = requestBaseBo.getAllinpayInfo();
        info.setTrxCode(transType.getCode());
        info.setVersion(transType.getVersion());
        info.setReqSn(reqSeqNo);

        Object requestData;
        if (TrxCodeEnum.CONTRACT_SIGN_SMS.equals(transType)) {
            requestData = getContractSignSmsBo(merchantId, form);
        } else {
            requestData = getContractSignBo(merchantId, form, verifyCode, originReqSeqNo);
        }

        List<Object> datas = Lists.newArrayList();
        datas.add(requestData);
        requestBaseBo.setDatas(datas);
    }

    /**
     * 预签约请求信息
     */
    private ContractSignSmsBo getContractSignSmsBo(String merchantId, CardVerifyFourElements form) {
        return ContractSignSmsBo.builder()
                .merchantId(merchantId)
                .tel(form.getMobile())
                .accountNo(form.getCardNo())
                .accountName(form.getName())
                .accountProp(AllinpayConstant.DEFAULT_CERT_ACCOUNT_PROP)
                .accountType(allinPayTransService.convertAccountType(form.getCardType()))
                .id(form.getIdNo())
                .idType(AllinpayConstant.DEFAULT_CERT_ID_TYPE)
                .remark("协议支付预签约")
                .build();
    }

    /**
     * 签约请求信息
     */
    private ContractSignBo getContractSignBo(String merchantId, CardVerifyFourElements form, String verifyCode, String originReqSeqNo) {
        return ContractSignBo.builder()
                .merchantId(merchantId)
                .tel(form.getMobile())
                .srcReqSn(originReqSeqNo)
                .verCode(verifyCode)
                .accountNo(form.getCardNo())
                .accountName(form.getName())
                .id(form.getIdNo())
                .idType(AllinpayConstant.DEFAULT_CERT_ID_TYPE)
                .build();
    }

}
