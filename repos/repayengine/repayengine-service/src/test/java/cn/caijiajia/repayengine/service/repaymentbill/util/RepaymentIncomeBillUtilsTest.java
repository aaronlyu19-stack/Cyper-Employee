package cn.caijiajia.repayengine.service.repaymentbill.util;

import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/17 15:46
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepaymentIncomeBillUtilsTest {


    @Test
    public void jTest() {
        RepaymentIncomeBillUtils.getIncomeStatus(Lists.newArrayList("ALL_RECHARGE"));
        RepaymentIncomeBillUtils.getIncomeStatus(Lists.newArrayList("PF_RECHARGE"));
        RepaymentIncomeBillUtils.getIncomeStatus(Lists.newArrayList("ECHARGE"));

    }
}
