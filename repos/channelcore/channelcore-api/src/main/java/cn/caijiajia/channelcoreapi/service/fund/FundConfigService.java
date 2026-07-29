package cn.caijiajia.channelcoreapi.service.fund;

import cn.caijiajia.channelcoreapi.constants.SystemOrg;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigFundPartnerBO;
import cn.caijiajia.channelcoreapi.domain.fundcore.FundConfigLendConfigBO;
import cn.caijiajia.channelcoreapi.integration.DelegatorFactory;
import cn.caijiajia.channelcoreapi.integration.fundconfig.IFundConfigDelegator;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <pre>
 * 资金配置服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/3/7
 */
@Slf4j
@Service("apiFundConfigService")
public class FundConfigService implements InitializingBean {

    /**
     * 渠道与资产银行关系
     */
    private static final Map<String, List<String>> CHANNEL_ASSET_BANK = Maps.newHashMap();
    /**
     * 渠道与资产ID关系
     */
    private static final Map<String, List<String>> CHANNEL_ASSET_ID = Maps.newHashMap();

    /**
     * 渠道与资产名关系
     */
    private static final Map<String, List<String>> CHANNEL_ASSET_BANK_NAME = Maps.newHashMap();

    @Autowired
    private DelegatorFactory delegatorFactory;
    @Value("${channel.system.org:HB}")
    private String systemOrg;

    /**
     * 获取渠道与资产银行关系
     *
     * @return Map<String, List < String>>
     */
    public Map<String, List<String>> getChannelAssetBank() {
        return CHANNEL_ASSET_BANK;
    }

    /**
     * 获取渠道与资产ID关系
     *
     * @return Map<String, List < String>>
     */
    public Map<String, List<String>> getChannelAssetId() {
        return CHANNEL_ASSET_ID;
    }

    /**
     * 获取渠道与资产ID关系
     *
     * @return Map<String, List < String>>
     */
    public Map<String, List<String>> getChannelAssetBankName() {
        return CHANNEL_ASSET_BANK_NAME;
    }

    /**
     * 刷新渠道资产银行信息。该方法通过调用远程服务获取资金方列表及放款配置，并根据这些信息更新渠道资产银行映射和渠道资产ID映射。
     * 这个方法是同步的，保证在多线程环境下的数据一致性。
     */
    public synchronized void refreshChannelAssetBank() {
        IFundConfigDelegator fundConfigDelegator = delegatorFactory.getDelegator(IFundConfigDelegator.class);
        // 初始化资产银行映射和资产ID映射
        Map<String, List<String>> assetBankMap = Maps.newHashMap();
        Map<String, List<String>> assetIdMap = Maps.newHashMap();
        Map<String, List<String>> assetBankNameMap = Maps.newHashMap();
        // 调用远程服务获取资金方列表
        final List<FundConfigFundPartnerBO> fundConfigFundPartnerBOList = fundConfigDelegator.fundPartnerList();
        // 如果获取资金方列表失败，记录错误日志并返回
        if (CollectionUtils.isEmpty(fundConfigFundPartnerBOList)) {
            log.error("获取资金方列表失败！");
            return;
        }
        // 遍历每个资金方，获取并处理其放款配置
        for (FundConfigFundPartnerBO fundConfigFundPartner : fundConfigFundPartnerBOList) {
            // 如果资金方总开关未打开，则跳过处理
            if (fundConfigFundPartner == null || BooleanUtils.isNotTrue(fundConfigFundPartner.getTotalSwitch())) {
                continue;
            }
            // 调用远程服务获取资金方放款配置
            FundConfigLendConfigBO lendConfig = fundConfigDelegator.getLendConfig(fundConfigFundPartner.getBankCode(), fundConfigFundPartner.getAssetId());
            // 如果获取放款配置失败，记录警告日志并跳过处理
            if (lendConfig == null || lendConfig.getFundBasicConfigModule() == null) {
                log.warn("{}获取资金方放款配置失败！", fundConfigFundPartner.getBankCode());
                continue;
            }
            // 处理支持的渠道信息，构建映射
            List<String> supportChannels = lendConfig.getFundBasicConfigModule().getSupportChannels();
            if (CollectionUtils.isEmpty(supportChannels)) {
                log.warn("{}获取资金方支持渠道配置失败！", fundConfigFundPartner.getBankCode());
                continue;
            }
            // 如果支持渠道为空，则跳过当前资金方
            for (String supportChannel : supportChannels) {
                // 更新资产银行映射
                if (assetBankMap.containsKey(supportChannel)) {
                    if (!assetBankMap.get(supportChannel).contains(fundConfigFundPartner.getBankCode())) {
                        assetBankMap.get(supportChannel).add(fundConfigFundPartner.getBankCode());
                        assetBankNameMap.get(supportChannel).add(fundConfigFundPartner.getBankName());
                    }
                } else {
                    assetBankMap.put(supportChannel, Lists.newArrayList(fundConfigFundPartner.getBankCode()));
                    assetBankNameMap.put(supportChannel, Lists.newArrayList(fundConfigFundPartner.getBankName()));
                }
                // 更新资产ID映射
                if (assetIdMap.containsKey(supportChannel)) {
                    if (!assetIdMap.get(supportChannel).contains(fundConfigFundPartner.getAssetId())) {
                        assetIdMap.get(supportChannel).add(fundConfigFundPartner.getAssetId());
                    }
                } else {
                    assetIdMap.put(supportChannel, Lists.newArrayList(fundConfigFundPartner.getBankCode()));
                }
            }
        }
        // 更新成员变量
        CHANNEL_ASSET_BANK.putAll(assetBankMap);
        CHANNEL_ASSET_BANK_NAME.putAll(assetBankNameMap);
        CHANNEL_ASSET_ID.putAll(assetIdMap);
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if (SystemOrg.HB.name().equals(systemOrg)) {
            this.refreshChannelAssetBank();
        }
    }
}
