package cn.caijiajia.repayfront.client;

import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.payment.feignclient.ValidationFeignClient;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/09 17:44
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class PaymentClientTest {

    @InjectMocks
    private PaymentClient paymentClient;
    @Mock
    private ValidationFeignClient validationFeignClient;

    @Test
    public void jTest() {


        Mockito.when(validationFeignClient.querySignContractInfo(Mockito.any())).thenReturn(null);
        paymentClient.querySignContractInfo("itemkey");

        Mockito.when(validationFeignClient.querySignContractInfo(Mockito.any())).thenReturn(ChannelContractInfoResp.builder().build());
        paymentClient.querySignContractInfo("itemkey");

        ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
        contractInfo.setCardNo("622848231313123");
        Mockito.when(validationFeignClient.querySignContractInfo(Mockito.any())).thenReturn(ChannelContractInfoResp.builder().contractInfoList(Lists.newArrayList(contractInfo)).build());
        paymentClient.querySignContractInfo("itemkey");


    }
}
