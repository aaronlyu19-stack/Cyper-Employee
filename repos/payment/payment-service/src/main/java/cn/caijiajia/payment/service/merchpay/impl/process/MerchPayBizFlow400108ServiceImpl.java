package cn.caijiajia.payment.service.merchpay.impl.process;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.configuration.entity.MerchPayConfigV2;
import cn.caijiajia.payment.common.constant.MerchPayWayEnum;
import cn.caijiajia.payment.common.constant.NotifyWayEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.bo.common.BizCodeConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.ChannelInfoBo;
import cn.caijiajia.payment.domain.bo.common.PayChannelBankInfo;
import cn.caijiajia.payment.domain.bo.common.PayRouterResultBo;
import cn.caijiajia.payment.domain.bo.common.TransConfigInfoBo;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialInput;
import cn.caijiajia.payment.domain.bo.common.channel.GetMerchSerialOutput;
import cn.caijiajia.payment.domain.bo.common.context.MerchPayApplyContext;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayPayeeInfo;
import cn.caijiajia.payment.domain.bo.merchpay.MerchPayTransInfo;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.service.common.IBizCodeService;
import cn.caijiajia.payment.service.common.IPayChannelInfoService;
import cn.caijiajia.payment.service.common.bizflow.annotation.PaymentProcess;
import cn.caijiajia.payment.service.common.channel.IChannelService;
import cn.caijiajia.payment.service.common.factory.ChannelServiceFactory;
import cn.caijiajia.payment.service.constant.BizFlowConstants;
import cn.caijiajia.payment.service.merchpay.AbstractMerchPayBizFlowService;
import cn.caijiajia.payment.util.PayUtils;
import com.google.common.base.Enums;
import com.google.common.base.Optional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Objects;

/**
 * 渠道代付前置处理
 */
@Slf4j
@PaymentProcess(BizFlowConstants.PROCESS_MERCH_PAY_PROCESS_NODE_400108)
public class MerchPayBizFlow400108ServiceImpl extends AbstractMerchPayBizFlowService {

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private ChannelServiceFactory channelServiceFactory;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Autowired
    private IPayChannelInfoService payChannelInfoService;

	@Autowired
	private IBizCodeService bizCodeService;


    private static final String SERIAL_REFUND_PRE = "RE_";

    private static final String SERIAL_REFUND_SPLIT = "_";

    @Override
    protected ProcessResult process(MerchPayApplyContext merchPayApplyContext) {

        // 填充渠道相关配置信息
        fullChannelInfoBo(merchPayApplyContext);

        // 完善代收账户相关配置信息
        fullMerchPayPayeeInfo(merchPayApplyContext);

        // 完善交易相关的配置信息
        fullMerchPayTransInfo(merchPayApplyContext);

        return createSuccessProcessResult();
    }

    /**
     * hb 和支付渠道交互流水号
     * 各个渠道流水号特殊点
     * 1.微信流水号长度：28，规则：只能由数字、大小写字母组成
     * @param channelInfoBo
     * @return
     */
    private String getMerchSerial(ChannelInfoBo channelInfoBo) {
        IChannelService channelService = channelServiceFactory.getThirdPartyChannelOrDefault(channelInfoBo.getThirdPartyChannelFullParam());

        GetMerchSerialInput getMerchSerialInput = GetMerchSerialInput.builder()
                .thirdPartyChannel(channelInfoBo.getThirdPartyChannelFullParam())
                .realChannel(channelInfoBo.getRealChannelFullParam())
                .merchId(channelInfoBo.getMerchIdFullParam())
                .build();
        GetMerchSerialOutput getMerchSerialOutput = channelService.getMerchPayMerchSerial(getMerchSerialInput);
        return getMerchSerialOutput.getMerchSerial();
    }

    /**
     * 填充渠道相关信息
     *
     * @param merchPayApplyContext
     * @return
     */
    private void fullChannelInfoBo(MerchPayApplyContext merchPayApplyContext) {
        // 策略输出结果
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();

        // 代付可用渠道
        List<ThirdPartyChannel> availableChannelList = payRouterResultBoFullParam.getAvailableChannelList();
        ThirdPartyChannel thirdPartyChannel = availableChannelList.get(0);

        ChannelInfoBo channelInfoBo = new ChannelInfoBo();
        channelInfoBo.setThirdPartyChannelFullParam(thirdPartyChannel);
        channelInfoBo.setRealChannelFullParam(thirdPartyChannel);
        PayChannelEnum payChannelEnum = PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name());
        channelInfoBo.setPayChannelEnumFullParam(payChannelEnum);

        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();

        // 获取渠道biz_code配置信息
        BizCodeConfigInfoBo payChannelBizCodeConfigInfoBo = this.getBizCodeConfigInfo(merchPayTransInfo, payRouterResultBoFullParam, payChannelEnum);
        channelInfoBo.setBizCodeConfigInfoBoFullParam(payChannelBizCodeConfigInfoBo);

        // 联合代付配置信息
        BizCodeConfig.ShareMerchInfos shareMerchInfos = payChannelBizCodeConfigInfoBo.getShareMerchInfos();
        if (shareMerchInfos != null
                && !CollectionUtils.isEmpty(shareMerchInfos.getJointMerchPayConfigInfoList())) {
            channelInfoBo.setJointMerchPayConfigInfoListFullParam(shareMerchInfos.getJointMerchPayConfigInfoList());
        }

        // 费率
        channelInfoBo.setHbCost(payRouterResultBoFullParam.getChannelCost());

        // 代付商户号
        String merchantId = payChannelBizCodeConfigInfoBo.getMerchantId();
        channelInfoBo.setMerchIdFullParam(merchantId);

        // 代付交易流水号
        String merchSerial = getMerchSerial(channelInfoBo);
        // 如果是退款流程，需要进一步处理退款三方流水号
        if(TransType.REFUND.name().equals(payRouterResultBoFullParam.getMerchPayWay())){
            merchSerial = getRefundMerchSerial(merchPayTransInfo);
        }
        merchPayTransInfo.setThirdPartyMerchSerialFullParam(merchSerial);


        // 商户号配置信息
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getOne(payChannelEnum, merchantId);
        channelInfoBo.setMerchantIdInfoFullParam(merchantIdInfo);

        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = merchPayConfigV2.getThirdPartyChannelConfig(thirdPartyChannel);
        if (!Objects.isNull(thirdPartyChannelConfig)) {
            channelInfoBo.setNeedOpenAccountFullParam(thirdPartyChannelConfig.isNeedOpenAccount());
        }
        merchPayApplyContext.setChannelInfoBoFullParam(channelInfoBo);
    }

    // 获取退款流水号
    private String getRefundMerchSerial(MerchPayTransInfo merchPayTransInfo) {
        return SERIAL_REFUND_PRE + merchPayTransInfo.getUserPayMerchSerial() + SERIAL_REFUND_SPLIT + merchPayTransInfo.getRefundTransCount();
    }

    private BizCodeConfigInfoBo getBizCodeConfigInfo(MerchPayTransInfo merchPayTransInfo,
                                                     PayRouterResultBo payRouterResultBoFullParam,
                                                     PayChannelEnum payChannelEnum) {
        // 判断是否异名结算场景
        boolean isYMJSScene = PaymentConstants.YMJS_BIZ_CODE.equals(merchPayTransInfo.getBizCode());
        // 使用上游定义支付渠道和商户号
        boolean isUpstreamDefPayInfo = PaymentConstants.YMJS_PAY_SOURCE_UPSTREAM_DEF.equals(payRouterResultBoFullParam.getPaySource());

        String collaborativeEntity = merchPayTransInfo.getCollaborativeEntity();

        if (isYMJSScene && isUpstreamDefPayInfo) {
            // 异名结算-上游定义场景，使用上游传入的支付渠道和商户号
            return BizCodeConfigInfoBo.builder()
                    .bizCode(merchPayTransInfo.getBizCode())
                    .payChannel(payChannelEnum)
                    .merchantId(merchPayTransInfo.getUpstreamDefMerchId())
                    .build();
        }

        if (MerchPayWayEnum.REFUND.name().equals(payRouterResultBoFullParam.getMerchPayWay())) {
            // 退款交易使用正向商户号信息
            return BizCodeConfigInfoBo.builder()
                    .bizCode(merchPayTransInfo.getBizCode())
                    .payChannel(EnumUtils.getEnumIgnoreCase(PayChannelEnum.class, merchPayTransInfo.getUserPayChannel()))
                    .merchantId(merchPayTransInfo.getUserPayMerchId())
                    .build();
        }

        TransConfigInfoBo transConfigInfoBoFullParam = merchPayTransInfo.getTransConfigInfoBoFullParam();
        List<BizCodeConfigInfoBo> bizCodeConfigInfoBoList = transConfigInfoBoFullParam.getBizCodeConfigInfoBoList();

        java.util.Optional<BizCodeConfigInfoBo> bizCodeConfigInfoBoOptional = bizCodeConfigInfoBoList.stream()
                .filter(bizCodeConfig -> bizCodeConfig.getPayChannel().equals(payChannelEnum))
                .filter(bizCodeConfig -> bizCodeService.isMatchCollaborativeEntity(collaborativeEntity, bizCodeConfig.getPayChannel(), bizCodeConfig.getMerchantId()))
                .findFirst();
        if (bizCodeConfigInfoBoOptional.isPresent()) {
            return bizCodeConfigInfoBoOptional.get();
        }

        return bizCodeConfigInfoBoList.stream()
                .filter(bizCodeConfig -> bizCodeConfig.getPayChannel().equals(payChannelEnum))
                .findFirst()
                .orElseThrow(() -> new CjjServerException(1001, "无渠道: " + payChannelEnum + " 对应的商户号配置信息！"));
    }



    /**
     * 完善代收账户相关配置信息
     *
     * @param merchPayApplyContext
     */
    private void fullMerchPayPayeeInfo(MerchPayApplyContext merchPayApplyContext) {
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        ThirdPartyChannel thirdPartyChannel = payRouterResultBoFullParam.getAvailableChannelList().get(0);

        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.ThirdPartyConfig thirdPartyChannelConfig = merchPayConfigV2.getThirdPartyChannelConfig(thirdPartyChannel);
        if (thirdPartyChannelConfig.isNeedTranslatePayeeBankCode()) {
            // 根据银行名称翻译为支付渠道需要的银行编码
            MerchPayPayeeInfo merchPayPayeeInfo = merchPayApplyContext.getMerchPayPayeeInfo();
            String payeeBankName = merchPayPayeeInfo.getPayeeBankName();
            merchPayPayeeInfo.setThirdPartyChannelPayeeBankNameFullParam(payeeBankName);
            PayChannelBankInfo mappingBankInfo = payChannelInfoService.getMappingBankInfo(payeeBankName, PayChannelEnum.valueOf(thirdPartyChannel.getChannelCode().name()));
            if (!Objects.isNull(mappingBankInfo)
                    && !StringUtils.isBlank(mappingBankInfo.getBankCode())) {
                merchPayPayeeInfo.setThirdPartyChannelPayeeBankCodeFullParam(mappingBankInfo.getBankCode());
            }
        }
    }

    /**
     * 完善交易相关配置信息
     *
     * @param merchPayApplyContext
     */
    private void fullMerchPayTransInfo(MerchPayApplyContext merchPayApplyContext) {
        PayRouterResultBo payRouterResultBoFullParam = merchPayApplyContext.getPayRouterResultBoFullParam();
        MerchPayTransInfo merchPayTransInfo = merchPayApplyContext.getMerchPayTransInfo();
        // 代付方式
        String merchPayWay = payRouterResultBoFullParam.getMerchPayWay();
        Optional<MerchPayWayEnum> merchPayWayEnumOptional = Enums.getIfPresent(MerchPayWayEnum.class, merchPayWay);
        MerchPayWayEnum merchPayWayEnum = merchPayWayEnumOptional.get();
        merchPayTransInfo.setMerchPayWayEnumFullParam(merchPayWayEnum);

        // 代付方式为拦截时被拦截交易处理为哪种终态，成功：SUCCESS 失败：FAILED
        if (MerchPayWayEnum.INTERCEPT.equals(merchPayWayEnum)) {
            String interceptResultStatus = payRouterResultBoFullParam.getInterceptResultStatus();
            TransResultStatus interceptTransResultStatusEnum = TransResultStatus.valueOf(interceptResultStatus);
            if (!PayUtils.isFinalStatus(interceptTransResultStatusEnum)) {
                throw new CjjServerException(ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getCode(), ErrorRspCodeEnum.MERCH_PAY_WAY_ENUM_ERROR.getMsg());
            }
            merchPayTransInfo.setInterceptResultStatusEnumFullParam(interceptTransResultStatusEnum);

            // 通知方式
            String notifyWay = payRouterResultBoFullParam.getNotifyWay();
            if (!StringUtils.isBlank(notifyWay)) {
                Optional<NotifyWayEnum> notifyWayEnumOptional = Enums.getIfPresent(NotifyWayEnum.class, notifyWay);
                NotifyWayEnum notifyWayEnum = notifyWayEnumOptional.get();
                merchPayTransInfo.setNotifyWayEnum(notifyWayEnum);
            }
        }

        // 回调地址及方式
        ThirdPartyChannel thirdPartyChannel = payRouterResultBoFullParam.getAvailableChannelList().get(0);

        MerchPayConfigV2 merchPayConfigV2 = paymentConfigs.getMerchPayConfigV2();
        MerchPayConfigV2.RealChannelConfig realChannelConfigMap = merchPayConfigV2.getRealChannelConfigMap(thirdPartyChannel, thirdPartyChannel);
        if (Objects.isNull(realChannelConfigMap)) {
            return;
        }
        if (!StringUtils.isBlank(realChannelConfigMap.getNotifyUrl())) {
            merchPayTransInfo.setNotifyUrlFullParam(realChannelConfigMap.getNotifyUrl());
        }
        if (!StringUtils.isBlank(realChannelConfigMap.getNotifyMethod())) {
            merchPayTransInfo.setNotifyMethodFullParam(realChannelConfigMap.getNotifyMethod());
        }
    }
}
