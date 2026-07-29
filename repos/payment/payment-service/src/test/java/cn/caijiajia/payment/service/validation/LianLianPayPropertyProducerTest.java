package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.LianLianPayPropertyProducer;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class LianLianPayPropertyProducerTest {

    @Test
    public void test(){
        LianLianPayPropertyProducer lianLianPayPropertyProducer = new LianLianPayPropertyProducer();
        Map<String, PayChannelField> map = new HashMap<>();
        map.put("privateKey",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        map.put("publicKey",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("1242131").build());
        String merchantId = "12312312";
        lianLianPayPropertyProducer.of(map,merchantId);
        Assert.assertTrue(Boolean.TRUE);
    }
}
