package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.AllInPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcLocalPath;
import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class AllInPayPropertyProducer implements IPayChannelPropertyProducer<AllInPayProperty> {

    @Override
    public AllInPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        AllInPayProperty property = new AllInPayProperty();
        property.setUserName(calcText(map.get("userName")));
        property.setUserPass(calcText(map.get("userPass")));
        property.setPriKeyStorePath(calcLocalPath(map.get("priKeyStoreName")));
        property.setKeyStorePassWord(calcText(map.get("keyStorePassWord")));
        property.setPubKeyStorePath(calcLocalPath(map.get("pubKeyStoreName")));
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        return property;
    }
}
