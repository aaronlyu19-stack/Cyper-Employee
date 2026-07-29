package cn.caijiajia.payment.service.common.impl;

import cn.caijiajia.payment.common.configuration.PaymentConfigs;
import cn.caijiajia.payment.common.constant.BizTypeEnum;
import cn.caijiajia.payment.common.constant.PayChannelEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.domain.dto.manage.BizCodeConfig;
import cn.caijiajia.payment.domain.dto.manage.MerchantIdInfo;
import cn.caijiajia.payment.repository.dto.QueryBizCodeConfigReq;
import cn.caijiajia.payment.repository.dto.TBizCodeConfig;
import cn.caijiajia.payment.repository.manager.master.IBizCodeRepository;
import cn.caijiajia.payment.repository.manager.master.IMerchantIdRepository;
import cn.caijiajia.payment.service.common.IBizCodeService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @description
 */
@Service
public class BizCodeServiceImpl implements IBizCodeService {

    @Autowired
    private IBizCodeRepository bizCodeRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private IMerchantIdRepository merchantIdRepository;

    @Autowired
    private PaymentConfigs paymentConfigs;

    @Override
    public List<BizCodeConfig> listEnabled4BizCodeBizType(String bizCode, BizTypeEnum bizTypeEnum) {

        List<TBizCodeConfig> tBizCodeConfigs = bizCodeRepository.listEnabled4BizCodeBizType(bizCode, bizTypeEnum);

        if (CollectionUtils.isEmpty(tBizCodeConfigs)) {
            return Lists.newArrayList();
        }
        return tBizCodeConfigs.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    @Override
    public List<BizCodeConfig> listEnabled4PayChannelBizType(ThirdPartyChannel thirdPartyChannel, BizTypeEnum bizTypeEnum) {

        QueryBizCodeConfigReq queryBizCodeConfigReq = QueryBizCodeConfigReq.builder()
                .thirdPartyChannel(thirdPartyChannel)
                .enable(true)
                .bizTypeEnums(Lists.newArrayList(bizTypeEnum))
                .build();

		return bizCodeRepository.queryBizCodeConfigList(queryBizCodeConfigReq);
    }

    @Override
    public List<BizCodeConfig> listEnabled4BizType(String bizCode, BizTypeEnum bizTypeEnum) {
        List<TBizCodeConfig> tBizCodeConfigs = bizCodeRepository.listEnabled4BizType(bizCode, bizTypeEnum);

        if (CollectionUtils.isEmpty(tBizCodeConfigs)) {
            return Lists.newArrayList();
        }
        return tBizCodeConfigs.stream()
                .map(this::mapToBizCodeConfig)
                .collect(Collectors.toList());
    }

    /**
     * 根据 bizCode 查询已启用的策略码配置列表
     *
     * @param bizCode 策略码
     * @return 策略码配置
     */
    @Override
    public List<BizCodeConfig> listBizCodeConfigListEnabledByBizCode(String bizCode) {
        return bizCodeRepository.queryBizCodeByCode(bizCode, true);
    }

    /**
     * TBizCodeConfig --> BizCodeConfig
     *
     * @param tBizCodeConfig
     * @return
     */
    private BizCodeConfig mapToBizCodeConfig(TBizCodeConfig tBizCodeConfig) {
        BizCodeConfig bizCodeConfig = modelMapper.map(tBizCodeConfig, BizCodeConfig.class);
        bizCodeConfig.setExtend(JSON.parseObject(tBizCodeConfig.getExtend(), BizCodeConfig.Extend.class));
        bizCodeConfig.setShareMerchInfos(JSON.parseObject(tBizCodeConfig.getShareMerchInfos(), BizCodeConfig.ShareMerchInfos.class));
        return bizCodeConfig;
    }

    /**
     * 判定输入的助贷方是否与配置项匹配
     * 配置项为空或SHKJ，都匹配 SHKJ
     * 配置项为其他，则要求配置项与输入的值一致
     *
     * @param inputCollaborativeEntity 输入的助贷方
     * @param payChannelEnum 支付渠道
     * @param merchId 商户号
     * @return true/false
     */
    @Override
    public boolean isMatchCollaborativeEntity(String inputCollaborativeEntity, PayChannelEnum payChannelEnum, String merchId) {
        if (StringUtils.isBlank(inputCollaborativeEntity)) {
            return true;
        }

        // 商户号信息
        MerchantIdInfo merchantIdInfo = merchantIdRepository.getByPayChannelAndMerchantId(payChannelEnum.name(), merchId);
        if (Objects.isNull(merchantIdInfo)
                || StringUtils.isBlank(merchantIdInfo.getMerchantSubject())) {
            return true;
        }

        String merchantSubject = merchantIdInfo.getMerchantSubject();
        Map<String, List<String>> merchantLenderCollaborativeMappingConfig = paymentConfigs.getMerchantLenderCollaborativeMappingConfig();
        List<String> lenderCollaborativeList = merchantLenderCollaborativeMappingConfig.getOrDefault(merchantSubject, Lists.newArrayList());
        return lenderCollaborativeList.contains(inputCollaborativeEntity);
    }
}



