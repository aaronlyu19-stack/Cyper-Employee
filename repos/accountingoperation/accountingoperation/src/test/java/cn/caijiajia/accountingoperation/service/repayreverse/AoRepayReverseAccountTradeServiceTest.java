package cn.caijiajia.accountingoperation.service.repayreverse;

import cn.caijiajia.accountingoperation.common.req.IncomeTradeQueryReq;
import cn.caijiajia.accountingoperation.common.resp.repayreverse.RepayReverseAccountTradResp;
import cn.caijiajia.accountingoperation.domain.WorkOrderRepayReverseWithBLOBs;
import cn.caijiajia.accountingoperation.service.order.orderinfo.StageOrderService;
import cn.caijiajia.loan.common.req.loan.CustomerResp;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfo;
import cn.caijiajia.loan.feignclient.bo.StageOrderInfoQueryReq;
import cn.caijiajia.loan.feignclient.proxy.InnerQueryProxy;
import cn.caijiajia.loan.feignclient.service.StageOrderInfoService;
import cn.caijiajia.loan.intergration.BaseLoanCoreFeignClient;
import cn.caijiajia.loan.intergration.LoanCoreFeignClient;
import cn.caijiajia.loanutil.enums.CompensatoryStateEnum;
import cn.caijiajia.loanutil.enums.DeductTypeEnum;
import cn.caijiajia.standingbook.common.resp.ClearingBookFundInfo;
import cn.caijiajia.standingbook.feignclient.StandingBookFeignClient;
import cn.sunline.feignclient.OrderClient;
import cn.sunline.feignclient.TnqBillClient;
import cn.sunline.feignclient.model.tnq.LoanOrderItemFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderReqFeign;
import cn.sunline.feignclient.model.tnq.TNQOrderRespFeign;
import cn.sunline.yer.dictionary.enums.OrderStatus;
import cn.sunline.yer.dictionary.enums.OrderType;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.*;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class AoRepayReverseAccountTradeServiceTest {

    @InjectMocks
    private AoRepayReverseAccountTradeService aoRepayReverseAccountTradeService;

    @Mock
    private OrderClient orderClient;


    @Mock
    private InnerQueryProxy innerQueryProxy;

    @Mock
    private StageOrderInfoService stageOrderInfoService;

    @Mock
    private StandingBookFeignClient standingBookFeignClient;

    @Mock
    private WorkOrderRepayReverseRepository workOrderRepayReverseRepository;

    @Mock
    private StageOrderService stageOrderService;


    @Test
    public void testSelectRepayAccountTrade() {
        // Setup
        final IncomeTradeQueryReq req = new IncomeTradeQueryReq("name", "mobile", "customerNo", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "incomeSerial", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "offlineWorkOrderNo", "stageOrderNo", "stagePlanNo", 0, 0);
        final List<RepayReverseAccountTradResp> expectedResult = Arrays.asList(new RepayReverseAccountTradResp("uid", "customerNo", "accountNo", "type", "tcCode", "direction", 0, "remark", "stageOrderNo", "txSource", 0, 0, "stagePlanNo", "fundSource", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "rsv1", "rsv2", "rsv3", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "tradeType", "product", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "deductType", 0L, "payChannel", "status", "clearingStatus"));

        // Configure OrderClient.tnqOrder(...).
        final TNQOrderRespFeign tnqOrderRespFeign = new TNQOrderRespFeign();
        final LoanOrderItemFeign loanOrderItemFeign = new LoanOrderItemFeign();
        loanOrderItemFeign.setOrderId("orderId");
        loanOrderItemFeign.setOrigOrderId("origOrderId");
        loanOrderItemFeign.setLendFundCode("lendFundCode");
        loanOrderItemFeign.setOrderType(OrderType.WITHDRAW);
        loanOrderItemFeign.setCardNo("cardNo");
        loanOrderItemFeign.setOrderAmt(0);
        loanOrderItemFeign.setSetupDate(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanOrderItemFeign.setDealAmt(0);
        loanOrderItemFeign.setDealTime(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        loanOrderItemFeign.setOrderStatus(OrderStatus.U);
        tnqOrderRespFeign.setOrderList(Arrays.asList(loanOrderItemFeign));
        tnqOrderRespFeign.setPage(0);
        tnqOrderRespFeign.setSize(0);
        tnqOrderRespFeign.setTotalData(0);
        tnqOrderRespFeign.setTotalPage(0);
        tnqOrderRespFeign.setEarlySettleAmt(0);
        when(orderClient.tnqOrder(any(TNQOrderReqFeign.class))).thenReturn(tnqOrderRespFeign);

        when(stageOrderService.getRepaymentStatusMap(Arrays.asList("value"))).thenReturn(new HashMap<>());

        // Configure StandingBookFeignClient.listClearingBookFundInfo(...).
        final List<ClearingBookFundInfo> clearingBookFundInfos = Arrays.asList(new ClearingBookFundInfo("orderNo", 0, "compensatoryFlag"));
        when(standingBookFeignClient.listClearingBookFundInfo("s")).thenReturn(clearingBookFundInfos);

        // Configure StageOrderInfoService.queryStageOrderInfos(...).
        final StageOrderInfo stageOrderInfo = new StageOrderInfo();
        stageOrderInfo.setPlanInfoList(Arrays.asList(new StageOrderInfo.PlanInfo("stagePlanNo", "exceedStatus", 0, 0, 0, "lendStatus", 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, DeductTypeEnum.AUTO_DEDUCT, 0, 0, 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), CompensatoryStateEnum.NOT_COMPENSATED, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "processTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "processTagContent", "handleTagType", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "handleTagContent", 0, 0, 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, "stmtNo", 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, "soldPayoff", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, 0, 0, 0, 0, 0, 1, 0)));
        stageOrderInfo.setBank("bank");
        stageOrderInfo.setAssetId("assetId");
        stageOrderInfo.setBusinessType("businessType");
        stageOrderInfo.setProduct("product");
        stageOrderInfo.setExceedDay(1);
        stageOrderInfo.setExceedStatus("exceedStatus");
        stageOrderInfo.setFeeRate(new BigDecimal("0.00"));
        stageOrderInfo.setAnnualFeeRate(new BigDecimal("0.00"));
        stageOrderInfo.setOriginAnnualFeeRate(new BigDecimal("0.00"));
        final List<StageOrderInfo> stageOrderInfos = Arrays.asList(stageOrderInfo);
        StageOrderInfoQueryReq queryReq = new StageOrderInfoQueryReq();
        queryReq.setUid("uid");
        queryReq.setStagePlanNos(Arrays.asList("value"));
        queryReq.setExceedStatus("exceedStatus");
        queryReq.setProducts(Arrays.asList("value"));
        queryReq.setChannel("channel");
        queryReq.setBusinessTypes(Arrays.asList("value"));
        queryReq.setCreationSerial("creationSerial");
        when(stageOrderInfoService.queryStageOrderInfos(eq(queryReq), any(BaseLoanCoreFeignClient.class))).thenReturn(stageOrderInfos);

        when(innerQueryProxy.getAccountNo("uid", "businessType")).thenReturn("result");

        // Configure InnerQueryProxy.getCustomerByUid(...).
        final CustomerResp customerResp = new CustomerResp(0, "uid", "customerNo", "name", "mobile", "identificationNo", 0, "currentStatus", "historyStatus", "blockCode", "defaultDebitCard", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "defaultCreditCard", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "auditMobile", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 1, 0, "defaultLendDebitCard", false);
        when(innerQueryProxy.getCustomerByUid("uid")).thenReturn(customerResp);

        // Configure WorkOrderRepayReverseRepository.selectApprovingAndFinishedRepayReverseList(...).
        final WorkOrderRepayReverseWithBLOBs workOrderRepayReverseWithBLOBs1 = new WorkOrderRepayReverseWithBLOBs();
        workOrderRepayReverseWithBLOBs1.setReverseRemark("reverseRemark");
        workOrderRepayReverseWithBLOBs1.setRejectReason("rejectReason");
        final List<WorkOrderRepayReverseWithBLOBs> workOrderRepayReverseWithBLOBs = Arrays.asList(workOrderRepayReverseWithBLOBs1);
        when(workOrderRepayReverseRepository.selectApprovingAndFinishedRepayReverseList("incomeSerial")).thenReturn(workOrderRepayReverseWithBLOBs);

        // Run the test
        final List<RepayReverseAccountTradResp> result = aoRepayReverseAccountTradeService.selectRepayAccountTrade(req, false);

        // Verify the results
        assertNotNull(result);
    }
}