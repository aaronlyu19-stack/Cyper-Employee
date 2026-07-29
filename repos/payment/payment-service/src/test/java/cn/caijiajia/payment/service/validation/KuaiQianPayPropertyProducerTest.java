package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.KuaiQianPayPropertyProducer;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.LianLianPayPropertyProducer;
import org.junit.Assert;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class KuaiQianPayPropertyProducerTest {

    @Test
    public void test(){
        KuaiQianPayPropertyProducer kuaiQianPayPropertyProducer = new KuaiQianPayPropertyProducer();
        Map<String, PayChannelField> map = new HashMap<>();
        map.put("terminalId",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        map.put("keyStorePassWord",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        FileModule fileModule = FileModule.builder().localPath("/Users/admin/Downloads").build();
        map.put("priKeyStoreName",PayChannelField.builder().type(PayChannelFieldType.FILE).value("bdsftp").module(fileModule).build());
        String merchantId = "12312312";
        kuaiQianPayPropertyProducer.of(map,merchantId);
        Assert.assertTrue(Boolean.TRUE);
    }
}
