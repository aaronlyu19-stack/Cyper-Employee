package cn.caijiajia.paymentengine.service.card.impl;

import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.payment.common.resp.ChannelContractInfoResp;
import cn.caijiajia.paymentengine.common.configuration.FundConfigCenter;
import cn.caijiajia.paymentengine.common.request.ContractChannelReq;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import com.google.common.collect.Lists;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.Date;

/**
 * @description: 单测
 * @author: wuqingwu
 * @create: 2024/10/12 13:55
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class CardManageServiceImplTest {

    @InjectMocks
    private CardManageServiceImpl cardManageService;
    @Mock
    private PaymentValidationClient paymentValidationClient;
    @Mock
    private FundConfigCenter fundConfigCenter;


    @Test
    public void jTest(){

        Mockito.when(paymentValidationClient.querySignContractInfo(Mockito.anyString(),Mockito.anyString())).thenReturn(null);
        cardManageService.queryContractChannel(ContractChannelReq.builder().build());

        ChannelContractInfoResp.ContractInfo contractInfo = new ChannelContractInfoResp.ContractInfo();
        contractInfo.setCardNo("cardNo");
        contractInfo.setContractNo("sdfaf");
        contractInfo.setSignAt(new Date());
        contractInfo.setThirdPartyChannel("channle");
        ChannelContractInfoResp contractInfoResp = ChannelContractInfoResp.builder().contractInfoList(Lists.newArrayList(contractInfo)).build();

        Mockito.when(paymentValidationClient.querySignContractInfo(Mockito.anyString(),Mockito.anyString())).thenReturn(contractInfoResp);
        cardManageService.queryContractChannel(ContractChannelReq.builder().build());

        Mockito.when(fundConfigCenter.querySignChannel(Mockito.anyString(),Mockito.anyString())).thenReturn(Lists.newArrayList());
        cardManageService.queryContractChannel(ContractChannelReq.builder().assetBank(BankEnum.WANDA).assetId("sdf").build());

    }
}
