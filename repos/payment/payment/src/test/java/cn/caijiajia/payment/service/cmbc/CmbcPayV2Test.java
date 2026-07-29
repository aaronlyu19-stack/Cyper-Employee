package cn.caijiajia.payment.service.cmbc;

import cn.caijiajia.payment.common.configuration.entity.CmbcMerchPayLimitConfig;
import cn.caijiajia.payment.util.TimeUtils;
import org.junit.Assert;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.test.context.junit4.SpringJUnit4ClassRunner;

@Ignore
@RunWith(SpringJUnit4ClassRunner.class)
//@ContextConfiguration(locations = {"classpath:applicationContext.xml"})
public class CmbcPayV2Test {

    @Test
    public void testNormalCmbcPayDisabled(){
        // 营业时间：00:10-23:45
        CmbcMerchPayLimitConfig cmbcMerchPayLimitConfig = new CmbcMerchPayLimitConfig();
        cmbcMerchPayLimitConfig.setOpenTimeStart("22:10");
        cmbcMerchPayLimitConfig.setOpenTimeEnd("23:10");
        boolean b = cmbcPayDisabled(cmbcMerchPayLimitConfig);
        Assert.assertEquals(false, b);
    }

    @Test
    public void testDarkTime() {
        // 营业时间 23:45-00:10
        CmbcMerchPayLimitConfig cmbcMerchPayLimitConfig = new CmbcMerchPayLimitConfig();
        cmbcMerchPayLimitConfig.setOpenTimeStart("23:45");
        cmbcMerchPayLimitConfig.setOpenTimeEnd("00:10");
        boolean b = cmbcPayDisabled(cmbcMerchPayLimitConfig);
        Assert.assertEquals(false, b);
    }

    public boolean cmbcPayDisabled(CmbcMerchPayLimitConfig cmbcMerchPayLimitConfig) {
        if (cmbcMerchPayLimitConfig == null) {
            return false;
        }
        String start = cmbcMerchPayLimitConfig.getOpenTimeStart();
        String end = cmbcMerchPayLimitConfig.getOpenTimeEnd();
        return TimeUtils.timeNotInRange(start, end);
    }
}
