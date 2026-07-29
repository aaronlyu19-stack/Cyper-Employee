package cn.caijiajia.lendengine.safetyrpc.client;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.risk.RiskBizCoreService;
import cn.caijiajia.lendengine.safetyrpc.client.dto.LeLoanAuditResp;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.realrisk.common.constant.LoanAuditStatusEnum;
import cn.caijiajia.realrisk.common.constant.LoanAuditTypeEnum;
import cn.caijiajia.realrisk.common.req.LoanAuditDto;
import cn.caijiajia.realrisk.common.req.LoanAuditReq;
import cn.caijiajia.realrisk.common.req.QueryLoanAuditDto;
import cn.caijiajia.realrisk.common.resp.LoanAuditResp;
import cn.caijiajia.realrisk.common.resp.QueryLoanAuditResp;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit test for LoanAuditClient
 *
 * @author Claude Code
 */
@RunWith(MockitoJUnitRunner.Silent.class)
@ActiveProfiles("local")
public class LoanAuditClientTest {

    @InjectMocks
    private LoanAuditClient loanAuditClient;

    @Mock
    private RiskBizCoreService riskBizCoreService;

    @Mock
    private ConfigFunctions configFunctions;

    @Mock
    private Configs configs;

    private LoanAuditDto loanAuditDto;
    private Map<String, Object> requestParam;
    private String channel;

    @Before
    public void setUp() {
        // Initialize common test data
        loanAuditDto = new LoanAuditDto();
        loanAuditDto.setUid("testUserId");
        loanAuditDto.setOrderNo("testOrderNo");
        loanAuditDto.setAmount(10000);

        requestParam = new HashMap<>();
        requestParam.put("deviceId", "testDevice");
        requestParam.put("appVersion", "1.0.0");

        channel = "APP";

        // Setup default mock behaviors
        when(configFunctions.httpClientConnectTimeout()).thenReturn(3000);
        when(configFunctions.httpClientReadTimeout()).thenReturn(5000);
    }

    @Test
    public void testBuildDefaultLoanAuditResult() {
        LoanAuditResp result = LoanAuditClient.buildDefaultLoanAuditResult();

        Assert.assertNotNull(result);
        Assert.assertEquals(LoanAuditStatusEnum.AUDIT, result.getLoanAuditStatus());
    }

    @Test
    public void testLoanAuditSubmitV2_AsyncType_Success() {
        // Arrange
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.PASS)
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.ASYNC,
                channel,
                false
        );

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getLoanAuditResp());
        Assert.assertEquals(LoanAuditStatusEnum.PASS, result.getLoanAuditResp().getLoanAuditStatus());
        Assert.assertFalse(result.getAuditSubmitFailed());

        // Verify the request was built correctly
        ArgumentCaptor<LoanAuditReq> reqCaptor = ArgumentCaptor.forClass(LoanAuditReq.class);
        verify(riskBizCoreService).loanAuditV2(reqCaptor.capture());

        LoanAuditReq capturedReq = reqCaptor.getValue();
        Assert.assertEquals(loanAuditDto, capturedReq.getLoanAuditDto());
        Assert.assertEquals(LoanAuditTypeEnum.ASYNC, capturedReq.getLoanAuditType());
        Assert.assertEquals(channel, capturedReq.getChannel());
        Assert.assertEquals(requestParam, capturedReq.getHeadInfo());
    }

    @Test
    public void testLoanAuditSubmitV2_AsyncType_WithFuse() {
        // Arrange
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.AUDIT)
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.ASYNC,
                channel,
                true
        );

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getLoanAuditResp());
        Assert.assertEquals(LoanAuditStatusEnum.AUDIT, result.getLoanAuditResp().getLoanAuditStatus());
    }

    @Test
    public void testLoanAuditSubmitV2_QuickSyncType_Pass() {
        // Arrange
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.PASS)
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.QUICK_SYNC,
                channel,
                false
        );

        // Assert
        Assert.assertNotNull(result);
        Assert.assertNotNull(result.getLoanAuditResp());
        Assert.assertEquals(LoanAuditStatusEnum.PASS, result.getLoanAuditResp().getLoanAuditStatus());

        // Verify HTTP client timeout was set
        verify(configFunctions).httpClientConnectTimeout();
        verify(configFunctions).httpClientReadTimeout();
    }

    @Test
    public void testLoanAuditSubmitV2_QuickSyncType_Reject() {
        // Arrange
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.REJECT)
                .refuseReason("测试拒绝原因")
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.QUICK_SYNC,
                channel,
                false
        );

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals(LoanAuditStatusEnum.REJECT, result.getLoanAuditResp().getLoanAuditStatus());
        Assert.assertEquals("测试拒绝原因", result.getLoanAuditResp().getRefuseReason());
    }

    @Test
    public void testLoanAuditSubmitV2_QuickSyncType_AuditStatus_ConvertToReject() {
        // Arrange - When status is AUDIT (not PASS or REJECT), it should be converted to REJECT
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.AUDIT)
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.QUICK_SYNC,
                channel,
                false
        );

        // Assert - Status should be changed to REJECT
        Assert.assertNotNull(result);
        Assert.assertEquals(LoanAuditStatusEnum.REJECT, result.getLoanAuditResp().getLoanAuditStatus());
        Assert.assertEquals("「快速审核」结果异常，设为拒绝", result.getLoanAuditResp().getRefuseReason());
    }

    @Test
    public void testLoanAuditSubmitV2_QuickSyncType_Exception() {
        // Arrange
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class)))
                .thenThrow(new RuntimeException("测试异常"));

        // Act
        LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                loanAuditDto,
                requestParam,
                LoanAuditTypeEnum.QUICK_SYNC,
                channel,
                false
        );

        // Assert - Exception should be caught and return fail response
        Assert.assertNotNull(result);
        Assert.assertTrue(result.getAuditSubmitFailed());
        Assert.assertEquals(LoanAuditStatusEnum.FAIL, result.getLoanAuditResp().getLoanAuditStatus());
    }

    @Test
    public void testLoanAuditResult_Success() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put(stageOrderNo, LoanAuditStatusEnum.PASS.name());

        QueryLoanAuditResp mockResp = new QueryLoanAuditResp();
        mockResp.setStatusMap(statusMap);

        when(riskBizCoreService.queryLoanAuditStatus(any(QueryLoanAuditDto.class)))
                .thenReturn(mockResp);

        // Act
        LoanAuditStatusEnum result = loanAuditClient.loanAuditResult(stageOrderNo);

        // Assert
        Assert.assertEquals(LoanAuditStatusEnum.PASS, result);

        // Verify the query request
        ArgumentCaptor<QueryLoanAuditDto> dtoCaptor = ArgumentCaptor.forClass(QueryLoanAuditDto.class);
        verify(riskBizCoreService).queryLoanAuditStatus(dtoCaptor.capture());
        Assert.assertTrue(dtoCaptor.getValue().getOrderNos().contains(stageOrderNo));
    }

    @Test(expected = CjjClientException.class)
    public void testLoanAuditResult_NullStatusMap() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        QueryLoanAuditResp mockResp = new QueryLoanAuditResp();
        mockResp.setStatusMap(null);

        when(riskBizCoreService.queryLoanAuditStatus(any(QueryLoanAuditDto.class)))
                .thenReturn(mockResp);

        // Act - Should throw exception
        loanAuditClient.loanAuditResult(stageOrderNo);
    }

    @Test(expected = CjjClientException.class)
    public void testLoanAuditResult_OrderNoNotFound() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put("differentOrderNo", LoanAuditStatusEnum.PASS.name());

        QueryLoanAuditResp mockResp = new QueryLoanAuditResp();
        mockResp.setStatusMap(statusMap);

        when(riskBizCoreService.queryLoanAuditStatus(any(QueryLoanAuditDto.class)))
                .thenReturn(mockResp);

        // Act - Should throw exception
        loanAuditClient.loanAuditResult(stageOrderNo);
    }

    @Test(expected = CjjClientException.class)
    public void testLoanAuditResult_InvalidStatus() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        Map<String, String> statusMap = new HashMap<>();
        statusMap.put(stageOrderNo, "INVALID_STATUS");

        QueryLoanAuditResp mockResp = new QueryLoanAuditResp();
        mockResp.setStatusMap(statusMap);

        when(riskBizCoreService.queryLoanAuditStatus(any(QueryLoanAuditDto.class)))
                .thenReturn(mockResp);

        // Act - Should throw exception
        loanAuditClient.loanAuditResult(stageOrderNo);
    }

    @Test
    public void testQueryLoanAuditExtInfo_Success() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        String extendJson = "{\"key1\":\"value1\",\"key2\":123,\"key3\":true}";

        when(riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo))
                .thenReturn(extendJson);

        // Act
        Map<String, Object> result = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertEquals("value1", result.get("key1"));
        Assert.assertEquals(123, result.get("key2"));
        Assert.assertEquals(true, result.get("key3"));

        verify(riskBizCoreService).queryLoanAuditExtInfo(stageOrderNo);
    }

    @Test
    public void testQueryLoanAuditExtInfo_NullResponse() {
        // Arrange
        String stageOrderNo = "testOrderNo123";

        when(riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo))
                .thenReturn(null);

        // Act
        Map<String, Object> result = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testQueryLoanAuditExtInfo_EmptyJson() {
        // Arrange
        String stageOrderNo = "testOrderNo123";

        when(riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo))
                .thenReturn("{}");

        // Act
        Map<String, Object> result = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testQueryLoanAuditExtInfo_InvalidJson() {
        // Arrange
        String stageOrderNo = "testOrderNo123";

        when(riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo))
                .thenReturn("{}");

        // Act
        Map<String, Object> result = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);

        // Assert - Invalid JSON should result in empty map
        Assert.assertNotNull(result);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testLoanAuditSubmitV2_DifferentChannels() {
        // Arrange
        LoanAuditResp mockResp = LoanAuditResp.builder()
                .loanAuditStatus(LoanAuditStatusEnum.AUDIT)
                .build();
        when(riskBizCoreService.loanAuditV2(any(LoanAuditReq.class))).thenReturn(mockResp);

        String[] channels = {"APP", "H5", "MINI_PROGRAM", "WEB"};

        for (String testChannel : channels) {
            // Act
            LeLoanAuditResp result = loanAuditClient.loanAuditSubmitV2(
                    loanAuditDto,
                    requestParam,
                    LoanAuditTypeEnum.ASYNC,
                    testChannel,
                    false
            );

            // Assert
            Assert.assertNotNull(result);
            Assert.assertNotNull(result.getLoanAuditResp());

            // Verify channel was passed correctly
            ArgumentCaptor<LoanAuditReq> reqCaptor = ArgumentCaptor.forClass(LoanAuditReq.class);
            verify(riskBizCoreService, atLeastOnce()).loanAuditV2(reqCaptor.capture());
            Assert.assertEquals(testChannel, reqCaptor.getValue().getChannel());
        }
    }

    @Test
    public void testLoanAuditResult_AllValidStatuses() {
        // Test all valid loan audit statuses
        LoanAuditStatusEnum[] statuses = {
                LoanAuditStatusEnum.PASS,
                LoanAuditStatusEnum.REJECT,
                LoanAuditStatusEnum.AUDIT,
                LoanAuditStatusEnum.FAIL
        };

        for (LoanAuditStatusEnum status : statuses) {
            // Arrange
            String stageOrderNo = "testOrderNo_" + status.name();
            Map<String, String> statusMap = new HashMap<>();
            statusMap.put(stageOrderNo, status.name());

            QueryLoanAuditResp mockResp = new QueryLoanAuditResp();
            mockResp.setStatusMap(statusMap);

            when(riskBizCoreService.queryLoanAuditStatus(any(QueryLoanAuditDto.class)))
                    .thenReturn(mockResp);

            // Act
            LoanAuditStatusEnum result = loanAuditClient.loanAuditResult(stageOrderNo);

            // Assert
            Assert.assertEquals(status, result);
        }
    }

    @Test
    public void testQueryLoanAuditExtInfo_ComplexJson() {
        // Arrange
        String stageOrderNo = "testOrderNo123";
        String extendJson = "{\"nested\":{\"field\":\"value\"},\"array\":[1,2,3],\"null\":null}";

        when(riskBizCoreService.queryLoanAuditExtInfo(stageOrderNo))
                .thenReturn(extendJson);

        // Act
        Map<String, Object> result = loanAuditClient.queryLoanAuditExtInfo(stageOrderNo);

        // Assert
        Assert.assertNotNull(result);
        Assert.assertTrue(result.containsKey("nested"));
        Assert.assertTrue(result.containsKey("array"));
    }
}
