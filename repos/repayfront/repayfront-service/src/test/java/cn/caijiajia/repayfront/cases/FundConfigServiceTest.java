package cn.caijiajia.repayfront.cases;

import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.repayfront.configuration.dto.PayToolFundConfig;
import org.apache.commons.lang3.BooleanUtils;
import org.junit.Assert;
import org.junit.Test;

import java.util.Optional;

//@SpringBootApplication
//@EnableDiscoveryClient
//@ComponentScan({"cn.caijiajia","cn.sunline"})
//@ConfigurationProperties(value = "application-local.properties")
//@ImportResource({"classpath:applicationContext.xml"})
public class FundConfigServiceTest {

    @Test
    public void repayDarkPeriod() {
        Optional<LendRule.RepaymentDarkPeriod> repaymentDarkPeriod1 = Optional.of(LendRule.builder().build())
                .map(LendRule::getRepaymentDarkPeriod)
                .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()));
        Assert.assertFalse(repaymentDarkPeriod1.isPresent());

        Optional<LendRule.RepaymentDarkPeriod> repaymentDarkPeriod2 = Optional.of(LendRule.builder().repaymentDarkPeriod(LendRule.RepaymentDarkPeriod.builder().build()).build())
                .map(LendRule::getRepaymentDarkPeriod)
                .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()));
        Assert.assertFalse(repaymentDarkPeriod2.isPresent());

        Optional<LendRule.RepaymentDarkPeriod> repaymentDarkPeriod3 = Optional.of(LendRule.builder().repaymentDarkPeriod(LendRule.RepaymentDarkPeriod.builder().darkPeriod(false).build()).build())
                .map(LendRule::getRepaymentDarkPeriod)
                .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()));
        Assert.assertFalse(repaymentDarkPeriod3.isPresent());

        Optional<LendRule.RepaymentDarkPeriod> repaymentDarkPeriod4 = Optional.of(LendRule.builder().repaymentDarkPeriod(LendRule.RepaymentDarkPeriod.builder().darkPeriod(true).build()).build())
                .map(LendRule::getRepaymentDarkPeriod)
                .filter(item -> BooleanUtils.isTrue(item.getDarkPeriod()));
        Assert.assertTrue(repaymentDarkPeriod4.isPresent());
    }
}
