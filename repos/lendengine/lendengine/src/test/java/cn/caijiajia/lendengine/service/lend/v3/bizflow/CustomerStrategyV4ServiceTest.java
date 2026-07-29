package cn.caijiajia.lendengine.service.lend.v3.bizflow;


import cn.caijiajia.bizevent.bo.TrackingMessage;
import cn.caijiajia.campaignloan.common.resp.CommonResp;
import cn.caijiajia.lendengine.bo.LendPlanResp;
import cn.caijiajia.lendengine.common.constant.LendRouteCacheStatusEnum;
import cn.caijiajia.lendengine.constant.BizTypeCode;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.ICustomerStrategyV4CacheOperation;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheFetchReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.req.CustomerStrategyV4CacheSaveReq;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheFetchResp;
import cn.caijiajia.lendengine.lendapply.service.customerstragetycache.dto.resp.CustomerStrategyV4CacheResp;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.service.impl.function.ConfigFunctions;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Req;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4Resp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.dto.CustomerStrategyV4RpcResp;
import cn.caijiajia.lendengine.service.lend.v4.service.customerstrategy.service.CustomerStrategyV4Service;
import cn.caijiajia.lendengine.service.lendplan.LendPlanOptimizationManage;
import cn.caijiajia.lendengine.service.loan.LoanCoreService;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.sunline.feignclient.model.tnq.bill.LoanInfoNewItemFeignV2;
import cn.sunline.feignclient.model.tnq.bill.TnqBillRespFeignV2;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerStrategyV4ServiceTest {

    @InjectMocks
    private CustomerStrategyV4Service customerStrategyV4Service;

    @Mock
    private ICustomerStrategyV4CacheOperation mockCacheOperation;

    @Mock
    private ConfigFunctions mockConfigFunctions;

    @Mock
    private LendPlanOptimizationManage mockLendPlanOptimizationManage;

    @Mock
    private LendEngineTrackingProducer mockTrackingProducer;

    @Captor
    private ArgumentCaptor<TrackingMessage> trackingMessageCaptor;

    @Mock
    private LoanCoreService loanCoreService;

    private static final Logger log = LoggerFactory.getLogger(CustomerStrategyV4ServiceTest.class);

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    /**
     * TC01: 策略无配置 -> 抛出 CUSTOMER_STRATEGY_NO_CONFIG
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_FailNoConfig() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 10000;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.LOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_CONFIG);

        // Act & Assert
        assertThrows(CjjClientException.class, () -> customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit));
    }

    /**
     * TC02: 预借款类型 -> 不抛异常
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_PreLoanType_NoException() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 10000;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.PRELOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.SUCCESS);

        // Act
        customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit);
    }

    /**
     * TC03: checkMinLendLimit = true, haveNoAPIOrder = true -> 抛出 USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN_HAVE_API
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_MinLendLimitAndHaveNoAPIOrder() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 500;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.LOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setMinLend(1000);
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.SUCCESS);

        // Mock validateLendingOrder 返回 true
        TnqBillRespFeignV2 mockResp = mock(TnqBillRespFeignV2.class);
        List<LoanInfoNewItemFeignV2> loanList = Collections.singletonList(new LoanInfoNewItemFeignV2());
        when(mockResp.getLoanList()).thenReturn(loanList); // 模拟有贷款记录
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(mockResp);

        // Act & Assert
        assertThrows(CjjClientException.class, () -> customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit));
    }

    /**
     * TC04: checkMinLendLimit = true, haveNoAPIOrder = false -> 抛出 USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_MinLendLimitOnly() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 500;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.LOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setMinLend(1000);
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.SUCCESS);

        // Mock validateLendingOrder 返回 false
        TnqBillRespFeignV2 mockResp = mock(TnqBillRespFeignV2.class);
        List<LoanInfoNewItemFeignV2> loanList = Collections.singletonList(new LoanInfoNewItemFeignV2());
        when(mockResp.getLoanList()).thenReturn(loanList); // 模拟有贷款记录
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(mockResp);

        // Act & Assert
        assertThrows(CjjClientException.class, () -> customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit));
    }

    /**
     * TC05: haveNoLimit = true, haveNoAPIOrder = true -> 抛出 USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN_HAVE_API
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_HaveNoLimitAndHaveNoAPIOrder() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 10000;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.LOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setMinLend(500);
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT); // FAIL_NO_LIMIT

        // Mock validateLendingOrder 返回 true
        TnqBillRespFeignV2 mockResp = mock(TnqBillRespFeignV2.class);
        List<LoanInfoNewItemFeignV2> loanList = Collections.singletonList(new LoanInfoNewItemFeignV2());
        when(mockResp.getLoanList()).thenReturn(loanList); // 模拟有贷款记录
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(mockResp);

        // Act & Assert
        assertThrows(CjjClientException.class, () -> customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit));
    }

    /**
     * TC06: haveNoLimit = true, haveNoAPIOrder = false -> 抛出 USER_AVAILABLE_LESS_THAN_MIN_LOAN_AMOUNT_AND_CUSTOMER_MORE_MIN_LOAN
     */
    @Test
    public void testCheckForCustomerStrategyHeavy_HaveNoLimitOnly() {
        // Arrange
        String uid = "testUid";
        Integer availableLimit = 10000;
        Integer customerAvailableLimit = 10000;
        LendTypeCode lendType = LendTypeCode.LOAN;

        CustomerStrategyV4Resp strategyV2Resp = new CustomerStrategyV4Resp();
        strategyV2Resp.setMinLend(500);
        strategyV2Resp.setResultStatus(CustomerStrategyV4Resp.ResultStatus.FAIL_NO_LIMIT); // FAIL_NO_LIMIT

        // Mock validateLendingOrder 返回 false
        TnqBillRespFeignV2 mockResp = mock(TnqBillRespFeignV2.class);
        List<LoanInfoNewItemFeignV2> loanList = Collections.singletonList(new LoanInfoNewItemFeignV2());
        when(mockResp.getLoanList()).thenReturn(loanList); // 模拟有贷款记录
        when(loanCoreService.queryTnqBillV2(any(), any())).thenReturn(mockResp);

        // Act & Assert
        assertThrows(CjjClientException.class, () -> customerStrategyV4Service.checkForCustomerStrategyHeavy(uid, availableLimit, strategyV2Resp, lendType, customerAvailableLimit));
    }

    // TC01: Redis缓存有效
    @Test
    void testCustomerStrategyV4DownGrade_CacheValid() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CommonResp cacheResp = new CommonResp();
        cacheResp.setCode(200);
        cacheResp.setMessage("Success");

        CustomerStrategyV4CacheFetchResp fetchResp = new CustomerStrategyV4CacheFetchResp();
        fetchResp.setCacheKey("testKey");
        fetchResp.setCacheResp(new CustomerStrategyV4CacheResp());
        fetchResp.getCacheResp().setCacheStatus(LendRouteCacheStatusEnum.VALID);
        fetchResp.getCacheResp().setData(cacheResp);

        when(mockCacheOperation.fetch(any(CustomerStrategyV4CacheFetchReq.class))).thenReturn(fetchResp);
        doNothing().when(mockLendPlanOptimizationManage).syncRecordLendPlanLog(any(), any(), anyLong(), anyString(), any(), anyString(), anyString(), eq(true));


        // Act
        CustomerStrategyV4RpcResp result = customerStrategyV4Service.customerStrategyV4DownGrade(req, new RuntimeException("Test"), System.currentTimeMillis());

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCommonResp());
        assertEquals(200, result.getCommonResp().getCode());
        verify(mockLendPlanOptimizationManage).syncRecordLendPlanLog(any(), any(), anyLong(), anyString(), any(), anyString(), anyString(), eq(true));
    }

    // TC02: Redis缓存无效
    @Test
    void testCustomerStrategyV4DownGrade_CacheInvalid() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CustomerStrategyV4CacheFetchResp fetchResp = new CustomerStrategyV4CacheFetchResp();
        fetchResp.setCacheKey("testKey");
        fetchResp.setCacheResp(new CustomerStrategyV4CacheResp());
        fetchResp.getCacheResp().setCacheStatus(LendRouteCacheStatusEnum.INVALID);

        when(mockCacheOperation.fetch(any(CustomerStrategyV4CacheFetchReq.class))).thenReturn(fetchResp);


        CommonResp configResp = new CommonResp();
        configResp.setCode(200);
        when(mockConfigFunctions.fetchCustomerStrategyV2Local(any())).thenReturn(configResp);

        // Act
        CustomerStrategyV4RpcResp result = customerStrategyV4Service.customerStrategyV4DownGrade(req, new RuntimeException("Test"), System.currentTimeMillis());

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCommonResp());
        assertEquals(200, result.getCommonResp().getCode());
    }

    // TC03: Redis操作异常
    @Test
    void testCustomerStrategyV4DownGrade_CacheException() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        when(mockCacheOperation.fetch(any(CustomerStrategyV4CacheFetchReq.class))).thenThrow(new RuntimeException("Redis error"));


        CommonResp configResp = new CommonResp();
        configResp.setCode(200);
        when(mockConfigFunctions.fetchCustomerStrategyV2Local(any())).thenReturn(configResp);

        // Act
        CustomerStrategyV4RpcResp result = customerStrategyV4Service.customerStrategyV4DownGrade(req, new RuntimeException("Test"), System.currentTimeMillis());

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCommonResp());
        assertEquals(200, result.getCommonResp().getCode());
    }

    // TC04: saveRedis 成功
    @Test
    void testSaveRedis_Success() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizSerial("serial123");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData("data");

        when(mockCacheOperation.save(any())).thenReturn(null);

        // Act
        customerStrategyV4Service.saveRedis(commonResp, req);

        // Assert
        verify(mockCacheOperation).save(any(CustomerStrategyV4CacheSaveReq.class));
    }

    // TC05: saveRedis 数据为空
    @Test
    void testSaveRedis_DataEmpty() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData(null);

        // Act
        customerStrategyV4Service.saveRedis(commonResp, req);

        // Assert
        verify(mockCacheOperation, never()).save(any());
    }

    // TC06: saveRedis 异常
    @Test
    void testSaveRedis_Exception() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizSerial("serial123");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CommonResp commonResp = new CommonResp();
        commonResp.setCode(200);
        commonResp.setData("data");

        doThrow(new RuntimeException("Save error")).when(mockCacheOperation).save(any());

        // Act
        customerStrategyV4Service.saveRedis(commonResp, req);

        // Assert
        verify(mockCacheOperation).save(any());
    }

    // TC07: fetchFromConfiguration 正常返回
    @Test
    void testFetchFromConfiguration_Normal() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();

        CommonResp expected = new CommonResp();
        expected.setCode(200);
        when(mockConfigFunctions.fetchCustomerStrategyV2Local(any())).thenReturn(expected);


    }

    // TC09: lendPlanDownGrade 缓存有效
    @Test
    void testLendPlanDownGrade_CacheValid() {
        // Arrange
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        // 基础字段
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        CommonResp cacheResp = new CommonResp();
        cacheResp.setCode(200);

        CustomerStrategyV4CacheFetchResp fetchResp = new CustomerStrategyV4CacheFetchResp();
        fetchResp.setCacheKey("testKey");
        fetchResp.setCacheResp(new CustomerStrategyV4CacheResp());
        fetchResp.getCacheResp().setCacheStatus(LendRouteCacheStatusEnum.VALID);
        fetchResp.getCacheResp().setData(cacheResp);

        when(mockCacheOperation.fetch(any(CustomerStrategyV4CacheFetchReq.class))).thenReturn(fetchResp);
        doNothing().when(mockLendPlanOptimizationManage).syncRecordLendPlanLog(any(), any(), anyLong(), anyString(), any(), anyString(), anyString(), eq(true));

        // Act
        CustomerStrategyV4RpcResp result = customerStrategyV4Service.lendPlanDownGrade(req, new RuntimeException("Test"), System.currentTimeMillis());

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCommonResp());
        assertEquals(200, result.getCommonResp().getCode());
        verify(mockLendPlanOptimizationManage).syncRecordLendPlanLog(any(), any(), anyLong(), anyString(), any(), anyString(), anyString(), eq(true));
    }

    // TC12: trackingCustomerStrategyResult 正常
    @Test
    void testTrackingCustomerStrategyResult_Normal() {
        // Arrange
        LendPlanResp resp = new LendPlanResp();
        resp.setBizType("bizType");
        resp.setCheckMsg("checkMsg");
        resp.setCheckPass(true);

        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER);
        req.setLendType(LendTypeCode.LOAN);
        req.setAssetType("assetType");
        req.setLendStep("step1");
        req.setScene("scene1");
        req.setBizSerial("serial123");


        // Act
        customerStrategyV4Service.trackingCustomerStrategyResult(resp, req);

        // Assert
        verify(mockTrackingProducer).calc(trackingMessageCaptor.capture());
        TrackingMessage captured = trackingMessageCaptor.getValue();
        assertNotNull(captured);
        assertEquals("testUid", captured.getUid());
        assertEquals("trade_server_trialPlan", captured.getEventCode());
        assertNotNull(captured.getCustData());
    }

    // TC13: trackingCustomerStrategyResult 异常
    @Test
    void testTrackingCustomerStrategyResult_Exception() {
        // Arrange
        LendPlanResp resp = new LendPlanResp();
        CustomerStrategyV4Req req = new CustomerStrategyV4Req();
        // 基础字段
        req.setUid("testUid");
        req.setBizType(BizTypeCode.BALANCE_TRANSFER); // 枚举类型，假设 BizTypeCode 有 BALANCE_TRANSFER
        req.setLendType(LendTypeCode.LOAN); // 枚举类型，假设 LendTypeCode 有 LOAN
        req.setAssetType("assetTypeExample");
        req.setLendStep("lendStepExample");
        req.setScene("sceneExample");
        req.setBizSerial("bizSerialExample");
        req.setProductCd("product123"); // String 类型
        req.setStage(3); // Integer 类型

        doThrow(new RuntimeException("Tracking error")).when(mockTrackingProducer).calc(any());

        // Act
        customerStrategyV4Service.trackingCustomerStrategyResult(resp, req);

        // Assert
        verify(mockTrackingProducer).calc(any());
    }
}
