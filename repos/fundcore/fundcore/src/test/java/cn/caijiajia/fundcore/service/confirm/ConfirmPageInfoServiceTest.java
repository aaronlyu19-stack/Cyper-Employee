package cn.caijiajia.fundcore.service.confirm;

import cn.caijiajia.fundcore.bo.confirm.ConfirmPageGwResp;
import cn.caijiajia.bankgateway.common.req.ConfirmPageInfoReq;
import cn.caijiajia.bankgateway.common.resp.ConfirmPageInfoResp;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.feign.customercenter.FundCoreCustomerCardService;
import cn.caijiajia.fundcore.feign.customercenter.bo.CustomerCardInfoBo;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ConfirmPageInfoServiceTest {

    @Mock
    private FundGatewayAdaptor fundGatewayAdaptor;

    @Mock
    private FundCoreCustomerCardService fundCoreCustomerCardService;

    @InjectMocks
    private ConfirmPageInfoService confirmPageInfoService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private ConfirmPageInfoReq buildReq() {
        return ConfirmPageInfoReq.builder()
                .uid(10001L)
                .orderNo("ORD202605250001")
                .loanLifeToken("LLT001")
                .assetBank("CITICCFC")
                .lendAmt(new BigDecimal("10000.00"))
                .stage(12)
                .annualFeeRate(new BigDecimal("0.1800"))
                .lendCardId("CARD001")
                .callbackUrl("https://app.example.com/lend/result")
                .build();
    }

    private CustomerCardInfoBo buildCardInfo() {
        CustomerCardInfoBo cardInfo = new CustomerCardInfoBo();
        cardInfo.setCardNo("6222000000001234");
        cardInfo.setFundttBankCode("CMB");
        return cardInfo;
    }

    @Test
    void testQuery_NonCITICCFC_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        req.setAssetBank("OTHER_BANK");

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("UNSUPPORTED_BANK", resp.getFailCode());
    }

    @Test
    void testQuery_CardNotFound_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(null);

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("CARD_NOT_FOUND", resp.getFailCode());
    }

    @Test
    void testQuery_CardQueryException_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString()))
                .thenThrow(new RuntimeException("card service error"));

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("CARD_NOT_FOUND", resp.getFailCode());
    }

    @Test
    void testQuery_GwCallException_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(buildCardInfo());
        when(fundGatewayAdaptor.sendMsg(eq("CITICCFC"), eq(TransCodeEnum.CONFIRM_PAGE_QUERY), anyString(), eq(ConfirmPageGwResp.class)))
                .thenThrow(new RuntimeException("gw timeout"));

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("GW_ERROR", resp.getFailCode());
    }

    @Test
    void testQuery_GwReturnsNull_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(buildCardInfo());
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(null);

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("GW_EMPTY", resp.getFailCode());
    }

    @Test
    void testQuery_GwReturnsFail_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(buildCardInfo());

        ConfirmPageGwResp gwResp = new ConfirmPageGwResp();
        gwResp.setStatus(StatusEnum.FAIL);
        gwResp.setRetCode("E001");
        gwResp.setRetMsg("资方拒绝");
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(gwResp);

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("E001", resp.getFailCode());
    }

    @Test
    void testQuery_GwReturnsSuccessButEmptyUrl_ReturnsFail() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(buildCardInfo());

        ConfirmPageGwResp gwResp = new ConfirmPageGwResp();
        gwResp.setStatus(StatusEnum.SUCCESS);
        gwResp.setConfirmPageUrl("");
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(gwResp);

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertFalse(resp.getSuccess());
        assertEquals("URL_EMPTY", resp.getFailCode());
    }

    @Test
    void testQuery_Success() {
        ConfirmPageInfoReq req = buildReq();
        when(fundCoreCustomerCardService.getCardByCardId(anyString(), anyString())).thenReturn(buildCardInfo());

        ConfirmPageGwResp gwResp = new ConfirmPageGwResp();
        gwResp.setStatus(StatusEnum.SUCCESS);
        gwResp.setConfirmPageUrl("https://citiccfc.example.com/confirm?token=abc");
        when(fundGatewayAdaptor.sendMsg(anyString(), any(), anyString(), any())).thenReturn(gwResp);

        ConfirmPageInfoResp resp = confirmPageInfoService.queryConfirmPageInfo(req);

        assertTrue(resp.getSuccess());
        assertEquals("https://citiccfc.example.com/confirm?token=abc", resp.getRedirectUrl());
        assertNull(resp.getFailCode());

        ArgumentCaptor<String> reqCaptor = ArgumentCaptor.forClass(String.class);
        verify(fundGatewayAdaptor).sendMsg(eq("CITICCFC"), eq(TransCodeEnum.CONFIRM_PAGE_QUERY), reqCaptor.capture(), eq(ConfirmPageGwResp.class));
        String gwReqBody = reqCaptor.getValue();
        assertTrue(gwReqBody.contains("ORD202605250001"));
        assertTrue(gwReqBody.contains("LLT001"));
        assertTrue(gwReqBody.contains("loan"));
        assertTrue(gwReqBody.contains("6222000000001234"));
        assertTrue(gwReqBody.contains("CMB"));
    }
}
