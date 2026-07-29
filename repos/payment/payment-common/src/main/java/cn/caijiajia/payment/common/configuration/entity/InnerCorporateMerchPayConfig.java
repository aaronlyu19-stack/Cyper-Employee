package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.configuration.entity.merchpay.InnerConfigComponent;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-03-27
 */
@Data
public class InnerCorporateMerchPayConfig {

    private static final String DEFAULT = "DEFAULT_BIZ_CODE";

    /**
     * 分渠道配置
     */
    private Map<String, InnerConfigComponent> bizCodeConfigMap;
    /**
     * 银行编码配置
     */
    private Map<String, String> bankCodeMap;


    public InnerConfigComponent getByBizCode(String bizCode) {
        if (StringUtils.isBlank(bizCode)) {
            return getDefaultConfig();
        }
        InnerConfigComponent config = MapUtils.getObject(bizCodeConfigMap, bizCode);
        if (config != null) {
            return config;
        }
        return getDefaultConfig();
    }

    private InnerConfigComponent getDefaultConfig() {
        return MapUtils.getObject(bizCodeConfigMap, DEFAULT);
    }
}
