package cn.caijiajia.paymentengine.service.common.impl;

import cn.caijiajia.paymentengine.common.configuration.PaymentengineConfigs;
import cn.caijiajia.paymentengine.service.common.ICommonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @desc:
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/5/20 17:05
 **/
@Service
@Slf4j
public class ICommonServiceImpl implements ICommonService {

    private static final String LIGHT_ASSET = "lightAsset";
    @Autowired
    private PaymentengineConfigs configs;

    /**
     * * 判断资产属性是否是轻资产
     */
    @Override
    public boolean isLightAsset(String assetBank, String assetId) {
        String assetKey = assetBank + "-" + assetId;
        if (configs.getFundsPartnerConfig() != null && configs.getFundsPartnerConfig().containsKey(assetKey)) {
            return LIGHT_ASSET.equals(configs.getFundsPartnerConfig().get(assetKey).getAssetsAttribute());
        }
        return false;
    }
}
