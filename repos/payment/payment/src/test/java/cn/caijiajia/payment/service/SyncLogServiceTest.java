package cn.caijiajia.payment.service;

import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.payment.common.configuration.entity.switchkey.function.PaymentConfigSmartFunctions;
import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.TransType;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import cn.caijiajia.payment.common.req.SearchLogForm;
import cn.caijiajia.payment.common.resp.TransLogResp;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.repository.manager.master.BpmRepository;
import cn.caijiajia.payment.service.channel.SyncLogService;
import cn.caijiajia.payment.service.common.PaymentTransService;
import cn.caijiajia.payment.service.common.paychannel.AppPayService;
import cn.caijiajia.payment.service.common.proxy.DynamicViewTrackingProxy;
import cn.caijiajia.payment.service.configuration.Configs;
import cn.caijiajia.payment.service.function.PaymentFunctions;
import cn.caijiajia.payment.service.merchpay.collaborativeentity.MulEntityDataShardingTableService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

;

@ExtendWith(MockitoExtension.class)
class SyncLogServiceTest {

    @Mock
    private MulEntityDataShardingTableService merchPayMulEntityDataShardingTableService;

    @Mock
    private PaymentTransService paymentTransService;

    @Mock
    private PaymentFunctions functions;

    @Mock
    private Configs configs;

    @Mock
    private DynamicViewTrackingProxy dynamicViewTrackingProxy;

    @Mock
    private AppPayService appPayService;

    @Mock
    private PaymentConfigSmartFunctions paymentConfigSmartFunctions;

    @Mock
    private BpmRepository bpmRepository;

    @InjectMocks
    private SyncLogService syncLogService;

    @Test
    public void testSearchLogV2_WithMerchPayAndXdTable() {
        // Setup
        SearchLogForm form = new SearchLogForm();
        form.setBizSerial("test123");
        form.setTransType(TransType.MERCH_PAY);
        form.setEntityTypeEnum(EntityTypeEnum.XD);

        TransLogResp expectedResp = new TransLogResp();
        when(merchPayMulEntityDataShardingTableService.useXdDataTableQueryGray(EntityTypeEnum.XD)).thenReturn(true);
        when(merchPayMulEntityDataShardingTableService.getTransResultByXdTable("test123", TransType.MERCH_PAY))
                .thenReturn(expectedResp);

        // Execute
        TransLogResp result = syncLogService.searchLogV2(form);

        // Verify
        assertEquals(expectedResp, result);
        verify(merchPayMulEntityDataShardingTableService).getTransResultByXdTable("test123", TransType.MERCH_PAY);
    }

    @Test
    public void testSearchLogV2_WithUserPayAndFinalStatus() {
        // Setup
        SearchLogForm form = new SearchLogForm();
        form.setBizSerial("test123");
        form.setEntityTypeEnum(EntityTypeEnum.XD);

        PaymentTransInfo transInfo = new PaymentTransInfo();
        transInfo.setResult(TransResultStatus.SUCCESS.name());
        transInfo.setThirdPartyCode("200");
        transInfo.setThirdPartyMessage("Success");
        transInfo.setThirdPartyMerchSerial("merch123");
        transInfo.setThirdPartyMerchId("mid123");
        transInfo.setThirdPartySerial("tps123");
        transInfo.setOrderNo("order123");
        transInfo.setAmount(100L);
        transInfo.setHbCode(123);
        transInfo.setName("Test User");
        transInfo.setCardNo("1234567890");
        transInfo.setThirdPartyChannel(ThirdPartyChannel.ALLINPAY.name());

        when(merchPayMulEntityDataShardingTableService.getByBizSerialTransType(
                EntityTypeEnum.XD, "test123", TransType.USER_PAY))
                .thenReturn(transInfo);

        when(functions.parseThirdPartyChannel(anyString()))
                .thenReturn(ThirdPartyChannel.ALLINPAY);

        when(configs.getMerchTransSerialMapBoV2())
                .thenReturn(null);

        // Execute
        TransLogResp result = syncLogService.searchLogV2(form);

        // Verify
        assertEquals(TransResultStatus.SUCCESS.name(), result.getResult());
        assertEquals("merch123", result.getMerchSerial());
        assertEquals(Long.valueOf(100), result.getAmount());
        verify(paymentTransService).freshPaymentTransHbCode(EntityTypeEnum.XD, transInfo);
    }

//    @Test
//    void testSearchLogV2_WithNonFinalStatus() {
//        // Setup
//        SearchLogForm form = new SearchLogForm();
//        form.setBizSerial("test123");
//        form.setEntityTypeEnum(EntityTypeEnum.NORMAL);
//
//        PaymentTransInfo transInfo = new PaymentTransInfo();
//        transInfo.setResult(TransResultStatus.PROCESSING.name());
//
//        when(merchPayMulEntityDataShardingTableService.getByBizSerialTransType(
//                EntityTypeEnum.NORMAL, "test123", TransType.USER_PAY))
//                .thenReturn(transInfo);
//
//        // Execute
//        TransLogResp result = syncLogService.searchLogV2(form);
//
//        // Verify
//        assertEquals(TransResultStatus.UNKNOWN.name(), result.getResult());
//    }
//
//    @Test
//    void testSearchLogV2_WithLifeToken() {
//        // Setup
//        SearchLogForm form = new SearchLogForm();
//        form.setBizSerial("test123");
//        form.setLifeToken("life123");
//        form.setEntityTypeEnum(EntityTypeEnum.NORMAL);
//
//        PaymentTransInfo transInfo = new PaymentTransInfo();
//        transInfo.setResult(TransResultStatus.SUCCESS.name());
//        transInfo.setUid("user123");
//
//        when(merchPayMulEntityDataShardingTableService.getByBizSerialTransType(
//                EntityTypeEnum.NORMAL, "test123", TransType.USER_PAY))
//                .thenReturn(transInfo);
//
//        // Execute
//        TransLogResp result = syncLogService.searchLogV2(form);
//
//        // Verify
//        verify(dynamicViewTrackingProxy).searchLog(argThat(input ->
//                "user123".equals(input.getUid()) && "life123".equals(input.getTranceId())));
//    }
//
//    @Test
//    void testSearchLogV2_WithNotFound() {
//        // Setup
//        SearchLogForm form = new SearchLogForm();
//        form.setBizSerial("test123");
//        form.setEntityTypeEnum(EntityTypeEnum.NORMAL);
//
//        when(merchPayMulEntityDataShardingTableService.getByBizSerialTransType(
//                EntityTypeEnum.NORMAL, "test123", TransType.USER_PAY))
//                .thenReturn(null);
//
//        // Execute
//        TransLogResp result = syncLogService.searchLogV2(form);
//
//        // Verify
//        assertEquals(TransResultStatus.FAILED.toString(), result.getResult());
//        assertEquals(ErrorResponseConstants.NO_TRANS_RECORD_CODE, result.getCode());
//    }
}
