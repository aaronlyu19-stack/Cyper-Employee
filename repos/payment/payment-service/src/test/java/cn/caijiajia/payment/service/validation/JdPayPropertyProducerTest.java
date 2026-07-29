package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.domain.bo.manage.JdPayProperty;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.domain.bo.manage.fieldmodule.FileModule;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.JdPayPropertyProducer;
import org.junit.Test;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

public class JdPayPropertyProducerTest {

    @Test
    public void test(){
        JdPayPropertyProducer jdPayPropertyProducer = new JdPayPropertyProducer();
        Map<String, PayChannelField> map = new HashMap<>();

        map.put("agreementNo",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        map.put("customerNo",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("1242131").build());
        map.put("signKey",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        map.put("md5key",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        map.put("keyStorePassWord",PayChannelField.builder().type(PayChannelFieldType.TEXT).value("12413").build());
        FileModule fileModule = FileModule.builder().localPath("/Users/admin/Downloads").build();
        map.put("priKeyStoreName",PayChannelField.builder().type(PayChannelFieldType.FILE).value("bdsftp").module(fileModule).build());
        map.put("pubKeyStoreName",PayChannelField.builder().type(PayChannelFieldType.FILE).value("bdsftp").module(fileModule).build());
        String merchantId = "12312312";
        JdPayProperty jdPayProperty = jdPayPropertyProducer.of(map,merchantId);
        Assert.isTrue("12413".equals(jdPayProperty.getAgreementNo()), "agreementNo error");
    }
}
