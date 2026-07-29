package cn.caijiajia.lendengine.rpcservice.fundconfig;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.fundconfig.common.base.ResponseWrapper;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.fundconfig.feignclient.FundConfigFeignClient;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.lendcommonservice.util.LELog;
import cn.caijiajia.lendengine.lendcommonservice.util.dto.LogPayLoad;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * 调用fundconfig获取资金配置中心内容相关处理类
 * 
 * @author 黄昊
 * @date 2023-10-20 10:46
 */
@Service
@Slf4j
public class FundConfigService implements InitializingBean {

    @Autowired
    private FundConfigFeignClient fundConfigFeignClient;

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    // 资金配置缓存
    private LoadingCache<String, Optional<FundConfigLendConfig>> lendConfigCache;
    private LoadingCache<String, Optional<FundConfigBasicConfig>> basicConfigCache;


    @Override
    public void afterPropertiesSet() throws Exception {
        this.lendConfigCache = CacheBuilder.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .initialCapacity(400)
                .maximumSize(400)
                .build(new CacheLoader<String, Optional<FundConfigLendConfig>>() {
                    @Override
                    public Optional<FundConfigLendConfig> load(String key) throws Exception {
                        return Optional.ofNullable(getFundConfigLendConfig(key));
                    }
                });
        this.basicConfigCache = CacheBuilder.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .initialCapacity(400)
                .maximumSize(400)
                .build(new CacheLoader<String, Optional<FundConfigBasicConfig>>() {
                    @Override
                    public Optional<FundConfigBasicConfig> load(String key) throws Exception {
                        return Optional.ofNullable(getFundConfigBasicConfig(key));
                    }
                });
    }

    /**
     * 获取默认兜底断直连模式
     *
     * @param assetBank
     * @param assetId
     * @return
     */
    public String buildDefaultFundLendMode(String assetBank, String assetId) {
        try {
            if (StringUtils.isBlank(assetBank) || StringUtils.isBlank(assetId)) {
                return FundLendModeEnum.NORMAL.name();
            }
            FundConfigBasicConfig fundConfigBasicConfig = getBasicConfig(assetBank, assetId);
            boolean confNull = Objects.isNull(fundConfigBasicConfig)
                    || Objects.isNull(fundConfigBasicConfig.getPartnerBasicConfigModule())
                    || Objects.isNull(fundConfigBasicConfig.getPartnerBasicConfigModule().getCutLineBackupModel());
            if (confNull) {
                LELog.warn(log, null, () -> LogPayLoad.of("获取默认兜底断直连模式为空", assetBank + assetId));
                return FundLendModeEnum.NORMAL.name();
            }
            String cutLineBackupModel = fundConfigBasicConfig.getPartnerBasicConfigModule().getCutLineBackupModel();
            return FundLendModeEnum.transferMode(cutLineBackupModel);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取默认兜底断直连模式异常", assetBank + assetId));
            return FundLendModeEnum.NORMAL.name();
        }
    }

    /**
     * 获取资方配置信息
     * @param bank 资方名称
     * @param assetId   资金包
     * @return 资方配置信息
     */
    public PartnerBasicConfigModule getPartnerBasicConfigModule(String bank, String assetId) {
        FundConfigBasicConfig basicConfig = getBasicConfig(bank, assetId);
        // 如果基本配置信息为空，则直接返回
        if (null == basicConfig) {
            return null;
        }
        return basicConfig.getPartnerBasicConfigModule();
    }
    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param bank    资方名称
     * @param assetId 资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    public FundConfigLendConfig getLendConfig(String bank, String assetId) {
        String key = bank + "-" + assetId;
        return getLendConfig(key);
    }

    /**
     * 是否支持随借随还
     *
     * @param assetBank 资方名称
     * @param assetProductId 资金包ID
     * @return true 支持随借随还，false 不支持
     */
    public boolean supportLoanAndPay(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetProductId);
        return supportLoanAndPay(lendConfig);
    }

    /**
     * 是否支持随借随还
     *
     * @param lendConfig    资金配置中心借款配置
     * @return true 支持随借随还，false 不支持
     */
    public static boolean supportLoanAndPay(FundConfigLendConfig lendConfig) {
        if (lendConfig == null) {
            return false;
        }
        String financialProductList = lendConfig.getFundBasicConfigModule().getFinancialProducts();
        return  financialProductList.contains("BALANCE_TRANSFER_ANY_REPAY") || financialProductList.contains("CASH_ANY_REPAY");
    }

    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param bankAssetId 资方名称-资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    public FundConfigLendConfig getLendConfig(String bankAssetId) {
        try {
            return this.lendConfigCache.get(bankAssetId).orElse(null);
        } catch (Exception e) {
            FundConfigLendConfig fundConfigLendConfig = this.getFundConfigLendConfig(bankAssetId);
            this.lendConfigCache.put(bankAssetId, Optional.ofNullable(fundConfigLendConfig));
            if (null == fundConfigLendConfig) {
                LELog.warn(log, e, () -> LogPayLoad.of("获取缓存「LendConfig」信息异常", bankAssetId));
            }
            return fundConfigLendConfig;
        }
    }

    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param bank    资方名称
     * @param assetId 资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    public FundConfigBasicConfig getBasicConfig(String bank, String assetId) {
        String key = bank + "-" + assetId;
        return getBasicConfig(key);
    }


    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param bankAssetId 资方名称-资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    public FundConfigBasicConfig getBasicConfig(String bankAssetId) {
        try {
            return this.basicConfigCache.get(bankAssetId).orElse(null);
        } catch (Exception e) {
            LELog.warn(log, e, () -> LogPayLoad.of("获取缓存「BasicConfig」信息异常", bankAssetId));
            FundConfigBasicConfig fundConfigBasicConfig = getFundConfigBasicConfig(bankAssetId);
            this.basicConfigCache.put(bankAssetId, Optional.ofNullable(fundConfigBasicConfig));
            if (null == fundConfigBasicConfig) {
                LELog.warn(log, e, () -> LogPayLoad.of("获取缓存「BasicConfig」信息异常", bankAssetId));
            }
            return fundConfigBasicConfig;
        }
    }

    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param key 资方名称-资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    private FundConfigLendConfig getFundConfigLendConfig(String key) {
        String[] split = key.split("-");
        if (split.length != 2) {
            return null;
        }
        FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(split[0], split[1]);
        if (lendConfig == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("获取资金配置中心「FundConfigLendConfig」信息为空", key));
            ResponseWrapper<FundConfigLendConfig> lendConfigRpcResp = fundConfigFeignClient.getLendConfig(split[0], split[1]);
            lendConfig = lendConfigRpcResp.checkIsSuccess() ? lendConfigRpcResp.getData() : null;
        }
        return lendConfig;
    }

    /**
     * 根据资方和资金包ID获取资金配置信息
     *
     * @param key 资方名称-资金包ID
     * @return 返回资金配置信息，如果获取过程中出现异常或无法成功获取配置，则返回null
     */
    private FundConfigBasicConfig getFundConfigBasicConfig(String key) {
        String[] split = key.split("-");
        if (split.length != 2) {
            return null;
        }
        FundConfigBasicConfig basicConfig = fundWorkshopConfigClient.getBasicConfig(split[0], split[1]);
        if (basicConfig == null) {
            LELog.warn(log, null, () -> LogPayLoad.of("获取资金配置中心「FundConfigBasicConfig」信息为空", key));
            ResponseWrapper<FundConfigBasicConfig> basicConfigRpcResp = fundConfigFeignClient.getBasicConfig(split[0], split[1]);
            basicConfig = basicConfigRpcResp.checkIsSuccess() ? basicConfigRpcResp.getData() : null;
        }
        return basicConfig;
    }

}
