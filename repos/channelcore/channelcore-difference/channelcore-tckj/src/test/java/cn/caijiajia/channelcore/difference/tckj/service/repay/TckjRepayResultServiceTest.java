package cn.caijiajia.channelcore.difference.tckj.service.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.UserInfo;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.channelcore.service.common.user.impl.UserServiceImpl;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 19:14
 */
public class TckjRepayResultServiceTest {

    @Mock
    private CommonService commonService;
    @Mock
    private RepayPlanServiceImpl repayPlanService;
    @Mock
    private LendBasicServiceImpl lendBasicService;
    @Mock
    private TckjRepayPlanService tckjRepayPlanService;
    @Mock
    private UserServiceImpl userService;

    @InjectMocks
    private TckjRepayResultService tckjRepayResultService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void repayResultNotify() {
        // Create mock objects
        OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}", OrderInfoResp.class);
        LendOrder lendOrder = JSON.parseObject("{\"amount\":100000,\"bankCardNo\":\"6214850120603637\",\"channel\":\"AQY\",\"createdAt\":1676529735000,\"cuid\":\"2211327134266081285555112144\",\"id\":2266,\"lendDate\":1676476800000,\"lentTime\":1676532727000,\"loanStatus\":\"LEND_SUCCESS\",\"message\":\"已放款\",\"orderNo\":\"AS202302161000016\",\"purpose\":\"装修\",\"serial\":\"123456789555666\",\"stage\":3,\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updatedAt\":1676532727000}", LendOrder.class);
        RepayOrder repayOrder = JSON.parseObject("{\"channel\":\"AQY\",\"createdAt\":1676539338000,\"cuid\":\"2211327134266081285555112144\",\"id\":1284,\"innerSerial\":\"33cad3f5-84e2-4fad-b667-9131c8e5fb28\",\"orderNo\":\"AS202302161000016\",\"repayFrom\":\"MANUAL_REPAY\",\"repayType\":\"SINGLE\",\"resultInfo\":\"{\\\"bizSerial\\\":\\\"33cad3f5-84e2-4fad-b667-9131c8e5fb28\\\",\\\"createAt\\\":1676539340000,\\\"extInfoMap\\\":{\\\"assetType\\\":\\\"heavyAsset\\\"},\\\"failureAmount\\\":0,\\\"lockSerial\\\":\\\"b6246953-acd8-4fe5-a949-2d3701d2762f\\\",\\\"rebackAmount\\\":0,\\\"rebackCardNo\\\":\\\"\\\",\\\"rebackChannel\\\":\\\"\\\",\\\"reduceAmount\\\":0,\\\"repayAmount\\\":34501,\\\"repayApplyNo\\\":\\\"b6246953-acd8-4fe5-a949-2d3701d2762f\\\",\\\"repayApplySplit\\\":true,\\\"repayDetailList\\\":[{\\\"deductDesc\\\":\\\"入账成功\\\",\\\"deductStatus\\\":\\\"RECORD_SUCCESS\\\",\\\"earlySettleFee\\\":0,\\\"fee\\\":1772,\\\"interest\\\":0,\\\"lateFee\\\":0,\\\"orderNo\\\":\\\"AS202302161000016\\\",\\\"payChannel\\\":\\\"PAYMENT\\\",\\\"payType\\\":\\\"DEBIT_CARD\\\",\\\"principle\\\":32729,\\\"repayAmount\\\":34501,\\\"repayChannel\\\":\\\"BAOFOOPAY\\\",\\\"stagePlanNo\\\":\\\"AS2023021610000160300\\\",\\\"warrantyFee\\\":0}],\\\"repayTag\\\":\\\"\\\",\\\"repayType\\\":\\\"BY_STAGE_PLAN\\\",\\\"repayWay\\\":\\\"MANUAL_REPAY\\\",\\\"requestSource\\\":\\\"AQY\\\",\\\"stageOrderNoList\\\":[\\\"AS202302161000016\\\"],\\\"stagePlanItemList\\\":[{\\\"amount\\\":34501,\\\"stageOrderNo\\\":\\\"AS202302161000016\\\",\\\"stagePlanNo\\\":\\\"AS2023021610000160300\\\"}],\\\"stagePlanNoList\\\":[\\\"AS2023021610000160300\\\"],\\\"standardCodeList\\\":[],\\\"status\\\":\\\"SUCCESS\\\",\\\"successAmount\\\":34501,\\\"uid\\\":\\\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\\\",\\\"updateAt\\\":1676539342000}\",\"serial\":\"123456789555667\",\"stages\":\"[1]\",\"status\":\"REPAY_SUCCESS\",\"uid\":\"a09f9d99-9e3e-4aaf-bbad-2397fe6da76a\",\"updatedAt\":1676600814000}", RepayOrder.class);

        // Mock dependencies
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any())).thenReturn(orderInfoResp);
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);
        Mockito.when(userService.queryByCuidAndChannel(Mockito.anyString(),Mockito.anyString()))
                .thenReturn(new UserInfo());

        // Call the method under test
        tckjRepayResultService.repayResultNotify(repayOrder);

    }
}