package cn.caijiajia.hbloandeal.service;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author: 黄昊
 * @date: 2025/11/26 3:41 PM
 * @description: 资金配置中心信息读取处理类
 */
@Service
public class FundConfigService {

    @Autowired
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    /**
     * 获取资金配中心配置信息
     *
     * @param assetBank      资方bank 编码
     * @param assetProductId 资方资金包id
     */
    public FundConfigLendConfig getLendConfig(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = fundWorkshopConfigClient.getLendConfig(assetBank, assetProductId);
        if (Objects.isNull(lendConfig)) {
            return null;
        } else {
            return lendConfig;
        }
    }

    /**
     * 获取资金配置中心资方的supportCard属性（是否获取资方支持卡列表）
     *
     * @param assetBank      资方
     * @param assetProductId 资金报
     * @return true/false
     */
    public Boolean supportCardsQueryAsset(String assetBank, String assetProductId) {
        FundConfigLendConfig lendConfig = getLendConfig(assetBank, assetProductId);
        if (Objects.isNull(lendConfig) || Objects.isNull(lendConfig.getCardConfigModule())) {
            return false;
        }
        return BooleanUtils.isTrue(lendConfig.getCardConfigModule().getSupportCards());
    }
}
