package cn.caijiajia.paymentengine.service.banlance.impl;

import cn.caijiajia.payment.common.resp.MerchPayResultResp;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.paymentengine.common.enums.PayBizTypeCode;
import cn.caijiajia.paymentengine.common.request.BanlanceWithDrawReq;
import cn.caijiajia.paymentengine.common.request.QueryPayTransLogReq;
import cn.caijiajia.paymentengine.domain.bo.pay.TryBalanceResult;
import cn.caijiajia.paymentengine.feign.AccountBalanceFeignDelegator;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.repository.dto.PayTransLog;
import cn.caijiajia.paymentengine.service.common.PCFunctions;
import cn.caijiajia.paymentengine.service.pay.impl.PayTransLogService;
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
 * @create: 2023/12/14 16:39
 */
@RunWith(MockitoJUnitRunner.class)
@ActiveProfiles("local")
public class BanlanceServiceImplTest {

    @InjectMocks
    private BanlanceServiceImpl banlanceService;

    @Mock
    private PayTransLogService payTransLogService;
    @Mock
    protected PCFunctions pcFunctions;
    @Mock
    private PaymentValidationClient paymentValidationClient;


    @Test
    public void jTest(){
        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.anyString())).thenReturn(new PayTransLog());
        banlanceService.banlanceWithDraw(BanlanceWithDrawReq.builder().build());

        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.anyString())).thenReturn(null);
        Mockito.when(payTransLogService.insert(Mockito.any())).thenReturn(true);
        Mockito.when(pcFunctions.tryBalance(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(TryBalanceResult.builder().success(false).build());
        Mockito.when(payTransLogService.updByBizSerial(Mockito.any())).thenReturn(true);
        banlanceService.banlanceWithDraw(BanlanceWithDrawReq.builder().build());

        Mockito.when(pcFunctions.tryBalance(Mockito.any(),Mockito.any(),Mockito.any(),Mockito.any())).thenReturn(TryBalanceResult.builder().success(true).build());
        Mockito.when(paymentValidationClient.merchPayV2(Mockito.any())).thenReturn(MerchPayResultResp.builder().build());
        Mockito.when(payTransLogService.updByBizSerial(Mockito.any())).thenReturn(true);
        banlanceService.banlanceWithDraw(BanlanceWithDrawReq.builder().build());
    }

    @Test
    public void jTest1(){
        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.any())).thenReturn(null);
        banlanceService.banlanceWithDrawResult("sw");
        PayTransLog payTransLog = new PayTransLog();
        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.any())).thenReturn(payTransLog);
        banlanceService.banlanceWithDrawResult("sw");
        banlanceService.queryPayTransLog(QueryPayTransLogReq.builder().uid("12314134134").payType(PayBizTypeCode.BALANCE_WITHDRAW).build());
    }

    @Test
    public void jTest2(){
        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.any())).thenReturn(null);
        banlanceService.schedulerQueryResult("222222");

        Mockito.when(payTransLogService.getPayTransLogsByBizSerial(Mockito.any())).thenReturn(new PayTransLog());
        Mockito.when(paymentValidationClient.searchLogV2(Mockito.any(),Mockito.any())).thenReturn(null);
        banlanceService.schedulerQueryResult("222222");

        Mockito.when(paymentValidationClient.searchLogV2(Mockito.any(),Mockito.any())).thenReturn(TransLogResp.builder().result("SUCCESS").build());
        Mockito.when(payTransLogService.updByBizSerial(Mockito.any())).thenReturn(true);
        banlanceService.schedulerQueryResult("222222");

        Mockito.when(paymentValidationClient.searchLogV2(Mockito.any(),Mockito.any())).thenReturn(TransLogResp.builder().result("FAILED").build());
        banlanceService.schedulerQueryResult("222222");
    }
}
