package cn.caijiajia.repayengine.service.repaymentbill.util;

import cn.caijiajia.repayengine.domain.bo.bill.BaseRepaymentBill;
import cn.caijiajia.repayengine.domain.bo.dcp.RepaymentBillHandleForDcp;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2024/04/17 15:51
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RepaymentBillUtilsTest {


    @Test
    public void jTest() {
        RepaymentBillUtils.safetyRepaymentBillHandle("repaymentBillNo", Lists.newArrayList(RepaymentBillHandleForDcp.builder().repaymentBillNo("repaymentBillNo").build()));
        RepaymentBillUtils.safetyBaseRepaymentBillHandle("repaymentBillNo", Lists.newArrayList(RepaymentBillHandleForDcp.builder().repaymentBillBaseNo("repaymentBillNo").build()));
        RepaymentBillUtils.safetyBaseRepaymentBill("repaymentBillNo", Lists.newArrayList(BaseRepaymentBill.builder().repaymentBillNo("repaymentBillNo").build()));

    }
}
