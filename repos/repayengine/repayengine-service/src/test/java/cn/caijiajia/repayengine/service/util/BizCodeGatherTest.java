package cn.caijiajia.repayengine.service.util;

import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.repayengine.domain.bo.bill.BaseDeductBill;
import cn.caijiajia.repayengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.repayengine.service.impl.function.RepayEngineFunctions;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/12 17:06
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BizCodeGatherTest {

    @InjectMocks
    private BizCodeGather bizCodeGather;
    @Mock
    private ConfigFunctions configFunctions;
    @Mock
    private RepayEngineFunctions repayEngineFunctions;


    @Test
    public void jTest() {

        Mockito.when(configFunctions.bgBizCodeMigrate(Mockito.any())).thenReturn(true);

        bizCodeGather.calcBizCodeV2(BaseDeductBill.builder().build(), RepayReq.builder().bank("HTBANK").build());

        Mockito.when(configFunctions.bgBizCodeMigrate(Mockito.any())).thenReturn(false);
        Mockito.when(repayEngineFunctions.getPaymentBizCode(Mockito.any(),Mockito.any())).thenReturn("HTBANK");

        bizCodeGather.calcBizCodeV2(BaseDeductBill.builder().build(), RepayReq.builder().bank("HTBANK").build());
        bizCodeGather.calcBizCodeV2(BaseDeductBill.builder().build(), RepayReq.builder().bank("HTBANK").build());
    }
}
