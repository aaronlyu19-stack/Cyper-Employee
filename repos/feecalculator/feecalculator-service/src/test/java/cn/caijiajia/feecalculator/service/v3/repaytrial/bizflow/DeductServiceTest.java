package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow;

import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.sunline.feignclient.model.tfc.AdjustAmountInfoBoFeign;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;


public class DeductServiceTest extends CommonBaseTest {

    @InjectMocks
    private DeductService deductService;

    @Test
    public void buildTrialDeduct() {
    }

    @Test
    public void deductDistributionByPlan() {
//        deductService.deductDistributionByPlan();
    }

    @Test
    public void buildRepaymentDetail() {
//        deductService.buildRepaymentDetail();
    }

    @Test
    public void empty() throws IllegalAccessException {
        AdjustAmountInfoBoFeign adjustAmountInfoBoFeign = null;
        Assert.assertTrue(deductService.empty(adjustAmountInfoBoFeign));
        adjustAmountInfoBoFeign = new AdjustAmountInfoBoFeign();
        Assert.assertTrue(deductService.empty(adjustAmountInfoBoFeign));
        adjustAmountInfoBoFeign.setChangeLeftValue(0);
        adjustAmountInfoBoFeign.setChangeValue(0);
        adjustAmountInfoBoFeign.setPostLeftValue(0);
        adjustAmountInfoBoFeign.setPostValue(0);
        Assert.assertTrue(deductService.empty(adjustAmountInfoBoFeign));
        adjustAmountInfoBoFeign.setChangeValue(1);
        Assert.assertFalse(deductService.empty(adjustAmountInfoBoFeign));
    }

}