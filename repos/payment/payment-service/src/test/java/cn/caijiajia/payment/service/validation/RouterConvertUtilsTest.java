package cn.caijiajia.payment.service.validation;

import cn.caijiajia.payment.common.constant.inner.PayChannelFieldType;
import cn.caijiajia.payment.domain.bo.manage.field.PayChannelField;
import cn.caijiajia.payment.service.manage.payconfig.impl.gather.LianLianPayPropertyProducer;
import cn.caijiajia.payment.service.userpay.util.RouterConvertUtils;
import org.junit.Test;
import org.springframework.util.Assert;

import java.util.HashMap;
import java.util.Map;

public class RouterConvertUtilsTest {
    @Test
    public void test(){

        org.junit.Assert.assertTrue(RouterConvertUtils.toBoolean("true"));
        Assert.isNull(RouterConvertUtils.toBoolean(null));
        RouterConvertUtils.toInteger("1");
        RouterConvertUtils.parseFact("");
        RouterConvertUtils.toStr("");
     }
}
