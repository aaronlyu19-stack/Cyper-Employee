package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcLocalPath;
import static cn.caijiajia.payment.util.FieldHandler.calcPathFileName;
import static cn.caijiajia.payment.util.FieldHandler.calcText;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class JdPayPropertyProducer implements IPayChannelPropertyProducer<JdPayProperty> {

    @Override
    public JdPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        JdPayProperty property = new JdPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setAgreementNo(calcText(map.get("agreementNo")));
        property.setCustomerNo(calcText(map.get("customerNo")));
        property.setSignKey(calcText(map.get("signKey")));
        property.setMd5key(calcText(map.get("md5key")));
        property.setKeyStorePassWord(calcText(map.get("keyStorePassWord")));
        property.setPriKeyStorePath(calcLocalPath(map.get("priKeyStoreName")));
        property.setPubKeyStorePath(calcLocalPath(map.get("pubKeyStoreName")));
        property.setPriKeyStoreName(calcPathFileName(map.get("priKeyStoreName")));
        property.setPubKeyStoreName(calcPathFileName(map.get("pubKeyStoreName")));
        return property;
    }
}
