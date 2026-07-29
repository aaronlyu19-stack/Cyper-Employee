package cn.caijiajia.hbloandeal.service.lendv4.sureLend;

import cn.caijiajia.hbloandeal.delegator.LendEngineFeignClient;
import cn.caijiajia.hbloandeal.lend.v2.confirmlend.ConfirmLendV2Req;
import cn.caijiajia.hbloandeal.service.EquityCommonService;
import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.hbloandeal.service.lendv2.component.LendV2CacheService;
import cn.caijiajia.hbloandeal.service.lendv2.confirmlend.ConfirmLendV2Service;
import cn.caijiajia.lendengine.common.req.LendConfirmReq;
import cn.caijiajia.lendengine.common.resp.LendConfirmResp;
import cn.caijiajia.lendfacade.common.req.LendConfirmRequest;
import cn.caijiajia.lendfacade.common.resp.LendConfirmResponse;
import cn.caijiajia.vipship.common.constant.VipProductClassEnum;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * SureLendV4Manage 单元测试类
 * 测试借款4.0确认流程的各种场景
 */
public class SureLendV4ManageTest extends BaseMockTest {

    @InjectMocks
    private SureLendV4Manage sureLendV4Manage;

    @Mock
    private ConfirmLendV2Service confirmLendV2Service;

    @Mock
    private LendEngineFeignClient lendEngineFeignClient;

    @Mock
    private LendV2CacheService cacheService;

    /**
     * 准备基础的 mock 数据
     */
    private void setupBasicMocks(String assetBank) {
        LendConfirmRequest confirmRequest = new LendConfirmRequest();
        confirmRequest.setUid("uid");
        when(confirmLendV2Service.buildConfirmRequest(any())).thenReturn(confirmRequest);

        LendConfirmResp confirmResp = new LendConfirmResp();
        confirmResp.setAssetBank(assetBank);
        when(lendEngineFeignClient.confirmLend(any())).thenReturn(confirmResp);
    }

    /**
     * 测试 lendConfirmManage 方法的基本流程
     */
    @Test
    public void testLendConfirmManage_BasicFlow() {
        // 准备测试数据
        ConfirmLendV2Req req = new ConfirmLendV2Req();
        req.setLoanLifeToken("loanLifeToken");
        req.setUid("uid");

        // Setup mocks
        setupBasicMocks("testAssetBank");

        // 执行测试
        LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

        // 验证结果
        Assert.assertNotNull(response);
        Assert.assertEquals("testAssetBank", response.getAssetBank());

        // 验证方法调用
        verify(confirmLendV2Service, times(1)).buildConfirmRequest(any());
        verify(lendEngineFeignClient, times(1)).confirmLend(any());
    }

    /**
     * 测试 fillEquityInfo - 优先使用 vipInfo (权益类会员)
     */
    @Test
    public void testFillEquityInfo_WithVipInfo_EquityProduct() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_equity.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock 缓存方法
        when(cacheService.queryCanUseEquity(anyString())).thenReturn(true);
        when(cacheService.querySupportEquity(anyString())).thenReturn(true);

        // 使用 try-with-resources 正确管理 MockedStatic
        try (MockedStatic<EquityCommonService> mockedStatic = Mockito.mockStatic(EquityCommonService.class)) {
            mockedStatic.when(() -> EquityCommonService.isEquityProduct(VipProductClassEnum.FEE_PACKAGE.name()))
                    .thenReturn(true);

            // 捕获 lendEngineFeignClient.confirmLend 的参数
            ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
            LendConfirmResp confirmResp = new LendConfirmResp();
            when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

            // 执行
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

            // 验证返回结果
            Assert.assertNotNull(response);

            // 验证捕获的参数
            LendConfirmReq capturedReq = captor.getValue();
            Assert.assertEquals(true, capturedReq.getHasUsedEquity());
            Assert.assertEquals("vip_token_123", capturedReq.getEquityToken());
            Assert.assertEquals("VIP_PRODUCT_001", capturedReq.getEquityProductCd());
            Assert.assertEquals("SCHEME", capturedReq.getSceneType());
            Assert.assertEquals(VipProductClassEnum.FEE_PACKAGE.name(), capturedReq.getExposeEquityProductClass());
            Assert.assertEquals(true, capturedReq.getCanUseEquity());
            Assert.assertEquals(true, capturedReq.getSupportEquity());

            // 验证静态方法调用
            mockedStatic.verify(() -> EquityCommonService.isEquityProduct(VipProductClassEnum.FEE_PACKAGE.name()), times(1));
        }

        // 验证缓存方法调用
        verify(cacheService, times(1)).queryCanUseEquity(anyString());
        verify(cacheService, times(1)).querySupportEquity(anyString());
    }

    /**
     * 测试 fillEquityInfo - 优先使用 vipInfo (非权益类会员)
     */
    @Test
    public void testFillEquityInfo_WithVipInfo_NonEquityProduct() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_nonEquity.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // 使用 try-with-resources 正确管理 MockedStatic
        try (MockedStatic<EquityCommonService> mockedStatic = Mockito.mockStatic(EquityCommonService.class)) {
            mockedStatic.when(() -> EquityCommonService.isEquityProduct(anyString()))
                    .thenReturn(false);

            // 捕获参数
            ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
            LendConfirmResp confirmResp = new LendConfirmResp();
            when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

            // 执行
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

            // 验证返回结果
            Assert.assertNotNull(response);

            // 验证 - 非权益类会员不设置 canUseEquity 和 supportEquity
            LendConfirmReq capturedReq = captor.getValue();
            Assert.assertEquals(true, capturedReq.getHasUsedEquity());
            Assert.assertEquals("vip_token_456", capturedReq.getEquityToken());
            Assert.assertNull(capturedReq.getCanUseEquity());
            Assert.assertNull(capturedReq.getSupportEquity());

            // 验证静态方法调用
            mockedStatic.verify(() -> EquityCommonService.isEquityProduct(anyString()), times(1));
        }
    }

    /**
     * 测试 fillEquityInfo - 使用 equityInfo (vipInfo 为空)
     */
    @Test
    public void testFillEquityInfo_WithEquityInfo() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withEquityInfo.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock 缓存方法
        when(cacheService.queryCanUseEquity(anyString())).thenReturn(true);
        when(cacheService.querySupportEquity(anyString())).thenReturn(false);

        // 捕获参数
        ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
        LendConfirmResp confirmResp = new LendConfirmResp();
        when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

        // 执行
        LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

        // 验证返回结果
        Assert.assertNotNull(response);

        // 验证
        LendConfirmReq capturedReq = captor.getValue();
        Assert.assertEquals(true, capturedReq.getHasUsedEquity());
        Assert.assertEquals("equity_token_789", capturedReq.getEquityToken());
        Assert.assertEquals("EQUITY_PRODUCT_001", capturedReq.getEquityProductCd());
        Assert.assertEquals("STEP_3", capturedReq.getSceneType());
        Assert.assertEquals(VipProductClassEnum.FEE_PACKAGE.name(), capturedReq.getExposeEquityProductClass());
        Assert.assertEquals(true, capturedReq.getCanUseEquity());
        Assert.assertEquals(false, capturedReq.getSupportEquity());

        // 验证缓存方法调用
        verify(cacheService, times(1)).queryCanUseEquity(anyString());
        verify(cacheService, times(1)).querySupportEquity(anyString());
    }

    /**
     * 测试 fillEquityInfo - vipInfo 和 equityInfo 都为空
     */
    @Test
    public void testFillEquityInfo_BothNull() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withoutEquityAndVip.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // 捕获参数
        ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
        LendConfirmResp confirmResp = new LendConfirmResp();
        when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

        // 执行
        LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

        // 验证返回结果
        Assert.assertNotNull(response);

        // 验证 - 不应该设置权益相关字段
        LendConfirmReq capturedReq = captor.getValue();
        Assert.assertNull(capturedReq.getHasUsedEquity());
        Assert.assertNull(capturedReq.getEquityToken());
        Assert.assertNull(capturedReq.getEquityProductCd());
        Assert.assertNull(capturedReq.getSceneType());
        Assert.assertNull(capturedReq.getExposeEquityProductClass());
    }

    /**
     * 测试 fillEquityInfo - vipInfo 和 equityInfo 都存在 (优先vipInfo)
     */
    @Test
    public void testFillEquityInfo_BothExist_PriorityVipInfo() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withBoth.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock 缓存方法
        when(cacheService.queryCanUseEquity(anyString())).thenReturn(true);
        when(cacheService.querySupportEquity(anyString())).thenReturn(true);

        // 使用 try-with-resources 正确管理 MockedStatic
        try (MockedStatic<EquityCommonService> mockedStatic = Mockito.mockStatic(EquityCommonService.class)) {
            mockedStatic.when(() -> EquityCommonService.isEquityProduct(VipProductClassEnum.FEE_PACKAGE.name()))
                    .thenReturn(true);

            // 捕获参数
            ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
            LendConfirmResp confirmResp = new LendConfirmResp();
            when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

            // 执行
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

            // 验证返回结果
            Assert.assertNotNull(response);

            // 验证 - 应该使用 vipInfo 的值，而不是 equityInfo
            LendConfirmReq capturedReq = captor.getValue();
            Assert.assertEquals("vip_token_123", capturedReq.getEquityToken()); // vipInfo 的 token
            Assert.assertEquals("VIP_PRODUCT_001", capturedReq.getEquityProductCd()); // vipInfo 的 product

            // 验证静态方法调用
            mockedStatic.verify(() -> EquityCommonService.isEquityProduct(VipProductClassEnum.FEE_PACKAGE.name()), times(1));
        }

        // 验证缓存方法调用
        verify(cacheService, times(1)).queryCanUseEquity(anyString());
        verify(cacheService, times(1)).querySupportEquity(anyString());
    }

    /**
     * 测试 fillEquityInfo - 权益类会员但缓存返回 false
     */
    @Test
    public void testFillEquityInfo_EquityProduct_CacheReturnsFalse() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_equity.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock 缓存方法返回 false
        when(cacheService.queryCanUseEquity(anyString())).thenReturn(false);
        when(cacheService.querySupportEquity(anyString())).thenReturn(false);

        // 使用 try-with-resources 正确管理 MockedStatic
        try (MockedStatic<EquityCommonService> mockedStatic = Mockito.mockStatic(EquityCommonService.class)) {
            mockedStatic.when(() -> EquityCommonService.isEquityProduct(VipProductClassEnum.FEE_PACKAGE.name()))
                    .thenReturn(true);

            // 捕获参数
            ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
            LendConfirmResp confirmResp = new LendConfirmResp();
            when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

            // 执行
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

            // 验证返回结果
            Assert.assertNotNull(response);

            // 验证 - canUseEquity 和 supportEquity 应为 false
            LendConfirmReq capturedReq = captor.getValue();
            Assert.assertEquals(false, capturedReq.getCanUseEquity());
            Assert.assertEquals(false, capturedReq.getSupportEquity());
        }
    }

    /**
     * 测试 lendConfirmManage - 当 buildConfirmRequest 返回 null
     */
    @Test
    public void testLendConfirmManage_BuildConfirmRequestReturnsNull() {
        // 准备测试数据
        ConfirmLendV2Req req = new ConfirmLendV2Req();
        req.setLoanLifeToken("loanLifeToken");

        // Mock buildConfirmRequest 返回 null
        when(confirmLendV2Service.buildConfirmRequest(any())).thenReturn(null);

        try {
            // 执行测试 - 预期会抛出 NullPointerException
            sureLendV4Manage.lendConfirmManage(req);
            Assert.fail("Should throw NullPointerException");
        } catch (NullPointerException e) {
            // 验证抛出异常
            Assert.assertNotNull(e);
        }
    }

    /**
     * 测试 lendConfirmManage - 当 confirmLend 返回 null
     */
    @Test
    public void testLendConfirmManage_ConfirmLendReturnsNull() {
        // 准备测试数据
        ConfirmLendV2Req req = new ConfirmLendV2Req();
        req.setLoanLifeToken("loanLifeToken");

        // Setup mocks
        LendConfirmRequest confirmRequest = new LendConfirmRequest();
        confirmRequest.setUid("uid");
        when(confirmLendV2Service.buildConfirmRequest(any())).thenReturn(confirmRequest);
        when(lendEngineFeignClient.confirmLend(any())).thenReturn(null);

        // 执行测试
        LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

        // 验证返回 null
        Assert.assertNull(response);
    }

    /**
     * 测试 fillEquityInfo - equityInfo 的 hasSelectedEquity 为 false
     */
    @Test
    public void testFillEquityInfo_EquityInfo_HasSelectedFalse() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withEquityInfo_notSelected.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock 缓存方法
        when(cacheService.queryCanUseEquity(anyString())).thenReturn(true);
        when(cacheService.querySupportEquity(anyString())).thenReturn(true);

        // 捕获参数
        ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
        LendConfirmResp confirmResp = new LendConfirmResp();
        when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

        // 执行
        LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

        // 验证返回结果
        Assert.assertNotNull(response);

        // 验证 - hasUsedEquity 应为 false
        LendConfirmReq capturedReq = captor.getValue();
        Assert.assertEquals(false, capturedReq.getHasUsedEquity());
    }

    /**
     * 测试 fillEquityInfo - vipInfo 的 hasSelected 为 false
     */
    @Test
    public void testFillEquityInfo_VipInfo_HasSelectedFalse() {
        // 准备测试数据
        ConfirmLendV2Req req = toObject("mockData/sureLend/confirmLendV2Req_withVipInfo_notSelected.json", ConfirmLendV2Req.class);

        // Setup mocks
        setupBasicMocks("assetBank");

        // Mock EquityCommonService
        try (MockedStatic<EquityCommonService> mockedStatic = Mockito.mockStatic(EquityCommonService.class)) {
            mockedStatic.when(() -> EquityCommonService.isEquityProduct(anyString()))
                    .thenReturn(false);

            // 捕获参数
            ArgumentCaptor<LendConfirmReq> captor = ArgumentCaptor.forClass(LendConfirmReq.class);
            LendConfirmResp confirmResp = new LendConfirmResp();
            when(lendEngineFeignClient.confirmLend(captor.capture())).thenReturn(confirmResp);

            // 执行
            LendConfirmResponse response = sureLendV4Manage.lendConfirmManage(req);

            // 验证返回结果
            Assert.assertNotNull(response);

            // 验证 - hasUsedEquity 应为 false
            LendConfirmReq capturedReq = captor.getValue();
            Assert.assertEquals(false, capturedReq.getHasUsedEquity());
        }
    }
}
