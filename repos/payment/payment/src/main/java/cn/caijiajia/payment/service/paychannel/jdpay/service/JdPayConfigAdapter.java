package cn.caijiajia.payment.service.paychannel.jdpay.service;

import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.service.manage.payconfig.IPayChannelConfigGather;
import com.google.common.collect.Maps;
import org.apache.http.util.Args;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @author liMingLiang
 * @date 2019-07-03
 */
@Service
public class JdPayConfigAdapter {

    @Autowired
    private IPayChannelConfigGather payChannelConfigGather;

    public Map<String, String> jdPayConfigOfMerchantId(String merchantId) {
        Args.notBlank(merchantId, "merchantId 不能为空");

        JdPayProperty property = payChannelConfigGather.safetyJdPayPropertyByMerchantId(merchantId);
        return buildPropertyMap(property);
    }

    private Map<String, String> buildPropertyMap(JdPayProperty property) {
        Map<String, String> map = Maps.newHashMap();
        map.put("merchant_no", property.getMerchantId());
        map.put("agreement_no", property.getAgreementNo());
        map.put("customer_no", property.getCustomerNo());
        map.put("md5key", property.getMd5key());
        map.put("shaKey", property.getSignKey());
        map.put("keyStorePassWord", property.getKeyStorePassWord());
        map.put("priKeyStoreName", property.getPriKeyStoreName());
        map.put("pubKeyStoreName", property.getPubKeyStoreName());
        return map;
    }
}
