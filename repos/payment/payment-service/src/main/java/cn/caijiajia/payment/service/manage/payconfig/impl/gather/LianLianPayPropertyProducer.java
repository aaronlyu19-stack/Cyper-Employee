package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.LianLianPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class LianLianPayPropertyProducer implements IPayChannelPropertyProducer<LianLianPayProperty> {

    @Override
    public LianLianPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        LianLianPayProperty property = new LianLianPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setPrivateKey(calcText(map.get("privateKey")));
        property.setPublicKey(calcText(map.get("publicKey")));
        return property;
    }
}
