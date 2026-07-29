package cn.caijiajia.repayfront.client;

import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import cn.caijiajia.riskaccountengine.common.resp.BlockCodeQueryResp;
import cn.caijiajia.riskaccountengine.common.resp.RiskAccountResp;
import cn.caijiajia.riskaccountengine.feignclient.BlockCodeFeignClient;
import cn.caijiajia.riskaccountengine.feignclient.CreditAccountFeignClient;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/12/22 14:00
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class RiskAccountEngineClientTest {
    @InjectMocks
    private RiskAccountEngineClient riskAccountEngineClient;
    @Mock
    private BlockCodeFeignClient blockCodeFeignClient;
    @Mock
    private CreditAccountFeignClient creditAccountFeignClient;


    @Test
    public void jTest() {
        Mockito.when(blockCodeFeignClient.listBlockCodes(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(null);
        riskAccountEngineClient.getBlockCode("", BusinessTypeEnum.BALANCE_TRANSFER);

        Mockito.when(blockCodeFeignClient.listBlockCodes(Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(Lists.newArrayList(BlockCodeQueryResp.builder().build()));
        riskAccountEngineClient.getBlockCode("", BusinessTypeEnum.BALANCE_TRANSFER);
    }


    @Test
    public void getMaxExceedStatus() {

        Mockito.when(creditAccountFeignClient.riskAccountList(Mockito.any())).thenReturn(Lists.newArrayList(RiskAccountResp.builder().build()));
        riskAccountEngineClient.getMaxExceedStatus("");


        Mockito.when(creditAccountFeignClient.riskAccountList(Mockito.any())).thenReturn(Lists.newArrayList(RiskAccountResp.builder().exceedStatus("M3").build(),RiskAccountResp.builder().exceedStatus("M0").build()));
        String maxExceedStatus = riskAccountEngineClient.getMaxExceedStatus("");
        assertEquals("M3",maxExceedStatus,"The result should be the same as the expected");
    }
}
