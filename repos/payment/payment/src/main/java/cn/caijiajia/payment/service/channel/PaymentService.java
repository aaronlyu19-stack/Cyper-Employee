/*
  Caijiajia confidential
  <p>
  Copyright (C) 2015 Shanghai Shuhe Co., Ltd. All rights reserved.
  <p>
  No parts of this file may be reproduced or transmitted in any form or by any means,
  electronic, mechanical, photocopying, recording, or otherwise, without prior written
  permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.payment.service.channel;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.client.feign.paygw.IMerchPayPayGwClient;
import cn.caijiajia.payment.client.feign.paygw.impl.MerchPayPayGwClientImpl;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwRequest;
import cn.caijiajia.payment.client.wrapper.paygw.MerchPayQueryAccountBalanceGwResponse;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.configuration.entity.switchkey.FunSwitchCode;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.*;
import cn.caijiajia.payment.common.constant.inner.AsyncFlag;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorResponseConstants;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.CertificateType;
import cn.caijiajia.payment.common.enums.MerchPayRealChannelStepEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.MulShareInfo;
import cn.caijiajia.payment.common.req.RefundReq;
import cn.caijiajia.payment.common.req.UserPayReq;
import cn.caijiajia.payment.common.req.WechatTransferReq;
import cn.caijiajia.payment.common.resp.MerchInfoResp;
import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.domain.bo.common.TransLogInfo;
import cn.caijiajia.payment.domain.bo.common.decision.output.PayChannelRouterOutput;
import cn.caijiajia.payment.domain.bo.common.form.UserPayForm;
import cn.caijiajia.payment.domain.bo.common.proxy.DynamicViewTrackingCommonInput;
import cn.caijiajia.payment.domain.bo.merchpay.*;
import cn.caijiajia.payment.domain.bo.userpay.TransResult;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitBo;
import cn.caijiajia.payment.domain.bo.userpay.UserPaySubmitResultBo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.domain.dto.TransShareLogInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.PaymentTrans;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.dto.TransLog;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPaymentTransRepository;
import cn.caijiajia.payment.repository.manager.master.impl.PaymentTransRepositoryImpl;
import cn.caijiajia.payment.repository.master.TransLogMapper;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.channel.ChannelService;
import cn.caijiajia.payment.service.common.factory.DecisionServiceFactory;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.merchpay.IMerchPayService;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import cn.caijiajia.payment.service.userpay.IUserPayService;
import cn.caijiajia.payment.service.validation.verifycard.service.VerifyCardCommonAssemble;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.PayPropertyValidator;
import cn.caijiajia.payment.util.PayUtils;
import cn.caijiajia.payment.util.StringUtil;
import cn.caijiajia.redis.client.DistributedLock;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.redisson.RedissonRedLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum.API_USER_PAY_REQUEST_OLD_SHARE_AND_NEW_SHARE_ALL_EXIST;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_AMOUNT_COUNT_MORE_REPAY_AMOUNT;
import static cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_INFO_DIFF_DB_SHARE_INFO;

/**
 * @author roderickwang
 */
@Slf4j
@Service
public class PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

    private static final PayLog PAY_LOG = PayLog.of(logger);
    @Autowired
    private TransLogMapper transLogMapper;

    @Autowired
    private ChannelService channelService;

    @Autowired
    private PayPropertyValidator validator;

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private PaymentConfigSmartFunctions configSmartFunctions;

    @Autowired
    private IUserPayService userPayServiceImpl;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Autowired
    private MulEntityDataShardingTableService mulEntityDataShardingTableService;


    /**
     * 代扣
     *
     * @param form
     * @return
     */
    public TransResult userPay(UserPayForm form) {
        if (!StringUtils.isBlank(form.getRepayLifeToken())) {
            DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                    .uid(form.getUid())
                    .tranceId(form.getRepayLifeToken())
                    .build();
            dynamicViewTrackingProxy.userPayApply(dynamicViewTrackingCommonInput);
        }

        if (handOverAsyncUserPay(form)) {
            // 异步还款
            return doAsyncUserPayPrepareV2(form);
        }

        // 同步还款
        return doUserPayV2(form);
    }

    private boolean handOverAsyncUserPay(UserPayForm form) {
        return form.getMinDeductAmount() != null;
    }

    private void checkUserPayForm(UserPayForm form) {
        if (form.getMinDeductAmount() != null && CollectionUtils.size(form.getShareAmounts()) != 0) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_MIN_AND_SHARE_AMOUNT);
        }
        if (form.getAmount() == null || form.getAmount() <= 0) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_AMOUNT_NOT_FOUND);
        }
        if (form.getMinDeductAmount() != null) {
            if (form.getMinDeductAmount() <= 0 || form.getMinDeductAmount() > form.getAmount()) {
                throw ExceptionUtils.newClientException(ErrorRspCodeEnum.KUAIQIAN_REQUEST_NON_FULL_PAYOUT_AMOUNT_EXCEPTION);
            }
        }

        if (configSmartFunctions.isSwitchOn(FunSwitchCode.USER_PAY_CHECK_SHARE_AMOUNT)) {
            if (!CollectionUtils.isEmpty(form.getShareAmounts())) {
                // 老的三方分账金额校验
                Integer shareAmtSum = form.getShareAmounts().stream().reduce(Integer::sum).orElse(0);
                if (shareAmtSum > form.getAmount()) {
                    throw ExceptionUtils.newClientException(API_USER_PAY_REQUEST_SHARE_AMOUNT_COUNT_MORE_REPAY_AMOUNT);
                }
            }
        }

        // 当前bizCode支持的所有分账商户号对应的业务类型
        QueryBizCodeConfigReq bizCodeConfigReq = QueryBizCodeConfigReq.builder()
                .bizCode(form.getBizCode())
                .bizTypeEnums(Lists.newArrayList(BizTypeEnum.WITHHOLD, BizTypeEnum.CONTRACT_WITHHOLD))
                .enable(true)
                .build();
        List<BizCodeConfig> bizCodeConfigs = bizCodeRepository.queryBizCodeConfigList(bizCodeConfigReq);

        // 多方分账参数校验
        this.checkMulShareInfo(form, bizCodeConfigs);
    }

    /**
     * 分账商户信息校验
     * 校验条件:
     * 多方分账，分账类型 和 分账金额 不能为null
     * 非足额代扣 和 分账不能同时存在 老的校验逻辑
     * 老的三方分账 和 四方分账不能同时存在
     * 分账总金额 <= 总金额(amount)
     * 分账商户数量 及 业务类型 要和当前bizCode在页面上配置的一致
     *
     * @param form
     * @return
     */
    private void checkMulShareInfo(UserPayForm form, List<BizCodeConfig> bizCodeConfigs) {
        if (CollectionUtils.isEmpty(form.getMulShareInfos())) {
            return;
        }

        boolean illegalShareInfo = form.getMulShareInfos().stream()
                .anyMatch(shareInfo -> (StringUtils.isBlank(shareInfo.getShareCode())
                        || ShareCodeEnum.valueOf(shareInfo.getShareCode()) == null
                        || shareInfo.getShareAmount() == null
                        || shareInfo.getShareAmount() < 0)
                );
        if (illegalShareInfo) {
            // 多方分账，分账类型 或者 分账金额 不能为null
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_SHARE_BIZ_TYPE_OR_SHARE_AMOUNT_IS_NULL);
        }

        if (form.getMinDeductAmount() != null) {
            // 非足额代扣 和 分账不能同时存在 老的校验逻辑
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.API_USER_PAY_REQUEST_MIN_AND_SHARE_AMOUNT);
        }

        if (!CollectionUtils.isEmpty(form.getShareAmounts())) {
            // 老的三方分账 和 四方分账不能同时存在
            throw ExceptionUtils.newClientException(API_USER_PAY_REQUEST_OLD_SHARE_AND_NEW_SHARE_ALL_EXIST);
        }

        int allShareAmount = form.getMulShareInfos().stream()
                .mapToInt(MulShareInfo::getShareAmount)
                .sum();
        if (allShareAmount > form.getAmount()) {
            // 分账总金额 <= 总金额(amount)
            throw ExceptionUtils.newClientException(API_USER_PAY_REQUEST_SHARE_AMOUNT_COUNT_MORE_REPAY_AMOUNT);
        }

        List<String> supportBizType = bizCodeConfigs.stream()
                .map(BizCodeConfig::fetchShareMerchInfos)
                .map(shareMerchInfos -> {
                    List<MulShareInfo> mulShareInfos = shareMerchInfos.getMulShareInfos();
                    if (!CollectionUtils.isEmpty(mulShareInfos)) {
                        // 过滤掉分账方 HB

                        List<MulShareInfo> shareInfoList = mulShareInfos.stream()
                                .filter(mulShareInfo -> !ShareCodeEnum.HB.name().equals(mulShareInfo.getShareCode()))
                                .collect(Collectors.toList());
                        shareMerchInfos.setMulShareInfos(shareInfoList);
                    }
                    return shareMerchInfos;
                })
                .filter(shareMerchInfos -> !CollectionUtils.isEmpty(shareMerchInfos.getMulShareInfos())
                        && shareMerchInfos.getMulShareInfos().size() == form.getMulShareInfos().size())
                .flatMap(shareMerchInfos -> shareMerchInfos.getMulShareInfos().stream()
                        .map(MulShareInfo::getShareCode))
                .distinct()
                .collect(Collectors.toList());
        // db中bizCode支持的分账商户号业务类型 和 form中分账商户号类型 的差异
        HashSet<String> supportBizTypeSet = Sets.newHashSet(supportBizType);
        Set<String> formShareBizType = form.getMulShareInfos().stream()
                .map(MulShareInfo::getShareCode)
                .collect(Collectors.toSet());
        Sets.SetView<String> diffBizTypes = Sets.difference(supportBizTypeSet, formShareBizType);
        if (supportBizType.size() != form.getMulShareInfos().size()
                || diffBizTypes.size() > 0) {
            // 分账商户数量 及 业务类型 要和当前bizCode在页面上配置的一致
            throw ExceptionUtils.newClientException(API_USER_PAY_REQUEST_SHARE_INFO_DIFF_DB_SHARE_INFO);
        }

    }

    /**
     * 询问是否有渠道能扣满足该笔扣款
     *
     * @param form
     * @return
     */
    public Object preUserPay(UserPayForm form) {
        if (form.getAmount() == null || form.getAmount() <= 0) {
            throw ExceptionUtils.newClientException(ErrorRspCodeEnum.PAY_AMOUNT_NOT_FOUND);
        }

        return channelService.preUserPay(form);
    }

    /**
     * 询问是否有分账渠道能满足该笔扣款
     */
    public Boolean preLedgerUserPay(UserPayReq userPayReq) {
        UserPayForm form = new UserPayForm();
        BeanUtils.copyProperties(userPayReq, form);
        processUserPayForm(userPayReq, form);

        return channelService.preLedgerUserPay(form);
    }

    private void processUserPayForm(UserPayReq userPayReq, UserPayForm form) {
        form.setCardType(CardTypeEnum.valueOf(userPayReq.getCardType()));

        if (StringUtils.isBlank(userPayReq.getCertificateType())) {
            userPayReq.setCertificateType(CertificateType.ID_CARD.toString());
        }
        form.setCertificateType(CertificateType.valueOf(userPayReq.getCertificateType()));

        // 如果分账金额列表为空,要设置一个默认分账金额做为分账标识给后续使用
        if (CollectionUtils.isEmpty(form.getShareAmounts())) {
            form.setShareAmounts(Lists.newArrayList(0));
        }
    }

    public String getThirdPartyChannelByTransSerial(String transSerial) {
        TransLog transLog = transLogMapper.selectByPrimaryKey(transSerial);
        if (transLog != null) {
            return transLog.getThirdPartyChannel();
        } else {
            throw new CjjClientException(ErrorResponseConstants.INVALID_TRANS_SERIAL_CODE, ErrorResponseConstants.INVALID_TRANS_SERIAL_MESSAGE);
        }
    }

    public TransResult asyncUserPay(UserPayForm form) {
        if (!StringUtils.isBlank(form.getRepayLifeToken())) {
            DynamicViewTrackingCommonInput dynamicViewTrackingCommonInput = DynamicViewTrackingCommonInput.builder()
                    .uid(form.getUid())
                    .tranceId(form.getRepayLifeToken())
                    .build();
            dynamicViewTrackingProxy.userPayApply(dynamicViewTrackingCommonInput);
        }

        if (CollectionUtils.isNotEmpty(form.getShareAmounts())
                || CollectionUtils.isNotEmpty(form.getMulShareInfos())) {
            PAY_LOG.info("分账扣款，走同步接口:" + StringUtil.print(form));
            return doUserPayV2(form);
        }

        // 异步还款
        return doAsyncUserPayPrepareV2(form);
    }

    /**
     * 处理bizflow还款
     *
     * @param form
     * @return
     */
    public TransResult doUserPayV2(UserPayForm form) {
        // 入参校验
        validator.validateWarn(form);
        checkUserPayForm(form);

        UserPaySubmitBo userPaySubmitBo = UserPaySubmitBo.buildUserPayForm2This(form, AsyncFlag.SYNC);

        UserPaySubmitResultBo userPaySubmitResultBo = userPayServiceImpl.apply(userPaySubmitBo);

        TransResult transResult = TransResult.builder()
                .amount(form.getAmount())
                .result(userPaySubmitResultBo.getTransResultStatus())
                .thirdPartySerial(userPaySubmitResultBo.getThirdPartySerial())
                .message(userPaySubmitResultBo.getMessage())
                .merchId(userPaySubmitResultBo.getMerchId())
                .merchSerial(userPaySubmitResultBo.getMerchSerial())
                .hbCode(userPaySubmitResultBo.getHbCode())
                .extend(userPaySubmitResultBo.getExtend())
                .build();

        if (PayUtils.isFinalStatus(userPaySubmitResultBo.getTransResultStatus())) {
            // 交易终态，将最后刷新结果列表
            refreshTransResult4Channel(form.getEntityTypeEnum(), transResult, form.getBizSerial());
        }

        return transResult;
    }

    private void refreshTransResult4Channel(EntityTypeEnum entityTypeEnum, TransResult transResult, String bizSerial) {
        List<TransLogInfo> transLogInfoList = mulEntityDataShardingTableService.listBizSerialTransTypeDesc(entityTypeEnum, bizSerial, TransType.USER_PAY);

        if (!CollectionUtils.isEmpty(transLogInfoList)) {
            TransLogInfo lastTransLogInfo = transLogInfoList.get(0);
            transResult.setTransSerial(lastTransLogInfo.getTransSerial());
            // 构建扩展信息
            transResult.buildTransResultExtend(lastTransLogInfo);

            // 分账商户号信息
            List<TransShareLogInfo> transShareLogInfoDbList = mulEntityDataShardingTableService.listByTransLogTransSerial(entityTypeEnum, lastTransLogInfo.getTransSerial());
            if (!CollectionUtils.isEmpty(transShareLogInfoDbList)) {
                Collection<String> shareMerchIdList = CollectionUtils.collect(transShareLogInfoDbList, TransShareLogInfo::getShareMemberId);
                if (!CollectionUtils.isEmpty(shareMerchIdList)) {
                    String thirdPartyChannel = lastTransLogInfo.getThirdPartyChannel();
                    MerchInfoResp merchInfoResp = buildMerchInfo(thirdPartyChannel, lastTransLogInfo.getMerchId(), Lists.newArrayList(shareMerchIdList));
                    transResult.setMerchInfoResp(merchInfoResp);
                }
            }

            List<String> channels = (List<String>) CollectionUtils.collect(transLogInfoList, TransLogInfo::getThirdPartyChannel);
            transResult.setChannels(channels);
        }
    }

    /**
     * 商户号快照信息
     *
     * @param merchId 主商户号
     * @param shareMerchIdList 分账商户号
     * @return
     */
    private MerchInfoResp buildMerchInfo(String thirdPartyChannelStr, String merchId, List<String> shareMerchIdList) {

        if (StringUtils.isBlank(thirdPartyChannelStr)) {
            return null;
        }
        if (StringUtils.isBlank(merchId)) {
            return null;
        }
        Optional<ThirdPartyChannel> thirdPartyChannelOptional = Enums.getIfPresent(ThirdPartyChannel.class, thirdPartyChannelStr);
        if (!thirdPartyChannelOptional.isPresent()) {
            return null;
        }

        List<String> merchIdList = Lists.newArrayList(merchId);
        if (!CollectionUtils.isEmpty(shareMerchIdList)) {
            merchIdList.addAll(shareMerchIdList);
        }

        List<MerchantIdInfo> merchantIdInfoDbList = merchantIdRepository.listSimpleChannelMerchId(merchIdList);
        if (CollectionUtils.isEmpty(merchantIdInfoDbList)) {
            return null;
        }

        // 主商户号信息
        List<MerchInfoResp> merchInfoRespList = merchantIdInfoDbList.stream()
                .filter(merchantIdInfo -> merchId.equals(merchantIdInfo.getMerchantId()))
                .map(merchantIdInfo -> {
                    MerchInfoResp merchInfoResp = new MerchInfoResp();
                    merchInfoResp.setMerchantSubject(merchantIdInfo.getMerchantSubject());
                    return merchInfoResp;
                })
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(merchInfoRespList)) {
            return null;
        }
        MerchInfoResp merchInfoResp = merchInfoRespList.get(0);

        // 分账商户信息
        if (CollectionUtils.isEmpty(shareMerchIdList)) {
            return merchInfoResp;
        }
        List<MerchInfoResp.ShareMerchShare> shareMerchShareList = merchantIdInfoDbList.stream()
                .filter(merchantIdInfo -> !merchId.equals(merchantIdInfo.getMerchantId())
                        && shareMerchIdList.contains(merchantIdInfo.getMerchantId()))
                .map(shareMerchantIdInfo -> {
                    MerchInfoResp.ShareMerchShare shareMerchShare = new MerchInfoResp.ShareMerchShare();
                    shareMerchShare.setMerchId(shareMerchantIdInfo.getMerchantId());
                    shareMerchShare.setMerchantSubject(shareMerchantIdInfo.getMerchantSubject());
                    return shareMerchShare;
                })
                .collect(Collectors.toList());
        merchInfoResp.setShareMerchShareList(shareMerchShareList);

        return merchInfoResp;
    }

    /**
     * 异步还款bizflow流程版本
     *
     * @param form
     * @return
     */
    private TransResult doAsyncUserPayPrepareV2(UserPayForm form) {

        // 入参校验
        validator.validateWarn(form);
        checkUserPayForm(form);

        UserPaySubmitBo userPaySubmitBo = UserPaySubmitBo.buildUserPayForm2This(form, AsyncFlag.ASYNC);

        UserPaySubmitResultBo userPaySubmitResultBo = userPayServiceImpl.apply(userPaySubmitBo);

        TransResult transResult = TransResult.builder()
                .amount(form.getAmount())
                .result(userPaySubmitResultBo.getTransResultStatus())
                .thirdPartySerial(userPaySubmitResultBo.getThirdPartySerial())
                .message(userPaySubmitResultBo.getMessage())
                .merchId(userPaySubmitResultBo.getMerchId())
                .merchSerial(userPaySubmitResultBo.getMerchSerial())
                .hbCode(userPaySubmitResultBo.getHbCode())
                .extend(userPaySubmitResultBo.getExtend())
                .build();

        if (PayUtils.isFinalStatus(userPaySubmitResultBo.getTransResultStatus())) {
            // 交易终态，将最后刷新结果列表
            refreshTransResult4Channel(form.getEntityTypeEnum(), transResult, form.getBizSerial());
        }

        return transResult;
    }

}
