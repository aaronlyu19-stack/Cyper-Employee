package cn.caijiajia.payment.common.configuration;

import cn.caijiajia.payment.common.configuration.entity.merchpay.PayMgrConfigComponent;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-04-26
 */
@Data
public class PayMgrCorporateMerchPayConfig {
    /**
     * 分渠道配置，key为配置项Id
     */
    private Map<String, PayMgrConfigComponent> bizCodeConfigMap;

    public PayMgrConfigComponent getByBizCode(String bizCode) {
        if (StringUtils.isBlank(bizCode)) {
            return null;
        }
        return MapUtils.getObject(bizCodeConfigMap, bizCode);
    }
}
