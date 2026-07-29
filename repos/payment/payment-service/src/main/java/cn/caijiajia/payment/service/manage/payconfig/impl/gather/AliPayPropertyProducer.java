package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.AliPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class AliPayPropertyProducer implements IPayChannelPropertyProducer<AliPayProperty> {

    @Override
    public AliPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        AliPayProperty property = new AliPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setAppId(calcText(map.get("appId")));
        return property;
    }
}
