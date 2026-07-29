package cn.caijiajia.accountingoperation;

import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.resp.PlanInfoQueryByUserResp;
import cn.caijiajia.accountingoperation.service.chargeup.ChargeUpService;
import cn.caijiajia.accountingoperation.service.repayreserve.OfflineRepayReserveService;
import org.junit.Ignore;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;

@Ignore
public class ReserveTest extends BaseTest {


    @Autowired
    private ChargeUpService chargeUpService;

    @Autowired
    private OfflineRepayReserveService offlineRepayReserveService;

    @Ignore
    @Test
    public void test1() {

        chargeUpService.supplementOverFlowPaymentUserInfo("");
        System.out.println();


    }

    @Ignore
    @Test
    public void test2() {
        OrderInfoQueryByUserReq build = OrderInfoQueryByUserReq.builder().customerNo("").uid("5f2c5d77-5ef7-4222-95a7-c12ce1d4b030").phoneNum("").build();
        PlanInfoQueryByUserResp planInfoQueryByUserResp = offlineRepayReserveService.queryPlanInfoByUser(build);
        System.out.println();

    }

}
