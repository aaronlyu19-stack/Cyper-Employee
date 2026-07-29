package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.KuaiQianPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcPathFileName;
import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class KuaiQianPayPropertyProducer implements IPayChannelPropertyProducer<KuaiQianPayProperty> {

    @Override
    public KuaiQianPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        KuaiQianPayProperty property = new KuaiQianPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setTerminalId(calcText(map.get("terminalId")));
        property.setPriKeyStoreName(calcPathFileName(map.get("priKeyStoreName")));
        property.setKeyStorePassWord(calcText(map.get("keyStorePassWord")));
        return property;
    }
}
