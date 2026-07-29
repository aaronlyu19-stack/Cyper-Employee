package cn.caijiajia.channelcoreapi.service.common;

import cn.caijiajia.assemble.element.domainobj.channelcore.api.*;
import cn.caijiajia.channelcoreapi.config.*;
import cn.caijiajia.channelcoreapi.config.ChannelPartnerConfig;
import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.convertor.ChannelConfigMapping;
import cn.caijiajia.channelcoreapi.util.ValidateUtil;
import cn.caijiajia.channelcoreconfig.common.api.ChannelCoreApiConfigRetriever;
import cn.caijiajia.channelcoreconfig.common.api.enums.ConfigKeyEnum;
import cn.caijiajia.channelcoreconfig.common.api.req.ChannelApiConfigObtainReq;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 资产配置中心配置获取
 *
 * @author 黄士民
 * @date 2025/1/6 13:45
 */
@Service("apiChannelConfigService")
public class ChannelConfigService {
    @Autowired
    private ChannelApiConfigs channelApiConfigs;
    @Autowired
    private ChannelCoreApiConfigRetriever apiConfigRetriever;
    @Value("${channel.system.org:HB}")
    private String channelSysOrg;
    @Value("${creditcore.tokenId}")
    private String creditCoreTokenId;

    /**
     * 使用confplus配置
     *
     * @param channel 渠道
     * @return true-使用confplus配置/false
     */
    private boolean useConfplusConfig(String channel) {
        Map<String, ChannelConfig> channelConfigMap = ObjectUtils.defaultIfNull(channelApiConfigs.getChannelConfig(), Maps.newHashMap());
        final ChannelConfig channelConfig = channelConfigMap.get(channel);
        return channelConfig != null && Indicator.isTrue(channelConfig.getUseConfplusConfig());
    }

    /**
     * 从confplus获取渠道配置-基础配置
     *
     * @param channel 渠道
     * @return 撞库配置
     */
    private ChannelBaseConfig getChannelBaseConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final ChannelBaseConfig channelBaseConfig = channelConfig.getChannelBaseConfig();
        ValidateUtil.checkArgument(channelBaseConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "渠道基础配置为空");
        ValidateUtil.validate(channelBaseConfig);
        return channelBaseConfig;
    }

    /**
     * 从confplus获取渠道配置-撞库配置
     *
     * @param channel 渠道
     * @return 撞库配置
     */
    private AccessConfig getAccessConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final AccessConfig accessConfig = channelConfig.getAccessConfig();
        ValidateUtil.checkArgument(accessConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "撞库配置为空");
        ValidateUtil.validate(accessConfig);
        return accessConfig;
    }

    /**
     * 从confplus获取渠道配置-授信配置
     *
     * @param channel 渠道
     * @return 授信配置
     */
    private CreditConfig getCreditConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final CreditConfig creditConfig = channelConfig.getCreditConfig();
        ValidateUtil.checkArgument(creditConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "授信配置为空");
        ValidateUtil.validate(creditConfig);
        return creditConfig;
    }

    /**
     * 从confplus获取渠道配置-绑卡配置
     *
     * @param channel 渠道
     * @return 绑卡配置
     */
    private BindCardConfig getBindCardConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final BindCardConfig bindCardConfig = channelConfig.getBindCardConfig();
        ValidateUtil.checkArgument(bindCardConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "绑卡配置为空");
        ValidateUtil.validate(bindCardConfig);
        return bindCardConfig;
    }

    /**
     * 从confplus获取渠道配置-借款配置
     *
     * @param channel 渠道
     * @return 借款配置
     */
    private LendConfig getLendConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final LendConfig lendConfig = channelConfig.getLendConfig();
        ValidateUtil.checkArgument(lendConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "借款配置为空");
        ValidateUtil.validate(lendConfig);
        return lendConfig;
    }

    /**
     * 从confplus获取渠道配置-还款配置
     *
     * @param channel 渠道
     * @return 还款配置
     */
    private RepayConfig getRepayConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final RepayConfig repayConfig = channelConfig.getRepayConfig();
        ValidateUtil.checkArgument(repayConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "还款配置为空");
        ValidateUtil.validate(repayConfig);
        return repayConfig;
    }

    /**
     * 从confplus获取渠道配置-协议配置
     *
     * @param channel 渠道
     * @return 协议配置
     */
    private ContractConfig getContractConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final ContractConfig contractConfig = channelConfig.getContractConfig();
        ValidateUtil.checkArgument(contractConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "协议配置为空");
        ValidateUtil.validate(contractConfig);
        return contractConfig;
    }

    /**
     * 获取渠道资产配置
     *
     * @param channel   渠道
     * @param configKey 配置key
     * @return 渠道资产配置
     */
    public Object getConfig(String channel, ConfigKeyEnum configKey) {
        ChannelApiConfigObtainReq req = new ChannelApiConfigObtainReq().setChannelCode(channel).setConfigKey(configKey);
        return apiConfigRetriever.retrieveConfig(req);
    }

    /**
     * 获取渠道基础配置
     *
     * @param channel 渠道
     * @return AccessConfig
     */
    public ChannelBaseConfig getChannelBaseConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getChannelBaseConfigFromConfplus(channel);
        }
        ChannelBasicInfo channelBasicInfo = (ChannelBasicInfo) getConfig(channel, ConfigKeyEnum.CHANNEL_BASIC_INFO);
        final ChannelBaseConfig channelBaseConfig = ChannelConfigMapping.INSTANCE.convertToChannelBaseConfig(channelBasicInfo);
        ValidateUtil.checkArgument(channelBaseConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "渠道基础配置为空");
        return channelBaseConfig;
    }

    /**
     * 获取渠道撞库配置
     *
     * @param channel 渠道
     * @return AccessConfig
     */
    public AccessConfig getAccessConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getAccessConfigFromConfplus(channel);
        }
        ChannelAccessPhase channelAccessPhase = (ChannelAccessPhase) getConfig(channel, ConfigKeyEnum.ACCESS_PHASE);
        AccessConfig accessConfig = ChannelConfigMapping.INSTANCE.convertToAccessConfig(channelAccessPhase);
        ValidateUtil.checkArgument(accessConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "撞库配置为空");
        return accessConfig;
    }

    /**
     * 获取渠道进件配置
     *
     * @param channel 渠道
     * @return CreditConfig
     */
    public CreditConfig getCreditConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getCreditConfigFromConfplus(channel);
        }
        ChannelCreditPhase creditPhase = (ChannelCreditPhase) getConfig(channel, ConfigKeyEnum.CREDIT_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        CreditConfig creditConfig = ChannelConfigMapping.INSTANCE.convertToCreditConfig(creditPhase, techConfig);
        ValidateUtil.checkArgument(creditConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "授信配置为空");
        creditConfig.setCreditDataToket(creditCoreTokenId);
        return creditConfig;
    }

    /**
     * 获取绑卡配置
     *
     * @param channel 渠道
     * @return BindCardConfig
     */
    public BindCardConfig getBindCardConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getBindCardConfigFromConfplus(channel);
        }
        ChannelBindCardPhase bindCardPhase = (ChannelBindCardPhase) getConfig(channel, ConfigKeyEnum.BIND_CARD_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        BindCardConfig bindCardConfig = ChannelConfigMapping.INSTANCE.convertToBindCardConfig(bindCardPhase, techConfig);
        ValidateUtil.checkArgument(bindCardConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "绑卡配置为空");
        return bindCardConfig;
    }

    /**
     * 获取借款配置
     *
     * @param channel 渠道
     * @return 借款配置
     */
    public LendConfig getLendConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getLendConfigFromConfplus(channel);
        }
        ChannelLendPhase lendPhase = (ChannelLendPhase) getConfig(channel, ConfigKeyEnum.LEND_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        ChannelOperationManage operationConfig = (ChannelOperationManage)getConfig(channel, ConfigKeyEnum.OPERATION_MANAGE);
        LendConfig lendConfig = ChannelConfigMapping.INSTANCE.convertToLendConfig(lendPhase, techConfig, operationConfig);
        ValidateUtil.checkArgument(lendConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "借款配置为空");
        return lendConfig;
    }

    /**
     * 获取还款配置
     *
     * @param channel 渠道
     * @return 还款配置
     */
    public RepayConfig getRepayConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getRepayConfigFromConfplus(channel);
        }
        ChannelRepayPhase repayPhase = (ChannelRepayPhase) getConfig(channel, ConfigKeyEnum.REPAY_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        RepayConfig repayConfig = ChannelConfigMapping.INSTANCE.convertToRepayConfig(repayPhase, techConfig);
        ValidateUtil.checkArgument(repayConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "还款配置为空");
        return repayConfig;
    }

    /**
     * 获取还款配置
     *
     * @param channel 渠道
     * @return 还款配置
     */
    public RepayConfig getRepayConfigNotThrowException(String channel) {
        if (useConfplusConfig(channel)) {
            return getRepayConfigFromConfplus(channel);
        }
        ChannelRepayPhase repayPhase = (ChannelRepayPhase) getConfig(channel, ConfigKeyEnum.REPAY_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        return ChannelConfigMapping.INSTANCE.convertToRepayConfig(repayPhase, techConfig);
    }

    /**
     * 获取协议配置
     *
     * @param channel 渠道
     * @return 协议配置
     */
    public ContractConfig getContractConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getContractConfigFromConfplus(channel);
        }
        ChannelContractPhase contractPhase = (ChannelContractPhase) getConfig(channel, ConfigKeyEnum.CONTRACT_PHASE);
        ChannelTechConfig techConfig = (ChannelTechConfig) getConfig(channel, ConfigKeyEnum.TECH_CONFIG);
        ContractConfig contractConfig = ChannelConfigMapping.INSTANCE.convertToContractConfig(techConfig);
        ChannelConfigMapping.INSTANCE.updateContractConfig(contractPhase, contractConfig);
        return contractConfig;
    }


    /**
     * 获取借款产品编码
     *
     * @param channel 渠道
     * @return 产品编码
     */
    public String getProductCode(String channel) {
        LendConfig lendConfig = getLendConfig(channel);
        return Optional.ofNullable(lendConfig)
                .map(LendConfig::getProductCode)
                .orElse(StringUtils.EMPTY);
    }

    /**
     * 获取资产渠道银行配置
     *
     * @param channel 渠道
     * @return 资产渠道银行配置
     */
    public Map<String, String> getAssetBankMap(String channel) {
        LendConfig lendConfig = getLendConfig(channel);
        return Optional.ofNullable(lendConfig)
                .map(LendConfig::getAssetBankMap)
                .orElse(Collections.emptyMap());
    }

    /**
     * 通过资产渠道银行配置，映射获取对应资金方bank
     *
     * @param channel   渠道
     * @param assetBank 资产渠道银行
     * @return 资金方bank
     */
    public String getBank(String channel, String assetBank) {
        Map<String, String> assetBankMap = getAssetBankMap(channel);
        return assetBankMap.get(assetBank);
    }

    /**
     * 获取渠道银行编码映射
     *
     * @param channel 渠道
     * @return 编码映射
     */
    public Map<String, String> getChannelBankCodeMap(String channel) {
        BindCardConfig bindCardConfig = this.getBindCardConfig(channel);
        return Optional.ofNullable(bindCardConfig)
                .map(BindCardConfig::getChannelBankNoMapping)
                .orElse(Collections.emptyMap());
    }


    /**
     * 获取渠道配置
     *
     * @param channel 渠道
     * @return ChannelConfig
     */
    public ChannelConfig getChannelConfig(String channel) {
        Map<String, ChannelConfig> channelConfigMap = ObjectUtils.defaultIfNull(getChannelConfig(), Maps.newHashMap());
        final ChannelConfig channelConfig = channelConfigMap.get(channel);
        ValidateUtil.checkArgument(channelConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL);
        return channelConfig;
    }

    /**
     * <strong>获取bizflow配置</strong>
     *
     * @return
     */
    public Map<String, String> getBizFlowKeyMapping() {
        return ObjectUtils
                .defaultIfNull(SystemOrg.HB.name().equals(channelSysOrg) ?
                        channelApiConfigs.getBizFlowKeyMapping() :
                        channelApiConfigs.getOrgBizFlowKeyMapping(), Maps.newHashMap());
    }

    /**
     * <strong>获取渠道灰度配置</strong>
     *
     * @return
     */
    public List<CommonGrayConfig> getCommonGrayConfig() {
        return ObjectUtils
                .defaultIfNull(SystemOrg.ZHX.name().equals(channelSysOrg) ?
                        channelApiConfigs.getOrgCommonGrayConfig() :
                        channelApiConfigs.getCommonGrayConfig(), Collections.emptyList());
    }


    /**
     * <strong>获取渠道配置</strong>
     *
     * @return
     */
    public Map<String, ChannelConfig> getChannelConfig() {
        return ObjectUtils
                .defaultIfNull(SystemOrg.HB.name().equals(channelSysOrg) ?
                        channelApiConfigs.getChannelConfig() :
                        channelApiConfigs.getOrgChannelConfig(), Maps.newHashMap());
    }

    /**
     * 获取加解密配置
     *
     * @param channel 渠道
     * @return 加解密配置
     */
    public SecurityConfig getEncryptConfig(String channel) {
        Map<String, SecurityConfig> channelSecurityConfig = channelApiConfigs.getChannelSecurityConfig();
        SecurityConfig securityConfig = channelSecurityConfig.get(channel);
        ValidateUtil.checkArgument(securityConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL);
        return securityConfig;

    }

    /**
     * 获取sftp配置
     *
     * @param channel 渠道
     * @return sftp配置
     */
    public SftpConfig getSftpConfig(String channel) {
        Map<String, SftpConfig> channelSftpConfig = channelApiConfigs.getChannelSftpConfig();
        SftpConfig sftpConfig = channelSftpConfig.get(channel);
        ValidateUtil.checkArgument(sftpConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL);
        return sftpConfig;
    }

    /**
     * 获取dp2oss配置
     *
     * @param channel 渠道
     * @return dp2oss配置
     */
    public DpToOssConfig getDpToOssConfig(String channel) {
        Map<String, DpToOssConfig> channelSftpConfig = channelApiConfigs.getDpToOssConfig();
        DpToOssConfig dpToOssConfig = channelSftpConfig.get(channel);
        ValidateUtil.checkArgument(dpToOssConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL);
        return dpToOssConfig;
    }

    /**
     * 获取渠道配置
     *
     * @param channel 渠道
     * @return ChannelPartnerConfig
     */
    public ChannelPartnerConfig getChannelPartnerConfig(String channel) {
        if (useConfplusConfig(channel)) {
            return getChannelPartnerConfigFromConfplus(channel);
        }
        cn.caijiajia.assemble.element.domainobj.channelcore.api.ChannelPartnerConfig channelPartnerConfig =
                (cn.caijiajia.assemble.element.domainobj.channelcore.api.ChannelPartnerConfig) getConfig(channel, ConfigKeyEnum.CHANNEL_PARTNER_CONFIG);
        return ChannelConfigMapping.INSTANCE.convertToChannelPartnerConfig(channelPartnerConfig);
    }

    /**
     * 从confplus获取渠道配置
     *
     * @param channel 渠道
     * @return 借款配置
     */
    private ChannelPartnerConfig getChannelPartnerConfigFromConfplus(String channel) {
        final ChannelConfig channelConfig = this.getChannelConfig(channel);
        final ChannelPartnerConfig channelPartnerConfig = channelConfig.getChannelPartnerConfig();
        ValidateUtil.checkArgument(channelPartnerConfig != null, ResponseEnum.CHANNEL_CONFIG_NULL, "渠道配置为空");
        ValidateUtil.validate(channelPartnerConfig);
        return channelPartnerConfig;

    }
}
