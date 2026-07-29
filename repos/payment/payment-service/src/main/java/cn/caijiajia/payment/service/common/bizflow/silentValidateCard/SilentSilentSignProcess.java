package cn.caijiajia.payment.service.common.bizflow.silentValidateCard;

import cn.caijiajia.action.common.dto.OfferRequest;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.common.bizflow.SilentSignProcessBO;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.tradecommon.tradeutil.ObjectCheckUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.CaseFormat;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Map;

/**
 * @author baizhaojun
 * @version 1.0.0
 * @since 2021/6/21
 */
@Component
@Slf4j
public class SilentSilentSignProcess extends BaseBizFlowProcess<OfferRequest> {
    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private PaymentConfigs configs;

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;


    private static final int SECONDARY_CHANNEL_FLAG = 1;
    private static final int THIRD_PARTY_MESSAGE_MAX_LENGTH = 200;
    private static final boolean SILENT_SIGN_FLAG = true;
    private static final boolean QUERY_CARD_VALIDATE_SUPER_NET_ENABLE = false;
    private static final boolean QUERY_CARD_VALIDATE_LENGTH_ENABLE = false;
    private static final String DO_SILENT_SIGN_ERROR = "撞库数据准备异常，bizSerial：{}";

    @Override
    protected ProcessResult doProcess(ProcessContext<OfferRequest> processContext, OfferRequest offerRequest) {
        Object flowData = processContext.getRequestParam().getFlowData();
        if (flowData instanceof SilentSignProcessBO) {
            try {
                silentSignValidationCard((SilentSignProcessBO) flowData);
            } catch (Exception e) {
                log.warn(DO_SILENT_SIGN_ERROR, processContext.getBizSerial(), e);
                return createErrorProcessResult(e.getMessage());
            }
        }
        return createSuccessProcessResult();
    }

    /**
     * 静默协议签约
     *
     * @param processData
     * @return
     */
    private ValidationResult silentSignValidationCard(SilentSignProcessBO processData) {
        //检查支付网关配置
        ValidationChannel mainValidationChannel = processData.getMainValidationChannel();
        Map<String, String> payGwMapping = configs.getPayGwMapping();
        ObjectCheckUtils.requireNotEmpty(payGwMapping, ErrorRspCodeEnum.INNER_ERROR_FOR_CONFIG);
        String payGwConfigStr =
                payGwMapping.get(mainValidationChannel + PayGatewayAdaptor.KEY_JOIN + BizTypeEnumV2.SILENT_VALIDATION_CARD.name());
        ObjectCheckUtils.requireNotEmpty(payGwConfigStr, ErrorRspCodeEnum.PAY_CHANNEL_BASE_URL_CONFIG_NOT_FOUND);

        // 发送报文
        ValidationResult validationResult = payGatewayAdaptor.sendMsg(mainValidationChannel.name(),
                BizTypeEnumV2.SILENT_VALIDATION_CARD, JSONObject.toJSONString(processData.getReqBody()),
                ValidationResult.class);
        ObjectCheckUtils.requireNotNull(validationResult, ErrorRspCodeEnum.DELEGATOR_RESPONSE_EMPTY);

        //组装结果
        buildResultAfterSend(validationResult, mainValidationChannel.name());

        //保存签约记录
        CardBinBo cardBinBo = bankInfoService.getCardInfo(processData.getReqBody().getCardNo(), CardTypeEnum.DEBIT,
                QUERY_CARD_VALIDATE_LENGTH_ENABLE,
                QUERY_CARD_VALIDATE_SUPER_NET_ENABLE);
        PaymentTransInfo paymentTransInfo = saveSilentSignPaymentTrans(processData, validationResult, cardBinBo);
        saveSilentSignTransLog(paymentTransInfo, processData, validationResult, cardBinBo);
        return validationResult;
    }


    /**
     * 组装支付网关响应结果
     *
     * @param validationResult
     * @return
     */
    private ValidationResult buildResultAfterSend(ValidationResult validationResult, String firstChannel) {
        if (ValidationResultEnum.SUCCESS.equals(validationResult.getStatus())) {
            validationResult.setStatus(ValidationResultEnum.SUCCESS);
        } else {
            validationResult.setStatus(ValidationResultEnum.FAILED);
        }
        validationResult.setThirdPartyMessage(StringUtils.left(validationResult.getMessage(),
                THIRD_PARTY_MESSAGE_MAX_LENGTH));
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(validationResult.getStatus(),
                StringUtils.left(validationResult
                        .getMessage(), 200), firstChannel);
        validationResult.setHbCode(hbCode);
        return validationResult;
    }

    /**
     * 保存静默签约结果到payment_trans
     *
     * @param processData
     * @param validationResult
     * @return
     */
    private PaymentTransInfo saveSilentSignPaymentTrans(SilentSignProcessBO processData,
                                                        ValidationResult validationResult, CardBinBo cardBinBo) {
        ObjectCheckUtils.requireNotNull(processData, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        ObjectCheckUtils.requireNotNull(validationResult, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
        BeanUtils.copyProperties(processData, paymentTransInfo);
        BeanUtils.copyProperties(processData.getReqBody(), paymentTransInfo);
        paymentTransInfo.setResult(validationResult.getStatus().name());
        paymentTransInfo.setChannelList(processData.getSecondaryValidationChannel().name());
        if (StringUtils.isNotBlank(validationResult.getStatusOriginal())) {
            paymentTransInfo.setThirdPartyCode(validationResult.getStatusOriginal());
        }
        paymentTransInfo.setThirdPartyMerchId(processData.getReqBody().getMerchantId());
        paymentTransInfo.setThirdPartyChannel(processData.getMainValidationChannel().name());
        paymentTransInfo.setThirdPartySerial(validationResult.getThirdPartySerial());
        paymentTransInfo.setHbCode(validationResult.getHbCode());
        paymentTransInfo.setThirdPartyMessage(StringUtils.left(validationResult.getMessage(),
                THIRD_PARTY_MESSAGE_MAX_LENGTH));

        //构建扩展参数
        buildExtend(paymentTransInfo, processData, validationResult, cardBinBo);

        // 保存订单表数据
        paymentTransRepository.insert(paymentTransInfo, TransType.SIGN_CONTRACT,
                AsyncFlag.SYNC);
        return paymentTransInfo;
    }

    private void buildExtend(PaymentTransInfo paymentTransInfo, SilentSignProcessBO processData,
                             ValidationResult result, CardBinBo cardBinBo) {
        ObjectCheckUtils.requireNotNull(paymentTransInfo, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        ObjectCheckUtils.requireNotNull(processData, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        ObjectCheckUtils.requireNotNull(result, ErrorRspCodeEnum.PARAMS_NOT_FOUND);
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        // 保存实名认证日志
        extend.setDebitCardNo(processData.getReqBody().getCardNo());
        if (cardBinBo != null) {
            extend.setDebitCardName(cardBinBo.getBankName());
        }

        // 协议签约扩展参数
        PaymentTransInfo.SignContractNoLog signContractNoLogExtend = new PaymentTransInfo.SignContractNoLog();
        signContractNoLogExtend.setSilentSignFlag(SILENT_SIGN_FLAG);
        signContractNoLogExtend.setPreTransSerial(processData.getReqBody().getOrderNo());
        if (StringUtils.isNotBlank(result.getContractNo())) {
            signContractNoLogExtend.setContractNo(result.getContractNo());
        }
        if (StringUtils.isNotBlank(processData.getReqBody().getContractNo())) {
            signContractNoLogExtend.setContractNo(processData.getReqBody().getContractNo());
        }
        signContractNoLogExtend.setPreStatus(paymentTransInfo.getResult());
        signContractNoLogExtend.setChannelFlag((byte) SECONDARY_CHANNEL_FLAG);
        signContractNoLogExtend.setStatusOriginal(result.getStatusOriginal());
        extend.setSignContractNoLog(signContractNoLogExtend);

        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
    }

    /**
     * 保存静默签约结果到trans_log
     *
     * @param processData
     * @param validationResult
     */
    private void saveSilentSignTransLog(PaymentTransInfo paymentTransInfo, SilentSignProcessBO processData,
                                        ValidationResult validationResult, CardBinBo cardBinBo) {
        TransLog transLog = new TransLog();
        BeanUtils.copyProperties(processData, transLog);
        transLog.setTransSerial(paymentTransInfo.fetchExtend().getTransLog().getTransSerial());
        transLog.setTransType(TransType.SIGN_CONTRACT.toString());
        if (cardBinBo != null) {
            transLog.setBankInfo(JSON.toJSONString(cardBinBo));
        }
        transLog.setThirdPartyChannel(paymentTransInfo.getThirdPartyChannel());
        transLog.setRealChannel(processData.getSecondaryValidationChannel().name());
        transLog.setMerchDate(new Date());
        transLog.setMerchSerial(paymentTransInfo.getThirdPartyMerchSerial());
        transLog.setMerchId(validationResult.getMerchId());
        transLog.setThirdPartySerial(validationResult.getThirdPartySerial());
        transLog.setResult(paymentTransInfo.getResult());
        transLog.setCode(validationResult.getCode());
        transLog.setMappingMessage(StringUtils.left(validationResult.getMessage(), THIRD_PARTY_MESSAGE_MAX_LENGTH));
        transLog.setMessage(StringUtils.left(validationResult.getMessage(), THIRD_PARTY_MESSAGE_MAX_LENGTH));
        transLog.setHbCode(validationResult.getHbCode());
        transLogMapper.insertSelective(transLog);
    }

    @Override
    public String getName() {
        return CaseFormat.UPPER_CAMEL.converterTo(CaseFormat.LOWER_CAMEL).convert(this.getClass().getSimpleName());
    }
}
