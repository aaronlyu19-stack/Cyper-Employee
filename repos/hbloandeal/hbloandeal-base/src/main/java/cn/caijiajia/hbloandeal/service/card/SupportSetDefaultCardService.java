package cn.caijiajia.hbloandeal.service.card;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.hbloandeal.configuration.Configs;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class SupportSetDefaultCardService {

    private static final String BANK_ASSET_SEPARATOR = "-";

    @Autowired
    private Configs configs;

    /**
     * 通过资金配置中心判断资方是否支持设定还卡
     *
     * @param bank
     * @return
     */
    public boolean isSupportSetDefaultCard(String bank) {
        final String keyPrefix = bank + BANK_ASSET_SEPARATOR;
        Map<String, LendRule> fundsPartners = configs.getFundsPartnerConfig();
        for (Map.Entry<String, LendRule> entry : fundsPartners.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith(keyPrefix)) {
                return Boolean.TRUE.equals(entry.getValue().getAssetRepayCardConfig());
            }
        }

        return false;
    }


    public boolean isSupportSetDefaultCard(String bank, String assetId) {
        if (0 == configs.getBankIsOut() || null == assetId) {
            return isSupportSetDefaultCard(bank);
        }
        final String keyPrefix = bank + BANK_ASSET_SEPARATOR + assetId;
        Map<String, LendRule> fundsPartners = configs.getFundsPartnerConfig();
        for (Map.Entry<String, LendRule> entry : fundsPartners.entrySet()) {
            String key = entry.getKey();
            if (key.equalsIgnoreCase(keyPrefix)) {
                return Boolean.TRUE.equals(entry.getValue().getAssetRepayCardConfig());
            }
        }
        return isSupportSetDefaultCard(bank);
    }

    /**
     * 读前置自己的配置
     *
     * @param bank
     * @return
     */
    private boolean isOut(String bank) {
        return bank != null && configs.getCardCallBankgatewaybanks() != null && configs.getCardCallBankgatewaybanks().contains(bank);
    }

    /**
     * 通过资金配置中心判断资方是否支持设定还卡
     *
     * @param bank
     * @return
     */
    public boolean isOutDefaultCard(String bank, String assetId) {
        if (0 == configs.getBankIsOut()) {
            return isOut(bank);
        }
        if (null == assetId) {
            return isSupportSetDefaultCard(bank);
        }
        final String keyPrefix = bank + BANK_ASSET_SEPARATOR + assetId;
        Map<String, LendRule> fundsPartners = configs.getFundsPartnerConfig();
        for (Map.Entry<String, LendRule> entry : fundsPartners.entrySet()) {
            String key = entry.getKey();
            if (key.equalsIgnoreCase(keyPrefix)) {
                return Boolean.TRUE.equals(entry.getValue().getAssetRepayCardConfig());
            }
        }
        return isSupportSetDefaultCard(bank);
    }

}
