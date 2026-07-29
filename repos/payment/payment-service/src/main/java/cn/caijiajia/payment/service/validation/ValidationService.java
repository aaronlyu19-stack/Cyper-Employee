package cn.caijiajia.payment.service.validation;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.payment.client.feign.CardDelegator;
import cn.caijiajia.payment.client.wrapper.card.CardInfo;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.CardTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.ValidationChannel;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.NeedValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.common.req.QueryChannelContractStatusReq;
import cn.caijiajia.payment.common.req.RefreshValidationReq;
import cn.caijiajia.payment.common.req.ShareSignContractReq;
import cn.caijiajia.payment.common.req.ShareSignContractResponse;
import cn.caijiajia.payment.common.req.ValidationReq;
import cn.caijiajia.payment.common.resp.ContractValidationResp;
import cn.caijiajia.payment.common.resp.NeedValidationCardResp;
import cn.caijiajia.payment.common.resp.QueryChannelContractStatusResp;
import cn.caijiajia.payment.common.resp.RefreshValidationResp;
import cn.caijiajia.payment.common.resp.ValidationResultResp;
import cn.caijiajia.payment.domain.bo.common.card.CardBinBo;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindInput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractFindOnput;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoBo;
import cn.caijiajia.payment.domain.bo.signcontract.SignContractInfoOutput;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.domain.bo.validation.GetContractValidationChannelBo;
import cn.caijiajia.payment.domain.bo.validation.ValidationLogForm;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.payment.domain.dto.PaymentTransDo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.dto.converter.PaymentContractInfoMapping;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.signcontract.ISignContractRepository;
import cn.caijiajia.payment.repository.master.PaymentContractInfoMapper;
import cn.caijiajia.payment.service.common.HbCodeConvertService;
import cn.caijiajia.payment.service.common.card.BankInfoService;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import cn.caijiajia.payment.service.common.sequence.PaymentSequenceService;
import cn.caijiajia.payment.service.signcontract.ISignContractService;
import cn.caijiajia.payment.util.CollectionUtil;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.StringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Collections2;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author gogogo
 */
@Slf4j
@Service
public class ValidationService {

    private static final PayLog PAY_LOG = PayLog.of(log);

    @Autowired
    private ChannelService channelService;

    @Autowired
    private VerifyCardReqService verifyCardReqService;

    @Autowired
    private BankInfoService bankInfoService;

    @Autowired
    private IPaymentTransRepository paymentTransRepository;

    @Autowired
    private PaymentSequenceService paymentSequenceService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private HbCodeConvertService hbCodeConvertService;

    @Autowired
    private ISignContractService signContractService;

    @Autowired
    private CardDelegator cardDelegator;

    @Autowired
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Autowired
    private ISignContractRepository signContractRepository;

    @Autowired
    private ThreadPoolTaskExecutor emptyReadExecutor;
    /**
     * 和hb签约
     */
    private static final String SIGN_HB = "hb";

    /**
     * 验卡bizCode
     */
    private static final String SIGN_BIZ_CODE = "CCREPAY";

    /**
     * 协议号共享message
     */
    private static final String SHARE_SIGN_MESSAGE = "协议号共享";

    /**
     * 分隔符
     */
    private static final String SEPARATE_FLAG = "_";

    public void validate(CardValidationRequestForm form) {
        channelService.validateCardV2(form);
    }

    /**
     * 判断传入的列表信息是否需要协议
     */
    public List<NeedValidationCardResp> checkNeedContractValidCard(String uid, List<NeedValidationCardReq> reqs) {
        if (CollectionUtils.isEmpty(reqs)) {
            return Lists.newArrayList();
        }
        List<String> cardNos = Lists.newArrayList(Collections2.transform(reqs, NeedValidationCardReq::getCardNo));

        final Map<String, Set<ValidationChannel>> cardPaymentTransSignSuccessChannels = paymentTransRepository.getCardSignSuccessChannelList(uid, cardNos);
        return getNeedValidationCardResps(uid, reqs, cardPaymentTransSignSuccessChannels);
    }

    /**
     * 判断传入的列表信息是否需要协议
     */
    public QueryChannelContractStatusResp queryChannelContractStatus(QueryChannelContractStatusReq req) {

        // 查询签约结果记录表，获取已经签约成功的渠道，key: cardNo value:签约成功的渠道
        String cardNo = req.getCardNo();

        Set<ValidationChannel> cardSignSuccessChannelSet = new HashSet<>();
        List<SignContractInfoBo> signContractSuccessList;
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID, req.getUid())) {
            signContractSuccessList = signContractService.listHbLastUidCardNoSuccess(req.getUid(), cardNo);
            if (CollectionUtil.isNotEmpty(signContractSuccessList)) {
                cardSignSuccessChannelSet = signContractSuccessList.stream().map(SignContractInfoBo::getSignContractChannelEnum).collect(Collectors.toSet());
            }
        } else {
            signContractSuccessList = null;
            Map<String, Set<ValidationChannel>> cardSignSuccessChannels = paymentTransRepository.getCardSignSuccessChannelList(req.getUid(), Lists.newArrayList(cardNo));
            cardSignSuccessChannelSet = MapUtils.isEmpty(cardSignSuccessChannels) ? new HashSet<>() : cardSignSuccessChannels.getOrDefault(cardNo, new HashSet<>());
        }

        return getChannelContractStatus(req.getUid(), req, cardSignSuccessChannelSet, signContractSuccessList);
    }

    private QueryChannelContractStatusResp getChannelContractStatus(String uid, QueryChannelContractStatusReq req, Set<ValidationChannel> cardSuccessChannels, List<SignContractInfoBo> signContractSuccessList) {

        CardBinBo cardInfo = bankInfoService.getCardInfo(req.getCardNo(), CardTypeEnum.DEBIT, false, false);

        if (cardInfo == null) {
            log.warn("Get channel contractStatus card info is null cardNo={}, cardType={}", req.getCardNo(), CardTypeEnum.DEBIT);
            throw new CjjClientException(ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_CODE, ErrorResponseConstants.VALIDATION_CARDINFO_ERROR_MESSAGE);
        }
        // 渠道路由可路由出的所有渠道
        GetContractValidationChannelBo bo = GetContractValidationChannelBo.builder()
                .uid(uid).cardNo(req.getCardNo())
                .cardType(cardInfo.getCardType())
                .bankName(cardInfo.getBankName())
                .assignChannel(null)
                .contractSignSuccessChannels(cardSuccessChannels)
                .isFilterSuccessChannel(false)
                .build();
        List<GetContractValidationChannelBo.SignContractSuccessInfo> signContractSuccessInfoList = GetContractValidationChannelBo.buildChannelBoSignContractInfo(signContractSuccessList);
        bo.setSignContractSuccessInfoList(signContractSuccessInfoList);
        List<ValidationChannel> routerSignContractChannels = channelService.chooseContractValidationChannel(bo).getValidationChannelList();
        log.info("Get channel contractStatus router sign channels={}", JSONObject.toJSONString(routerSignContractChannels));

        // 渠道及对应状态
        List<QueryChannelContractStatusResp.ChannelSignContractStatus> channelSignContractStatusList = Lists.newArrayList();
        if (CollectionUtils.isEmpty(routerSignContractChannels)) {

            // 渠道路由未路由出渠道
            return QueryChannelContractStatusResp.builder()
                    .channelSignContractStatusList(channelSignContractStatusList)
                    .build();
        }

        Map<ValidationChannel, List<SignContractInfoBo>> signContractInfoMap = Maps.newHashMap();
        if (!CollectionUtils.isEmpty(signContractSuccessList)) {
            signContractInfoMap = signContractSuccessList.stream()
                    .collect(Collectors.groupingBy(SignContractInfoBo::getSignContractChannelEnum));
        }
        for (ValidationChannel channel : routerSignContractChannels) {

            boolean validationStatus = false;
            if (cardSuccessChannels.contains(channel)) {
                validationStatus = true;

                if (signSuccessNeedReSign(signContractInfoMap, channel, uid)) {
                    validationStatus = false;
                }
            }

            QueryChannelContractStatusResp.ChannelSignContractStatus channelSignContractStatus = QueryChannelContractStatusResp.ChannelSignContractStatus.builder()
                    .channel(channel.name())
                    .status(validationStatus)
                    .build();
            channelSignContractStatusList.add(channelSignContractStatus);
        }

        return QueryChannelContractStatusResp.builder()
                .channelSignContractStatusList(channelSignContractStatusList)
                .build();
    }

    /**
     * 协议成功是否需要重新签约
     *
     * @param signContractInfoMap 历史成功签约记录
     * @param channel 签约渠道
     * @param uid 用户id
     * @return true：需要重新签约，false：不需要重新签约
     */
    private boolean signSuccessNeedReSign(Map<ValidationChannel, List<SignContractInfoBo>> signContractInfoMap, ValidationChannel channel, String uid) {
        if (paymentConfigSmartFunctions.isSwitchOn(FunSwitchCode.SIGN_CONTRACT_SEARCH_SUCCESS_SIGN_CONTRACT_GRAY_UID, uid)) {
            if (MapUtils.isNotEmpty(signContractInfoMap)) {
                List<SignContractInfoBo> signContractInfoBoList = signContractInfoMap.get(channel);
                SignContractInfoBo successSignContractInfoBo = CollectionUtil.isNotEmpty(signContractInfoBoList) ? signContractInfoBoList.get(0) : null;
                if (successSignContractInfoBo != null
                        && successSignContractInfoBo.getNeedReSignFlag()) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<NeedValidationCardResp> getNeedValidationCardResps(String uid, List<NeedValidationCardReq> reqs,
                                                                    Map<String, Set<ValidationChannel>> cardSignSuccessChannels) {
        List<NeedValidationCardResp> respList = Lists.newArrayList();
        for (NeedValidationCardReq req : reqs) {
            GetContractValidationChannelBo bo = GetContractValidationChannelBo.builder()
                    .uid(uid)
                    .cardNo(req.getCardNo())
                    .mobile(req.getMobile())
                    .cardType(req.getCardType())
                    .bankName(req.getBankName())
                    .assignChannel(req.getValidationChannel())
                    .contractSignSuccessChannels(cardSignSuccessChannels.get(req.getCardNo()))
                    .isFilterSuccessChannel(true)
                    .build();

            // 签约渠道选取
            List<ValidationChannel> channelList = channelService.chooseContractValidationChannel(bo).getValidationChannelList();

            String channel = null;
            boolean needValidCard = false;
            if (CollectionUtils.isNotEmpty(channelList)) {
                needValidCard = true;
                channel = channelList.get(0).name();
            }
            NeedValidationCardResp resp = NeedValidationCardResp.builder()
                    .uid(uid)
                    .channel(channel)
                    .cardNo(req.getCardNo())
                    .needValidCard(needValidCard)
                    .build();
            respList.add(resp);
        }
        return respList;
    }

    public ContractValidationResp preValidationCardV2(PreValidationCardReq req) {
        CardValidationRequestForm form = verifyCardReqService.buildForPreContractCardVerify(req);

        return channelService.preContractValidateCardPayTransV2(form, req.getValidationChannel());
    }


    public ContractValidationResp doValidationCard(DoValidationCardReq req) {
        CardValidationRequestForm form = verifyCardReqService.buildForResumeContractCardVerify(req);

        return channelService.doContractValidateCardV2(form);
    }

    public ValidationResultResp validateNotExceptionV2(ValidationReq req) {
        try {
            CardValidationRequestForm form = new CardValidationRequestForm();
            BeanUtils.copyProperties(req, form);
            form.setCardType(CardTypeEnum.valueOf(req.getCardType()));
            if (StringUtils.isBlank(req.getCertificateType())) {
                req.setCertificateType(CertificateType.ID_CARD.toString());
            }
            form.setCertificateType(CertificateType.valueOf(req.getCertificateType()));

            ValidationResult validationResult = channelService.validateCardV2CG(form);

            return buildValidationCardResult(validationResult);
        } catch (Exception e) {

            PAY_LOG.error(e, LogPayLoad.of("验卡失败异常", req));
            return buildExceptionValidationCardResult(e.getMessage(), ValidationResultStatus.FAILED);
        }
    }

    /**
     * 构建验卡结果
     *
     * @param validationResult
     * @return
     */
    private ValidationResultResp buildValidationCardResult(ValidationResult validationResult) {
        ValidationResultResp resultResp = new ValidationResultResp();

        String thirdPartyMessage = validationResult.getThirdPartyMessage();
        ValidationResultStatus status;
        if (ValidationResultEnum.SUCCESS.equals(validationResult.getStatus())) {
            status = ValidationResultStatus.SUCCESS;
        } else {
            status = ValidationResultStatus.FAILED;
        }
        resultResp.setStatus(status);
        resultResp.setThirdPartyMessage(thirdPartyMessage);
        resultResp.setHbCode(validationResult.getHbCode());

        return resultResp;
    }

    /**
     * 构建异常情况验卡结果
     *
     * @param exceptionMessage
     * @param status
     * @return
     */
    private ValidationResultResp buildExceptionValidationCardResult(String exceptionMessage, ValidationResultStatus status) {
        ValidationResultResp resultResp = new ValidationResultResp();

        resultResp.setStatus(status);
        resultResp.setMessage(exceptionMessage);
        Integer hbCode = hbCodeConvertService.getHBCodeByRespMessage(ValidationResultEnum.valueOf(status.name()), exceptionMessage, TransType.VALIDATION_CARD.name());
        resultResp.setHbCode(hbCode);
        resultResp.setThirdPartyMessage(exceptionMessage);

        return resultResp;
    }

    public Object validateSuperNetCardBin(String cardNo, CardTypeEnum cardType) {
        CardBinBo selectCardBin = bankInfoService.getCardBinFromChinaPay(cardNo, cardType, false);
        if (selectCardBin == null || StringUtils.isEmpty(selectCardBin.getSuperNetBankCode())
                || StringUtils.isEmpty(selectCardBin.getSuperNetBankNo())) {
            log.warn(ErrorResponseConstants.CARD_NO_INVALID_MESSAGE + cardNo);
            throw new CjjClientException(ErrorResponseConstants.CARD_NO_INVALID_CODE,
                    ErrorResponseConstants.CARD_NO_INVALID_MESSAGE);
        }
        return selectCardBin;
    }

    public String getMobile(ValidationLogForm validationLogForm) {
        String mobile = "";
        CardInfo cardInfo = cardDelegator.getCardInfo(validationLogForm.getCardNo(), validationLogForm.getUid());
        if (null != cardInfo) {
            if (StringUtils.isNotBlank(cardInfo.getMobile())) {
                mobile = cardInfo.getMobile();
            }
        }
        if (StringUtil.isNullOrEmpty(mobile)) {
            mobile = queryByDBV2(validationLogForm.getUid(), validationLogForm.getCardNo());
        }
        return mobile;
    }

    public ShareSignContractResponse batchSaveShareSignContract(ShareSignContractReq shareSignContractReq) {

        // 过滤掉不支持共享的渠道
        List<ShareSignContractReq.SignContractInfo> supportContractNo = shareSignContractReq.getSignContractInfos().stream()
                .filter(signContractInfo -> !paymentConfigs.getNotSupportContractNoChannel().contains(signContractInfo.getThirdPartyChannel().name()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(supportContractNo)) {
            log.error("No share sign num shareSignContractReq={}, no supportChannel={}", JSONObject.toJSONString(shareSignContractReq), paymentConfigs.getNotSupportContractNoChannel());
            return ShareSignContractResponse.builder()
                    .result(TransResultStatus.SUCCESS.name())
                    .build();
        }
        shareSignContractReq.setSignContractInfos(supportContractNo);

        // 订单表
        ShareSignContractReq orderShareSignContractReq = new ShareSignContractReq();
        BeanUtils.copyProperties(shareSignContractReq, orderShareSignContractReq);
        ShareSignContractResponse shareSignContractResponse = batchSaveShareSignContractPaymentTrans(orderShareSignContractReq);

        return shareSignContractResponse;
    }

    /**
     * 订单表
     *
     * @param shareSignContractReq
     */
    public ShareSignContractResponse batchSaveShareSignContractPaymentTrans(ShareSignContractReq shareSignContractReq) {
        // 1.过滤出在hb已经签约成功过的记录，以及同资方已经共享过的签约记录
        filterSuccessSignV2(shareSignContractReq);
        if (CollectionUtils.isEmpty(shareSignContractReq.getSignContractInfos())) {
            return ShareSignContractResponse.builder()
                    .result(TransResultStatus.SUCCESS.name())
                    .build();
        }

        // 2.构建签约记录bo
        List<PaymentTransDo> paymentTransDos = assemblePaymentTransDos(shareSignContractReq);
        if (CollectionUtils.isEmpty(paymentTransDos)) {
            return ShareSignContractResponse.builder()
                    .result(TransResultStatus.SUCCESS.name())
                    .build();
        }

        // 3.1.新增签约记录
        List<PaymentTransDo> insertPayment = paymentTransDos.stream()
                .filter(paymentTransDo ->
                        StringUtils.isBlank(paymentTransDo.getOrderNo())
                        && !StringUtils.isBlank(paymentTransDo.getExtend().getSignContractNoLog().getContractNo()))
                .map(paymentTransDo -> {
                    paymentTransDo.setOrderNo(paymentSequenceService.getPaymentTransSerialNo());
                    return paymentTransDo;
                })
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(insertPayment)) {
            // 订单表
            paymentTransRepository.batchInsert(insertPayment);
        }

        // 3.2.更新协议号
        List<PaymentTransDo> updatePayment = paymentTransDos.stream()
                .filter(paymentTransDo ->
                        !StringUtils.isBlank(paymentTransDo.getOrderNo())
                        && !StringUtils.isBlank(paymentTransDo.getExtend().getSignContractNoLog().getContractNo()))
                .collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(updatePayment)) {
            // 订单表
            updatePayment.stream()
                    .forEach(paymentTransDo -> {
                        Optional<PaymentTransInfo> dbPaymentTransOpt = paymentTransRepository.getByOrderNo(paymentTransDo.getOrderNo());
                        if (dbPaymentTransOpt.isPresent()) {
                            PaymentTransInfo dbPaymentTransInfo = dbPaymentTransOpt.get();
                            PaymentTransInfo.Extend dbExtend = dbPaymentTransInfo.fetchExtend();
                            PaymentTransInfo.SignContractNoLog dbSignContractNoLog = dbExtend.getSignContractNoLog();

                            PaymentTransInfo.Extend reqExtend = paymentTransDo.fetchExtend();
                            PaymentTransInfo.SignContractNoLog reqSignContractNoLog = reqExtend.getSignContractNoLog();
                            // 更新协议号
                            dbSignContractNoLog.setContractNo(reqSignContractNoLog.getContractNo());

                            PaymentTransInfo record = PaymentTransInfo.builder()
                                    .orderNo(paymentTransDo.getOrderNo())
                                    .extend(dbExtend)
                                    .build();
                            paymentTransRepository.updateByPrimaryKeySelective(record);
                        }
                    });

        }

        return buildBatchSaveShareSignContractPaymentTransResult(paymentTransDos);
    }


    private ShareSignContractResponse buildBatchSaveShareSignContractPaymentTransResult(List<PaymentTransDo> paymentTransDos) {
        List<ShareSignContractResponse.SignContractInfo> signContractInfoList = paymentTransDos.stream()
                .map(paymentTransDo -> {
                    ShareSignContractResponse.SignContractInfo signContractInfo = new ShareSignContractResponse.SignContractInfo();
                    signContractInfo.setCardNo(paymentTransDo.getCardNo());
                    signContractInfo.setThirdPartyChannel(paymentTransDo.getThirdPartyChannel());
                    signContractInfo.setResult(paymentTransDo.getResult());
                    signContractInfo.setThirdPartyMessage(paymentTransDo.getThirdPartyMessage());
                    return signContractInfo;
                })
                .collect(Collectors.toList());

        // 存在协议签约共享失败交易
        boolean existFailed = signContractInfoList.stream()
                .anyMatch(paymentTrans -> !TransResultStatus.SUCCESS.name().equals(paymentTrans.getResult()));

        return ShareSignContractResponse.builder()
                .signContractInfoList(signContractInfoList)
                .result(existFailed ? TransResultStatus.FAILED.name() : TransResultStatus.SUCCESS.name())
                .build();
    }

    /**
     * 订单表，过滤掉签约成功的签约记录
     *
     * @param shareSignContractReq
     */
    public void filterSuccessSignV2(ShareSignContractReq shareSignContractReq) {
        List<String> cardNos = Lists.newArrayList(Collections2.transform(shareSignContractReq.getSignContractInfos(), ShareSignContractReq.SignContractInfo::getCardNo));

        // 所有签约成功的记录
        List<PaymentTransInfo> allSuccessContractNos = paymentTransRepository.getCardSignSuccessChannelList(cardNos);
        if (CollectionUtils.isEmpty(allSuccessContractNos)) {
            return;
        }

        // 构建key:thirdPartyChannel_shareFund,value:contractNo_orderNo
        Map<String, String> signCardFund = Maps.newHashMap();
        for (PaymentTransInfo sign : allSuccessContractNos) {
            PaymentTransInfo.Extend extend = sign.fetchExtend();
            PaymentTransInfo.SignContractNoLog signContractNoLog = extend.getSignContractNoLog();

            String shareFund;
            if (StringUtils.isBlank(signContractNoLog.getShareFund())) {
                shareFund = SIGN_HB;
            } else {
                shareFund = signContractNoLog.getShareFund();
            }

            String keyVal = StringUtils.join(sign.getThirdPartyChannel(), SEPARATE_FLAG, shareFund);
            String valueVal = StringUtils.join(signContractNoLog.getContractNo(), SEPARATE_FLAG, sign.getOrderNo());

            signCardFund.put(keyVal, valueVal);
        }

        // 过滤掉已经和hb签约及资方共享过的成功记录
        List<ShareSignContractReq.SignContractInfo> reqSignInfo = shareSignContractReq.getSignContractInfos().stream()
                .filter(req -> {
                    // 该渠道是否已和hb有成功的签约记录
                    String signChannelFund = StringUtils.join(req.getThirdPartyChannel().name(), SEPARATE_FLAG, SIGN_HB);
                    if (signCardFund.keySet().contains(signChannelFund)) {
                        return false;
                    }

                    signChannelFund = StringUtils.join(req.getThirdPartyChannel().name(), SEPARATE_FLAG, shareSignContractReq.getShareFund());
                    if (!signCardFund.keySet().contains(signChannelFund)) {
                        // 新增
                        return true;
                    }

                    if (StringUtils.isBlank(signCardFund.get(signChannelFund))) {
                        // 数据异常
                    }

                    if (!StringUtils.equals(StringUtils.substringBefore(signCardFund.get(signChannelFund), SEPARATE_FLAG), req.getContractNo())) {
                        // 更新, 协议号不一致
                        req.setUpdateOrderNo(StringUtils.substringAfter(signCardFund.get(signChannelFund), SEPARATE_FLAG));
                        return true;
                    } else {
                        // 幂等
                        return false;
                    }
                })
                .collect(Collectors.toList());

        shareSignContractReq.setSignContractInfos(reqSignInfo);
    }

    /**
     * 转换成订单表中签约记录
     *
     * @param shareSignContractReq
     * @return
     */
    private List<PaymentTransDo> assemblePaymentTransDos(ShareSignContractReq shareSignContractReq) {
        List<ShareSignContractReq.SignContractInfo> signContractInfos = shareSignContractReq.getSignContractInfos();
        return signContractInfos.stream()
                .map(signContractInfo -> assemblePaymentTransDos(shareSignContractReq, signContractInfo))
                .collect(Collectors.toList());
    }

    private PaymentTransDo assemblePaymentTransDos(ShareSignContractReq shareSignContractReq, ShareSignContractReq.SignContractInfo signContractInfo) {
        TransResultStatus signContractResult = TransResultStatus.SUCCESS;
        String thirdPartyMessage = SHARE_SIGN_MESSAGE;
        String contractNo = signContractInfo.getContractNo();
        String thirdPartyCode = null;

        // 是否命中京东协议支付配置灰度开关
        boolean matchedJDPayGrayscale = paymentConfigs.getInterfaceSwitchGrayscaleConfig()
                .matchGrayscaleInput(shareSignContractReq.getUid(), signContractInfo.getThirdPartyChannel().name());

        if (signContractInfo.isNeedCheckContractNo() && !matchedJDPayGrayscale) {
            // 从支付机构检查协议号是否正确
            SignContractFindInput signContractFindInput = buildSignContractFindInput(shareSignContractReq, signContractInfo);
            SignContractFindOnput signContractFindOnput = signContractService.find(signContractFindInput);
            if (signContractFindOnput != null
                    && !StringUtils.isBlank(signContractFindOnput.getContractNo())) {
                contractNo = signContractFindOnput.getContractNo();
            } else {
                signContractResult = TransResultStatus.FAILED;
                thirdPartyMessage = signContractFindOnput.getThirdPartyMessage();
                thirdPartyCode = signContractFindOnput.getThirdPartyCode();
                contractNo = null;
            }
        }
        PaymentTransInfo paymentTransInfo = PaymentTransDo.builder()
                .bizCode(SIGN_BIZ_CODE)
                .result(signContractResult.name())
                .uid(shareSignContractReq.getUid())
                .name(shareSignContractReq.getName())
                .cardNo(signContractInfo.getCardNo())
                .cardType(signContractInfo.getCardType().name())
                .mobile(shareSignContractReq.getMobile())
                .certificateNo(shareSignContractReq.getCertificateNo())
                .thirdPartyChannel(signContractInfo.getThirdPartyChannel().name())
                .thirdPartyMessage(thirdPartyMessage)
                .thirdPartyMerchDay(new Date())
                .transType(TransType.SIGN_CONTRACT.name())
                .build();
        if (!StringUtils.isBlank(signContractInfo.getMerchId())) {
            paymentTransInfo.setThirdPartyMerchId(signContractInfo.getMerchId());
        }
        if (!StringUtils.isBlank(thirdPartyCode)) {
            paymentTransInfo.setThirdPartyCode(thirdPartyCode);
        }
        if (StringUtils.isBlank(shareSignContractReq.getCertificateType())) {
            paymentTransInfo.setCertificateType(CertificateType.ID_CARD.name());
        } else {
            paymentTransInfo.setCertificateType(shareSignContractReq.getCertificateType());
        }
        PaymentTransInfo.Extend extend = paymentTransInfo.fetchExtend();
        if (CardTypeEnum.CREDIT.equals(signContractInfo.getCardType())) {
            extend.setCreditCardNo(signContractInfo.getCardNo());
            extend.setCreditCardName(signContractInfo.getBankName());
        } else {
            extend.setDebitCardNo(signContractInfo.getCardNo());
            extend.setDebitCardName(signContractInfo.getBankName());
        }

        PaymentTransInfo.SignContractNoLog paymentTransSign = new PaymentTransInfo.SignContractNoLog();
        paymentTransSign.setChannelFlag((byte) 1);
        paymentTransSign.setContractNo(contractNo);
        paymentTransSign.setPreStatus(signContractResult.name());
        paymentTransSign.setShareFund(shareSignContractReq.getShareFund());
        extend.setSignContractNoLog(paymentTransSign);
        paymentTransInfo.setExtend(extend);

        PaymentTransDo paymentTransDo = modelMapper.map(paymentTransInfo, PaymentTransDo.class);
        paymentTransDo.setFinishAt(new Date());

        if (!StringUtils.isBlank(signContractInfo.getUpdateOrderNo())) {
            // 需要更新协议号
            paymentTransDo.setOrderNo(signContractInfo.getUpdateOrderNo());
        }

        return paymentTransDo;
    }

    private String queryByDBV2(String uid, String bankCardNo) {

        Optional<PaymentTransInfo> validationLog = paymentTransRepository.getValidationLog(uid, bankCardNo, null, TransResultStatus.SUCCESS);

        if (!validationLog.isPresent()) {
            return null;
        }

        return validationLog.get().getMobile();
    }

    private SignContractFindInput buildSignContractFindInput(ShareSignContractReq shareSignContractReq, ShareSignContractReq.SignContractInfo signContractInfo) {
        SignContractFindInput signContractFindInput = new SignContractFindInput();

        signContractFindInput.setMerchId(signContractInfo.getMerchId());
        signContractFindInput.setCardNo(signContractInfo.getCardNo());
        signContractFindInput.setName(shareSignContractReq.getName());
        signContractFindInput.setMobile(shareSignContractReq.getMobile());
        signContractFindInput.setCertificateNo(shareSignContractReq.getCertificateNo());
        signContractFindInput.setThirdPartyChannel(ThirdPartyChannel.valueOf(signContractInfo.getThirdPartyChannel().name()));

        return signContractFindInput;
    }

    /**
     * 更新绑卡信息
     * @param refreshValidationReq 请求对象
     * @return 更新结果
     */
    public RefreshValidationResp refreshValidationTrans(RefreshValidationReq refreshValidationReq) {
        //发码记录
        List<PaymentTransInfo> paymentTransSigns= paymentTransRepository.listTransTypeOrderNoList(refreshValidationReq.getOrderNoList(), TransType.SIGN_CONTRACT);
        //未查到到记录
        if(CollectionUtils.isEmpty(paymentTransSigns)){
            return RefreshValidationResp.builder()
                    .status(ValidationResultStatus.FAILED.name())
                    .code(ErrorResponseConstants.INVALID_TRANS_SERIAL_CODE)
                    .message(ErrorResponseConstants.INVALID_TRANS_SERIAL_MESSAGE)
                    .build();
        }
        List<String> bizSerialList = paymentTransSigns.stream().filter(item -> StringUtils.isNotBlank(item.getBizSerial())).map(PaymentTransInfo::getBizSerial).distinct().collect(Collectors.toList());
        if(CollectionUtils.isEmpty(bizSerialList)){
            return RefreshValidationResp.builder()
                    .status(ValidationResultStatus.FAILED.name())
                    .code(ErrorResponseConstants.INVALID_TRANS_SERIAL_CODE)
                    .message(ErrorResponseConstants.INVALID_TRANS_SERIAL_MESSAGE)
                    .build();
        }
        //验码记录
        List<PaymentTransInfo> paymentTransVals = paymentTransRepository.listTransTypeBizSerialList(bizSerialList, TransType.VALIDATION_CARD);
        if(CollectionUtils.isNotEmpty(paymentTransVals)){
            paymentTransSigns.addAll(paymentTransVals);
        }

        List<String> orderNoList = paymentTransSigns.stream().map(PaymentTransInfo::getOrderNo).distinct().collect(Collectors.toList());
        try {
            //更新数据库
            channelService.refreshValidationTrans(orderNoList,refreshValidationReq.getUid());
            return RefreshValidationResp.builder()
                    .status(ValidationResultStatus.SUCCESS.name())
                    .message(ValidationResultStatus.SUCCESS.getMessage())
                    .build();
        }catch (Exception e){
            log.warn("更新数据库异常:{}",e.getMessage());
            return RefreshValidationResp.builder()
                    .status(ValidationResultStatus.FAILED.name())
                    .code(ErrorResponseConstants.SYSTEM_ERROR_CODE)
                    .message(ErrorResponseConstants.SYSTEM_ERROR_MESSAGE)
                    .build();
        }


    }

}
