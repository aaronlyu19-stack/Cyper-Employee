package cn.caijiajia.repayfront.client;

import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.loan.proxy.LoanFeignClientProxy;
import com.google.common.collect.Lists;
import org.assertj.core.util.Maps;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/22 13:53
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class LoanClientTest {
    @InjectMocks
    private LoanClient loanClient;
    @Mock
    private LoanFeignClientProxy loanFeignClientProxy;
    @Mock
    private LoanFeignClient loanFeignClient;


    @Test
    public void jTest() {



        Mockito.when(loanFeignClient.getLendItemValues(Mockito.any())).thenReturn(null);
        loanClient.getLendItemValues("","itemkey");
        Mockito.when(loanFeignClient.getLendItemValues(Mockito.any())).thenReturn(Maps.newHashMap("channel","channel"));
        loanClient.getLendItemValues("","itemkey");
        Mockito.when(loanFeignClient.getLendItemValues(Mockito.any())).thenReturn(Maps.newHashMap("itemkey","channel"));
        loanClient.getLendItemValues("","itemkey");

        Mockito.when(loanFeignClientProxy.getOrdersInfo(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(StageOrdersResp.builder().ordersInfoList(Lists.newArrayList(OrdersInfo.builder().accountNo("wef").build())).build());

        try {

            loanClient.getOrdersInfo(StageOrdersReq.builder().build());
        }catch (Exception e){

        }
        Mockito.when(loanFeignClientProxy.getOrdersInfo(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(null);
        try {
            loanClient.getOrdersInfo(StageOrdersReq.builder().build());
        } catch (Exception e){

        }
        Mockito.when(loanFeignClientProxy.getOrdersInfo(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(StageOrdersResp.builder().build());
       try {
            loanClient.getOrdersInfo(StageOrdersReq.builder().build());
       } catch (Exception e){

       }

    }
}
