package cn.caijiajia.channelcore.openapi.mq.hello;

import cn.caijiajia.channelcore.config.service.notify.ConfigNotifyService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.config.ChannelBaseConfig;
import cn.caijiajia.channelcore.entity.config.ChannelConfig;
import cn.caijiajia.channelcore.entity.config.RepayConfig;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayBasicService;
import cn.caijiajia.channelcore.service.common.repay.IRepayPlanService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.stubbing.Answer;

/**
 * @author wuxiaoxing
 * @date 2024/10/18 10:33
 */
public class HelloRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private HelloRepayResultRabbitMqHandler helloRepayResultRabbitMqHandler;
    @Mock
    private IRepayBasicService repayBasicService;
    @Mock
    private ILendBasicService lendBasicService;
    @Mock
    private IRepayPlanService repayPlanService;
    @Mock
    private ConfigsUtil configsUtil;
    @Mock
    private ConfigNotifyService configNotifyService;

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
        String request = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"621***95\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":13059}],\"reduceAmount\":0,\"bizSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"stageOrderNoList\":[\"AS202410171000011\"],\"failureAmount\":0,\"repayTag\":\"\",\"mq_request_id\":\"4de833bc-1b1b-4653-9016-b7bcbd776f08\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"repayWay\":\"MANUAL_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":13059,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":1702,\"fee\":877,\"orderStatus\":\"LENDING\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":1702,\"repaymentInterest\":0,\"principal\":10480,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"bank\":\"HTBANK\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"HTBANK\",\"repaymentDate\":1729094400000,\"accountNo\":\"0131629110692224\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":10480,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":13059,\"orderNo\":\"AS202410171000011\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":877,\"stagePlanNo\":\"AS2024101710000111201\",\"leftFee\":0,\"stage\":2,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"not_usr_mdt\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"requestSource\":\"accountingoperation\",\"message\":\"\",\"successAmount\":13059,\"repayApplySplit\":true,\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024101710000111201\"],\"repayChannel\":\"\",\"finishedTime\":1729147668000,\"repayApplyNo\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"repayDetailList\":[{\"principle\":10480,\"warrantyFee\":1702,\"fee\":877,\"compoundInterest\":0,\"repayAmount\":13059,\"deductStartedAt\":1729147667511,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"deductCreatedAt\":1729147667000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1729147667514,\"interest\":0,\"deductBillNo\":\"8c92c6f5-d8c9-4c56-9317-3ca76f476881\",\"orderNo\":\"AS202410171000011\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1729147670290,\"stagePlanNo\":\"AS2024101710000111201\",\"repayChannel\":\"BAOFOOPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1729147668912,\"customerNo\":\"013162911069\"}],\"status\":\"SUCCESS\"}";
        helloRepayResultRabbitMqHandler.verifyParameter(JSON.parseObject(request, RepayApplyResultMsg.class));
    }

    @Test
    public void handle() {

        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    return null;
                });

        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.any(),Mockito.any()))
                .thenAnswer(e->{
                    LendOrder lendOrder = new LendOrder();
                    lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
                    return lendOrder;
                });

        Mockito.when(configsUtil.fetchChannelConfigGray(SystemConstant.HELLO_ROUTENAME))
                .thenAnswer(invocationOnMock -> {
                    ChannelConfig channelConfig = new ChannelConfig();
                    RepayConfig repayConfig = new RepayConfig();
                    channelConfig.setRepayConfig(repayConfig);

                    ChannelBaseConfig channelBaseConfig = new ChannelBaseConfig();
                    channelConfig.setChannelBaseConfig(channelBaseConfig);
                    return channelConfig;
                });

        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenAnswer((Answer<OrderInfoResp>) invocationOnMock -> {
                    OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}", OrderInfoResp.class);
                    orderInfoResp.setLendStatus(LendOrderStatusEnum.PAY_OFF.name());
                    return orderInfoResp;
                });

        String request = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"621***95\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":13059}],\"reduceAmount\":0,\"bizSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"stageOrderNoList\":[\"AS202410171000011\"],\"failureAmount\":0,\"repayTag\":\"\",\"mq_request_id\":\"4de833bc-1b1b-4653-9016-b7bcbd776f08\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"repayWay\":\"MANUAL_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":13059,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":1702,\"fee\":877,\"orderStatus\":\"LENDING\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":1702,\"repaymentInterest\":0,\"principal\":10480,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"bank\":\"HTBANK\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"HTBANK\",\"repaymentDate\":1729094400000,\"accountNo\":\"0131629110692224\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":10480,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":13059,\"orderNo\":\"AS202410171000011\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":877,\"stagePlanNo\":\"AS2024101710000111201\",\"leftFee\":0,\"stage\":2,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"not_usr_mdt\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"requestSource\":\"accountingoperation\",\"message\":\"\",\"successAmount\":13059,\"repayApplySplit\":true,\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024101710000111201\"],\"repayChannel\":\"\",\"finishedTime\":1729147668000,\"repayApplyNo\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"repayDetailList\":[{\"principle\":10480,\"warrantyFee\":1702,\"fee\":877,\"compoundInterest\":0,\"repayAmount\":13059,\"deductStartedAt\":1729147667511,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"deductCreatedAt\":1729147667000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1729147667514,\"interest\":0,\"deductBillNo\":\"8c92c6f5-d8c9-4c56-9317-3ca76f476881\",\"orderNo\":\"AS202410171000011\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1729147670290,\"stagePlanNo\":\"AS2024101710000111201\",\"repayChannel\":\"BAOFOOPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1729147668912,\"customerNo\":\"013162911069\"}],\"status\":\"SUCCESS\"}";
        helloRepayResultRabbitMqHandler.handle(JSON.parseObject(request, RepayApplyResultMsg.class));
    }
}