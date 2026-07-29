package cn.caijiajia.channelcore.test.handler.lend;

import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.difference.defaults.handle.lend.LendQueryHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.LendQueryRequest;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendQueryService;
import cn.caijiajia.channelcore.test.PowerMockBaseTest;
import cn.caijiajia.lendengine.common.resp.LendGetUserLendDataResp;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import com.google.common.collect.Lists;
import org.junit.Ignore;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;

import java.util.Date;

import static org.mockito.Matchers.any;
import static org.powermock.api.mockito.PowerMockito.doAnswer;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * <p>
 * </p>
 *
 * @author xun.wang
 * @since 2020-11-06 11:45:38
 */
@Ignore
public class LendQueryTest extends PowerMockBaseTest {
    @InjectMocks
    private LendQueryHandlerService lendQueryHandlerService;

    @Mock
    private ILendBasicService iLendBasicService;
    @Mock
    private ILendQueryService iLendQueryService;
    @Test
    public void handle() throws Exception {
        when(iLendBasicService, "queryByOrderNo" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "queryLendingOrdersByUid" ,any()).thenReturn(Lists.newArrayList());
        when(iLendBasicService, "queryExtBySerialAndChannel" ,any(),any()).thenReturn(new LendOrderExt());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageByOrderNo" ,any(),any(),any());
        when(iLendBasicService, "dealLendResult" ,any()).thenReturn(new LendOrder());
        when(iLendBasicService, "getUserLendData" ,any(),any()).thenReturn(new LendGetUserLendDataResp());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "saveLendOrder" ,any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateOrderNoAndStatusBySerialAndChannel" ,any(),any(),any(),any());
        doAnswer( invocation -> {return null; }).when(iLendBasicService, "updateStatusAndMessageBySerialAndChannel" ,any(),any(),any(),any());
        LendOrder lendOrder=new LendOrder();
        lendOrder.setLoanStatus("SUBMIT_FAIL");
        lendOrder.setUpdatedAt(new Date());
        lendOrder.setOrderNo("BT202103221020339");
        when(iLendBasicService, "queryBySerialAndChannel" ,any(),any()).thenReturn(lendOrder);
        when(iLendBasicService, "queryByOrderNoAndChannel" ,any(),any()).thenReturn(new LendOrder());
        when(iLendQueryService, "lendQuery" ,any()).thenReturn(new OrdersInfo());
        lendQueryHandlerService.handle(new LendQueryRequest());
    }
}

