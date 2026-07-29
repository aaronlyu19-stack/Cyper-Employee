package cn.caijiajia.lendengine.lendapply.service.query;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.LendPurpose;
import cn.caijiajia.lendengine.common.bo.OrderInfoBo;
import cn.caijiajia.lendengine.common.constant.RepaymentEnum;
import cn.caijiajia.lendengine.common.req.EquityOrderInfoReq;
import cn.caijiajia.lendengine.common.req.QueryOrderInfoReq;
import cn.caijiajia.lendengine.common.resp.EquityOrderInfoResp;
import cn.caijiajia.lendengine.common.resp.OrderStatusCheckResp;
import cn.caijiajia.lendengine.common.resp.QueryOrderInfoResp;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.domain.PendingLendRequest;
import cn.caijiajia.lendengine.domain.TExtension;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.ldmapper.PendingLendRequestMapper;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.repository.util.LendApplyRebuildUtils;
import cn.caijiajia.lendengine.lendapply.service.product.ProductConfigProvider;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.safetyrpc.SafetyRpc;
import cn.caijiajia.lendengine.service.extend.IExtendService;
import cn.caijiajia.lendengine.service.impl.lendapply.TidbLendApplyService;
import cn.caijiajia.lendengine.service.impl.lendview.LendViewServiceImpl;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyExtFieldConstants;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendrecord.ILendRecordService;
import cn.caijiajia.lendengine.service.lendrecord.LendRecord;
import cn.caijiajia.lendengine.service.loantrial.LoanCoreTrialService;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;
import com.alibaba.fastjson.JSON;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * LendViewServiceImpl 单元测试类
 *
 * @author 张能华
 * @date 2025/8/7 09:59
 */
public class LendViewServiceImplTest extends BaseMockTest {


    @InjectMocks
    private LendViewServiceImpl lendViewService;

    @Mock
    private LightAssetProxyService lightAssetProxyService;

    @Mock
    private IExtendService iExtendService;

    @Mock
    private ILendRecordService lendRecordService;

    @Mock
    private TidbLendApplyService tidbLendApplyService;

    @Mock
    private Configs configs;

    @Mock
    private TLendApplyMapper lendApplyMapper;

    @Mock
    private LoanCoreTrialService loanCoreTrialService;

    @Mock
    private ProductConfigProvider productConfigProvider;

    @Mock
    private SafetyRpc safetyRpc;

    @Mock
    private PendingLendRequestMapper pendingLendRequestMapper;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(LendApplyRebuildUtils.class, "LEND_LOCATION_LABEL", "lendLocationLabel");
    }


    /**
     * 测试 buildOrderWithExtensionFields - 填充借款位置信息
     */
    @Test
    void testBuildOrderWithExtensionFields_OnlyQueryLendLocation_ShouldFillLendLocation() {
        // Given - 准备数据
        TLendApply tLendApply = new TLendApply();
        tLendApply.setOrderNo("ORDER001");
        tLendApply.setExtNo("extNo1");
        tLendApply.setCreatedAt(new Date());

        List<TLendApply> tLendApplies = List.of(tLendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Collections.singletonList(orderInfoBo));

        TExtension tExtension = new TExtension();
        tExtension.setExtNo("extNo1");
        tExtension.setContent("{\"lendLocationLabel\":\"北京市\"}");
        List<TExtension> tExtensions = List.of(tExtension);

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setOnlyQueryLendLocation(true);

        // Mock
        when(iExtendService.getTextension(anyList())).thenReturn(tExtensions);

        // When - 调用被测方法
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then - 验证结果
        assertEquals(1, orderInfoBos.size());
        assertEquals("北京市", orderInfoBos.get(0).getLendLocation());
        verify(iExtendService).getTextension(anyList());
    }

    /**
     * 测试 buildOrderWithExtensionFields - 填充曝光权益信息
     */
    @Test
    void testBuildOrderWithExtensionFields_QueryExposeEquity_ShouldFillExposeEquityFields() {
        // Given - 准备数据
        TLendApply tLendApply = new TLendApply();
        tLendApply.setOrderNo("ORDER001");
        tLendApply.setExtNo("extNo1");

        List<TLendApply> tLendApplies = List.of(tLendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Collections.singletonList(orderInfoBo));

        TExtension tExtension = new TExtension();
        tExtension.setExtNo("extNo1");
        tExtension.setContent("{\"exposeEquityProductClass\":\"FEEPACKAGE\",\"exposeEquityToken\":\"TOKEN001\"}");
        List<TExtension> tExtensions = Arrays.asList(tExtension);

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setQueryExposeEquity(true);

        // Mock
        when(iExtendService.getTextension(anyList())).thenReturn(tExtensions);

        // When - 调用被测方法
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then - 验证结果
        assertEquals(1, orderInfoBos.size());
        assertEquals("FEEPACKAGE", orderInfoBos.get(0).getExposeEquityProductClass());
        assertEquals("TOKEN001", orderInfoBos.get(0).getExposeEquityToken());
        verify(iExtendService).getTextension(anyList());
    }

    /**
     * 测试 buildOrderWithExtensionFields - 同时填充借款位置和曝光权益信息
     */
    @Test
    void testBuildOrderWithExtensionFields_BothFlags_ShouldFillAllFields() {
        // Given - 准备数据
        TLendApply tLendApply = new TLendApply();
        tLendApply.setOrderNo("ORDER001");
        tLendApply.setExtNo("extNo1");

        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Arrays.asList(orderInfoBo));

        TExtension tExtension = new TExtension();
        tExtension.setExtNo("extNo1");
        tExtension.setContent("{\"lendLocationLabel\":\"上海市\",\"exposeEquityProductClass\":\"COUPON\",\"exposeEquityToken\":\"TOKEN002\"}");
        List<TExtension> tExtensions = Arrays.asList(tExtension);

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setOnlyQueryLendLocation(true);
        req.setQueryExposeEquity(true);

        // Mock
        when(iExtendService.getTextension(anyList())).thenReturn(tExtensions);

        // When - 调用被测方法
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then - 验证结果
        assertEquals(1, orderInfoBos.size());
        assertEquals("上海市", orderInfoBos.get(0).getLendLocation());
        assertEquals("COUPON", orderInfoBos.get(0).getExposeEquityProductClass());
        assertEquals("TOKEN002", orderInfoBos.get(0).getExposeEquityToken());
        verify(iExtendService).getTextension(anyList());
    }

    /**
     * 测试 buildOrderWithExtensionFields - 当orderInfoBos为空时直接返回
     */
    @Test
    void testBuildOrderWithExtensionFields_EmptyOrderInfoBos_ShouldReturnDirectly() {
        // Given
        List<TLendApply> tLendApplies = new ArrayList<>();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>();
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setOnlyQueryLendLocation(true);

        // When
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then - 验证不会调用扩展服务
        verify(iExtendService, never()).getTextension(anyList());
    }

    /**
     * 测试 buildOrderWithExtensionFields - 当扩展信息为空时不抛异常
     */
    @Test
    void testBuildOrderWithExtensionFields_EmptyExtensions_ShouldNotThrowException() {
        // Given
        TLendApply tLendApply = new TLendApply();
        tLendApply.setOrderNo("ORDER001");
        tLendApply.setExtNo("extNo1");

        List<TLendApply> tLendApplies = Arrays.asList(tLendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Arrays.asList(orderInfoBo));

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setQueryExposeEquity(true);

        // Mock - 返回空扩展信息列表
        when(iExtendService.getTextension(anyList())).thenReturn(Collections.emptyList());

        // When & Then - 不应抛出异常
        assertDoesNotThrow(() ->
            lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req)
        );
    }

    /**
     * 测试 buildOrderWithExtensionFields - 处理多个订单
     */
    @Test
    void testBuildOrderWithExtensionFields_MultipleOrders_ShouldFillAllOrders() {
        // Given
        TLendApply tLendApply1 = new TLendApply();
        tLendApply1.setOrderNo("ORDER001");
        tLendApply1.setExtNo("extNo1");

        TLendApply tLendApply2 = new TLendApply();
        tLendApply2.setOrderNo("ORDER002");
        tLendApply2.setExtNo("extNo2");

        List<TLendApply> tLendApplies = Arrays.asList(tLendApply1, tLendApply2);

        OrderInfoBo orderInfoBo1 = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        OrderInfoBo orderInfoBo2 = OrderInfoBo.builder()
                .orderNo("ORDER002")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Arrays.asList(orderInfoBo1, orderInfoBo2));

        TExtension tExtension1 = new TExtension();
        tExtension1.setExtNo("extNo1");
        tExtension1.setContent("{\"exposeEquityProductClass\":\"TYPE1\",\"exposeEquityToken\":\"PROD1\"}");

        TExtension tExtension2 = new TExtension();
        tExtension2.setExtNo("extNo2");
        tExtension2.setContent("{\"exposeEquityProductClass\":\"TYPE2\",\"exposeEquityToken\":\"PROD2\"}");

        List<TExtension> tExtensions = Arrays.asList(tExtension1, tExtension2);

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setQueryExposeEquity(true);

        // Mock
        when(iExtendService.getTextension(anyList())).thenReturn(tExtensions);

        // When
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then
        assertEquals(2, orderInfoBos.size());
        assertEquals("TYPE1", orderInfoBos.get(0).getExposeEquityProductClass());
        assertEquals("PROD1", orderInfoBos.get(0).getExposeEquityToken());
        assertEquals("TYPE2", orderInfoBos.get(1).getExposeEquityProductClass());
        assertEquals("PROD2", orderInfoBos.get(1).getExposeEquityToken());
    }


    /**
     * 测试 queryOrderInfo 方法 - 当查询结果为空时返回 null
     */
    @Test
    void testQueryOrderInfo_WhenResultIsEmpty_ShouldReturnNull() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean())).thenReturn(Collections.emptyList());

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNull(result);
        verify(tidbLendApplyService).queryLendApply(any(TLendApplyExample.class), anyBoolean());
    }


    /**
     * 测试 queryOrderInfo 方法 - 处理降额借款
     */
    @Test
    void testQueryOrderInfo_ReduceLend_ShouldGetExtContent() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setFetchFundTag(false);

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setBizTypeTag(""); // 假设4表示降额借款
        lendApply.setExtNo("EXT001");
        lendApply.setStage((byte) 1);
        Map<String, Object> extContent = new HashMap<>();
        extContent.put("applyPrincipal", 5000);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(lendApply));
        when(iExtendService.getContent("EXT001")).thenReturn(JSON.toJSONString(extContent));

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getOrderInfoBos().size());

    }

    /**
     * 测试 queryOrderInfo 方法 - 轻资产订单状态同步
     */
    @Test
    void testQueryOrderInfo_LightAssetOrder_ShouldSyncStatus() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setFetchFundTag(false);

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setAccountType("LIGHT_ASSET"); // 假设这是轻资产类型
        lendApply.setApplyStatus("lent"); // 假设30表示已放款状态
        lendApply.setStage((byte) 1);

        // 将账户类型添加到LightUtils的账户类型集合中
        Set<String> lightAccountTypes = new HashSet<>();
        lightAccountTypes.add("LIGHT_ASSET");

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(lendApply));

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);

    }

    /**
     * 测试 queryOrderInfo 方法 - 过滤极限贷订单(JX开头)
     */
    @Test
    void testQueryOrderInfo_FilterJxOrder_ShouldExcludeJxOrder() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setFetchFundTag(false);

        TLendApply jxOrder = new TLendApply();
        jxOrder.setOrderNo("JX123456"); // 极限贷订单
        jxOrder.setUid("testUid");

        TLendApply normalOrder = new TLendApply();
        normalOrder.setOrderNo("NORMAL001");
        normalOrder.setUid("testUid");
        normalOrder.setStage((byte) 1);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(jxOrder, normalOrder));

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getOrderInfoBos().size());
        assertEquals("NORMAL001", result.getOrderInfoBos().get(0).getOrderNo());
    }

    /**
     * 测试 convertLendPurpose 方法 - 正常转换借款用途
     */
    @Test
    void testConvertLendPurpose_NormalCase_ShouldReturnChineseLabel() {
        // Given
        List<LendPurpose> lendPurposes = new ArrayList<>();
        LendPurpose purpose = new LendPurpose();
        purpose.setKey("1");
        purpose.setLabel("日常消费");
        lendPurposes.add(purpose);

        when(configs.getCashLoanProposes()).thenReturn(lendPurposes);

        // When
        String result = lendViewService.convertLendPurpose("1");

        // Then
        assertEquals("日常消费", result);
    }

    /**
     * 测试 convertLendPurpose 方法 - 空值处理
     */
    @Test
    void testConvertLendPurpose_EmptyValue_ShouldReturnOriginalValue() {
        // When
        String result = lendViewService.convertLendPurpose("");

        // Then
        assertEquals("", result);
    }

    /**
     * 测试 convertLendPurpose 方法 - 非枚举值处理
     */
    @Test
    void testConvertLendPurpose_NonEnumValue_ShouldReturnOriginalValue() {
        // Given
        List<LendPurpose> lendPurposes = new ArrayList<>();
        LendPurpose purpose = new LendPurpose();
        purpose.setKey("1");
        purpose.setLabel("日常消费");
        lendPurposes.add(purpose);

        when(configs.getCashLoanProposes()).thenReturn(lendPurposes);

        // When
        String result = lendViewService.convertLendPurpose("SPECIAL_FUND");

        // Then
        assertEquals("SPECIAL_FUND", result);
    }



    /**
     * 测试 queryOrderInfo 方法 - 正常流程测试
     */
    @Test
    void testQueryOrderInfo_NormalFlow_ShouldReturnCorrectResponse() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setUid("testUid");
        req.setOrderNos(Arrays.asList("ORDER001", "ORDER002"));
        req.setFetchFundTag(false);

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setUid("testUid");
        lendApply.setApplyStatus("lent");
        lendApply.setAccountType("NORMAL");
        lendApply.setStage((byte) 1);

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(lendApply));

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getOrderInfoBos().size());
        assertEquals("ORDER001", result.getOrderInfoBos().get(0).getOrderNo());
        verify(tidbLendApplyService).queryLendApply(any(TLendApplyExample.class), anyBoolean());
        verify(lightAssetProxyService).handleForLentStatus(anyList());
    }


    /**
     * 测试 queryOrderInfo 方法 - 获取资方信息
     */
    @Test
    void testQueryOrderInfo_FetchFundTagTrue_ShouldGetFundInfo() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setFetchFundTag(true);

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setExtNo("EXT001");
        lendApply.setStage((byte) 1);

        Map<String, Object> extContent = new HashMap<>();
        extContent.put(LendApplyExtFieldConstants.KEY_LEND_RECORD_BIZ_SERIAL, "BIZ_SERIAL_001");

        LendRecord lendRecord = new LendRecord();
        lendRecord.setFundTag("FUND_TAG_001");

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(lendApply));
        when(iExtendService.getContent("EXT001")).thenReturn(JSON.toJSONString(extContent));
        when(lendRecordService.getByBizSerial("BIZ_SERIAL_001", false)).thenReturn(lendRecord);

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getOrderInfoBos().size());
        assertEquals("FUND_TAG_001", result.getOrderInfoBos().get(0).getFundTag());
        verify(iExtendService).getContent("EXT001");
        verify(lendRecordService).getByBizSerial("BIZ_SERIAL_001", false);
    }

    // ============================== queryEquityOrderInfo 测试 ==============================

    /**
     * 测试 queryEquityOrderInfo - 正常流程
     */
    @Test
    void testQueryEquityOrderInfo_NormalCase_ShouldReturnEquityOrderInfo() {
        // Given
        String uid = "testUid";
        EquityOrderInfoReq req = new EquityOrderInfoReq();
        req.setUid(uid);

        // 构造hold单订单
        TLendApply lendApply = new TLendApply();
        lendApply.setUid(uid);
        lendApply.setBizSerial("BIZ001");
        lendApply.setLendAmount(10000);
        lendApply.setStage((byte) 12);
        lendApply.setLendCardId("123");
        lendApply.setLendFeeRate(new java.math.BigDecimal("15000"));
        lendApply.setCustomerIrr(new java.math.BigDecimal("24000"));
        lendApply.setAssetProductId("456");
        lendApply.setAssetBank("TEST_BANK");
        lendApply.setBizTypeTag(RepaymentEnum.ANY_REPAY.name());
        lendApply.setAccountType("NORMAL");
        lendApply.setApplyStatus(LendApplyStatus.equityHold.name());
        lendApply.setCouponId("789");
        lendApply.setApplyTime(new Date());

        // 构造试算响应
        LeLoanTrialResp trialResp = new LeLoanTrialResp();
        TrialStagePlanForTrialResp stagePlan = new TrialStagePlanForTrialResp();
        stagePlan.setStageNo(1);
        stagePlan.setTotalAmount(1000);
        stagePlan.setRepaymentDate(new Date());
        trialResp.setTrialStagePlanForTrialRespList(Arrays.asList(stagePlan));

        // 构造LendRecord
        LendRecord lendRecord = new LendRecord();
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setProductCd("PRODUCT_CD_001");
        lendApplyBo.setAccount(account);
        lendRecord.setLendSnapshot(JSON.toJSONString(lendApplyBo));

        // Mock
        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(lendRecordService.getByBizSerial("BIZ001", true)).thenReturn(lendRecord);
        when(safetyRpc.getCoupon("789")).thenReturn(new cn.caijiajia.lendengine.bo.Coupon());
        when(productConfigProvider.safetyAccountType("PRODUCT_CD_001")).thenReturn("NORMAL");
        when(loanCoreTrialService.trial(any())).thenReturn(trialResp);

        // When
        EquityOrderInfoResp result = lendViewService.queryEquityOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals("BIZ001", result.getBizSerial());
        assertEquals(10000, result.getLendAmount());
        assertEquals(12, result.getStage());
        assertEquals("123", result.getLendCardId());
        assertEquals(new java.math.BigDecimal("15000"), result.getLendFeeRate());
        assertEquals(new java.math.BigDecimal("24000"), result.getCustomerIrr());
        assertEquals("456", result.getAssetId());
        assertEquals("TEST_BANK", result.getAssetBank());
        assertEquals(RepaymentEnum.ANY_REPAY.name(), result.getRepayMethod());
        assertNotNull(result.getRepayPlan());
        assertEquals(Integer.valueOf(1000), result.getRepayPlan().getFirstRepayAmt());
    }

    /**
     * 测试 queryEquityOrderInfo - hold单不存在
     */
    @Test
    void testQueryEquityOrderInfo_NoHoldOrder_ShouldReturnNull() {
        // Given
        EquityOrderInfoReq req = new EquityOrderInfoReq();
        req.setUid("testUid");

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());

        // When
        EquityOrderInfoResp result = lendViewService.queryEquityOrderInfo(req);

        // Then
        assertNull(result);
        verify(lendApplyMapper).selectByExample(any(TLendApplyExample.class));
        verify(lendRecordService, never()).getByBizSerial(anyString(), anyBoolean());
    }

    /**
     * 测试 queryEquityOrderInfo - 试算失败返回null
     */
    @Test
    void testQueryEquityOrderInfo_TrialFailed_ShouldReturnNull() {
        // Given
        String uid = "testUid";
        EquityOrderInfoReq req = new EquityOrderInfoReq();
        req.setUid(uid);

        TLendApply lendApply = new TLendApply();
        lendApply.setUid(uid);
        lendApply.setBizSerial("BIZ001");
        lendApply.setApplyStatus(LendApplyStatus.equityHold.name());

        LendRecord lendRecord = new LendRecord();
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setProductCd("PRODUCT_CD_001");
        lendApplyBo.setAccount(account);
        lendRecord.setLendSnapshot(JSON.toJSONString(lendApplyBo));

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(lendRecordService.getByBizSerial("BIZ001", true)).thenReturn(lendRecord);
        when(safetyRpc.getCoupon(any())).thenReturn(new cn.caijiajia.lendengine.bo.Coupon());
        when(productConfigProvider.safetyAccountType(anyString())).thenReturn("NORMAL");
        when(loanCoreTrialService.trial(any())).thenReturn(null);

        // When
        EquityOrderInfoResp result = lendViewService.queryEquityOrderInfo(req);

        // Then
        assertNull(result);
    }

    /**
     * 测试 queryEquityOrderInfo - LendRecord不存在
     */
    @Test
    void testQueryEquityOrderInfo_NoLendRecord_ShouldReturnNull() {
        // Given
        String uid = "testUid";
        EquityOrderInfoReq req = new EquityOrderInfoReq();
        req.setUid(uid);

        TLendApply lendApply = new TLendApply();
        lendApply.setUid(uid);
        lendApply.setBizSerial("BIZ001");
        lendApply.setApplyStatus(LendApplyStatus.equityHold.name());

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(lendRecordService.getByBizSerial("BIZ001", true)).thenReturn(null);

        // When
        EquityOrderInfoResp result = lendViewService.queryEquityOrderInfo(req);

        // Then
        assertNull(result);
    }

    /**
     * 测试 queryEquityOrderInfo - 优惠券不可用场景
     */
    @Test
    void testQueryEquityOrderInfo_CouponNotAvailable_ShouldContinueWithoutCoupon() {
        // Given
        String uid = "testUid";
        EquityOrderInfoReq req = new EquityOrderInfoReq();
        req.setUid(uid);

        TLendApply lendApply = new TLendApply();
        lendApply.setUid(uid);
        lendApply.setBizSerial("BIZ001");
        lendApply.setCouponId("999");
        lendApply.setApplyStatus(LendApplyStatus.equityHold.name());
        lendApply.setLendAmount(10000);
        lendApply.setStage((byte) 12);
        lendApply.setAccountType("NORMAL");
        lendApply.setApplyTime(new Date());

        LendRecord lendRecord = new LendRecord();
        LendApplyBo lendApplyBo = new LendApplyBo();
        LendApplyBo.Account account = new LendApplyBo.Account();
        account.setProductCd("PRODUCT_CD_001");
        lendApplyBo.setAccount(account);
        lendRecord.setLendSnapshot(JSON.toJSONString(lendApplyBo));

        LeLoanTrialResp trialResp = new LeLoanTrialResp();

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(lendRecordService.getByBizSerial("BIZ001", true)).thenReturn(lendRecord);
        when(safetyRpc.getCoupon("999")).thenThrow(new RuntimeException("优惠券不可用"));
        when(productConfigProvider.safetyAccountType(anyString())).thenReturn("NORMAL");
        when(loanCoreTrialService.trial(any())).thenReturn(trialResp);

        // When
        EquityOrderInfoResp result = lendViewService.queryEquityOrderInfo(req);

        // Then
        assertNotNull(result);
        verify(loanCoreTrialService).trial(any());
    }

    // ============================== closeOrderStatusCheck 测试 ==============================

    /**
     * 测试 closeOrderStatusCheck - 无未完成订单,可注销
     */
    @Test
    void testCloseOrderStatusCheck_NoUnfinishedOrders_ShouldReturnCanClose() {
        // Given
        String uid = "testUid";

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());
        when(pendingLendRequestMapper.selectByExample(any()))
                .thenReturn(Collections.emptyList());

        // When
        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        // Then
        assertNotNull(result);
        assertTrue(result.getCanClose());
        assertTrue(result.getUnfinishedOrders().isEmpty());
    }

    /**
     * 测试 closeOrderStatusCheck - 存在未完成借款申请,不可注销
     */
    @Test
    void testCloseOrderStatusCheck_HasUnfinishedLendApply_ShouldReturnCannotClose() {
        // Given
        String uid = "testUid";

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setApplyStatus("commitWait");
        lendApply.setAssetProductId("123");
        lendApply.setLendAmount(10000);

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(pendingLendRequestMapper.selectByExample(any()))
                .thenReturn(Collections.emptyList());

        // When
        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        // Then
        assertNotNull(result);
        assertFalse(result.getCanClose());
        assertEquals(1, result.getUnfinishedOrders().size());
        assertEquals("ORDER001", result.getUnfinishedOrders().get(0).getOrderNo());
        assertEquals("123", result.getUnfinishedOrders().get(0).getAssetId());
        assertEquals(10000L, result.getUnfinishedOrders().get(0).getLendAmount());
    }

    /**
     * 测试 closeOrderStatusCheck - 存在未完成预借款流水,不可注销
     */
    @Test
    void testCloseOrderStatusCheck_HasUnfinishedPendingLend_ShouldReturnCannotClose() {
        // Given
        String uid = "testUid";

        PendingLendRequest pendingLend = new PendingLendRequest();
        pendingLend.setLendToken("PENDING001");
        pendingLend.setAssetId("456");
        pendingLend.setRequestedPrincipal(5000);
        pendingLend.setStatus("PROCESSING");
        pendingLend.setOrderNo("PENDING_ORDER_001");

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Collections.emptyList());
        when(pendingLendRequestMapper.selectByExample(any()))
                .thenReturn(Arrays.asList(pendingLend));

        // When
        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        // Then
        assertNotNull(result);
        assertFalse(result.getCanClose());
        assertEquals(1, result.getUnfinishedOrders().size());
        assertEquals("PENDING001", result.getUnfinishedOrders().get(0).getOrderNo());
        assertEquals("456", result.getUnfinishedOrders().get(0).getAssetId());
        assertEquals(5000L, result.getUnfinishedOrders().get(0).getLendAmount());
        assertEquals("PROCESSING", result.getUnfinishedOrders().get(0).getRefuseReason());
    }

    /**
     * 测试 closeOrderStatusCheck - 同时存在借款申请和预借款流水且去重
     */
    @Test
    void testCloseOrderStatusCheck_BothExistWithDeduplication_ShouldReturnCannotClose() {
        // Given
        String uid = "testUid";

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setApplyStatus("auditWait");
        lendApply.setAssetProductId("123");
        lendApply.setLendAmount(10000);

        // 预借款流水的订单号和借款申请的订单号相同，应被去重
        PendingLendRequest pendingLend1 = new PendingLendRequest();
        pendingLend1.setLendToken("PENDING001");
        pendingLend1.setOrderNo("ORDER001");
        pendingLend1.setAssetId("456");
        pendingLend1.setRequestedPrincipal(5000);
        pendingLend1.setStatus("PROCESSING");

        // 预借款流水的订单号不同，不会被去重
        PendingLendRequest pendingLend2 = new PendingLendRequest();
        pendingLend2.setLendToken("PENDING002");
        pendingLend2.setOrderNo("ORDER002");
        pendingLend2.setAssetId("789");
        pendingLend2.setRequestedPrincipal(8000);
        pendingLend2.setStatus("INIT");

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply));
        when(pendingLendRequestMapper.selectByExample(any()))
                .thenReturn(new ArrayList<>(Arrays.asList(pendingLend1, pendingLend2)));

        // When
        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        // Then
        assertNotNull(result);
        assertFalse(result.getCanClose());
        assertEquals(2, result.getUnfinishedOrders().size());

        // 验证去重：ORDER001应该只出现一次(来自lendApply)
        long order001Count = result.getUnfinishedOrders().stream()
                .filter(o -> "ORDER001".equals(o.getOrderNo()))
                .count();
        assertEquals(1, order001Count);

        // 验证ORDER002存在(来自pendingLend2)
        assertTrue(result.getUnfinishedOrders().stream()
                .anyMatch(o -> "PENDING002".equals(o.getOrderNo())));
    }

    /**
     * 测试 closeOrderStatusCheck - 多个未完成订单
     */
    @Test
    void testCloseOrderStatusCheck_MultipleUnfinishedOrders_ShouldReturnAllOrders() {
        // Given
        String uid = "testUid";

        TLendApply lendApply1 = new TLendApply();
        lendApply1.setOrderNo("ORDER001");
        lendApply1.setApplyStatus("approveWait");
        lendApply1.setAssetProductId("111");
        lendApply1.setLendAmount(10000);

        TLendApply lendApply2 = new TLendApply();
        lendApply2.setOrderNo("ORDER002");
        lendApply2.setApplyStatus("signWait");
        lendApply2.setAssetProductId("222");
        lendApply2.setLendAmount(20000);

        when(lendApplyMapper.selectByExample(any(TLendApplyExample.class)))
                .thenReturn(Arrays.asList(lendApply1, lendApply2));
        when(pendingLendRequestMapper.selectByExample(any()))
                .thenReturn(Collections.emptyList());

        // When
        OrderStatusCheckResp result = lendViewService.closeOrderStatusCheck(uid);

        // Then
        assertNotNull(result);
        assertFalse(result.getCanClose());
        assertEquals(2, result.getUnfinishedOrders().size());
    }

    // ============================== 边界场景和异常场景测试 ==============================

    /**
     * 测试 convertLendPurpose - null值处理
     */
    @Test
    void testConvertLendPurpose_NullValue_ShouldReturnNull() {
        // When
        String result = lendViewService.convertLendPurpose(null);

        // Then
        assertNull(result);
    }

    /**
     * 测试 buildOrderWithExtensionFields - 订单无extNo
     */
    @Test
    void testBuildOrderWithExtensionFields_OrderWithoutExtNo_ShouldSkipOrder() {
        // Given
        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setExtNo(null); // 无扩展编号

        List<TLendApply> tLendApplies = Arrays.asList(lendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Arrays.asList(orderInfoBo));

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setOnlyQueryLendLocation(true);

        // When
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then
        assertNull(orderInfoBos.get(0).getLendLocation());
        verify(iExtendService, never()).getTextension(anyList());
    }

    /**
     * 测试 buildOrderWithExtensionFields - 扩展信息content为空
     */
    @Test
    void testBuildOrderWithExtensionFields_ExtensionContentEmpty_ShouldNotFillFields() {
        // Given
        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setExtNo("extNo1");

        List<TLendApply> tLendApplies = Arrays.asList(lendApply);

        OrderInfoBo orderInfoBo = OrderInfoBo.builder()
                .orderNo("ORDER001")
                .build();
        List<OrderInfoBo> orderInfoBos = new ArrayList<>(Arrays.asList(orderInfoBo));

        TExtension tExtension = new TExtension();
        tExtension.setExtNo("extNo1");
        tExtension.setContent(""); // 空内容

        when(iExtendService.getTextension(anyList())).thenReturn(Arrays.asList(tExtension));

        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setOnlyQueryLendLocation(true);

        // When
        lendViewService.buildOrderWithExtensionFields(tLendApplies, orderInfoBos, req);

        // Then
        assertNull(orderInfoBos.get(0).getLendLocation());
    }

    /**
     * 测试 queryOrderInfo - 查询扩展字段标志同时开启
     */
    @Test
    void testQueryOrderInfo_WithExtensionFieldsFlags_ShouldCallBuildExtensionFields() {
        // Given
        QueryOrderInfoReq req = new QueryOrderInfoReq();
        req.setUid("testUid");
        req.setOnlyQueryLendLocation(true);
        req.setQueryExposeEquity(true);

        TLendApply lendApply = new TLendApply();
        lendApply.setOrderNo("ORDER001");
        lendApply.setStage((byte) 1);
        lendApply.setExtNo("EXT001");

        TExtension tExtension = new TExtension();
        tExtension.setExtNo("EXT001");
        tExtension.setContent("{\"lendLocationLabel\":\"北京市\",\"exposeEquityProductClass\":\"COUPON\"}");

        when(tidbLendApplyService.queryLendApply(any(TLendApplyExample.class), anyBoolean()))
                .thenReturn(Arrays.asList(lendApply));
        when(iExtendService.getTextension(anyList())).thenReturn(Arrays.asList(tExtension));

        // When
        QueryOrderInfoResp result = lendViewService.queryOrderInfo(req);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getOrderInfoBos().size());
        assertEquals("北京市", result.getOrderInfoBos().get(0).getLendLocation());
        assertEquals("COUPON", result.getOrderInfoBos().get(0).getExposeEquityProductClass());
        verify(iExtendService).getTextension(anyList());
    }


}
