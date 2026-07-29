package cn.caijiajia.channelcore.openapi.mq.dxm;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.entity.webvo.defaults.Lend.OrderInfoResp;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.openapi.service.dxm.DxmRepayService;
import cn.caijiajia.channelcore.service.bo.repay.RepayPlanReq;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.loan.common.constants.StageOrderStatus;
import cn.caijiajia.paymentengine.common.response.CardBinResp;
import cn.caijiajia.paymentengine.feignclient.CardBinFeignClient;
import com.alibaba.fastjson.JSON;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/6 14:16
 */
@Ignore
public class DxmRepayResultRabbitMqHandlerTest {

    @InjectMocks
    private DxmRepayResultRabbitMqHandler dxmRepayResultRabbitMqHandler;

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Mock
    private CardBinFeignClient cardBinFeignClient;

    @Mock
    private DxmRepayService dxmRepayService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        Mockito.when(cardBinFeignClient.getCardBin(Mockito.any(), Mockito.any(), Mockito.any()))
                .thenAnswer(invocationOnMock -> {
                    CardBinResp cardBinResp = new CardBinResp();
                    cardBinResp.setBankShortName("测试");
                    return cardBinResp;
                });
    }

    @Test
    public void handle() {

        // Set repayOrder properties

        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.any())).thenReturn(null);

        LendOrder lendOrder = new LendOrder();
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        lendOrder.setOrderNo("AS202410171000011");
        lendOrder.setCuid("123");
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(lendOrder);

        OrderInfoResp orderInfoResp = new OrderInfoResp();
        orderInfoResp.setLendStatus(StageOrderStatus.PAY_OFF.name());

        Mockito.when(repayPlanService.getRepayPlan(RepayPlanReq.builder().orderNo(lendOrder.getOrderNo()).build())).thenReturn(orderInfoResp);

        String request = "{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"621***95\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":13059}],\"reduceAmount\":0,\"bizSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"stageOrderNoList\":[\"AS202410171000011\"],\"failureAmount\":0,\"repayTag\":\"\",\"mq_request_id\":\"4de833bc-1b1b-4653-9016-b7bcbd776f08\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"repayWay\":\"MANUAL_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":13059,\"deductType\":\"MANUAL_DEDUCT\",\"warrantyFee\":1702,\"fee\":877,\"orderStatus\":\"LENDING\",\"planStatus\":\"PAY_OFF\",\"leftLateFee\":0,\"repaymentWarrantyFee\":1702,\"repaymentInterest\":0,\"principal\":10480,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"bank\":\"HTBANK\",\"leftPrincipal\":0,\"interest\":0,\"assetId\":\"HTBANK\",\"repaymentDate\":1729094400000,\"accountNo\":\"0131629110692224\",\"leftAmount\":0,\"leftInterest\":0,\"repaymentPrincipal\":10480,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":13059,\"orderNo\":\"AS202410171000011\",\"planExceedStatus\":\"M0\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":877,\"stagePlanNo\":\"AS2024101710000111201\",\"leftFee\":0,\"stage\":2,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":0,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"not_usr_mdt\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"requestSource\":\"accountingoperation\",\"message\":\"\",\"successAmount\":13059,\"repayApplySplit\":true,\"extInfoMap\":{\"MANUAL_DEDUCT\":\"MANUAL_DEDUCT_ALL\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2024101710000111201\"],\"repayChannel\":\"\",\"finishedTime\":1729147668000,\"repayApplyNo\":\"7d11fd80-53d3-4736-a40d-34b63e5fbeae\",\"repayDetailList\":[{\"principle\":10480,\"warrantyFee\":1702,\"fee\":877,\"compoundInterest\":0,\"repayAmount\":13059,\"deductStartedAt\":1729147667511,\"uid\":\"1d379d3b-31aa-4557-86b5-761b993ef501\",\"deductCreatedAt\":1729147667000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1729147667514,\"interest\":0,\"deductBillNo\":\"8c92c6f5-d8c9-4c56-9317-3ca76f476881\",\"orderNo\":\"AS202410171000011\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1729147670290,\"stagePlanNo\":\"AS2024101710000111201\",\"repayChannel\":\"BAOFOOPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1729147668912,\"customerNo\":\"013162911069\"}],\"status\":\"SUCCESS\"}";

        // Act
        RabbitMqProcessResponse result = dxmRepayResultRabbitMqHandler.handle(JSON.parseObject(request, RepayApplyResultMsg.class));


    }
}