package cn.caijiajia.channelcore.difference.ppd.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.ppd.entity.webvo.PPdNotifOutDTO;
import cn.caijiajia.channelcore.difference.ppd.service.PpdRepayNotifyService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayResultRabbitMqRequest;
import cn.caijiajia.channelcore.integration.mq.ChannelcoreProductImpl;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.credit.impl.CreditQueryServiceImpl;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 16:19
 */
public class PPdRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private PPdRepayResultRabbitMqHandler ppdRepayResultRabbitMqHandler;

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private CreditQueryServiceImpl creditQueryServiceImpl;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Mock
    private CommonService commonService;

    @Mock
    private ChannelcoreProductImpl channelcoreProductImpl;

    @Spy
    private PpdRepayNotifyService ppdRepayNotifyService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        ReflectionTestUtils.setField(ppdRepayNotifyService, "creditQueryServiceImpl", creditQueryServiceImpl);
        ReflectionTestUtils.setField(ppdRepayNotifyService, "repayPlanService", repayPlanService);
        ReflectionTestUtils.setField(ppdRepayNotifyService, "commonService", commonService);

        PPdNotifOutDTO outDto = new PPdNotifOutDTO();
        outDto.setCode(200);
        Mockito.when(commonService.egressPost(Mockito.anyString(), Mockito.anyString(), Mockito.any(), Mockito.any())).thenReturn(outDto);

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"amount\":100000,\"auditStatus\":\"audited\",\"bankCardNo\":\"690755534809422065\",\"bankName\":\"CMB\",\"channel\":\"PPD\",\"createdAt\":1713328587000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"id\":3596,\"lendDate\":1713283200000,\"lentTime\":1713328743000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202404171000014\",\"purpose\":\"日常消费\",\"serial\":\"sstest59604813\",\"stage\":6,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713328743000}";
                    return JSON.parseObject(result, LendOrder.class);
                });

        Mockito.when(creditQueryServiceImpl.getUserApply(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"assetAccountExpireDate\":1715788800000,\"assetAuditStatus\":\"ACCEPTED\",\"assetLimit\":10000000,\"channel\":\"PPD\",\"createdAt\":1713262627000,\"creditLimit\":10000000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"firstBusType\":\"API_ASSET\",\"id\":40947,\"lawid\":\"24ebda10-b5b3-439c-8acd-fdd257b3089b\",\"lightLimit\":0,\"outerRiskCode\":\"shuhe_api\",\"serial\":\"5afcbcde-fbda-11ee-91e0-00163e0655ea\",\"status\":\"ACCEPTED\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713262639000}";
                    return JSON.parseObject(result, UserApply.class);
                });
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"accountNo\":\"0131628028122201\",\"annualFeeRate\":35.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316280281244H45430\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02999167,\"firstInterestDate\":1713283200000,\"interestRate\":0.00066600,\"lendCardId\":\"4d334f20-a156-4649-b725-d3ca5d6f4c40\",\"lendStatus\":\"LENDING\",\"lendTime\":1713328742000,\"orderNo\":\"AS202404171000014\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2999,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"paidAmount\":18459,\"prepaymentFee\":0,\"principal\":15460,\"repaidAt\":1741849277000,\"repaymentDate\":1713369600000,\"stageNo\":1,\"stagePlanNo\":\"AS2024041710000140600\",\"warrantyFee\":0},{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":2535,\"interest\":0,\"lateFee\":0,\"leftAmount\":18459,\"leftFee\":2535,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":15924,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"prepaymentFee\":0,\"principal\":15924,\"repaymentDate\":1718553600000,\"stageNo\":2,\"stagePlanNo\":\"AS2024041710000140601\",\"warrantyFee\":0},{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":2058,\"interest\":0,\"lateFee\":0,\"leftAmount\":18459,\"leftFee\":2058,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":16401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"prepaymentFee\":0,\"principal\":16401,\"repaymentDate\":1721145600000,\"stageNo\":3,\"stagePlanNo\":\"AS2024041710000140602\",\"warrantyFee\":0},{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1566,\"interest\":0,\"lateFee\":0,\"leftAmount\":18459,\"leftFee\":1566,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":16893,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"prepaymentFee\":0,\"principal\":16893,\"repaymentDate\":1723824000000,\"stageNo\":4,\"stagePlanNo\":\"AS2024041710000140603\",\"warrantyFee\":0},{\"amount\":18459,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":1059,\"interest\":0,\"lateFee\":0,\"leftAmount\":18459,\"leftFee\":1059,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":17400,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"prepaymentFee\":0,\"principal\":17400,\"repaymentDate\":1726502400000,\"stageNo\":5,\"stagePlanNo\":\"AS2024041710000140604\",\"warrantyFee\":0},{\"amount\":18460,\"couponFeeDownAmount\":0,\"couponWarrantyFeeDownAmount\":0,\"exceedStatus\":\"M0\",\"fee\":538,\"interest\":0,\"lateFee\":0,\"leftAmount\":18460,\"leftFee\":538,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":17922,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"paidAmount\":0,\"prepaymentFee\":0,\"principal\":17922,\"repaymentDate\":1729094400000,\"stageNo\":6,\"stagePlanNo\":\"AS2024041710000140605\",\"warrantyFee\":0}],\"principal\":100000,\"productCd\":\"API_ASSET_SELF\",\"productGroupCd\":\"DEFAULT_ORDER_GROUP\",\"totalStage\":6,\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\"}";
                    OrderInfoResp orderInfoResp = JSON.parseObject(result, OrderInfoResp.class);
                    return orderInfoResp;
                });
    }

    @Test
    public void testFail() {
        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"PPD\",\"createdAt\":1713850887000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"extInfo\":\"{\\\"repayReturnUrl\\\":\\\"1233333\\\",\\\"creditType\\\":\\\"1\\\"}\",\"id\":2044,\"innerSerial\":\"35541c67-5973-4561-89f4-134bc74aa980\",\"message\":\"aaa\",\"orderNo\":\"AS202404171000014\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"35541c67-5973-4561-89f4-134bc74aa980\\\",\\\"createAt\\\":1713850889000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":18459,\\\"lockSerial\\\":\\\"35541c67-5973-4561-89f4-134bc74aa980\\\",\\\"message\\\":\\\"aaa\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":18459,\\\"repayApplyNo\\\":\\\"35541c67-5973-4561-89f4-134bc74aa980\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账失败\\\",\\\"deductStatus\\\":\\\"RECORD_FAILED\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"repayChannel\\\":\\\"PAYMENT\\\",\\\"stagePlanNo\\\":\\\"-\\\"}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"PPD\\\",\\\"stageOrderNoList\\\":[\\\"AS202404171000014\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":18459,\\\"stageOrderNo\\\":\\\"AS202404171000014\\\",\\\"stagePlanNo\\\":\\\"AS2024041710000140600\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2024041710000140600\\\"],\\\"standardCodeList\\\":[\\\"P100036\\\"],\\\"status\\\":\\\"FAILURE\\\",\\\"successAmount\\\":0,\\\"uid\\\":\\\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\\\",\\\"updateAt\\\":1713850890000}\",\"serial\":\"aa2cddae34ef4c86a92356d7ade4ce1a\",\"stages\":\"[1]\",\"status\":\"REPAY_FAIL\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713850938000}";
                    return JSON.parseObject(result, RepayOrder.class);
                });

        String request = "{\"result\":\"REPAY_FAIL\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"amount\":18459,\"orderNo\":\"AS202404171000014\",\"periodNos\":[1],\"repayApplyResultResp\":{\"stagePlanItemList\":[{\"amount\":18459,\"stageOrderNo\":\"AS202404171000014\",\"stagePlanNo\":\"AS2024041710000140600\"}],\"reduceAmount\":0,\"repayAmount\":18459,\"updateAt\":1713850890000,\"bizSerial\":\"35541c67-5973-4561-89f4-134bc74aa980\",\"stageOrderNoList\":[\"AS202404171000014\"],\"failureAmount\":18459,\"repayTag\":\"\",\"createAt\":1713850889000,\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"repayWay\":\"MANUAL_REPAY\",\"standardCodeList\":[\"P100036\"],\"lockSerial\":\"35541c67-5973-4561-89f4-134bc74aa980\",\"requestSource\":\"PPD\",\"message\":\"aaa\",\"successAmount\":0,\"repayApplySplit\":false,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024041710000140600\"],\"repayApplyNo\":\"35541c67-5973-4561-89f4-134bc74aa980\",\"repayDetailList\":[{\"deductDesc\":\"入账失败\",\"stagePlanNo\":\"-\",\"payType\":\"DEBIT_CARD\",\"repayChannel\":\"PAYMENT\",\"deductStatus\":\"RECORD_FAILED\",\"payChannel\":\"PAYMENT\"}],\"status\":\"FAILURE\"},\"handleDesc\":\"aaa\",\"actualAmount\":0,\"repaymentId\":\"aa2cddae34ef4c86a92356d7ade4ce1a\",\"channel\":\"PPD\",\"mq_request_id\":\"cdbfa4e8-ab2c-484a-a452-6c6e0b298609\"}";
        RepayResultRabbitMqRequest repayResultRabbitMqRequest = JSON.parseObject(request, RepayResultRabbitMqRequest.class);
        RabbitMqProcessResponse response = ppdRepayResultRabbitMqHandler.handle(repayResultRabbitMqRequest);
    }

    @Test
    public void testSuccess() {
        Mockito.when(repayBasicService.queryBySerialAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer(invocationOnMock -> {
                    String result = "{\"channel\":\"PPD\",\"createdAt\":1713855672000,\"cuid\":\"91b1848b6baf97eee458343765af8047\",\"extInfo\":\"{\\\"repayReturnUrl\\\":\\\"1233333\\\",\\\"creditType\\\":\\\"1\\\"}\",\"id\":2045,\"innerSerial\":\"fd235b14-c9b8-4ae2-ab18-e00468916a82\",\"orderNo\":\"AS202404171000014\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"fd235b14-c9b8-4ae2-ab18-e00468916a82\\\",\\\"createAt\\\":1713855675000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"fd235b14-c9b8-4ae2-ab18-e00468916a82\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":18459,\\\"repayApplyNo\\\":\\\"fd235b14-c9b8-4ae2-ab18-e00468916a82\\\",\\\"repayApplySplit\\\":false,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":2999,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202404171000014\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":15460,\\\"repayAmount\\\":18459,\\\"repayChannel\\\":\\\"ALLINPAY\\\",\\\"stagePlanNo\\\":\\\"AS2024041710000140600\\\",\\\"warrantyFee\\\":0}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"PPD\\\",\\\"stageOrderNoList\\\":[\\\"AS202404171000014\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":18459,\\\"stageOrderNo\\\":\\\"AS202404171000014\\\",\\\"stagePlanNo\\\":\\\"AS2024041710000140600\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2024041710000140600\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":18459,\\\"uid\\\":\\\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\\\",\\\"updateAt\\\":1713855677000}\",\"serial\":\"97aa0656cdfe430a9e0e3ad9e18fdbfa\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"updatedAt\":1713855729000}";
                    return JSON.parseObject(result, RepayOrder.class);
                });
        String request = "{\"result\":\"REPAY_SUCCESS\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"amount\":18459,\"orderNo\":\"AS202404171000014\",\"periodNos\":[1],\"repayApplyResultResp\":{\"stagePlanItemList\":[{\"amount\":18459,\"stageOrderNo\":\"AS202404171000014\",\"stagePlanNo\":\"AS2024041710000140600\"}],\"reduceAmount\":0,\"repayAmount\":18459,\"updateAt\":1713855677000,\"bizSerial\":\"fd235b14-c9b8-4ae2-ab18-e00468916a82\",\"stageOrderNoList\":[\"AS202404171000014\"],\"failureAmount\":0,\"repayTag\":\"\",\"createAt\":1713855675000,\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"083d0d60-8ce5-4c22-9efe-2554f6eed30f\",\"repayWay\":\"MANUAL_REPAY\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"fd235b14-c9b8-4ae2-ab18-e00468916a82\",\"requestSource\":\"PPD\",\"successAmount\":18459,\"repayApplySplit\":false,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024041710000140600\"],\"rebackCardNo\":\"\",\"repayApplyNo\":\"fd235b14-c9b8-4ae2-ab18-e00468916a82\",\"repayDetailList\":[{\"principle\":15460,\"orderNo\":\"AS202404171000014\",\"warrantyFee\":0,\"deductDesc\":\"入账成功\",\"fee\":2999,\"repayAmount\":18459,\"stagePlanNo\":\"AS2024041710000140600\",\"payType\":\"DEBIT_CARD\",\"interest\":0,\"repayChannel\":\"ALLINPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\"}],\"status\":\"SUCCESS\"},\"actualAmount\":18459,\"repaymentId\":\"97aa0656cdfe430a9e0e3ad9e18fdbfa\",\"channel\":\"PPD\",\"mq_request_id\":\"9596042b-4532-4bb3-8a25-6d96a0b4dbc7\"}";
        RepayResultRabbitMqRequest repayResultRabbitMqRequest = JSON.parseObject(request, RepayResultRabbitMqRequest.class);
        RabbitMqProcessResponse response = ppdRepayResultRabbitMqHandler.handle(repayResultRabbitMqRequest);
    }

    @Test
    public void verifyParameter() {
    }
    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }


}