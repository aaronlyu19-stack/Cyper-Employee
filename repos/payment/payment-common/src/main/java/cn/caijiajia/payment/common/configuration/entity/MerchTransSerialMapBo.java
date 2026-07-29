package cn.caijiajia.payment.common.configuration.entity;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Data;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.BooleanUtils;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-01-28
 */
@Data
public class MerchTransSerialMapBo {
    private Map<ThirdPartyChannel, Boolean> onTransSerial;
    private Map<ThirdPartyChannel, Boolean> onBizSerial;
    private Map<ThirdPartyChannel, Boolean> onMerchSerial;

    private static boolean containersContain(ThirdPartyChannel thirdPartyChannel, Map<ThirdPartyChannel, Boolean> container) {
        if (MapUtils.isEmpty(container)) {
            return false;
        } else {
            return BooleanUtils.isTrue(container.get(thirdPartyChannel));
        }
    }

    public boolean transSerialContain(ThirdPartyChannel thirdPartyChannel) {
        return containersContain(thirdPartyChannel, onTransSerial);
    }

    public boolean bizSerialContain(ThirdPartyChannel thirdPartyChannel) {
        return containersContain(thirdPartyChannel, onBizSerial);
    }

}
