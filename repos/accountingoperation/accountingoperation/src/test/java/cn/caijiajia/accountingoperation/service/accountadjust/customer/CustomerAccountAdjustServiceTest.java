package cn.caijiajia.accountingoperation.service.accountadjust.customer;

import cn.caijiajia.accountingoperation.common.resp.accountadjust.customer.QueryCustomerOrderInfoResp;
import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.feecalculator.common.req.adjust.order.AdjustOrderV1Req;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.apache.commons.compress.utils.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;

import static org.junit.Assert.assertEquals;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CustomerAccountAdjustServiceTest {
    @InjectMocks
    private CustomerAccountAdjustService customerAccountAdjustService;

    @Test
    public void testBuildQueryCustomerOrderInfoResp() {
        // Setup
        final TnqBillRespFeignV2 respFeign = new TnqBillRespFeignV2();
        respFeign.setLoanCount(0L);
        final LoanInfoNewItemFeignV2 loanInfoNewItemFeignV2 = new LoanInfoNewItemFeignV2();
        loanInfoNewItemFeignV2.setUid("uid");
        loanInfoNewItemFeignV2.setBillNo("billNo");
        loanInfoNewItemFeignV2.setCusOrderNo("cusOrderNo");
        loanInfoNewItemFeignV2.setExBizOrderId("exBizOrderId");
        loanInfoNewItemFeignV2.setProductGroupCd("productGroupCd");
        loanInfoNewItemFeignV2.setProductCd("productCd");
        loanInfoNewItemFeignV2.setProductName("productName");
        loanInfoNewItemFeignV2.setProductSubCd("productSubCd");
        loanInfoNewItemFeignV2.setBank("SELF");
        loanInfoNewItemFeignV2.setLendFundCode("lendFundCode");
        loanInfoNewItemFeignV2.setTermList(Lists.newArrayList());
        respFeign.setLoanList(Arrays.asList(loanInfoNewItemFeignV2));

        final AdjustOrderV1Req adjustOrderV1Req = new AdjustOrderV1Req(Arrays.asList(new AdjustOrderV1Req.OrderInfoV1("orderNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), Arrays.asList(new AdjustOrderV1Req.PlanInfoV1("stagePlanNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, new AdjustOrderV1Req.SubComponentsInfo(0, 0, 0, 0), Arrays.asList(new AdjustOrderV1Req.PlanAdjustComponentV1(ComponentsEnum.PRINCIPAL, 0)))))), DirectionEnum.DOWN, 0, "adjustDimension");
        final QueryCustomerOrderInfoResp.OrderInfoResp orderInfoResp = new QueryCustomerOrderInfoResp.OrderInfoResp();
        orderInfoResp.setOrderNo("orderNo");
        orderInfoResp.setBankName("SELF");
        orderInfoResp.setAssetId("assetId");
        orderInfoResp.setOrderOverDueStatus("orderOverDueStatus");
        orderInfoResp.setApplyTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        orderInfoResp.setOrderType("orderType");
        orderInfoResp.setFeeTotal(0);
        orderInfoResp.setMaxAdjustAmount(0);
        orderInfoResp.setAdjustAmount(0);
        orderInfoResp.setTotalLeftFee(0);

        // Run the test
        final QueryCustomerOrderInfoResp result = customerAccountAdjustService.buildQueryCustomerOrderInfoResp(respFeign, adjustOrderV1Req);

        // Verify the results
        Assert.assertNotNull(result);
    }
}