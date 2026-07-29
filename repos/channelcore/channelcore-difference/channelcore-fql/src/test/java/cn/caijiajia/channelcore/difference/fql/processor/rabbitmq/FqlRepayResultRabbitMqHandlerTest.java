package cn.caijiajia.channelcore.difference.fql.processor.rabbitmq;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.fql.service.repay.FqlRepayResultService;
import cn.caijiajia.channelcore.entity.RabbitMqProcessResponse;
import cn.caijiajia.channelcore.entity.mqdto.RepayApplyResultMsg;
import cn.caijiajia.channelcore.enums.LendOrderStatusEnum;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayPlanServiceImpl;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import com.alibaba.fastjson.JSONObject;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

/**
 * @author wuxiaoxing
 * @date 2023/12/11 0:15
 */
public class FqlRepayResultRabbitMqHandlerTest {

    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private FqlRepayResultService fqlRepayResultService;

    @InjectMocks
    private FqlRepayResultRabbitMqHandler fqlRepayResultRabbitMqHandler;

    @Mock
    private RepayPlanServiceImpl repayPlanService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {

        HttpReqContextLocal.creation();
        ParameterThreadLocal.setRequestChannel(SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, SystemChannel.FQL.getChannel());
        HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTEKEY, SystemChannel.FQL.getChannel());

        // Arrange
        RepayApplyResultMsg request = JSONObject.parseObject("{\"payResultItemList\":[{\"payType\":\"DEBIT_CARD\",\"payInstrumentNo\":\"6230***75\",\"repayChannel\":\"\",\"failureAmount\":0,\"message\":\"\",\"successAmount\":1000}],\"reduceAmount\":0,\"bizSerial\":\"d52f60f9-7756-4d85-bedc-d0f4d4826675\",\"stageOrderNoList\":[\"AS202303241069306\"],\"failureAmount\":0,\"repayTag\":\"\",\"mq_request_id\":\"b2fe4bdd-1fea-4789-99db-5014b63aee5b\",\"repayType\":\"BY_STAGE_PLAN\",\"uid\":\"e8903ba1-ddcd-4067-b3c0-3229daed2889\",\"repayWay\":\"AUTO_DEDUCT\",\"repayEnhanceDetailList\":[{\"repaymentAmount\":1000,\"deductType\":\"AUTO_DEDUCT\",\"warrantyFee\":5517,\"fee\":1642,\"orderStatus\":\"EXCEED\",\"planStatus\":\"LENDING\",\"leftLateFee\":0,\"repaymentWarrantyFee\":0,\"repaymentInterest\":0,\"principal\":33024,\"uid\":\"e8903ba1-ddcd-4067-b3c0-3229daed2889\",\"bank\":\"HTBANK\",\"leftPrincipal\":1779,\"interest\":0,\"assetId\":\"HTBANK_ZHX_FDB\",\"repaymentDate\":1692806400000,\"accountNo\":\"011972614862214\",\"leftAmount\":8938,\"leftInterest\":0,\"repaymentPrincipal\":1000,\"repaymentCompoundInterest\":0,\"supportAnyRepayInd\":\"N\",\"amount\":40183,\"orderNo\":\"AS202303241069306\",\"planExceedStatus\":\"M1\",\"annualFeeRate\":35.99000000,\"repaymentLateFee\":0,\"repaymentEarlySettleFee\":0,\"repaymentFee\":0,\"stagePlanNo\":\"AS2023032410693061204\",\"leftFee\":1642,\"stage\":5,\"earlySettleFee\":0,\"lateFee\":0,\"businessType\":\"API_ASSET\",\"leftEarlySettleFee\":0,\"leftWarrantyFee\":5517,\"productCd\":\"API_ASSET_SELF\"}],\"sceneCode\":\"plc_col_tdt_trd\",\"standardCodeList\":[],\"rebackAmount\":0,\"rebackChannel\":\"\",\"lockSerial\":\"d52f60f9-7756-4d85-bedc-d0f4d4826675\",\"requestSource\":\"autodeduct_AQY\",\"message\":\"\",\"successAmount\":1000,\"repayApplySplit\":false,\"extInfoMap\":{\"batchDeductNo\":\"f6f97b5c-2b6a-4b0c-8944-5cc1815680a6\",\"batchFlag\":\"addBatch\",\"isNewData\":\"Y\",\"batchDeductExecNo\":\"d52f60f9-7756-4d85-bedc-d0f4d4826675\",\"deductByBizPlan\":\"Y\",\"assetType\":\"heavyAsset\"},\"stagePlanNoList\":[\"AS2023032410693061204\"],\"repayChannel\":\"\",\"finishedTime\":1693120153000,\"repayApplyNo\":\"d52f60f9-7756-4d85-bedc-d0f4d4826675\",\"repayDetailList\":[{\"principle\":1000,\"warrantyFee\":0,\"fee\":0,\"compoundInterest\":0,\"repayAmount\":1000,\"deductStartedAt\":1693120087162,\"uid\":\"e8903ba1-ddcd-4067-b3c0-3229daed2889\",\"deductCreatedAt\":1693120084000,\"payType\":\"DEBIT_CARD\",\"deductEndedAt\":1693120151396,\"interest\":0,\"deductBillNo\":\"17317b58-9959-438b-8dea-f529315c9369\",\"orderNo\":\"AS202303241069306\",\"deductDesc\":\"入账成功\",\"recordEndedAt\":1693120157113,\"stagePlanNo\":\"AS2023032410693061204\",\"repayChannel\":\"BAIDUFULLCARDPAY\",\"earlySettleFee\":0,\"lateFee\":0,\"deductStatus\":\"RECORD_SUCCESS\",\"payChannel\":\"PAYMENT\",\"recordStartedAt\":1693120153654,\"customerNo\":\"01197261486\"}],\"status\":\"SUCCESS\"}",
                RepayApplyResultMsg.class);


        // Mocking queryByOrderNoAndChannel method
        String orderNo = "AS202303241069306";
        LendOrder lendOrder = new LendOrder();
        lendOrder.setOrderNo(orderNo);
        lendOrder.setLoanStatus(LendOrderStatusEnum.LEND_SUCCESS.name());
        Mockito.when(lendBasicService.queryByOrderNoAndChannel(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(lendOrder);

        // Mocking queryByInnerSerial method
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setOrderNo(orderNo);
        Mockito.when(repayBasicService.queryByInnerSerial(Mockito.anyString())).thenReturn(null);

        // Mocking repayResultNotify method
        Mockito.doNothing().when(fqlRepayResultService).repayResultNotify(repayOrder);

        // Act
        RabbitMqProcessResponse result = fqlRepayResultRabbitMqHandler.handle(request);


    }

    @Test
    public void convertPayType() {
    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}