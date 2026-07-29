package cn.caijiajia.feecalculator.service.v2.repaytrial;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.PeriodAmountMapping;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Test;

import java.math.BigDecimal;
import java.util.List;

public class FundCoreServiceTest {

    @Test
    public void getConfigsCapitalIRR() {

        LendRule lendRule = LendRule.builder()
                .rate(BigDecimal.valueOf(25.55))
                .build();

        List<PeriodAmountMapping> periodAmountMapping = Lists.newArrayList();
        lendRule.setPeriodAmountMapping(periodAmountMapping);
        PeriodAmountMapping periodAmountMapping_3 = new PeriodAmountMapping();
        PeriodAmountMapping periodAmountMapping_6 = new PeriodAmountMapping();
        periodAmountMapping.add(periodAmountMapping_3);
        periodAmountMapping.add(periodAmountMapping_6);

        periodAmountMapping_3.setPeriodCapitalCost(null);
        periodAmountMapping_3.setPeriod(3);
        periodAmountMapping_6.setPeriodCapitalCost(BigDecimal.valueOf(13.33));
        periodAmountMapping_6.setPeriod(6);

        BigDecimal rate_3 = FundCoreService.getConfigsCapitalIRR(lendRule, 3);
        BigDecimal rate_6 = FundCoreService.getConfigsCapitalIRR(lendRule, 6);
        lendRule.setPeriodAmountMapping(null);
        BigDecimal rate_empty = FundCoreService.getConfigsCapitalIRR(lendRule, 6);

        Assert.assertEquals(rate_3,BigDecimal.valueOf(0.2555));
        Assert.assertEquals(rate_6,BigDecimal.valueOf(0.1333));
        Assert.assertEquals(rate_empty, BigDecimal.valueOf(0.2555));
    }
}