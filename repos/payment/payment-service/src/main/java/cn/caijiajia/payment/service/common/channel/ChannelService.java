package cn.caijiajia.payment.service.common.channel;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.ChannelPollingConfig;
import cn.caijiajia.payment.common.configuration.entity.ChannelRouterConfig;
import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.DecisionResultEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.ValidationCodeEnum;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.resp.ContractValidationResp;
import cn.caijiajia.payment.domain.bo.common.bizflow.ChannelRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.decision.input.ContractSignChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.input.PayChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.input.ValidationCardChannelRouterInput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ContractSignChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.common.decision.output.PayChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.common.decision.output.ValidationCardChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.GetContractValidationChannelBo;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.PaymentTransExample;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.dto.TransLogExample;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentTransMapper;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.TransLogService;
import cn.caijiajia.payment.service.common.bizflow.impl.BizFlowService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.factory.ValidationFactory;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.common.sequence.ValidationSequenceService;
import cn.caijiajia.payment.service.constant.ChannelRouterDecisionCodeEnum;
import cn.caijiajia.payment.service.manage.payconfig.IBankNameInnerConfigService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigCommonGather;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigProxyRepository;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.service.validation.IValidattion;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.tradecommon.tradeutil.IDUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.base.Enums;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.http.util.Args;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author chencheng
 */
@Slf4j
@Service
public class ChannelService extends BaseService implements ApplicationContextAware {

    private static final String JXD_UID_PREFIX = "jxd";

    private static final Logger logger = LoggerFactory.getLogger(ChannelService.class);

    private static final PayLog PAY_LOG = PayLog.of(logger);

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private TransLogService transLogService;

    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private ValidationFactory validationFactory;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private IBankNameInnerConfigService bankNameConfigService;

    @Autowired
    private IPayConfigCommonGather payConfigGather;

    @Autowired
    private IPayConfigProxyRepository payConfigProxyRepository;

    private ApplicationContext applicationContext;

    @Autowired
    private PaymentTransService paymentTransService;

    @Autowired
    private PaymentTransMapper paymentTransMapper;

    @Autowired
    private BizFlowService bizFlowService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private DecisionServiceFactory decisionServiceFactory;

    @Autowired
    private ValidationSequenceService validationSequenceService;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private ISignContractRepository signContractRepository;

    @Autowired
    private IBizCodeService bizCodeService;

    public TransResult userPayByBizFlow(UserPayForm form) {

        // 卡信息
        String cardNo = form.getCardNo();
        CardTypeEnum cardType = form.getCardType();

        CardBinBo cardInfo = null;
        try {
            if (configSmartFunctions.isSwitchOn(FunSwitchCode.GET_CARD_BIN_VALIDATE_CARD_LENGTH_SWITCH, form.getBizSerial())) {
                // 获取 card_bin 校验卡长度
                cardInfo = bankInfoService.getCardInfo(cardNo, cardType, true, false);
            } else {
                cardInfo = bankInfoService.getCardInfo(cardNo, cardType, false, false);
            }
        } catch (Exception e) {

            TransResult transResultCardBinNotFound = new TransResult();
            log.error("从 card 获取 card_bin 错误直接置失败", e);
            transResultCardBinNotFound.setResult(TransResultStatus.FAILED);
            transResultCardBinNotFound.setCode(ErrorResponseConstants.CARD_NO_INVALID_CODE);
            transResultCardBinNotFound.setMessage(ErrorResponseConstants.CARD_NO_INVALID_MESSAGE);
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(transResultCardBinNotFound.getResult(), transResultCardBinNotFound.getMessage(), form.getUid(), form.getBizSerial(), null);
            transResultCardBinNotFound.setHbCode(hbCode);
            paymentTransService.updatePaymentTransResult(form.getPaymentTransSerial(), transResultCardBinNotFound);
            transLogService.insertInitTransLog(form, cardInfo, transResultCardBinNotFound);
            return transResultCardBinNotFound;
        }

        // 选取渠道
        ChannelRouterResultBo channelRouterResultBo = chosePayChannelV2(form.getUid(), cardInfo, form, form.getBizCode());
        List<ThirdPartyChannel> channels = channelRouterResultBo.getThirdPartyChannelList();
        channels = refreshThirdPartyChannelsForShare(form, channels);

        // 返回对象
        TransResult transResult = new TransResult();
        if (!form.isNeedChange() && form.isFirstChannelNeedChange()) {
            //最优渠道不切换 ，outswitch回答需要切换
            transResult.setHbCode(PaymentConstants.USER_PAY_UNKNOWN_HB_CODE);
            transResult.setCode(ErrorResponseConstants.ASYNC_USERPAY_WAIT_CODE);
            transResult.setMessage(ErrorResponseConstants.ASYNC_USERPAY_WAIT_MESSAGE + ",channel" + form.getChannel());
            return transResult;
        }

        // 无可用渠道
        if (CollectionUtils.isEmpty(channels)) {
            PAY_LOG.info("代扣无可用渠道直接置失败, form:" + JSON.toJSONString(form) + " ,cardInfo:" + JSON.toJSONString(cardInfo), form.getUid());
            transResult.setResult(TransResultStatus.FAILED);
            transResult.setCode(ErrorResponseConstants.NO_CHANNEL);
            transResult.setMessage(ErrorResponseConstants.NO_CHANNEL_MESSAGE);
            Integer hbCode = hbCodeConvertService.getHbCodeByThirdPartyMessage(transResult.getResult(), transResult.getMessage(), form.getUid(), form.getBizSerial(), null);
            transResult.setHbCode(hbCode);
            paymentTransService.updatePaymentTransResult(form.getPaymentTransSerial(), transResult);
            transLogService.insertInitTransLog(form, cardInfo, transResult);
            return transResult;
        }
        // 重新设置
        channelRouterResultBo.setChannelsList(channels.stream().map(c -> c.name()).collect(Collectors.toList()));

        // 更新 payment_trans 中渠道列表
        PaymentTrans record = new PaymentTrans();
        record.setOrderNo(form.getPaymentTransSerial());
        String channelsStr = channelsToString(channels);
        record.setChannelList(channelsStr);
        paymentTransMapper.updateByPrimaryKeySelective(record);

        return bizFlowService.initRepayBizFlow(form, channelRouterResultBo);
    }

    public List<String> supportChannelList(String bizCode) {
        return payConfigProxyRepository.supportChannelList(bizCode);
    }

    /**
     * 验卡-订单表
     *
     * @param form the input of user card info
     */
    @SuppressWarnings("Duplicates")
    public void validateCardV2(CardValidationRequestForm form) {

        checkCardForm(form);

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.USE_SUCCESSFUL_VERIFICATION_CARD_CACHE_SWITCH, form.getUid())) {
            // 读取订单表数据
            if (hasRecentSuccessValidationResultV2(form)) {
                PAY_LOG.info("当前用户已经有" + paymentConfigs.getCardValidationSuccessIntervalInHours() + "小时内的成功验卡记录", form.getUid());
                return;
            }
        }

        // 选择渠道
        CardBinBo cardInfo = bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), false, false);

        ChannelRouterResultBo channelRouterResultBo = choseValidationChannelV2(form.getUid(), cardInfo, form);
        List<ValidationChannel> channelList = channelRouterResultBo.getValidationChannelList();

        if (channelList == null || channelList.size() == 0) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_NO_CHANNEL, ErrorResponseConstants.VALIDATION_NO_CHANNEL_MESSAGE);
        }

        // 落订单表
        String paymentTransSerialNo = paymentSequenceService.getPaymentTransSerialNo();
        form.setPaymentTransSerial(paymentTransSerialNo);
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(paymentTransSerialNo);
        paymentTransBo.setUid(form.getUid());
        paymentTransBo.setName(form.getName());
        paymentTransBo.setMobile(form.getMobile());
        paymentTransBo.setCertificateType(form.getCertificateType().toString());
        paymentTransBo.setCertificateNo(form.getCertificateNo());
        CardTypeEnum cardType = form.getCardType();
        paymentTransBo.setCardType(cardType.toString());
        String cardNo = form.getCardNo();
        paymentTransBo.setCardNo(form.getCardNo());
        paymentTransBo.setBizCode(form.getBizCode());
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setChannelList(StringUtils.join(channelList, "|"));
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        // 保存实名认证日志
        if (CardTypeEnum.DEBIT.equals(cardType)) {
            extend.setDebitCardNo(cardNo);
            extend.setDebitCardName(queryBankName(cardNo, cardType));
        } else {
            extend.setCreditCardNo(cardNo);
            extend.setCreditCardName(queryBankName(cardNo, cardType));
        }
        paymentTransRepository.insert(paymentTransBo, TransType.VALIDATION_CARD, AsyncFlag.SYNC);

        ValidationChannel validationChannel = channelList.get(0);
        IValidattion service = queryValidationService(validationChannel);
        // 设置当前渠道的费用
        form.setChannelCost(channelRouterResultBo.getChannelCostMap().get(validationChannel.name()));
        ValidationResult validationResult = service.validateCardV2(form);

        if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())
                && needChange(PaymentConstants.VALIDATION)) {
            // 若验卡失败则遍历所有可用渠道
            for (int i = 1; i < channelList.size(); i++) {
                ChannelPollingConfig.PollingConfig pollingConfig = paymentConfigs.getChannelPollingConfig().getBankCardAuth();
                // 达到最大轮询次数
                if (i >= pollingConfig.getMaxRetry()) {
                    break;
                }
                // 遇到不支持重试的结果码

                if (configSmartFunctions.isSwitchOn(FunSwitchCode.CHANNEL_POLLING_RESP_CODE_LIMIT_SWITCH, form.getUid())) {
                    if (notSupportContinuePolling(pollingConfig.getNotSupportRetryResultCodeMap()
                            .get(validationChannel.name()), validationResult)) {
                        break;
                    }
                }

                if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())
                        && needChange(PaymentConstants.VALIDATION)) {
                    String reason = validationResult.getMessage();
                    validationChannel = channelList.get(i);
                    service = queryValidationService(validationChannel);
                    // 设置当前渠道的费用
                    form.setChannelCost(channelRouterResultBo.getChannelCostMap().get(validationChannel.name()));
                    // 主渠道验卡失败 换备用渠道
                    validationResult = service.validateCardV2(form);

                }
            }
        }

        PaymentTransInfo record = new PaymentTransInfo();
        record.setOrderNo(paymentTransSerialNo);
        record.setThirdPartyChannel(validationChannel.toString());
        record.setResult(ValidationResultEnum.statusToTransResult(validationResult.getStatus()).toString());
        record.setThirdPartyCode(validationResult.getStatusOriginal());
        record.setThirdPartyMerchSerial(validationResult.getTransSerialNo());
        record.setThirdPartyMessage(validationResult.getMessage());
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(validationResult.getStatus(), validationResult.getThirdPartyMessage(), validationChannel.toString());
        record.setHbCode(hbCode);
        paymentTransRepository.updateByPrimaryKeySelective(record);

        if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_ERROR_CODE, validationResult.getMessage());
        }

    }

    /**
     * 验卡-订单表
     *
     * @param form the input of user card info
     */
    @SuppressWarnings("Duplicates")
    public ValidationResult validateCardV2CG(CardValidationRequestForm form) {

        // 关键参数校验
        checkCardForm(form);

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.USE_SUCCESSFUL_VERIFICATION_CARD_CACHE_SWITCH, form.getUid())) {
            // 使用近某段时间内成功的验卡数据
            if (hasRecentSuccessValidationResultV2(form)) {
                PAY_LOG.info("当前用户已经有" + paymentConfigs.getCardValidationSuccessIntervalInHours() + "小时内的成功验卡记录", form.getUid());
                return ValidationResult.builder()
                        .status(ValidationResultEnum.SUCCESS)
                        .build();
            }
        }

        // 卡信息
        CardBinBo cardInfo = bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), false, false);

        // 过验卡路由,筛选出可用渠道
        ChannelRouterResultBo channelRouterResultBo = choseValidationChannelV2(form.getUid(), cardInfo, form);
        List<ValidationChannel> channelList = channelRouterResultBo.getValidationChannelList();
        if (CollectionUtils.isEmpty(channelList)) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_NO_CHANNEL, ErrorResponseConstants.VALIDATION_NO_CHANNEL_MESSAGE);
        }

        // 落验卡订单表数据
        String paymentTransSerialNo = paymentSequenceService.getPaymentTransSerialNo();
        form.setPaymentTransSerial(paymentTransSerialNo);
        saveInitValidationPaymentTrans(form, channelList);

        // 验卡
        // 首渠道验卡
        ValidationChannel validationChannel = channelList.get(0);
        IValidattion service = queryValidationService(validationChannel);
        // 设置当前渠道的费用
        form.setChannelCost(channelRouterResultBo.getChannelCostMap().get(validationChannel.name()));
        ValidationResult validationResult = service.validateCardV2(form);
        if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())
                && needChange(PaymentConstants.VALIDATION)) {
            // 首个渠道验卡失败，遍历所有可用渠道
            for (int i = 1; i < channelList.size(); i++) {
                ChannelPollingConfig.PollingConfig pollingConfig = paymentConfigs.getChannelPollingConfig().getBankCardAuth();
                // 达到最大轮询次数
                if (i >= pollingConfig.getMaxRetry()) {
                    break;
                }

                // 遇到不支持重试的结果码
                if (configSmartFunctions.isSwitchOn(FunSwitchCode.CHANNEL_POLLING_RESP_CODE_LIMIT_SWITCH, form.getUid())) {
                    if (notSupportContinuePolling(pollingConfig.getNotSupportRetryResultCodeMap()
                            .get(validationChannel.name()), validationResult)) {
                        break;
                    }
                }

                if (ValidationResultEnum.FAILED.equals(validationResult.getStatus())
                        && needChange(PaymentConstants.VALIDATION)) {
                    String reason = validationResult.getMessage();
                    validationChannel = channelList.get(i);
                    service = queryValidationService(validationChannel);
                    // 设置当前渠道的费用
                    form.setChannelCost(channelRouterResultBo.getChannelCostMap().get(validationChannel.name()));
                    // 主渠道验卡失败 换备用渠道
                    validationResult = service.validateCardV2(form);

                }
            }
        }

        // 验卡结束，更新订单表验卡结果
        updateValidationPaymentTransResult(paymentTransSerialNo, validationChannel, validationResult);

        return validationResult;
    }

    /**
     * 保存初始状态验卡订单表数据
     *
     * @param form
     * @param channelList
     */
    private void saveInitValidationPaymentTrans(CardValidationRequestForm form, List<ValidationChannel> channelList) {
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(form.getPaymentTransSerial());
        paymentTransBo.setUid(form.getUid());
        paymentTransBo.setName(form.getName());
        paymentTransBo.setMobile(form.getMobile());
        paymentTransBo.setCertificateType(form.getCertificateType().toString());
        paymentTransBo.setCertificateNo(form.getCertificateNo());
        CardTypeEnum cardType = form.getCardType();
        paymentTransBo.setCardType(cardType.toString());
        String cardNo = form.getCardNo();
        paymentTransBo.setCardNo(form.getCardNo());
        paymentTransBo.setBizCode(form.getBizCode());
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setChannelList(StringUtils.join(channelList, "|"));
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        // 保存实名认证日志
        if (CardTypeEnum.DEBIT.equals(cardType)) {
            extend.setDebitCardNo(cardNo);
            extend.setDebitCardName(queryBankName(cardNo, cardType));
        } else {
            extend.setCreditCardNo(cardNo);
            extend.setCreditCardName(queryBankName(cardNo, cardType));
        }
        paymentTransRepository.insert(paymentTransBo, TransType.VALIDATION_CARD, AsyncFlag.SYNC);
    }

    /**
     * 更新订单表验卡结果
     *
     * @param paymentTransSerialNo
     * @param validationChannel
     * @param validationResult
     */
    private void updateValidationPaymentTransResult(String paymentTransSerialNo, ValidationChannel validationChannel, ValidationResult validationResult) {
        PaymentTransInfo record = new PaymentTransInfo();
        record.setOrderNo(paymentTransSerialNo);
        record.setThirdPartyChannel(validationChannel.toString());
        record.setResult(ValidationResultEnum.statusToTransResult(validationResult.getStatus()).toString());
        record.setThirdPartyCode(validationResult.getStatusOriginal());
        record.setThirdPartyMerchSerial(validationResult.getTransSerialNo());
        record.setThirdPartyMessage(validationResult.getMessage());
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(validationResult.getStatus(), validationResult.getThirdPartyMessage(), validationChannel.toString());
        record.setHbCode(hbCode);
        paymentTransRepository.updateByPrimaryKeySelective(record);
    }

    /**
     * 不需要继续轮询
     *
     * @param notSupportRetryResultCodeMap
     * @param validationResult
     * @return
     */
    private boolean notSupportContinuePolling(Map<String, Set<String>> notSupportRetryResultCodeMap,
                                              ValidationResult validationResult) {
        if (org.springframework.util.CollectionUtils.isEmpty(notSupportRetryResultCodeMap)) {
            return false;
        }

        String shouldChannelResultCode = validationResult.getStatusOriginal();
        if (notSupportRetryResultCodeMap.getOrDefault("statusOriginal", Collections.emptySet())
                .contains(shouldChannelResultCode)) {
            log.info("statusOriginal is {} , 不需要继续轮询！", shouldChannelResultCode);
            return true;
        }

        shouldChannelResultCode = validationResult.getRetCode();
        if (notSupportRetryResultCodeMap.getOrDefault("retCode", Collections.emptySet())
                .contains(shouldChannelResultCode)) {
            log.info("retCode is {} , 不需要继续轮询！", shouldChannelResultCode);
            return true;
        }

        shouldChannelResultCode = String.valueOf(validationResult.getCode());
        if (notSupportRetryResultCodeMap.getOrDefault("code", Collections.emptySet())
                .contains(shouldChannelResultCode)) {
            log.info("code is {} , 不需要继续轮询！", shouldChannelResultCode);
            return true;
        }
        return false;
    }

    /**
     * 订单表预绑卡V2
     */
    public ContractValidationResp preContractValidateCardPayTransV2(CardValidationRequestForm form, String validationChannel) {
        CardBinBo cardInfo = bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), false, false);

        String cardNo = form.getCardNo();

        Set<ValidationChannel> contractSignSuccessChannels = null;
        long start = System.currentTimeMillis();
        List<SignContractInfoBo> signContractSuccessList;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID, form.getUid())) {
            signContractSuccessList = signContractService.listHbLastUidCardNoSuccess(form.getUid(), cardNo);
            if (CollectionUtil.isNotEmpty(signContractSuccessList)) {
                contractSignSuccessChannels = signContractSuccessList.stream().map(SignContractInfoBo::getSignContractChannelEnum).collect(Collectors.toSet());
            }
        } else {
            signContractSuccessList = null;
            Map<String, Set<ValidationChannel>> cardSignSuccessChannels = paymentTransRepository.getCardSignSuccessChannelList(form.getUid(), Lists.newArrayList(cardNo));
            contractSignSuccessChannels = cardSignSuccessChannels.get(cardNo);
        }

        log.info("【preContractValidateCardPayTransV2....uid:{}..执行，耗时：{} ms】", form.getUid(), System.currentTimeMillis() - start);

        // 路由筛选出的可用渠道
        ChannelRouterResultBo resultBo = getValidationChannels(cardInfo, validationChannel, contractSignSuccessChannels, form, signContractSuccessList);
        List<ValidationChannel> channelList = resultBo.getValidationChannelList();

        // 过滤逻辑迁移到蚁盾
        if (!configSmartFunctions.isSwitchOn(FunSwitchCode.CONTRACT_SIGN_CHANNEL_ROUTER_SWITCH, form.getUid())) {
            channelList = filterValidationSuccessChannel(channelList, contractSignSuccessChannels);
        }
        return getContractValidationRespV2(form, channelList, resultBo);
    }

    /**
     * 确认绑卡-订单表
     *
     * @param form
     */
    public ContractValidationResp doContractValidateCardV2(CardValidationRequestForm form) {
        Args.notBlank(form.getTransSerial(), "transSerial");

		Optional<PaymentTransInfo> paymentTransSerialOpt = paymentTransRepository.getByTransSerial(form.getTransSerial(), TransType.SIGN_CONTRACT);
		if (!paymentTransSerialOpt.isPresent()) {
			return ContractValidationResp.builder()
					.status(ValidationResultStatus.FAILED)
					.code(ValidationCodeEnum.VALID_ERROR.toString())
					.hbCode(ValidationCodeEnum.VALID_ERROR.getCode())
                    .message(ValidationCodeEnum.VALID_ERROR.getMessage())
					.build();
		}
		PaymentTransInfo paymentTransBo = paymentTransSerialOpt.get();
		if (TransResultStatus.SUCCESS.toString().equals(paymentTransBo.getResult())) {
            ContractValidationResp contractValidationResp = ContractValidationResp.builder()
                    .status(ValidationResultStatus.SUCCESS)
                    .code(ValidationCodeEnum.NORMAL.toString())
                    .thirdPartyMessage(paymentTransBo.getThirdPartyMessage())
                    .build();
            if (paymentTransBo.getHbCode() != null) {
                contractValidationResp.setHbCode(paymentTransBo.getHbCode());
            } else {
                contractValidationResp.setHbCode(ValidationCodeEnum.NORMAL.getCode());
            }
			return contractValidationResp;
		}

        ValidationChannel channel = ValidationChannel.valueOf(paymentTransBo.getChannelList());
        IValidattion contractValidChannel = validationFactory.getValidationChannel(channel, null);

        ValidationResult result = contractValidChannel.resumeValidationCardV2(form);

        return buildValidationResult(result);
    }

    /**
     * 获取协议验卡渠道
     * 决策树渠道排除已经验卡成功的渠道
     */
    public List<ValidationChannel> filterValidationSuccessChannel(List<ValidationChannel> validationChannels, Set<ValidationChannel> successChannels) {
        log.info("待过滤全渠道列表：{}，已协议签约成功的渠道列表：{}", validationChannels, successChannels);
        if (CollectionUtils.isEmpty(validationChannels) || CollectionUtils.isEmpty(successChannels)) {
            return validationChannels;
        }

        List<ValidationChannel> validationChannelList = Lists.newArrayList();
        for (ValidationChannel channel : validationChannels) {
            if (!successChannels.contains(channel)) {
                validationChannelList.add(channel);
            }
        }
        return validationChannelList;
    }

    private Optional<ValidationChannel> assignContractChannel(String validationChannel) {
        ValidationChannel assignChannel = checkAssignContractValidationChannel(validationChannel);
        return Optional.ofNullable(assignChannel);
    }

    private ValidationChannel checkAssignContractValidationChannel(String validationChannel) {
        if (StringUtils.isBlank(validationChannel)) {
            return null;
        }
        return Enums.getIfPresent(ValidationChannel.class, validationChannel)
                .toJavaUtil()
                .filter(channel -> channel.getFlag() == 1)
                .orElseThrow(() -> PayExceptionUtils.newClientExceptionWithDevMsg(ErrorRspCodeEnum.SIGN_CONTRACT_ASSIGN_CHANNEL_ERROR, validationChannel));
    }

    private ContractValidationResp buildValidationResult(ValidationResult result) {
        ValidationResultStatus validStatus = ValidationResultEnum.SUCCESS.equals(result.getStatus())
                ? ValidationResultStatus.SUCCESS
                : ValidationResultStatus.FAILED;

        ValidationCodeEnum code = ValidationCodeEnum.NORMAL;
        if (ValidationResultStatus.FAILED == validStatus) {
            ValidationCodeEnum codeEnum = ValidationCodeEnum.getEnumByCode(result.getCode());
            if (codeEnum != null) {
                code = codeEnum;
            } else {
                code = ValidationCodeEnum.VALID_ERROR;
            }
        }

        return ContractValidationResp.builder()
                .sendVCode(true)
                .status(validStatus)
                .code(code.toString())
                .message(result.getMessage())
                .hbCode(result.getHbCode())
                .thirdPartyMessage(result.getThirdPartyMessage())
                .transSerial(result.getTransSerialNo())
                .build();
    }

    /**
     * 读订单表数据
     *
     * @param form
     * @return
     */
    protected boolean hasRecentSuccessValidationResultV2(CardValidationRequestForm form) {
        final Integer interval = paymentConfigs.getCardValidationSuccessIntervalInHours();
        if (interval == null) {
            return false;
        }

        final PaymentTransExample example = new PaymentTransExample();
        final PaymentTransExample.Criteria criteria = example.createCriteria();
        // 四要素（三要素）相同且成功
        final CardTypeEnum cardType = form.getCardType();
        criteria.andUidEqualTo(form.getUid())
                .andCertificateNoEqualTo(form.getCertificateNo())
                .andCertificateTypeEqualTo(form.getCertificateType().toString())
                .andNameEqualTo(form.getName())
                .andCardTypeEqualTo(cardType.toString())
                .andCardNoEqualTo(form.getCardNo())
                .andTransTypeEqualTo(TransType.VALIDATION_CARD.toString())
                .andResultEqualTo(TransResultStatus.SUCCESS.toString())
                .andCreatedAtGreaterThanOrEqualTo(DateUtil.addAndSubtractHour(-interval));
        if (cardType == CardTypeEnum.DEBIT) {
            // cannot be null because of validation
            criteria.andMobileEqualTo(form.getMobile());
        }

        return paymentTransMapper.countByExample(example) > 0;
    }

    private static void validateDebitCardWithMobile(CardValidationRequestForm form) {
        if (form.getCardType() == CardTypeEnum.DEBIT && StringUtils.isBlank(form.getMobile())) {
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_ERROR_CODE,
                    ErrorResponseConstants.VALIDATION_MOBILE_EMPTY_MESSAGE);
        }
    }

    /**
     * 选择验卡渠道
     *
     * @param uid
     * @param cardInfo
     * @param form
     * @return
     */
    private ChannelRouterResultBo choseValidationChannelV2(String uid, CardBinBo cardInfo, CardValidationRequestForm form) {

        return choseValidationChannelV2ByBizFlow(uid, cardInfo, form);
    }

    private List<ValidationChannel> getValidationChannels(CardBinBo cardInfo, CardValidationRequestForm form, String channelStr) {
        List<ValidationChannel> channelList = new ArrayList<>();
        String[] channels = channelStr.split(",");
        for (String str : channels) {
            // 只保留合法的渠道代码
            try {
                channelList.add(ValidationChannel.valueOf(str));
            } catch (Exception e) {
                log.warn("存在非法的验卡渠道代码 -> 验卡：{}", str);
            }
        }
        //删除超出验卡次数限制的验证渠道
        List<ValidationChannel> removeList = new ArrayList<>();
        for (ValidationChannel validationChannel : channelList) {
            if (exceedValidateChannelLimitV2(form, validationChannel)) {
                PAY_LOG.info("信用卡:" + form.getCardNo() + "超出" + validationChannel + "渠道验卡次数限制，从渠道List中删除该渠道");
                removeList.add(validationChannel);
            }
        }
        for (ValidationChannel validationChannel : removeList) {
            channelList.remove(validationChannel);
            if (channelList.size() == 0) {
                if (CardTypeEnum.CREDIT.toString().equals(cardInfo.getCardType())) {
                    throw new CjjClientException(ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_CODE,
                            ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_CREDIT_MESSAGE);
                }
                if (CardTypeEnum.DEBIT.toString().equals(cardInfo.getCardType())) {
                    throw new CjjClientException(ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_CODE,
                            ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_DEBIT_MESSAGE);
                }
                throw new CjjClientException(ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_CODE,
                        ErrorResponseConstants.VALIDATION_EXCEED_LIMIT_MESSAGE);
            }
        }
        return channelList;
    }

    private ChannelRouterResultBo choseValidationChannelV2ByBizFlow(String uid, CardBinBo cardInfo, CardValidationRequestForm form) {
        ChannelRouterResultBo channelRouterResultBo = new ChannelRouterResultBo();
        // 调用bizflow -> 蚁盾，获取验卡渠道路由
        String channelStr;
        try {
            ValidationCardChannelRouterInput input = new ValidationCardChannelRouterInput();
            input.setUid(uid);
            input.setBankName(cardInfo.getBankName());
            input.setBankCardType(form.getCardType().name());
            ValidationCardChannelRouterOutput output = decisionServiceFactory.getValidationCardRouterDecisionService().execute(input);
            // 可用渠道
            channelStr = output.getAvailableChannels();
            // 正常无匹配渠道
            if (StringUtils.isEmpty(output.getAvailableChannels())) {
                if (Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.NOT_FOUND_CHANNEL.getCode())
                        || Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.INVALID_PARAM.getCode())) {
                    ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getBankCardAuth();
                    channelStr = defaultConfig.getSpecials().getOrDefault(cardInfo.getBankName(), defaultConfig.getDefaultChannels());
                    PAY_LOG.info(String.format("用户【%s】无法获取任何一个符合要求的验卡渠道，但可以使用默认配置：%s，原因：%s", form.getUid(), channelStr, output.getDecisionMessage()));
                } else {
                    PAY_LOG.info(String.format("无法获取任何一个符合要求的验卡渠道：%s，原因：%s", form.getUid(), output.getDecisionMessage()));
                    return ChannelRouterResultBo.empty();
                }
            }
            // 解析并填充渠道费用信息
            channelRouterResultBo.setChannelCostMap(channelRouterResultBo.parseAndGetChannelCostMap(output.getChannelCostInfo()));

        } catch (Exception e) {
            ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getBankCardAuth();
            channelStr = defaultConfig.getSpecials().getOrDefault(cardInfo.getBankName(), defaultConfig.getDefaultChannels());
            PAY_LOG.warn(e, String.format("用户【%s】使用规则流方式选择验卡渠道失败，降级默认配置渠道路由:%s", form.getUid(), channelStr));
        }

        List<ValidationChannel> channelList = getValidationChannels(cardInfo, form, channelStr);
        channelRouterResultBo.setChannelsList(channelList.stream().map(c -> c.name()).collect(Collectors.toList()));
        return channelRouterResultBo;
    }

    /**
     * 选择协议验卡渠道
     *
     * @param bo
     * @return
     */
    public ChannelRouterResultBo chooseContractValidationChannel(GetContractValidationChannelBo bo) {
        Optional<ValidationChannel> assignChannel = assignContractChannel(bo.getAssignChannel());
        if (assignChannel.isPresent()) {
            // 上游指定签约渠道

            ChannelRouterResultBo channelRouterResultBo = new ChannelRouterResultBo();
            if (bo.isFilterSuccessChannel()) {
                List<ValidationChannel> validationChannels =
                        filterValidationSuccessChannel(Lists.newArrayList(assignChannel.get()), bo.getContractSignSuccessChannels());
                channelRouterResultBo.setChannelsList(validationChannels.stream().map(ValidationChannel::name).collect(Collectors.toList()));

                if (CollectionUtils.isEmpty(validationChannels)
                        && !StringUtils.isBlank(bo.getMobile())) {
                    if (configSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE, bo.getUid())) {
                        // 根据手机号是否一致判断是否需要重新签约
                        ChannelRouterResultBo channelRouterResultBo4Mobile = chooseContractValidationChannel4Mobile(bo);
                        channelRouterResultBo.setChannelsList(channelRouterResultBo4Mobile.getChannelsList());
                        logger.info("chooseContractValidationChannel assignChannel channelsList={}, uid={}", channelRouterResultBo.getChannelsList(), bo.getUid());
                    }
                }

            } else {
                channelRouterResultBo.setChannelsList(Lists.newArrayList(assignChannel.get().name()));
            }
            return channelRouterResultBo;
        }

        // 使用规则流方式选择协议签约渠道
        ChannelRouterResultBo channelRouterResultBo = chooseContractValidationChannelByBizflow(bo);

        if (channelRouterResultBo == null
                || CollectionUtils.isEmpty(channelRouterResultBo.getChannelsList())) {

            // 策略返回渠道为空，根据手机号是否一致判断是否需要重新签约
            if (!StringUtils.isBlank(bo.getMobile()) && StringUtils.isNotBlank(bo.getUid())) {
                if (configSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRTACT_REPEAT_CHANGE_MOBILE, bo.getUid())) {
                    channelRouterResultBo = chooseContractValidationChannel4Mobile(bo);
                    logger.info("chooseContractValidationChannel bizflow channelsList={}, uid={}", channelRouterResultBo.getChannelsList(), bo.getUid());
                }
            }
        }

        return channelRouterResultBo;
    }

    /**
     * 银行卡变更手机号支持重复签约
     * 从历史签约渠道中选取最近签约成功过手机号不一致的渠道进行签约
     *
     * @param bo
     * @return
     */
    private ChannelRouterResultBo chooseContractValidationChannel4Mobile(GetContractValidationChannelBo bo) {

        // 根据卡号查询签约成功记录
        List<SignContractInfoBo> signContractSuccessList = signContractService.listUidCardNoStatus(bo.getUid(), Lists.newArrayList(bo.getCardNo()), TransResultStatus.SUCCESS);
        if (CollectionUtils.isEmpty(signContractSuccessList)) {
            return ChannelRouterResultBo.empty();
        }

        // 过滤手机号不一致签约记录
        List<SignContractInfoBo> signContractSuccessNoEqualsMobileList = signContractSuccessList.stream()
                .filter(signContractInfoBo -> !StringUtils.equals(signContractInfoBo.getMobile(), bo.getMobile()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(signContractSuccessNoEqualsMobileList)) {
            return ChannelRouterResultBo.empty();
        }

        // 只保留 biz_code_config 中启用的渠道（biz_code=CCREPAY, channel_biz_type=CONTRACT_CERTIFICATION, enabled=1）
        List<BizCodeConfig> enabledConfigs = bizCodeService.listEnabled4BizCodeBizType("CCREPAY", BizTypeEnum.CONTRACT_CERTIFICATION);
        Map<String, String> flagChannelMap = paymentConfigs.getFlagChannelMap();
        Set<String> enabledContractChannels = enabledConfigs.stream()
                .map(config -> flagChannelMap.get(config.getPayChannel().name() + "_1"))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        signContractSuccessNoEqualsMobileList = signContractSuccessNoEqualsMobileList.stream()
                .filter(signContractInfoBo -> enabledContractChannels.contains(signContractInfoBo.getSignContractChannelEnum().name()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(signContractSuccessNoEqualsMobileList)) {
            return ChannelRouterResultBo.empty();
        }

        // signContractSuccessNoEqualsMobileList to channelRouterResultBo 并倒叙排列
        ChannelRouterResultBo channelRouterResultBo = new ChannelRouterResultBo();
        List<String> channelsList = signContractSuccessNoEqualsMobileList.stream()
                .sorted(Comparator.comparing(SignContractInfoBo::getCreatedAt).reversed())
                .map(signContractInfoBo -> signContractInfoBo.getSignContractChannelEnum().name())
                .distinct()
                .collect(Collectors.toList());
        channelRouterResultBo.setChannelsList(channelsList);
        return channelRouterResultBo;
    }

    /**
     * 调用bizflow -> 蚁盾，获取支付渠道路由
     *
     * @param bo
     * @return
     */
    private ChannelRouterResultBo chooseContractValidationChannelByBizflow(GetContractValidationChannelBo bo) {
        ChannelRouterResultBo channelRouterResultBo = new ChannelRouterResultBo();
        String channelStr = "";
        boolean isDegrade = false;
        try {
            ContractSignChannelRouterInput input = new ContractSignChannelRouterInput();
            input.setUid(bo.getUid());
            input.setBankName(bo.getBankName());
            input.setBankCardType(bo.getCardType());
            input.setContractSignSuccessChannelList("");
            input.setSignContractScene(bo.getSignContractScene());
            input.setPrioritySignChannelList(bo.getPrioritySignChannelList());
            input.setLoanLifeToken(bo.getLoanLifeToken());
            input.setAmount(bo.getAmount());
            input.setChannel(bo.getChannel());
            input.setSignContractSuccessInfoList(bo.getSignContractSuccessInfoList());

            // 过滤已经成功签约的渠道
            if (bo.isFilterSuccessChannel()) {
                Set<ValidationChannel> contractSignSuccessChannels = bo.getContractSignSuccessChannels();
                if (CollectionUtils.isNotEmpty(contractSignSuccessChannels)) {
                    input.setContractSignSuccessChannelList(StringUtils.join(contractSignSuccessChannels, ","));
                }
            }

            ContractSignChannelRouterOutput output = decisionServiceFactory.getContractSignChannelRouterDecisionService().execute(input);
            // 可用渠道
            channelStr = output.getAvailableChannels();
            // 正常无匹配渠道
            if (StringUtils.isBlank(output.getAvailableChannels())) {
                if (Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.NOT_FOUND_CHANNEL.getCode())
                        || Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.INVALID_PARAM.getCode())) {
                    isDegrade = true;
                    ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getContractSign();
                    channelStr = defaultConfig.getSpecials().getOrDefault(bo.getBankName(), defaultConfig.getDefaultChannels());
                    PAY_LOG.info(String.format("用户【%s】无法获取任何一个符合要求的协议签约渠道，但可以使用兜底配置：%s , 原因：%s", bo.getUid(), channelStr, output.getDecisionMessage()));
                } else {
                    // 可重复签约渠道
                    String repeatSignContractChannel = paymentConfigs.getSignContractConfig().getRepeatSignContractChannel();
                    if (DecisionResultEnum.ACCEPT.name().equalsIgnoreCase(output.getDecisionResult())
                            && !StringUtils.isBlank(repeatSignContractChannel)) {
                        // 策略执行成功，无可用渠道列表
                        if (!CollectionUtils.isEmpty(bo.getContractSignSuccessChannels())
                                && bo.isFilterSuccessChannel()
                                && bo.isSuccessChannelRepeatSignContract()) {
                            // 所有渠道均已签约成功，支持指定渠道重新签约
                            // 可重复签约渠道
                            channelStr = repeatSignContractChannel;
                        }
                    } else {
                        PAY_LOG.info(String.format("无法获取任何一个符合要求的协议签约渠道：%s , 原因：%s", bo.getUid(), output.getDecisionMessage()));
                        return ChannelRouterResultBo.empty();
                    }
                }
            }
            // 解析并填充渠道费用信息
            channelRouterResultBo.setChannelCostMap(channelRouterResultBo.parseAndGetChannelCostMap(output.getChannelCostInfo()));

        } catch (Exception e) {
            isDegrade = true;
            ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getContractSign();
            channelStr = defaultConfig.getSpecials().getOrDefault(bo.getBankName(), defaultConfig.getDefaultChannels());
            PAY_LOG.warn(e, String.format("用户【%s】使用规则流方式选择协议签约渠道失败，降级默认配置渠道路由:%s", bo.getUid(), channelStr));
        }

        // 判断返回的渠道代码是否合法，不合法的移除
        List<String> list = new ArrayList<>();
        String[] channelArrays = channelStr.split(",");
        for (String channel : channelArrays) {
            try {
                ValidationChannel.valueOf(channel);
                list.add(channel);
            } catch (Exception e) {
                log.warn("存在非法的渠道代码 -> 协议签约：{}", channel);
            }
        }
        if (list.isEmpty()) {
            log.warn("协议签约没有可用的渠道：{}", bo.getUid());
            return ChannelRouterResultBo.empty();
        }
        channelRouterResultBo.setChannelsList(list);

        // 如果是降级后，需要重新过滤成功签约的渠道
        if (isDegrade && bo.isFilterSuccessChannel()) {
            List<ValidationChannel> validationChannels =
                    filterValidationSuccessChannel(list.stream().map(ValidationChannel::valueOf).collect(Collectors.toList()), bo.getContractSignSuccessChannels());
            channelRouterResultBo.setChannelsList(validationChannels.stream().map(ValidationChannel::name).collect(Collectors.toList()));
        }
        return channelRouterResultBo;
    }

    private boolean exceedValidateChannelLimitV2(CardValidationRequestForm form, ValidationChannel channel) {
        if (null != paymentConfigs.getCardValidationCount()) {
            if (null != paymentConfigs.getCardValidationCount().get(channel.toString())) {
                Map<String, Object> cardValidationMap = paymentConfigs.getCardValidationCount().get(channel.toString());
                try {
                    // 查trans_log表
                    TransLogExample example = new TransLogExample();
                    example.createCriteria()
                            .andTransTypeEqualTo(TransType.VALIDATION_CARD.toString())
                            .andCardNoEqualTo(form.getCardNo())
                            .andCreatedAtBetween(getCardValidationTime(cardValidationMap), DateUtil.getNow())
                            .andThirdPartyChannelEqualTo(channel.toString())
                            .andResultNotEqualTo(TransResultStatus.SUCCESS.toString());
                    List<TransLog> validations = transLogMapper.selectByExample(example);
                    Integer validLogCount = 0;
                    String thirdPartyResultMessage = cardValidationMap.get("thirdPartyResultMessage").toString();
                    for (TransLog transLog : validations) {
                        if (!StringUtil.isNullOrEmpty(transLog.getThirdPartyResult())) {
                            String message = JSON.parseObject(transLog.getThirdPartyResult()).get(thirdPartyResultMessage).toString();
                            if (validateMessage(message, cardValidationMap)) {
                                validLogCount++;
                                if (validLogCount >= Integer.parseInt(cardValidationMap.get("count").toString())) {
                                    return true;
                                }
                            }
                        }
                    }
                } catch (Exception e) {
                    return false;
                }
            }
        }
        return false;
    }

    private Date getCardValidationTime(Map<String, Object> cardValidationMap) {
        Map<String, Integer> cardValidationTimeMap = (Map<String, Integer>) cardValidationMap.get("cardValidationTime");
        return DateUtil.getSpecifiedDate(0 - cardValidationTimeMap.get("date"), 0 - cardValidationTimeMap.get("hour"),
                0 - cardValidationTimeMap.get("minute"), 0 - cardValidationTimeMap.get("second"));
    }

    private boolean validateMessage(String message, Map<String, Object> cardValidationMap) {
        List<String> messageEnumStrings = (List<String>) cardValidationMap.get("message");
        return messageEnumStrings.contains(message);
    }

    private IValidattion queryValidationService(ValidationChannel channel) {
        return (IValidattion) applicationContext.getBean(channel.getImplName());
    }

    public boolean needChange(String channel) {
        Map<String, Integer> switchs = paymentConfigs.getChannelChangeSwitchs();
        if (switchs != null) {
            Integer channelSwitch = switchs.get(channel);
            return 1 == channelSwitch;
        }
        return false;
    }

    /**
     * 代扣前置
     */
    public Object preUserPay(UserPayForm form) {
        JSONObject result = new JSONObject();

        CardBinBo cardInfo;
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.GET_CARD_BIN_VALIDATE_CARD_LENGTH_SWITCH, form.getBizSerial())) {
            // 获取 card_bin 校验卡长度
            cardInfo = bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), true, false);
        } else {
            cardInfo = bankInfoService.getCardInfo(form.getCardNo(), form.getCardType(), false, false);
        }

        Integer repayAmount = form.getAmount();
        long splitAmount = bankNameConfigService.splitDeductAmount(cardInfo.getBankName()).orElse(0L);
        if (splitAmount < repayAmount) {
            result.put("code", "none");
            result.put("amount", splitAmount);
            return result;
        }

        ChannelRouterResultBo channelRouterResultBo = chosePayChannelV2(form.getUid(), cardInfo, form, form.getBizCode());
        List<ThirdPartyChannel> channels = channelRouterResultBo.getThirdPartyChannelList();

        if (CollectionUtils.isEmpty(channels)) {
            PAY_LOG.warn(null, LogPayLoad.of(ErrorRspCodeEnum.THIRD_PARTY_CHANNEL_NOT_FOUND.getMsg(), form), form.getUid());
            result.put("code", "none");
            return result;
        }

        result.put("code", "have");
        result.put("channels", channels);
        return result;
    }

    /**
     * 分账代扣前置
     */
    public Boolean preLedgerUserPay(UserPayForm form) {

        // 卡信息
        String cardNo = form.getCardNo();
        CardTypeEnum cardType = form.getCardType();

        CardBinBo cardInfo;
        if (configSmartFunctions.isSwitchOn(FunSwitchCode.GET_CARD_BIN_VALIDATE_CARD_LENGTH_SWITCH, form.getBizSerial())) {
            // 获取 card_bin 校验卡长度
            cardInfo = bankInfoService.getCardInfo(cardNo, cardType, true, false);
        } else {
            cardInfo = bankInfoService.getCardInfo(cardNo, cardType, false, false);
        }

        // 选取渠道
        ChannelRouterResultBo channelRouterResultBo = chosePayChannelV2(form.getUid(), cardInfo, form, form.getBizCode());
        List<ThirdPartyChannel> channels = channelRouterResultBo.getThirdPartyChannelList();

        if (CollectionUtils.isNotEmpty(channels)) {
            return CollectionUtils.isNotEmpty(calcShareThirdPartyChannelsV2(form, channels));
        }
        return false;
    }

    private String channelsToString(List<ThirdPartyChannel> channels) {
        if (channels == null || channels.size() == 0) {
            return "";
        }
        StringBuilder s = new StringBuilder();
        for (ThirdPartyChannel channel : channels) {
            s.append(channel.toString()).append("|");
        }
        return s.toString();
    }

    /**
     * 判断是否需要分账，若需要则返回分账支持渠道
     */
    private List<ThirdPartyChannel> refreshThirdPartyChannelsForShare(UserPayForm form, List<ThirdPartyChannel> channels) {
        if (CollectionUtil.isNotEmpty(form.getShareAmounts())
                || CollectionUtil.isNotEmpty(form.getMulShareInfos())
                && CollectionUtil.isNotEmpty(channels)) {
            // 老的三方分账 或 多方分账
            return calcShareThirdPartyChannelsV2(form, channels);
        }
        return channels;
    }

    private List<ThirdPartyChannel> calcShareThirdPartyChannelsV2(UserPayForm form, List<ThirdPartyChannel> channels) {
        List<ThirdPartyChannel> ledgerChannels = Lists.newArrayList();
        for (ThirdPartyChannel channel : channels) {
            Optional<Pair<PayChannelEnum, BizTypeEnum>> pairOptional = payConfigFunctions.parseChannelForUserPay(channel);
            if (!pairOptional.isPresent()) {
                continue;
            }
            Pair<PayChannelEnum, BizTypeEnum> pair = pairOptional.get();
            List<MulShareInfo> mulShareInfos = payConfigGather.shareMerchantInfos(
                    form.getBizCode(), pair.getLeft(), pair.getRight());
            if (CollectionUtils.isNotEmpty(mulShareInfos)) {
                ledgerChannels.add(channel);
            }
        }
        return ledgerChannels;
    }

    /**
     * 选择代扣支付渠道
     */
    private ChannelRouterResultBo chosePayChannelV2(String uid, CardBinBo bankInfo, UserPayForm form, String bizCode) {
        PAY_LOG.info("路由选择代扣支付渠道「准备参数」：bankInfo：" + JSON.toJSONString(bankInfo) + " ,form:" + JSON.toJSONString(form) + " ,bizCode:" + bizCode, uid);
        //根据决策流查询符合的渠道
        Map<String, Object> map = new HashMap<>(16);
        map.put("amount", form.getAmount());
        map.put("bankName", bankInfo.getBankName());
        map.put("uid", uid);
        map.put("bizCode", bizCode);
        ChannelRouterResultBo channelRouterResultBo = calcChannelList(form, uid, map, bankInfo);
        List<String> channelList = channelRouterResultBo.getChannelsList();
        bizCodeSupportChannel(bizCode, channelList, Lists.newArrayList());
        PAY_LOG.info("代扣决策路由选择渠道「渠道支持配置筛选结果」，map:" + JSON.toJSONString(map) + ",channelStr:" + JSON.toJSONString(channelList), uid);
        if (CollectionUtils.isEmpty(channelRouterResultBo.getChannelsList())) {
            return ChannelRouterResultBo.empty();
        }
        List<String> unused = new ArrayList<>();
        for (String channel : channelList) {
            ThirdPartyChannelService channelService = queryService(ThirdPartyChannel.valueOf(channel));
            if (!channelService.isSupportV2(form)) {
                unused.add(channel);
            }
        }
        channelList.removeAll(unused);
        if (CollectionUtils.isEmpty(channelList)) {
            PAY_LOG.warn(null, "多次尝试代扣无可用渠道「渠道筛选最终结果」，map:" + JSON.toJSONString(map), uid);
            return ChannelRouterResultBo.empty();
        }
        PAY_LOG.info("代扣渠道选择结果「渠道筛选最终结果」 ：" +
                JSON.toJSONString(channelRouterResultBo.getChannelsList()), uid);
        return channelRouterResultBo;
    }

    /**
     * 根据bizcode看是否支持该渠道
     */
    private void bizCodeSupportChannel(String bizCode, List<String> channelList, List<String> unused) {
        if (CollectionUtils.isEmpty(channelList)) {
            return;
        }
        List<String> channelListNew = Lists.newArrayList();
        List<String> channelListSupported = supportChannelList(bizCode);
        for (String channel : channelList) {
            if (channelListSupported.contains(channel)) {
                channelListNew.add(channel);
            } else {
                unused.add(channel);
            }
        }
        channelList.clear();
        channelList.addAll(channelListNew);
        if (!unused.isEmpty()) {
            channelList.removeAll(unused);
        }
    }

    private ChannelRouterResultBo calcChannelList(UserPayForm form, String uid, Map<String, Object> map, CardBinBo bankInfo) {

        String channelStr = "";
        // 使用规则流方式选择支付渠道
        return calcChannelListByBizFlow(form, uid, map, bankInfo);
    }

    /**
     * 调用bizflow -> 蚁盾，获取支付渠道路由
     *
     * @param form
     * @param uid
     * @param map
     * @param bankInfo
     * @return
     */
    private ChannelRouterResultBo calcChannelListByBizFlow(UserPayForm form, String uid, Map<String, Object> map, CardBinBo bankInfo) {
        ChannelRouterResultBo bo = new ChannelRouterResultBo();
        String channelStr = "";
        try {
            PayChannelRouterInput input = new PayChannelRouterInput();
            input.setUid(uid);
            input.setBankName(bankInfo.getBankName());
            input.setBankCardType(form.getCardType().name());
            input.setPayAmount(Objects.isNull(form.getAmount()) ? -1 : form.getAmount() / 100D);
            input.setBizCode(form.getBizCode());
            PayChannelRouterOutput output = decisionServiceFactory.getPayChannelRouterDecisionService().execute(input);
            // 可用渠道
            channelStr = output.getAvailableChannels();
            // 正常无匹配渠道
            if (StringUtils.isEmpty(output.getAvailableChannels())) {
                if (Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.NOT_FOUND_CHANNEL.getCode())
                        || Objects.equals(output.getDecisionCode(), ChannelRouterDecisionCodeEnum.INVALID_PARAM.getCode())) {
                    ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getPay();
                    channelStr = defaultConfig.getSpecials().getOrDefault(bankInfo.getBankName(), defaultConfig.getDefaultChannels());
                    PAY_LOG.info(String.format("用户【%s-%s】无法获取任何一个符合要求的支付渠道，但可以使用兜底配置：%s , 原因：%s",
                            form.getBizSerial(), uid, channelStr, output.getDecisionMessage()));
                } else {
                    PAY_LOG.info(String.format("用户【%s-%s】无法获取任何一个符合要求的支付渠道，原因：%s", form.getBizSerial(), uid, output.getDecisionMessage()));
                    return ChannelRouterResultBo.empty();
                }
            }
            // 解析并填充渠道费用信息
            bo.setChannelCostMap(bo.parseAndGetChannelCostMap(output.getChannelCostInfo()));

        } catch (Exception e) {
            ChannelRouterConfig.DefaultConfig defaultConfig = paymentConfigs.getChannelRouterConfig().getPay();
            channelStr = defaultConfig.getSpecials().getOrDefault(bankInfo.getBankName(), defaultConfig.getDefaultChannels());
            PAY_LOG.warn(e, String.format("用户【%s-%s】使用规则流方式选择支付渠道失败，降级默认配置渠道路由：%s", form.getBizSerial(), uid, channelStr));
        }

        List<String> list = new ArrayList<>();
        // 判断返回的渠道代码是否合法，不合法的移除
        String[] channelArrays = channelStr.split(",");
        for (String channel : channelArrays) {
            try {
                ThirdPartyChannel.valueOf(channel);
                list.add(channel);
            } catch (Exception e) {
                log.warn("存在非法的渠道代码 -> 支付：{}", channel);
            }
        }
        if (list.isEmpty()) {
            log.warn("支付没有可用的渠道：{}", form.getUid());
            return ChannelRouterResultBo.empty();
        }
        bo.setChannelsList(list);
        return bo;
    }

    private ThirdPartyChannelService queryService(ThirdPartyChannel channel) {
        return (ThirdPartyChannelService) applicationContext.getBean(channel.getImplName());
    }

    /**
     * 验卡参数检查
     *
     * @param form
     */
    private void checkCardForm(CardValidationRequestForm form) {
        form.setCertificateType(CertificateType.ID_CARD);
        validationUid(form.getUid());

        validateDebitCardWithMobile(form);
    }

    private void validationUid(String uid) {
        if (uid.startsWith(JXD_UID_PREFIX)) {
            logger.error("不支持jxd用户的普通验卡.uid:{}", uid);
            throw new CjjClientException(ErrorResponseConstants.VALID_CARD_UID_ILLEGAL_CODE,
                    ErrorResponseConstants.VALID_CARD_UID_ILLEGAL_MSG, "uid:" + uid);
        }
    }

    private ChannelRouterResultBo getValidationChannels(CardBinBo cardInfo,
                                                        String assignChannel,
                                                        Set<ValidationChannel> contractSignSuccessChannels,
                                                        CardValidationRequestForm form,
                                                        List<SignContractInfoBo> signContractSuccessList) {

        GetContractValidationChannelBo bo = GetContractValidationChannelBo.builder()
                .uid(form.getUid())
                .cardNo(form.getCardNo())
                .bankName(cardInfo.getBankName())
                .cardType(cardInfo.getCardType())
                .assignChannel(assignChannel)
                .isFilterSuccessChannel(true)
                .contractSignSuccessChannels(contractSignSuccessChannels)
                .mobile(form.getMobile())
                .successChannelRepeatSignContract(true)
                .signContractScene(form.getSignContractScene())
                .prioritySignChannelList(form.getPrioritySignChannelList())
                .loanLifeToken(form.getLoanLifeToken())
                .amount(form.getAmount())
                .channel(form.getChannel())
                .build();

        List<GetContractValidationChannelBo.SignContractSuccessInfo> signContractSuccessInfoList= GetContractValidationChannelBo.buildChannelBoSignContractInfo(signContractSuccessList);
        bo.setSignContractSuccessInfoList(signContractSuccessInfoList);
        return chooseContractValidationChannel(bo);
    }

    private ContractValidationResp getContractValidationRespV2(CardValidationRequestForm form, List<ValidationChannel> channelList,
                                                               ChannelRouterResultBo channelRouterResultBo) {
        if (CollectionUtil.isEmpty(channelList)) {
            return ContractValidationResp.builder()
                    .sendVCode(false)
                    .status(ValidationResultStatus.FAILED)
                    .code(ValidationCodeEnum.NOT_SUPPORT.toString())
                    .hbCode(ValidationCodeEnum.NOT_SUPPORT.getCode())
                    .message(ErrorResponseConstants.VALIDATION_NO_CHANNEL_MESSAGE)
                    .build();
        }

        // 协议签约轮询机制
        return getContractValidationRespV2WithPolling(form, channelList, channelRouterResultBo);
    }

    /**
     * 协议签约V2 - 轮训
     *
     * @param form
     * @param channelList
     * @param channelRouterResultBo
     * @return
     */
    private ContractValidationResp getContractValidationRespV2WithPolling(CardValidationRequestForm form, List<ValidationChannel> channelList,
                                                                          ChannelRouterResultBo channelRouterResultBo) {
        // 初始化订单表
        String paymentTransSerialNo = validationSequenceService.getValidationSerialNo();
        form.setPaymentTransSerial(paymentTransSerialNo);
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(paymentTransSerialNo);
        paymentTransBo.setBizSerial(IDUtils.genUUID());
        paymentTransBo.setUid(form.getUid());
        paymentTransBo.setName(form.getName());
        paymentTransBo.setMobile(form.getMobile());
        paymentTransBo.setCertificateType(form.getCertificateType().toString());
        paymentTransBo.setCertificateNo(form.getCertificateNo());
        CardTypeEnum cardType = form.getCardType();
        paymentTransBo.setCardType(cardType.toString());
        String cardNo = form.getCardNo();
        paymentTransBo.setCardNo(form.getCardNo());
        paymentTransBo.setBizCode(form.getBizCode());
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        paymentTransBo.setChannelList(StringUtils.join(channelList, "|"));
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        if (!StringUtils.isBlank(form.getLoanLifeToken())) {
            extend.setLoanLifeToken(form.getLoanLifeToken());
        }
        // 保存实名认证日志
        if (CardTypeEnum.DEBIT.equals(cardType)) {
            extend.setDebitCardNo(cardNo);
            extend.setDebitCardName(queryBankName(cardNo, cardType));
        } else {
            extend.setCreditCardNo(cardNo);
            extend.setCreditCardName(queryBankName(cardNo, cardType));
        }
        paymentTransRepository.insert(paymentTransBo, TransType.SIGN_CONTRACT, AsyncFlag.SYNC);

        IValidattion contractValidChannel = null;
        ValidationResult result = null;
        int retry = 0;
        for (ValidationChannel validationChannel : channelList) {
            contractValidChannel = validationFactory.getValidationChannel(validationChannel, null);
            // 设置当前渠道费用
            form.setChannelCost(channelRouterResultBo.getChannelCostMap().get(validationChannel.name()));
            // 预签约
            result = contractValidChannel.preValidationCardV2(form);

            // 提前退出轮训条件
            // 1. 达到最大轮训次数
            if (++retry >= paymentConfigs.getChannelPollingConfig().getContractSign().getMaxRetry()) {
                break;
            }
            // 2. 协议签约成功
            if (ValidationResultEnum.SUCCESS.equals(result.getStatus())) {
                break;
            }
            // 3. 失败且参数验证失败
            if (ValidationResultEnum.FAILED.equals(result.getStatus()) &&
                    Objects.equals(result.getCode(), ValidationCodeEnum.TIME_OUT.getCode())) {
                break;
            }

            // 4.遇到不支持重试的结果码，不需要继续轮询
            if (configSmartFunctions.isSwitchOn(FunSwitchCode.CHANNEL_POLLING_RESP_CODE_LIMIT_SWITCH, form.getUid())) {
                if (notSupportContinuePolling(paymentConfigs.getChannelPollingConfig()
                        .getContractSign().getNotSupportRetryResultCodeMap().get(validationChannel.name()), result)) {
                    break;
                }
            }
        }

        // 更新协议签约交易订单最终的状态
        PaymentTrans updatePaymentTransInfo = new PaymentTrans();
        updatePaymentTransInfo.setOrderNo(paymentTransSerialNo);
        // 转换后payment自身code
        updatePaymentTransInfo.setHbCode(result.getHbCode());
        if (ValidationResultEnum.FAILED.equals(result.getStatus())) {
            // 发码失败则交易直接失败
            updatePaymentTransInfo.setResult(TransResultStatus.FAILED.toString());
        } else if (ValidationResultEnum.SUCCESS.equals(result.getStatus())) {
            // 发码成功
            updatePaymentTransInfo.setResult(TransResultStatus.INIT.toString());
        } else {
            updatePaymentTransInfo.setResult(result.getStatus().toString());
        }
        paymentTransMapper.updateByPrimaryKeySelective(updatePaymentTransInfo);

        // 返回结果
        return buildValidationResult(result);
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        this.applicationContext = applicationContext;
    }


    /**
     * 更新数据库
     * @param orderNoList 流水号列表
     * @param uid 用户标识
     */
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = "transactionManager")
    public void refreshValidationTrans(List<String> orderNoList, String uid) {
        paymentTransMapper.batchUpdUidByOrderNo(orderNoList, uid);
        transLogMapper.batchUpdUidByTransSerial(orderNoList, uid);
        // 保存改造点 5 无uid数据进行数据同步
        for (String orderNo : orderNoList) {
            PaymentTransInfo paymentTransInfo = new PaymentTransInfo();
            paymentTransInfo.setOrderNo(orderNo);
            signContractRepository.insertOrUpdateContract(paymentTransInfo, Boolean.TRUE);
        }
    }
}
