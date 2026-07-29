package cn.caijiajia.channelcore.difference.tckj.service.lend;

import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendOrderWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.tckj.service.repay.TckjRepayPlanService;
import cn.caijiajia.channelcore.entity.mqdto.LendResultRabbitMqRequest;
import cn.caijiajia.channelcore.enums.LendAuditStatusEnum;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.lendengine.common.resp.GetLendResultV2Resp;
import cn.caijiajia.lendengine.feignclient.LendFeignClient;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.Date;

/**
 * @author wuxiaoxing
 * @date 2023/12/7 18:54
 */
public class TckjLendResultServiceTest {

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private LendFeignClient lendFeignClient;

    @Mock
    private LendOrderWrapMapper lendOrderWrapMapper;

    @Mock
    private CommonService commonService;

    @Mock
    private TckjRepayPlanService tckjRepayPlanService;

    @InjectMocks
    private TckjLendResultService tckjLendResultService;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void dealLendResult() {
        LendResultRabbitMqRequest request = new LendResultRabbitMqRequest();

        LendOrder lendOrder = new LendOrder();
        lendOrder.setSerial("1111");
        lendOrder.setLentTime(new Date());
        lendOrder.setOrderNo("123");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setAmount(100000L);
        lendOrder.setAuditStatus(LendAuditStatusEnum.AUDITED.getCode());

        // Mocking dependencies
        Mockito.when(lendBasicService.dealLendResult(Mockito.any())).thenReturn(lendOrder);

        GetLendResultV2Resp getLendResultResp = new GetLendResultV2Resp();
        getLendResultResp.setLendStatus("lendFailed");

        Mockito.when(lendFeignClient.getLendResultV2(Mockito.anyMap())).thenReturn(getLendResultResp);
        Mockito.doNothing().when(tckjRepayPlanService).convertRepayPlanAndNotify(Mockito.any(), Mockito.any());


        OrderInfoResp orderInfoResp = JSON.parseObject("{\"accountNo\":\"0131624796392213\",\"annualFeeRate\":26.99000000,\"assetId\":\"FOCUS_LOAN\",\"bank\":\"FOCUS_LOAN\",\"businessType\":\"API_ASSET\",\"cusOrderNo\":\"316247963931543326\",\"discountedEarlySettleFee\":0,\"earlySettleAmount\":0,\"exceedDay\":0,\"exceedStatus\":\"M0\",\"feeRate\":0.02249167,\"firstInterestDate\":1672848000000,\"interestRate\":0.00065500,\"lendCardId\":\"c5eac112-d471-4359-97ed-11f3a0cb2b02\",\"lendStatus\":\"LENDING\",\"lendTime\":1672891504000,\"orderNo\":\"AS202301051000010\",\"orderType\":\"API_ASSET\",\"originalEarlySettleFee\":0,\"plans\":[{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2249,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7352,\"repaidAt\":1672382939000,\"repaymentDate\":1675526400000,\"stageNo\":1,\"stagePlanNo\":\"AS2023010510000101200\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":2084,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7517,\"repaidAt\":1672382847000,\"repaymentDate\":1677945600000,\"stageNo\":2,\"stagePlanNo\":\"AS2023010510000101201\",\"warrantyFee\":0},{\"amount\":9601,\"deductType\":\"MANUAL_REPAY\",\"exceedStatus\":\"M0\",\"fee\":1915,\"interest\":0,\"lateFee\":0,\"leftAmount\":0,\"leftFee\":0,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":0,\"leftWarrantyFee\":0,\"lendStatus\":\"PAY_OFF\",\"prepaymentFee\":0,\"principal\":7686,\"repaidAt\":1672384743000,\"repaymentDate\":1680624000000,\"stageNo\":3,\"stagePlanNo\":\"AS2023010510000101202\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1742,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1742,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":7859,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":7859,\"repaymentDate\":1683216000000,\"stageNo\":4,\"stagePlanNo\":\"AS2023010510000101203\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1565,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1565,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8036,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8036,\"repaymentDate\":1685894400000,\"stageNo\":5,\"stagePlanNo\":\"AS2023010510000101204\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1384,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1384,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8217,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8217,\"repaymentDate\":1688486400000,\"stageNo\":6,\"stagePlanNo\":\"AS2023010510000101205\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1200,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1200,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8401,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8401,\"repaymentDate\":1691164800000,\"stageNo\":7,\"stagePlanNo\":\"AS2023010510000101206\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":1011,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":1011,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8590,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8590,\"repaymentDate\":1693843200000,\"stageNo\":8,\"stagePlanNo\":\"AS2023010510000101207\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":817,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":817,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8784,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8784,\"repaymentDate\":1696435200000,\"stageNo\":9,\"stagePlanNo\":\"AS2023010510000101208\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":620,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":620,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":8981,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":8981,\"repaymentDate\":1699113600000,\"stageNo\":10,\"stagePlanNo\":\"AS2023010510000101209\",\"warrantyFee\":0},{\"amount\":9601,\"exceedStatus\":\"M0\",\"fee\":418,\"interest\":0,\"lateFee\":0,\"leftAmount\":9601,\"leftFee\":418,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9183,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9183,\"repaymentDate\":1701705600000,\"stageNo\":11,\"stagePlanNo\":\"AS2023010510000101210\",\"warrantyFee\":0},{\"amount\":9605,\"exceedStatus\":\"M0\",\"fee\":211,\"interest\":0,\"lateFee\":0,\"leftAmount\":9605,\"leftFee\":211,\"leftInterest\":0,\"leftLateFee\":0,\"leftPrepaymentFee\":0,\"leftPrincipal\":9394,\"leftWarrantyFee\":0,\"lendStatus\":\"LENDING\",\"prepaymentFee\":0,\"principal\":9394,\"repaymentDate\":1704384000000,\"stageNo\":12,\"stagePlanNo\":\"AS2023010510000101211\",\"warrantyFee\":0}],\"principal\":100000,\"totalStage\":12,\"uid\":\"0896fee4-2295-4136-9035-7124c4e8ad3f\"}",OrderInfoResp.class);
        Mockito.when(repayPlanService.getRepayPlan(Mockito.any()))
                .thenReturn(orderInfoResp);

        // Call the method to be tested
        tckjLendResultService.dealLendResult(request);

    }

    @Test
    public void getAndDealLendResult() {
    }

    @Test
    public void lendAuditResultNotify() {
    }

    @Test
    public void convertAuditStatus() {
    }

    @Test
    public void convertStatus() {
    }
}