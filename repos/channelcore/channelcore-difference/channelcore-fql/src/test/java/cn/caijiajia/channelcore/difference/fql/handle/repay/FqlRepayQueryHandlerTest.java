package cn.caijiajia.channelcore.difference.fql.handle.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.RepayOrder;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepayQueryResponse;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepayQueryRequest;
import cn.caijiajia.channelcore.enums.RepayOrderStatusEnum;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.repay.impl.RepayBasicServiceImpl;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.google.common.collect.Lists;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author wuxiaoxing
 * @date 2023/12/13 17:53
 */
public class FqlRepayQueryHandlerTest {

    @Mock
    private RepayBasicServiceImpl repayBasicService;

    @Mock
    private LoanDelegator loanDelegator;

    @InjectMocks
    private FqlRepayQueryHandler fqlRepayQueryHandler;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // Mock data
        String repaymentId = "123456";
        List<RepayOrder> repayOrderList = new ArrayList<>();
        RepayOrder repayOrder = new RepayOrder();
        repayOrder.setOrderNo("order123");
        repayOrder.setMessage("success");
        repayOrder.setStatus(RepayOrderStatusEnum.REPAY_SUCCESS.name());
        repayOrder.setCreatedAt(new Date());
        repayOrder.setUpdatedAt(new Date());
        repayOrder.setResultInfo("{\"bizSerial\":\"8d1806d2-a57d-4a34-8a2c-caa6638ef551\",\"createAt\":1686624090000,\"extInfoMap\":{\"assetType\":\"heavyAsset\"},\"failureAmount\":0,\"lockSerial\":\"8d1806d2-a57d-4a34-8a2c-caa6638ef551\",\"rebackAmount\":0,\"rebackCardNo\":\"\",\"rebackChannel\":\"\",\"reduceAmount\":0,\"repayAmount\":17852,\"repayApplyNo\":\"8d1806d2-a57d-4a34-8a2c-caa6638ef551\",\"repayApplySplit\":false,\"repayDetailList\":[{\"deductDesc\":\"入账成功\",\"deductStatus\":\"RECORD_SUCCESS\",\"earlySettleFee\":0,\"fee\":642,\"interest\":0,\"lateFee\":0,\"orderNo\":\"AS202306121000043\",\"payChannel\":\"PAYMENT\",\"payType\":\"DEBIT_CARD\",\"principle\":16401,\"repayAmount\":17852,\"repayChannel\":\"BAOFOOPAY\",\"stagePlanNo\":\"AS2023061210000430600\",\"warrantyFee\":809}],\"repayTag\":\"\",\"repayType\":\"BY_STAGE_PLAN\",\"repayWay\":\"MANUAL_REPAY\",\"requestSource\":\"FQL\",\"stageOrderNoList\":[\"AS202306121000043\"],\"stagePlanItemList\":[{\"amount\":17852,\"stageOrderNo\":\"AS202306121000043\",\"stagePlanNo\":\"AS2023061210000430600\"}],\"stagePlanNoList\":[\"AS2023061210000430600\"],\"standardCodeList\":[],\"status\":\"SUCCESS\",\"successAmount\":17852,\"uid\":\"c5c4f2df-d23a-4132-9ce0-0ee8d6dab36a\",\"updateAt\":1686624093000}");
        repayOrderList.add(repayOrder);
        Mockito.when(repayBasicService.queryListBySerialAndChannel(Mockito.anyString(), Mockito.anyString())).thenReturn(repayOrderList);
        StageOrdersResp stageOrderInfoResp = new StageOrdersResp();
        stageOrderInfoResp.setOrdersInfoList(Lists.newArrayList());
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setOrderNo("order123");
        stageOrderInfoResp.getOrdersInfoList().add(ordersInfo);
        Mockito.when(loanDelegator.getOrdersInfo(Mockito.anyString(), Mockito.anyList(), Mockito.anyList(), Mockito.anyBoolean())).thenReturn(stageOrderInfoResp);

        RepayQueryRequest repayQueryRequest = new RepayQueryRequest();
        repayQueryRequest.setRepaymentId(repaymentId);

        // Execute the method
        FqlRepayQueryResponse response = fqlRepayQueryHandler.handle(repayQueryRequest);

    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}