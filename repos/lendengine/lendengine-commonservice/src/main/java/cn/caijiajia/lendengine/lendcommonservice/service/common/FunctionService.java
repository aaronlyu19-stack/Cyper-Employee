package cn.caijiajia.lendengine.lendcommonservice.service.common;

import cn.caijiajia.cardengine.common.constant.BizTypeCode;
import cn.caijiajia.feign.threadlocal.HttpClientThreadLocal;
import cn.caijiajia.lendengine.client.delegator.FeatureQueryServiceDelegator;
import cn.caijiajia.lendengine.client.delegator.MagicQueryServiceDelegator;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class FunctionService {

    @Autowired
    private MagicQueryServiceDelegator magicQueryServiceDelegator;

    @Autowired
    private FeatureQueryServiceDelegator featureQueryServiceDelegator;

    @Autowired
    private LcConfigs configs;

    private static String BT_TAG = "u_featurehub_feature_clc_usr_cus_bt_prd_tag_UID";

    private static String CASH_TAG = "u_featurehub_feature_clc_usr_cus_csh_prd_tag_UID";

    /**
     * 从标签平台获取
     *
     * @param uid
     * @param businessType
     * @return
     */
    public String getProductFormTagPlatform(String uid, String businessType) {
        try {
            if (LEGraySwitchUtil.isSwitchOn(LEFunSwitchCode.APR_NEW_PRODUCT_SWITCH, uid, configs.getFunGraySwitch())) {
                HttpClientThreadLocal.setConnectTimeout(200);
                HttpClientThreadLocal.setReadTimeout(200);
                String key = BizTypeCode.isBalanceTransfer(businessType) ? BT_TAG : (BizTypeCode.isCash(businessType) ? CASH_TAG : null);
                if (StringUtils.isNotBlank(key)) {
                    // 特征获取
                    return featureQueryServiceDelegator.getFeatureValue(uid, key);
                }
            }
        } catch (Exception e) {
            log.warn("get product value from tag platform error", e);
        }
        return null;
    }

}
