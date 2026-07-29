package cn.caijiajia.channelcore.difference.fql.handle.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.constants.lend.OrderStateEnum;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.lend.FqlLendOrderListResponse;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.service.common.lend.impl.LendBasicServiceImpl;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import com.github.pagehelper.PageInfo;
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
 * @date 2023/12/10 22:29
 */
public class FqlLendOrderListHandlerTest {
    @Mock
    private LendBasicServiceImpl lendBasicService;

    @Mock
    private LoanDelegator loanDelegator;

    @InjectMocks
    private FqlLendOrderListHandler fqlLendOrderListHandler;


    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void verifyParameter() {
    }

    @Test
    public void handle() {
        // 设置测试数据
        FqlLendOrderListRequest request = new FqlLendOrderListRequest();
        request.setOpenId("testOpenId");
        request.setPage(1);
        request.setPageSize(10);

        List<String> orderStateList = new ArrayList<>();
        orderStateList.add("20");
        orderStateList.add("350");
        orderStateList.add("360");
        orderStateList.add("430");
        request.setOrderStateList(orderStateList.toString());

        // 模拟lendBasicService的查询方法
        PageInfo<LendOrder> pageInfo = new PageInfo<>();
        List<LendOrder> lendOrderList = new ArrayList<>();
        LendOrder order1 = new LendOrder();
        order1.setSerial(String.valueOf(1));
        order1.setAmount((long) 100.0);
        order1.setLoanStatus("LEND_SUCCESS");
        order1.setCreatedAt(new Date());
        order1.setOrderNo("111111");
        FqlLendOrderListResponse.OrderInfo orderInfo1 = FqlLendOrderListResponse.OrderInfo.builder()
                .fqlOrderId(order1.getSerial())
                .partnerOrderId("H" + order1.getSerial())
                .capitalAmount(100.0)
                .fqNum(1)
                .createOrderTime(DateUtil.convert2Str(order1.getCreatedAt(), DateUtil.STANDARD_DATE_TIME_FORMAT))
                .monPay(0.0)
                .build();
        orderInfo1.setOrderState(OrderStateEnum.SUCCESS.getCode());
        lendOrderList.add(order1);

        pageInfo.setTotal(1);
        pageInfo.setList(lendOrderList);
        Mockito.when(lendBasicService.queryPageListByCuidAndChannel(Mockito.anyString(), Mockito.anyString(), Mockito.anyList(), Mockito.anyInt(), Mockito.anyInt()))
                .thenReturn(pageInfo);

        // 模拟loanDelegator的查询方法
        StageOrdersResp stageOrderInfoResp = new StageOrdersResp();
        List<OrdersInfo> ordersInfoList = new ArrayList<>();
        OrdersInfo ordersInfo = new OrdersInfo();
        ordersInfo.setOrderAmount((int) 30.0);
        ordersInfo.setOrderNo("111111");
        ordersInfo.setPlanInfoList(Lists.newArrayList(OrdersInfo.PlanInfo.builder().amount(100).build()));
        ordersInfoList.add(ordersInfo);
        stageOrderInfoResp.setOrdersInfoList(ordersInfoList);
        Mockito.when(loanDelegator.getOrdersInfo(Mockito.anyString(),Mockito.anyList(),Mockito.anyList(),Mockito.anyBoolean())).thenReturn(stageOrderInfoResp);

        // 调用被测方法
        FqlLendOrderListResponse response = fqlLendOrderListHandler.handle(request);
    }

    @Test
    public void convertToDo() {
    }

    @Test
    public void convertToDto() {
    }
}