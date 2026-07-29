package cn.caijiajia.payment.service.manage.payconfig.impl;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import cn.caijiajia.payment.common.configuration.entity.PaymentPayConfigFunctions;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.domain.dto.manage.PayChannelInfo;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.repository.manager.master.IPayChannelRepository;
import cn.caijiajia.payment.service.common.cache.PayConfigCacheService;
import cn.caijiajia.payment.service.manage.payconfig.IPayConfigProxyRepository;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
@Slf4j
@Repository
public class PayConfigProxyRepositoryImpl implements IPayConfigProxyRepository {

    private static final Set<BizTypeEnum> BIZ_TYPE_SET = Sets.newHashSet(BizTypeEnum.WITHHOLD, BizTypeEnum.CONTRACT_WITHHOLD);

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private IPayChannelRepository payChannelRepository;

    @Autowired
    private PayConfigCacheService payConfigCacheService;

    @Autowired
    private PaymentPayConfigFunctions payConfigFunctions;

    @Override
    public Optional<BizCodeConfig> getBizCodeConfig(String bizCode, PayChannelEnum payChannel, BizTypeEnum bizType) {
        if (payConfigFunctions.cacheDisabled()) {
            return bizCodeRepository.getOne(bizCode, payChannel, bizType, true);
        }
        Optional<BizCodeConfig> bizCodeConfig = payConfigCacheService.getBizCodeConfigEnabled(bizCode, payChannel, bizType);

        if (bizCodeConfig.isPresent()) {
            return bizCodeConfig;
        }

        bizCodeConfig = bizCodeRepository.getOne(bizCode, payChannel, bizType, true);
        bizCodeConfig.ifPresent(codeConfig -> payConfigCacheService.saveBizCodeConfigEnabled(bizCode, payChannel, bizType, codeConfig));
        return bizCodeConfig;
    }

    @Override
    public Optional<BizCodeConfig> getBizCodeConfigBlurPayChannel(String bizCode, BizTypeEnum bizType) {
        if (payConfigFunctions.cacheDisabled()) {
            return bizCodeRepository.getOne(bizCode, null, bizType, true);
        }
        Optional<BizCodeConfig> bizCodeConfig = payConfigCacheService.getBizCodeConfigEnabledBlurPayChannel(bizCode, bizType);
        if (bizCodeConfig.isPresent()) {
            return bizCodeConfig;
        }
        bizCodeConfig = bizCodeRepository.getOne(bizCode, null, bizType, true);
        bizCodeConfig.ifPresent(codeConfig -> payConfigCacheService.saveBizCodeConfigEnabledBlurPayChannel(bizCode, bizType, codeConfig));
        return bizCodeConfig;
    }

    @Override
    public MerchantIdInfo safetyGetMerchantIdInfo(PayChannelEnum payChannel, String merchantId) {
        if (payConfigFunctions.cacheDisabled()) {
            return merchantIdRepository.safetyGetOne(payChannel, merchantId);
        }
        Optional<MerchantIdInfo> optional = payConfigCacheService.getMerchantIdInfoEnabled(payChannel, merchantId);
        if (optional.isPresent()) {
            return optional.get();
        }
        MerchantIdInfo merchantIdInfo = merchantIdRepository.safetyGetOne(payChannel, merchantId);
        payConfigCacheService.saveMerchantIdInfoEnabled(payChannel, merchantId, merchantIdInfo);
        return merchantIdInfo;
    }

    @Override
    public PayChannelInfo safetyGetPayChannelInfo(PayChannelEnum payChannel) {
        if (payConfigFunctions.cacheDisabled()) {
            return payChannelRepository.safetyGetOne(payChannel);
        }
        Optional<PayChannelInfo> optional = payConfigCacheService.getPayChannelInfo(payChannel);
        if (optional.isPresent()) {
            return optional.get();
        }
        PayChannelInfo payChannelInfo = payChannelRepository.safetyGetOne(payChannel);
        payConfigCacheService.savePayChannelInfo(payChannel, payChannelInfo);
        return payChannelInfo;
    }

    @Override
    public List<String> supportChannelList(String bizCode) {
        if (payConfigFunctions.cacheDisabled()) {
            return doQuerySupportChannelList(bizCode);
        }
        Optional<List<String>> optional = payConfigCacheService.getPayChannelListByBizCode(bizCode);
        if (optional.isPresent()
                && CollectionUtils.isNotEmpty(optional.get())) {
            return optional.get();
        }
        List<String> channelListStr = doQuerySupportChannelList(bizCode);
        payConfigCacheService.savePayChannelListByBizCode(bizCode, channelListStr);
        return channelListStr;
    }

    private List<String> doQuerySupportChannelList(String bizCode) {
        List<BizCodeConfig> bizCodeConfigList = bizCodeRepository.queryBizCodeConfigListEnabledByBizCode(bizCode);
        return bizCodeConfigList.stream()
                .filter(this::isUserPay)
                .filter(BizCodeConfig::getEnabled)
                .map(item -> payConfigFunctions.parseChannelForUserPay(item.getPayChannel(), item.getChannelBizType()).orElse(null))
                .filter(Objects::nonNull)
                .distinct()
                .map(ThirdPartyChannel::name)
                .collect(Collectors.toList());
    }

    @Override
    public List<MerchantIdInfo> getMerchantIdInfoByPayChannel(PayChannelEnum payChannel) {
        return merchantIdRepository.getByPayChannel(payChannel);
    }

    private boolean isUserPay(BizCodeConfig bizCodeConfig) {
        return BIZ_TYPE_SET.contains(bizCodeConfig.getChannelBizType());
    }
}
