package cn.caijiajia.payment.service.manage.payconfig.impl.gather;

import cn.caijiajia.payment.domain.bo.manage.BaiduPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelPropertyProducer;
import com.google.common.base.Preconditions;
import org.springframework.util.StringUtils;

import java.util.Map;

import static cn.caijiajia.payment.util.FieldHandler.calcText;
import static cn.caijiajia.payment.util.FieldHandler.calcTextNocheck;

/**
 * @author liMingLiang
 * @date 2019/12/17
 */
public class BaiduPayPropertyProducer implements IPayChannelPropertyProducer<BaiduPayProperty> {

    @Override
    public BaiduPayProperty of(Map<String, PayChannelField> map, String merchantId) {
        BaiduPayProperty property = new BaiduPayProperty();
        property.setMerchantId(Preconditions.checkNotNull(merchantId));
        property.setSignKey(calcText(map.get("signKey")));
        if (!StringUtils.isEmpty(calcTextNocheck(map.get("payorBankNo")))) {
            property.setPayorBankNo(calcText(map.get("payorBankNo")));
        }
        if (!StringUtils.isEmpty(calcTextNocheck(map.get("payorBankNoCode")))) {
            property.setPayorBankNoCode(calcText(map.get("payorBankNoCode")));
        }
        return property;
    }
}
