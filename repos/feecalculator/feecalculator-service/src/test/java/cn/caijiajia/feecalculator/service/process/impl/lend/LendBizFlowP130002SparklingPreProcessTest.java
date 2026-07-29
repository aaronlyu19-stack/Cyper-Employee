package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.feecalculator.service.CommonBaseTest;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.CycleType;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.InjectMocks;

import java.util.Date;
import java.util.List;

public class LendBizFlowP130002SparklingPreProcessTest extends CommonBaseTest {

    @InjectMocks
    private LendBizFlowP130002SparklingPreProcess sparklingPreProcess;


    @Test
    public void getCycleInterval() {
        Assert.assertEquals(3, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.D, 3));
        Assert.assertEquals(30, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.M, 1));
        Assert.assertEquals(61, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.M, 2));
        Assert.assertEquals(120, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.M, 4));
        Assert.assertEquals(365, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.Y, 1));
        Assert.assertEquals(731, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.Y, 2));
        Assert.assertEquals(1096, (int) sparklingPreProcess.getCycleIntervalDays(new Date(), CycleType.Y, 3));
    }

    @Test
    public void testGetFreeStages() {
        ProductSub productSub = new ProductSub();
        productSub.setRepFreePeriodType("A");
        productSub.setRepFreePeriodValue(5);
        int totalStage = 12;
        List<Integer> a = sparklingPreProcess.getFreeStages(totalStage, productSub);
        System.out.println(a);
    }
}