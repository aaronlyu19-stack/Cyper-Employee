package cn.caijiajia.channelcoreapi.api.handler.riskaccount;

import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustQueryReq;
import cn.caijiajia.channelcoreapi.api.handler.bean.riskaccount.AccountAdjustQueryResp;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.riskaccount.AccountAdjustBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.channelcoreapi.repository.po.CreditApplyRecord;
import cn.caijiajia.channelcoreapi.service.credit.CreditQueryService;
import cn.caijiajia.channelcoreapi.service.riskaccount.RiskAccountOperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * {@link GuaranteeAccountAdjustQueryApiHandlerImpl#handle(AccountAdjustQueryReq)} 的单元测试
 */
class GuaranteeAccountAdjustQueryApiHandlerImplTest {

    @InjectMocks
    private GuaranteeAccountAdjustQueryApiHandlerImpl handler;

    @Mock
    private RiskAccountOperationService riskAccountOperationService;

    @Mock
    private CreditQueryService creditQueryService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * 测试正常流程：授信记录存在，所有 channelAccountId 都能映射到授信记录，查询成功
     */
    @Test
    void testHandle_NormalCase_Success() {
        // Given
        AccountAdjustQueryReq req = (AccountAdjustQueryReq) new AccountAdjustQueryReq()
                .setAdjustSerial("adjustSerial123")
                .setChannelAccountIdList(Arrays.asList("accountId1", "accountId2"))
                .setChannel("testChannel");

        List<CreditApplyRecord> creditApplyRecords = Arrays.asList(
                new CreditApplyRecord().setChannelAccountId("accountId1").setRequestSerial("serial1"),
                new CreditApplyRecord().setChannelAccountId("accountId2").setRequestSerial("serial2")
        );

        when(creditQueryService.findByChannelAndAccount(anyString(), anyList())).thenReturn(creditApplyRecords);

        AccountAdjustBO accountAdjustBO1 = new AccountAdjustBO();
        accountAdjustBO1.setCode(ResponseEnum.SUCCESS);
        accountAdjustBO1.setMsg("成功");
        AccountAdjustBO accountAdjustBO2 = new AccountAdjustBO();
        accountAdjustBO2.setCode(ResponseEnum.SUCCESS);
        accountAdjustBO2.setMsg("成功");

        doAnswer(invocation -> {
            AccountAdjustBO bo = invocation.getArgument(0);
            bo.setCode(accountAdjustBO1.getCode());
            bo.setMsg(accountAdjustBO1.getMsg());
            return null;
        }).when(riskAccountOperationService).riskAccountAdjustQuery(any(AccountAdjustBO.class));

        // When
        AccountAdjustQueryResp resp = handler.handle(req);

        // Then
        assertNotNull(resp);
        assertEquals("adjustSerial123", resp.getAdjustSerial());
        assertEquals(2, resp.getAccountAdjustDetailList().size());
        assertEquals("accountId1", resp.getAccountAdjustDetailList().get(0).getChannelAccountId());
        assertEquals("accountId2", resp.getAccountAdjustDetailList().get(1).getChannelAccountId());
    }

    /**
     * 测试授信记录为空的情况：应抛出 ApiBizException
     */
    @Test
    void testHandle_CreditApplyRecordListEmpty_ThrowsException() {
        // Given
        AccountAdjustQueryReq req = (AccountAdjustQueryReq) new AccountAdjustQueryReq()
                .setChannelAccountIdList(Collections.singletonList("accountId1"))
                .setChannel("testChannel");

        when(creditQueryService.findByChannelAndAccount(anyString(), anyList())).thenReturn(Collections.emptyList());

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> handler.handle(req));
        assertEquals(ResponseEnum.PARAM_ERROR.getCode(), exception.getCode());
        assertEquals("渠道用户Id映射授信记录为空", exception.getMessage());
    }

    /**
     * 测试部分授信记录缺失的情况：应抛出 ApiBizException
     */
    @Test
    void testHandle_PartialCreditApplyRecordMissing_ThrowsException() {
        // Given
        AccountAdjustQueryReq req = (AccountAdjustQueryReq) new AccountAdjustQueryReq()
                .setAdjustSerial("adjustSerial123")
                .setChannelAccountIdList(Arrays.asList("accountId1", "accountId2"))
                .setChannel("testChannel");

        List<CreditApplyRecord> creditApplyRecords = Collections.singletonList(
                new CreditApplyRecord().setChannelAccountId("accountId1").setRequestSerial("serial1")
        );

        when(creditQueryService.findByChannelAndAccount(anyString(), anyList())).thenReturn(creditApplyRecords);

        AccountAdjustBO accountAdjustBO = new AccountAdjustBO();
        accountAdjustBO.setCode(ResponseEnum.SUCCESS);
        accountAdjustBO.setMsg("成功");
        doAnswer(invocation -> {
            AccountAdjustBO bo = invocation.getArgument(0);
            bo.setCode(accountAdjustBO.getCode());
            bo.setMsg(accountAdjustBO.getMsg());
            return null;
        }).when(riskAccountOperationService).riskAccountAdjustQuery(any(AccountAdjustBO.class));

        // When & Then
        ApiBizException exception = assertThrows(ApiBizException.class, () -> handler.handle(req));
        assertEquals(ResponseEnum.PARAM_ERROR.getCode(), exception.getCode());
        assertEquals("渠道用户Id映射授信记录不存在", exception.getMessage());
    }
}
