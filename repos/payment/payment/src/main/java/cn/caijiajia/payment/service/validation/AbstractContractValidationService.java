package cn.caijiajia.payment.service.validation;

import cn.caijiajia.framework.exceptions.HttpClientException;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.PayGatewayAdaptor;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.BizTypeEnumV2;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.CommonConst;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.ValidationCodeEnum;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.event.Event;
import cn.caijiajia.payment.domain.bo.common.event.HisSuccessSignContractInvalidEventInput;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.SingContractProtocolInfo;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.channel.BaseService;
import cn.caijiajia.payment.service.common.event.IEventService;
import cn.caijiajia.payment.service.common.event.impl.HisSuccessSignContractInvalidHandler;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.middleware.paygw.util.PayGwFunctions;
import cn.caijiajia.payment.service.obtaindata.IObtainDataService;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

@Slf4j
public abstract class AbstractContractValidationService extends BaseService implements IValidattion {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private Configs configs;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private PayGwFunctions payGwFunctions;

    @Autowired
    private VerifyCardReqService verifyCardReqService;

    @Autowired
    private PayGatewayAdaptor payGatewayAdaptor;

    @Autowired
    private IObtainDataService obtainDataService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private IPayConfigCommonGather payConfigCommonGather;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private IEventService eventService;

    @Autowired
    private ISignContractRepository signContractRepository;

    public abstract ValidationResult preContractValidationCardV2(CardValidationRequestForm form,
                                                                 PaymentTransInfo paymentTransBo);

    public abstract ValidationResult resumeContractValidationCardV2(CardValidationRequestForm form,
                                                                    PaymentTransInfo paymentTransBo);

    /**
     * 获取逻辑上的枚举渠道
     *
     * @return
     */
    public abstract ValidationChannel getChannel();

    /**
     * 获取真实枚举渠道
     */
    public abstract ValidationChannel getRealChannel();

    /**
     * 协议签约V2
     * 1.sign_contract_no_log 和 payment_trans 中数据双写
     * @param form
     * @return
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    @Override
    public ValidationResult preValidationCardV2(CardValidationRequestForm form) {
        // 轮训机制
        return preValidationCardV2WithPolling(form);
    }

    /**
     * 协议签约V2 - 轮询的方式
     * @param form
     * @return
     */
    private ValidationResult preValidationCardV2WithPolling(CardValidationRequestForm form) {
        verifyCardReqService.validateForPreVerifyCard(form);

        String bizCode = form.getBizCode();
        String name = form.getName();
        String mobile = form.getMobile();
        String cardNo = form.getCardNo();
        CardTypeEnum cardType = form.getCardType();
        String certificateNo = form.getCertificateNo();
        CertificateType certificateType = form.getCertificateType();
        ValidationChannel channel = getChannel();
        String channelName = channel.toString();
        int channelFlag = getRealChannel().getFlag();

        // 订单表交易记录
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        // 确认签约的时候，上游会拿这个字段来查
        String validationSerialNo = form.getPaymentTransSerial();
        paymentTransBo.setOrderNo(validationSerialNo);
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setName(name);
        // 真实渠道
        paymentTransBo.setChannelList(getRealChannel().name());
        paymentTransBo.setUid(form.getUid());
        paymentTransBo.setBizCode(bizCode);
        paymentTransBo.setMobile(mobile);
        paymentTransBo.setCardNo(cardNo);
        paymentTransBo.setCardType(cardType.toString());
        paymentTransBo.setCertificateNo(certificateNo);
        paymentTransBo.setCertificateType(certificateType.toString());
        paymentTransBo.setThirdPartyChannel(channel.toString());

        String bankName = queryBankName(cardNo, cardType);
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        if (!StringUtils.isBlank(form.getLoanLifeToken())) {
            extend.setLoanLifeToken(form.getLoanLifeToken());
        }
        if (CardTypeEnum.DEBIT.equals(cardType)) {
            extend.setDebitCardNo(cardNo);
            extend.setDebitCardName(bankName);
        } else {
            extend.setCreditCardNo(cardNo);
            extend.setCreditCardName(bankName);
        }
        // 协议签约扩展参数
        PaymentTransInfo.SignContractNoLog signContractNoLogExtend = new PaymentTransInfo.SignContractNoLog();
        extend.setSignContractNoLog(signContractNoLogExtend);
        signContractNoLogExtend.setPreTransSerial(validationSerialNo);

        ValidationResult validationResult = new ValidationResult();
        String message = null;
        Integer code = null;
        try {

            Map<String, String> payGwMapping = configs.getPayGwMapping();
            String payGwConfigStr = payGwMapping.get(getChannel() + PayGatewayAdaptor.KEY_JOIN + BizTypeEnumV2.PRE_VALIDATION_CARD.name());
            if (MapUtils.isEmpty(payGwMapping) || StringUtils.isBlank(payGwConfigStr)) {
                // 老逻辑

                validationResult = preContractValidationCardV2(form, paymentTransBo);
            } else {
                // 脚本化

                // 请求参数
                JSONObject params = new JSONObject();
                params.put("cardValidationRequestForm", form);
                JSONObject signParam = new JSONObject();
                signParam.put("preTransSerial", signContractNoLogExtend.getPreTransSerial());
                signParam.put("bankName", bankName);

                // 协议号需hb生成的渠道
                if (configs.getContractNoSelfCreateChannels().contains(getChannel().toString())) {
                    String selfContractNo = paymentSequenceService.getSelfContractNo(getChannel());
                    signContractNoLogExtend.setContractNo(selfContractNo);
                    signParam.put("contractNo", selfContractNo);
                }
                params.put("signContractNoLog", signParam);

                // 查询商户号
                String merchantId = payConfigCommonGather.merchantIdInitialize(bizCode, PayChannelEnum.valueOf(getChannel().name()), BizTypeEnum.CONTRACT_CERTIFICATION)
                        .orElseThrow(createConfigNotFoundException(bizCode, BizTypeEnum.CONTRACT_CERTIFICATION));
                params.put("merchantId", merchantId);

                paymentTransBo.setThirdPartyMerchId(merchantId);
                JSONObject obtainDate = obtainDataService.obtainDate(getChannel().name(), BizTypeEnumV2.PRE_VALIDATION_CARD, paymentTransBo);
                params.put("obtainDate", obtainDate);

                // 发送报文
                validationResult = payGatewayAdaptor.sendMsg(getChannel().name(), BizTypeEnumV2.PRE_VALIDATION_CARD, JSONObject.toJSONString(params), ValidationResult.class);
                validationResult.setMerchId(merchantId);

                paymentTransBo.setThirdPartyMerchId(validationResult.getMerchId());
                paymentTransBo.setThirdPartySerial(validationResult.getThirdPartySerial());
                if (!StringUtils.isBlank(validationResult.getRsv())) {
                    // 连连确认签约的时候会使用
                    signContractNoLogExtend.setRsv(validationResult.getRsv());
                }
                if (!StringUtils.isBlank(validationResult.getContractNo())) {
                    // 协议号，预签约返回，渠道：京东
                    signContractNoLogExtend.setContractNo(validationResult.getContractNo());
                }
            }

        } catch (HttpClientException e) {
            PAY_LOG.warn(e, channelName + "验卡超时异常", paymentTransBo.getUid());
            message = "验证超时，请稍后重试";
            code = ValidationCodeEnum.TIME_OUT.getCode();
            validationResult.setStatus(ValidationResultEnum.FAILED);
        } catch (CjjClientException e) {
            payGwFunctions.printLog(e, LogPayLoad.of(channelName + "验卡普通异常", paymentTransBo.getUid()));
            message = "验卡异常，请稍后重试";
            validationResult.setStatus(ValidationResultEnum.FAILED);
        } catch (Exception e) {
            PAY_LOG.error(e, channelName + "验卡系统异常", paymentTransBo.getUid());
            message = "验卡异常，请稍后重试";
            validationResult.setStatus(ValidationResultEnum.FAILED);
        }

        validationResult.setMessage(TradeUtils.nvl(validationResult.getMessage(), message));
        if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())) {
            // todo-gzz: error 若发码失败，则直接失败
            message = throwMsg(form.getCardType(), validationResult.getStatusOriginal());
        }

        paymentTransBo.setThirdPartyMessage(StringUtils.left(validationResult.getMessage(),48));
        signContractNoLogExtend.setPreStatus(validationResult.getStatus().toString());
        signContractNoLogExtend.setChannelFlag((byte) channelFlag);
        signContractNoLogExtend.setStatusOriginal(validationResult.getStatusOriginal());

        // 关联transLog
        String transLogTransSerial = IDUtils.genUUID();
        PaymentTransInfo.TransLog log = new PaymentTransInfo.TransLog();
        log.setTransSerial(transLogTransSerial);
        extend.setTransLog(log);
        // 更新订单表数据
        paymentTransRepository.updateByPrimaryKeySelective(paymentTransBo);

        TransLog transLog = new TransLog();
        transLog.setTransSerial(transLogTransSerial);
        transLog.setOrderNo(paymentTransBo.getOrderNo());
        transLog.setTransType(TransType.SIGN_CONTRACT.toString());
        transLog.setUid(form.getUid());
        transLog.setName(form.getName());
        transLog.setCertificateType(form.getCertificateType().toString());
        transLog.setCertificateNo(form.getCertificateNo());
        transLog.setCardType(form.getCardType().toString());
        transLog.setCardNo(form.getCardNo());
        transLog.setBizCode(form.getBizCode());
        transLog.setThirdPartyChannel(paymentTransBo.getThirdPartyChannel());
        transLog.setRealChannel(getRealChannel().name());
        transLog.setRealChannelCost(form.getChannelCost());
        transLog.setMerchDate(new Date());
        transLog.setMerchSerial(signContractNoLogExtend.getPreTransSerial());
        transLog.setMerchId(validationResult.getMerchId());
        transLog.setThirdPartySerial(validationResult.getThirdPartySerial());
        transLog.setResult(ValidationResultEnum.SUCCESS.equals(validationResult.getStatus())
                ? TransResultStatus.SUCCESS.toString() : TransResultStatus.FAILED.toString());
        JSONObject transLogExtend = new JSONObject();
        transLogExtend.putIfAbsent(TransLogInfo.EXTEND_KEY_OPERATE_TYPE, TransLogInfo.EXTEND_KEY_OPERATE_TYPE_VALUE_PRE_SIGN_CONTRACT);
        transLog.setExtend(transLogExtend.toJSONString());
        transLog.setCode(Objects.isNull(code) ? validationResult.getCode() : code);
        transLog.setMappingMessage(StringUtils.left(message,200));
        transLog.setMessage(StringUtils.left(validationResult.getMessage(),200));
        transLog.setBankInfo(JSON.toJSONString(queryCardInfo(cardNo, cardType)));

        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(validationResult.getStatus(), StringUtils.left(validationResult.getMessage(), 200), channel.toString());
        transLog.setHbCode(hbCode);
        transLogMapper.insertSelective(transLog);

        if (code != null) {
            validationResult.setCode(code);
        }
        // 转换后payment自身code
        validationResult.setHbCode(hbCode);
        // 渠道方返回原始message
        validationResult.setThirdPartyMessage(StringUtils.left(validationResult.getMessage(), 200));
        validationResult.setMessage(message);
        validationResult.setTransSerialNo(paymentTransBo.getOrderNo());
        return validationResult;
    }

    private Supplier<CjjServerException> createConfigNotFoundException(String bizCode, BizTypeEnum bizType) {
        return () -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.PAY_CHANNEL_BASE_CONFIG_NOT_FOUND, "bizCode:" + bizCode + ", bizType:" + bizType);
    }

    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    @Override
    public ValidationResult resumeValidationCardV2(CardValidationRequestForm form) {
        verifyCardReqService.validateForResumeVerifyCard(form);

        // 订单表
        Optional<PaymentTransInfo> paymentTransOpt = paymentTransRepository.getByTransSerial(form.getTransSerial(), TransType.SIGN_CONTRACT);
        if (!paymentTransOpt.isPresent()) {
            return ValidationResult.builder()
                    .status(ValidationResultEnum.FAILED)
                    .message(ValidationCodeEnum.VALID_ERROR.getMessage())
                    .build();
        }
        PaymentTransInfo paymentTransBo = paymentTransOpt.get();
        if (TransResultStatus.SUCCESS.toString().equals(paymentTransBo.getResult())) {
            return ValidationResult.builder()
                    .status(ValidationResultEnum.SUCCESS)
                    .build();
        }

        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignContractNoLog paymentSignContractNoLog = extend.getSignContractNoLog();
        String validationSerialNo = validationSequenceService.getValidationSerialNo();
        paymentSignContractNoLog.setResumeTransSerial(validationSerialNo);
        ValidationResult result = null;
        String message = null;

        try {

            Map<String, String> payGwMapping = configs.getPayGwMapping();
            String payGwConfigStr = payGwMapping.get(getChannel() + PayGatewayAdaptor.KEY_JOIN + BizTypeEnumV2.RESUME_VALIDATION_CARD.name());
            if (MapUtils.isEmpty(payGwMapping) || StringUtils.isBlank(payGwConfigStr)) {
                // 老逻辑

                result = resumeContractValidationCardV2(form, paymentTransBo);
            } else {
                // 脚本化

                // 请求参数
                JSONObject params = new JSONObject();
                params.put("cardValidationRequestForm", form);

                JSONObject paymentSignContractNoParam = new JSONObject();

                // 商户号
                paymentSignContractNoParam.put("merchId", paymentTransBo.getThirdPartyMerchId());
                // 签约接口返回的授权令牌--连连渠道使用
                paymentSignContractNoParam.put("rsv", paymentSignContractNoLog.getRsv());
                // 商户用户唯一编号
                paymentSignContractNoParam.put("thirdPartySerial", paymentTransBo.getThirdPartySerial());
                // 预绑卡时流水号
                String preTransSerial = paymentTransBo.fetchExtend().getSignContractNoLog().getPreTransSerial();
                paymentSignContractNoParam.put("preTransSerial", preTransSerial);

                // 预签约时渠道返回的协议号
                paymentSignContractNoParam.put("contractNo", paymentSignContractNoLog.getContractNo());
                params.put("signContractNoLog", paymentSignContractNoParam);

                JSONObject obtainDate = obtainDataService.obtainDate(getChannel().name(), BizTypeEnumV2.RESUME_VALIDATION_CARD, paymentTransBo);
                params.put("obtainDate", obtainDate);

                // 发送报文
                result = payGatewayAdaptor.sendMsg(getChannel().name(), BizTypeEnumV2.RESUME_VALIDATION_CARD, JSONObject.toJSONString(params), ValidationResult.class);

            }
        } catch (CjjClientException e) {
            payGwFunctions.printLog(e, LogPayLoad.of(paymentTransBo.getThirdPartyChannel() + "验卡普通异常", paymentTransBo.getUid()));
            message = "验卡异常，请稍后重试";
        } catch (Exception e) {
            PAY_LOG.error(e, paymentTransBo.getThirdPartyChannel() + "验卡系统异常", paymentTransBo.getUid());
            message = "验卡异常，请稍后重试";
        }
        if (result == null) {
            result = new ValidationResult();
        }
        result.setMessage(TradeUtils.nvl(result.getMessage(), message));

        if (ValidationResultEnum.SUCCESS.equals(result.getStatus())
                && (configs.getContractNoSelfCreateChannels().contains(getChannel().toString())
                || StringUtils.isNotBlank(result.getContractNo()))) {
            // 协议号hb来源：1.在预签约时hb生成传给支付渠道; 2.协议号签约成功后渠道方返回

            result.setStatus(ValidationResultEnum.SUCCESS);

            paymentTransBo.setResult(TransResultStatus.SUCCESS.toString());
            if (StringUtils.isNotBlank(result.getContractNo())) {
                paymentSignContractNoLog.setContractNo(result.getContractNo());
            }

            List<SingContractProtocolInfo> singContractProtocolInfoList = result.getSingContractProtocolInfoList();
            if (CollectionUtils.isNotEmpty(singContractProtocolInfoList)) {
                // 渠道方返回的银联挂载协议信息
                paymentSignContractNoLog.setSingContractProtocolInfoList(singContractProtocolInfoList);
            }
        } else {
            result.setStatus(ValidationResultEnum.FAILED);

            paymentTransBo.setResult(TransResultStatus.FAILED.toString());
            if (StringUtils.isNotBlank(result.getStatusOriginal())) {
                paymentTransBo.setThirdPartyCode(result.getStatusOriginal());
            }

            if (StringUtils.isBlank(result.getMessage())) {
                result.setMessage(PaymentConstants.DO_CONTRACT_SIGN_FAILED);
            }
        }


        paymentSignContractNoLog.setVerfCode(form.getVerfCode());
        paymentTransBo.setThirdPartyMessage(StringUtils.left(result.getMessage(),48));
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(result.getStatus(), StringUtils.left(result.getMessage(), 48), getChannel().toString());
        paymentTransBo.setHbCode(hbCode);
        result.setHbCode(hbCode);
        result.setThirdPartyMessage(result.getMessage());
        paymentTransRepository.updateByPrimaryKeySelective(paymentTransBo);

        // 落协议签约验证流水
        insertDoSignContractTransLog(paymentTransBo, form, result);

        if (TransResultStatus.SUCCESS.toString().equals(paymentTransBo.getResult())) {
            // 落验卡交易记录
            insertSuccessValidationCard(paymentTransBo, form, hbCode);
            // 历史签约成功协议签约记录刷新为失效状态
            hisSuccessSignContractInvalidEvent(paymentTransBo);
        }
        if (StringUtils.isNotBlank(message)) {
            result.setMessage(message);
        }

        return result;
    }

    /**
     * 落成功的鉴权记录
     *
     * @param paymentTransBo 协议签约成功记录
     * @param form 协议签约请求参数
     * @param hbCode hbCode
     */
    private void insertSuccessValidationCard(PaymentTransInfo paymentTransBo, CardValidationRequestForm form, Integer hbCode) {
        PaymentTransInfo validationLog = new PaymentTransInfo();
        BeanUtils.copyProperties(paymentTransBo, validationLog);
        validationLog.setOrderNo(IDUtils.genUUID());
        validationLog.setTransactionChannelSource(TransType.SIGN_CONTRACT.name());
        paymentTransRepository.insert(validationLog, TransType.VALIDATION_CARD, AsyncFlag.SYNC);

        TransLog transLog = new TransLog();
        transLog.setTransSerial(IDUtils.genUUID());
        transLog.setOrderNo(validationLog.getOrderNo());
        transLog.setTransType(TransType.VALIDATION_CARD.toString());
        transLog.setUid(form.getUid());
        transLog.setName(validationLog.getName());
        transLog.setCertificateType(validationLog.getCertificateType());
        transLog.setCertificateNo(validationLog.getCertificateNo());
        transLog.setCardType(validationLog.getCardType());
        transLog.setCardNo(validationLog.getCardNo());
        transLog.setBizCode(validationLog.getBizCode());
        transLog.setThirdPartyChannel(validationLog.getThirdPartyChannel());
        transLog.setRealChannel(transLog.getThirdPartyChannel());
        transLog.setRealChannelCost(form.getChannelCost());
        transLog.setMerchDate(new Date());
        transLog.setMerchSerial(validationLog.getThirdPartyMerchSerial());
        transLog.setResult(validationLog.getResult());
        transLog.setMessage(validationLog.getThirdPartyMessage());
        transLog.setHbCode(hbCode);
        transLog.setTransactionChannelSource(TransType.SIGN_CONTRACT.name());
        transLogMapper.insertSelective(transLog);
    }

    /**
     * 历史签约成功协议签约记录刷新为失效状态
     *
     * @param paymentTransBo 当前协议签约成功记录
     */
    private void hisSuccessSignContractInvalidEvent(PaymentTransInfo paymentTransBo) {
        try {
            if (paymentTransBo == null) {
                return;
            }

            String thirdPartyChannel = paymentTransBo.getThirdPartyChannel();
            if (!paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID, paymentTransBo.getUid())) {
                return;
            }

            // 保存协议签约是否重新签约事件
            HisSuccessSignContractInvalidEventInput hisSuccessSignContractInvalidEventInput = HisSuccessSignContractInvalidEventInput.builder()
                    .uid(paymentTransBo.getUid())
                    .currentSignContractOrderNo(paymentTransBo.getOrderNo())
                    .cardNo(paymentTransBo.getCardNo())
                    .thirdPartyChannel(thirdPartyChannel)
                    .build();
            Event event = HisSuccessSignContractInvalidHandler.buildEvent(hisSuccessSignContractInvalidEventInput);
            eventService.insertEvent(event, CommonConst.PAYMENT_SYSTEM_NAME);
        } catch (Exception e) {
            log.warn("saveAddReSignContractEvent error", e);
        }
    }

    @Override
    public ValidationResult validateCardV2(CardValidationRequestForm form) {
        throw new RuntimeException();
    }

    private String throwMsg(CardTypeEnum cardType, String code) {
        Map validationMsg = configs.getValidationMsg();
        Map cardMsg = (Map) validationMsg.get(cardType.toString());
        String msg = (String) cardMsg.get("default");
        if (cardMsg.containsKey(code)) {
            msg = (String) cardMsg.get(code);
        }
        return msg;
    }

    private int insertDoSignContractTransLog(PaymentTransInfo paymentTransBo, CardValidationRequestForm form, ValidationResult result) {
        try {
            String transLogTransSerial = IDUtils.genUUID();
            TransLog signTransLog = new TransLog();
            signTransLog.setTransSerial(transLogTransSerial);
            signTransLog.setOrderNo(paymentTransBo.getOrderNo());
            signTransLog.setTransType(TransType.SIGN_CONTRACT.toString());
            signTransLog.setUid(form.getUid());
            signTransLog.setName(form.getName());
            signTransLog.setCertificateType(paymentTransBo.getCertificateType());
            signTransLog.setCertificateNo(paymentTransBo.getCertificateNo());
            signTransLog.setCardType(form.getCardType().toString());
            signTransLog.setCardNo(form.getCardNo());
            signTransLog.setBizCode(form.getBizCode());
            signTransLog.setThirdPartyChannel(paymentTransBo.getThirdPartyChannel());
            signTransLog.setRealChannel(getRealChannel().name());
            signTransLog.setMerchDate(new Date());
            PaymentTransInfo.SignContractNoLog signContractNoLogExtend = Objects.isNull(paymentTransBo.fetchExtend()) ? null : paymentTransBo.fetchExtend().getSignContractNoLog();
            if (!Objects.isNull(signContractNoLogExtend)) {
                signTransLog.setMerchSerial(signContractNoLogExtend.getResumeTransSerial());
            }
            signTransLog.setMerchId(paymentTransBo.getThirdPartyMerchId());
            signTransLog.setThirdPartySerial(paymentTransBo.getThirdPartySerial());
            signTransLog.setResult(paymentTransBo.getResult());
            if (!Objects.isNull(result)
                    && !Objects.isNull(result.getCode())) {
                signTransLog.setCode(result.getCode());
            }
            signTransLog.setMessage(paymentTransBo.getThirdPartyMessage());
            JSONObject transLogExtend = new JSONObject();
            transLogExtend.putIfAbsent(TransLogInfo.EXTEND_KEY_OPERATE_TYPE, TransLogInfo.EXTEND_KEY_OPERATE_TYPE_VALUE_DO_SIGN_CONTRACT);
            transLogExtend.putIfAbsent(TransLogInfo.EXTEND_KEY_VERIFY_CODE, form.getVerfCode());
            signTransLog.setExtend(transLogExtend.toJSONString());
            ValidationResultEnum validationResultEnum = Enums.getIfPresent(ValidationResultEnum.class, paymentTransBo.getResult()).isPresent() ? ValidationResultEnum.valueOf(paymentTransBo.getResult()) : ValidationResultEnum.UNKNOWN;
            Integer hbCodeInt = hbCodeConvertService.getHBCodeByRespMessage(validationResultEnum, StringUtils.left(paymentTransBo.getThirdPartyMessage(), 200), paymentTransBo.getThirdPartyChannel());
            signTransLog.setHbCode(hbCodeInt);
            return transLogMapper.insertSelective(signTransLog);
        } catch (Exception e) {
            log.info("insertDoSignContractTransLog error", e);
        }
        return 0;
    }
}
