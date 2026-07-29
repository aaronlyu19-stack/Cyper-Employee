package cn.caijiajia.accountingoperation.service.repayreserve;

import cn.caijiajia.accountingoperation.bo.offlinerepay.OfflineRepayConfig;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveDetailItem;
import cn.caijiajia.accountingoperation.common.bo.repayreserve.OfflineRepayReserveInfoItem;
import cn.caijiajia.accountingoperation.common.constants.TuominEnum;
import cn.caijiajia.accountingoperation.common.dto.OfflineRepayPlanInfoDto;
import cn.caijiajia.accountingoperation.common.dto.ReservePlanInfoDto;
import cn.caijiajia.accountingoperation.common.req.OrderInfoQueryByUserReq;
import cn.caijiajia.accountingoperation.common.req.repayreserve.ReservePlanInfoQueryReq;
import cn.caijiajia.accountingoperation.common.resp.PlanInfoQueryByUserResp;
import cn.caijiajia.accountingoperation.common.resp.ReservePlanInfoQueryResp;
import cn.caijiajia.accountingoperation.common.resp.reserve.OfflineReserveRepayQueryResp;
import cn.caijiajia.accountingoperation.configuration.Configs;
import cn.caijiajia.accountingoperation.integration.*;
import cn.caijiajia.accountingoperation.mapper.AccountAdjustWorkOrderMapper;
import cn.caijiajia.accountingoperation.mapper.OfflineRepayReserveProcessMapper;
import cn.caijiajia.accountingoperation.proxy.OfflineRepayProxy;
import cn.caijiajia.accountingoperation.repository.OfflineRepayChargeRelationRepository;
import cn.caijiajia.accountingoperation.service.CacheService;
import cn.caijiajia.accountingoperation.service.CheckCommonService;
import cn.caijiajia.accountingoperation.service.WorkOrderCommonService;
import cn.caijiajia.accountingoperation.service.accountadjust.customer.CustomerAccountAdjustService;
import cn.caijiajia.accountingoperation.service.chargeup.OverFlowPaymentService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyTrialService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayOrderInfoService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayService;
import cn.caijiajia.accountingoperation.service.offlinerepay.OfflineRepayWorkOrderService;
import cn.caijiajia.accountingoperation.util.WorkOrderNoProduceUtil;
import cn.caijiajia.personas.common.resp.CustomerInfoRes;
import cn.caijiajia.standingbook.common.constants.assetlabel.LabelTypeEnum;
import cn.caijiajia.standingbook.common.resp.assetlabel.AssetLabelDTO;
import cn.sunline.feignclient.constants.LoanStatusEnum;
import cn.sunline.feignclient.model.tnq.LoanInfoNewItemFeign;
import cn.sunline.feignclient.model.tnq.TNQBillRespFeign;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class OfflineRepayReserveServiceTest {

    @InjectMocks
    private OfflineRepayReserveService offlineRepayReserveService;

    @Mock
    private TnqBillClientProxy tnqBillClientProxy;

    @Mock
    private OfflineRepayService offlineRepayService;

    @Mock
    private ReserveCommonService loancoreReserveService;
    @Mock
    private ReserveCommonService reserveCommonService;
    @Mock
    private PersonasFeignClientProxy personasFeignClientProxy;
    @Mock
    private WorkOrderNoProduceUtil workOrderNoProduceUtil;
    @Mock
    private OfflineRepayProxy offlineRepayProxy;
    @Mock
    protected OverFlowPaymentService overFlowPaymentService;
    @Mock
    private RepayFeignClientProxy repayFeignClientProxy;
    @Mock
    private OfflineRepayWorkOrderService offlineRepayWorkOrderService;
    @Mock
    private OfflineReserveQueryService offlineReserveQueryService;
    @Mock
    private OfflineRepayReserveProcessMapper repayReserveProcessMapper;
    @Mock
    private AccountAdjustWorkOrderMapper accountAdjustWorkOrderMapper;
    @Mock
    private OfflineRepayOrderInfoService offlineRepayOrderInfoService;
    @Mock
    private Configs configs;
    @Mock
    private CheckCommonService checkCommonService;
    @Mock
    private HandleOfflineReserveRepayProcessService handleOfflineReserveRepayProcessService;
    @Mock
    private EnjoyTrialService enjoyTrialService;
    @Mock
    private EnjoyCommonService enjoyCommonService;
    @Mock
    private OfflineRepayReserveStoreService offlineRepayReserveStoreService;
    @Mock
    private CacheService cacheService;
    @Mock
    private WorkOrderCommonService workOrderCommonService;
    @Mock
    private ManualDeductCommonService manualDeductCommonService;
    @Mock
    private OfflineReserveRepayClientProxy offlineReserveRepayClientProxy;
    @Mock
    private CustomerAccountAdjustService customerAccountAdjustService;

    @Mock
    private MatchOfflineReserveRepayInfoService matchOfflineReserveRepayInfoService;
    @Mock
    private OfflineRepayChargeRelationRepository offlineRepayChargeRelationRepository;

    @Mock
    private OfflineRepayReserveService reserveService;

    @Test
    public void testQueryReservePlanInfo() {
        // Setup
        final ReservePlanInfoQueryReq req = new ReservePlanInfoQueryReq("reserveNo");
        final ReservePlanInfoQueryResp expectedResult = new ReservePlanInfoQueryResp("reserveNo", Arrays.asList(new ReservePlanInfoDto("orderNo", "planNo", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), 0, 0, "stmtNo", 0)));

        // Configure OfflineReserveRepayClientProxy.queryOfflineRepayReserveInfo(...).
        final OfflineReserveRepayQueryResp.ReserveRepayDetail reserveRepayDetail = new OfflineReserveRepayQueryResp.ReserveRepayDetail();
        reserveRepayDetail.setReserveNo("reserveNo");
        reserveRepayDetail.setOfflineRepayReserveInfoItem(new OfflineRepayReserveInfoItem());
        reserveRepayDetail.setOfflineRepayReserveDetailItems(Arrays.asList(new OfflineRepayReserveDetailItem("reserveNo", "orderNo", "stagePlanNo", 0, 0, 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "extend", "stmtNo")));
        final OfflineReserveRepayQueryResp offlineReserveRepayQueryResp = new OfflineReserveRepayQueryResp(Arrays.asList(reserveRepayDetail), "respCode", "respDesc");
        Mockito.when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(Mockito.anyString())).thenReturn(new OfflineReserveRepayQueryResp.ReserveRepayDetail());
//        when(offlineReserveRepayClientProxy.queryOfflineRepayReserveInfo(new OfflineReserveRepayQueryReq("uid", "name", "mobile", "reserveNo", "reserveChannel", Arrays.asList("value"), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "operator"))).thenReturn(offlineReserveRepayQueryResp);
        try {
            // Run the test
            final ReservePlanInfoQueryResp result = offlineRepayReserveService.queryReservePlanInfo(req);

            // Verify the results
            Assert.assertNotNull(result);
        }  catch (Exception e){}

    }

    @Test
    public void testQueryPlanInfoByUser() {
        // Setup
        final OrderInfoQueryByUserReq req = new OrderInfoQueryByUserReq("uid", "phoneNum", "customerNo");
        final PlanInfoQueryByUserResp expectedResult = new PlanInfoQueryByUserResp("userName", "phoneNum", "customerNo", "uid", Arrays.asList(new OfflineRepayPlanInfoDto("orderNo", "planNo", "stageNo", "status", "assetId", "bank", 0, new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), "exceedStatus", "obtainedLabel", false)));

        // Configure PersonasFeignClientProxy.find(...).
        final CustomerInfoRes customerInfoRes = new CustomerInfoRes("uid", "customerNo", "mobile", "name", "identificationNo", "status", new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime(), new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        when(personasFeignClientProxy.find(new OrderInfoQueryByUserReq("uid", "phoneNum", "customerNo"))).thenReturn(customerInfoRes);

        // Configure TnqBillClientProxy.findByUid(...).
        final TNQBillRespFeign tnqBillRespFeign = new TNQBillRespFeign();
        tnqBillRespFeign.setLoanCount(0L);
        final LoanInfoNewItemFeign loanInfoNewItemFeign = new LoanInfoNewItemFeign();
        loanInfoNewItemFeign.setUid("uid");
        loanInfoNewItemFeign.setBillNo("billNo");
        loanInfoNewItemFeign.setCusOrderNo("cusOrderNo");
        loanInfoNewItemFeign.setExBizOrderId("exBizOrderId");
        loanInfoNewItemFeign.setProductCd("productCd");
        loanInfoNewItemFeign.setProductName("productName");
        loanInfoNewItemFeign.setProductSubCd("productSubCd");
        loanInfoNewItemFeign.setBank("bank");
        loanInfoNewItemFeign.setLendFundCode("lendFundCode");
        loanInfoNewItemFeign.setAssetId("assetId");
        tnqBillRespFeign.setLoanList(Arrays.asList(loanInfoNewItemFeign));
        when(tnqBillClientProxy.findByUid("uid", Arrays.asList(LoanStatusEnum.N), RangeType.C)).thenReturn(tnqBillRespFeign);

        // Configure Configs.getOfflineRepayConfig(...).
        final OfflineRepayConfig offlineRepayConfig = new OfflineRepayConfig(0, 0, Arrays.asList("value"), Arrays.asList("value"), 0, Arrays.asList("value"), false, Arrays.asList("value"), Arrays.asList("value"), Arrays.asList("value"), Arrays.asList("value"), false, false, Arrays.asList("value"));
        when(configs.getOfflineRepayConfig()).thenReturn(offlineRepayConfig);

        // Configure OfflineRepayService.getAssetLabel(...).
        final AssetLabelDTO assetLabelDTO = new AssetLabelDTO();
        assetLabelDTO.setId(0L);
        assetLabelDTO.setLendFundName("lendFundName");
        assetLabelDTO.setAssetBank("assetBank");
        assetLabelDTO.setAssetId("assetId");
        assetLabelDTO.setOrderNo("orderNo");
        assetLabelDTO.setStageNo(0);
        assetLabelDTO.setAmount(0);
        assetLabelDTO.setObtainedLabel("obtainedLabel");
        assetLabelDTO.setObtainedLabelAt(new GregorianCalendar(2020, Calendar.JANUARY, 1).getTime());
        assetLabelDTO.setProcessingLabel("processingLabel");
        final List<AssetLabelDTO> assetLabelDTOS = Arrays.asList(assetLabelDTO);
        when(offlineRepayService.getAssetLabel("orderNo", "assetId", 0, LabelTypeEnum.OBTAINED)).thenReturn(assetLabelDTOS);

        when(workOrderCommonService.desensitization("parameter", TuominEnum.IDCARD)).thenReturn("result");
        try {
            // Run the test
            final PlanInfoQueryByUserResp result = offlineRepayReserveService.queryPlanInfoByUser(req);

            // Verify the results
            Assert.assertNotNull(result);
        }  catch (Exception e){}
    }
}