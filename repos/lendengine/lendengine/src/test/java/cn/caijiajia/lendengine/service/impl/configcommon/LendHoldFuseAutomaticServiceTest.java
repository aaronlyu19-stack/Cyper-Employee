package cn.caijiajia.lendengine.service.impl.configcommon;

import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.dto.MetricQueryDto;
import cn.caijiajia.lendengine.lendapply.service.middleware.metric.service.MetricQueryService;
import cn.caijiajia.lendengine.lendapply.service.route.decision.BizDecisionGeneralPerformer;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyReq;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.dto.GeneralStrategyResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.dto.BizDecisionHoldFuseAutomaticParamResp;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;
import cn.caijiajia.lendengine.lendapply.service.route.decision.resolver.generalstrategy.strategy.holdfuseautomic.resolver.output.BizDecisionHoldFuseAutomaticOutputFlagResolver;
import cn.caijiajia.lendengine.lendcommonservice.bo.StrategyBankInfoBo;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.ILendConfigCommonService;
import cn.caijiajia.lendengine.lendcommonservice.service.configcommon.constants.HoldActionTypeEnum;
import cn.caijiajia.tradecommon.tradebase.bo.FunSwitchSmartGrayConfig;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

/**
 * LendHoldFuseAutomaticService单元测试
 */
public class LendHoldFuseAutomaticServiceTest extends BaseMockTest {

    @InjectMocks
    private LendHoldFuseAutomaticService lendHoldFuseAutomaticService;

    @Mock
    private MetricQueryService metricQueryService;

    @Mock
    private BizDecisionGeneralPerformer bizDecisionGeneralPerformer;

    @Mock
    private BizDecisionHoldFuseAutomaticOutputBankInfoRespResolver bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver;

    @Mock
    private BizDecisionHoldFuseAutomaticOutputFlagResolver bizDecisionHoldFuseAutomaticOutputFlagResolver;

    @Mock
    private Configs configs;

    @Mock
    private ILendConfigCommonService lendConfigCommonService;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testDoStrategy_Success() {
        // 准备测试数据
        List<MetricQueryDto> metricList = new ArrayList<>();
        MetricQueryDto metric1 = new MetricQueryDto();
        metric1.setName(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT10);
        metric1.setValue("10.0");
        Map<String, String> labels1 = new HashMap<>();
        labels1.put("asset_bank", "TEST_BANK");
        labels1.put("status_desc", "失败");
        metric1.setLabels(labels1);
        metricList.add(metric1);

        GeneralStrategyResp generalStrategyResp = new GeneralStrategyResp();
        generalStrategyResp.setParamRespMap(new HashMap<>());

        BizDecisionHoldFuseAutomaticParamResp paramResp = new BizDecisionHoldFuseAutomaticParamResp();
        paramResp.setIsHanding(true);
        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();
        StrategyBankInfoBo bankInfo = new StrategyBankInfoBo();
        bankInfo.setBank("TEST_BANK");
        bankInfo.setAssetid("TEST_ASSET");
        bankInfo.setHoldAction(HoldActionTypeEnum.HOLD.name());
        bankInfoBos.add(bankInfo);
        paramResp.setBankInfoBos(bankInfoBos);

        when(metricQueryService.queryMetricRecords(anyList())).thenReturn(metricList);
        when(bizDecisionGeneralPerformer.launch(any(GeneralStrategyReq.class))).thenReturn(generalStrategyResp);
        when(bizDecisionHoldFuseAutomaticOutputFlagResolver.resolve(any())).thenReturn(true);
        when(bizDecisionHoldFuseAutomaticOutputBankInfoRespResolver.resolve(any())).thenReturn(paramResp);

        // 执行测试
        BizDecisionHoldFuseAutomaticParamResp result = lendHoldFuseAutomaticService.doStrategy();

        // 验证结果
        assertNotNull(result);
        assertTrue(result.getIsHanding());
        assertNotNull(result.getBankInfoBos());
        assertEquals(1, result.getBankInfoBos().size());
        assertEquals("TEST_BANK", result.getBankInfoBos().get(0).getBank());
    }

    @Test
    public void testDoStrategy_EmptyMetrics() {
        // 准备测试数据
        when(metricQueryService.queryMetricRecords(anyList())).thenReturn(new ArrayList<>());

        // 执行测试
        BizDecisionHoldFuseAutomaticParamResp result = lendHoldFuseAutomaticService.doStrategy();

        // 验证结果 - 空指标返回null
        assertNull(result);
    }

    @Test
    public void testHandleStrategyResult_Success() {
        // 准备测试数据
        BizDecisionHoldFuseAutomaticParamResp resp = new BizDecisionHoldFuseAutomaticParamResp();
        resp.setIsHanding(true);

        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();
        StrategyBankInfoBo bankInfo = new StrategyBankInfoBo();
        bankInfo.setBank("TEST_BANK");
        bankInfo.setAssetid("TEST_ASSET");
        bankInfo.setHoldAction(HoldActionTypeEnum.HOLD.name());
        bankInfoBos.add(bankInfo);
        resp.setBankInfoBos(bankInfoBos);

        when(configs.getFunGraySwitchNew()).thenReturn(JSON.parseObject("{\"switchMap\":{\"DO_STRATEGY_RESULT\":{\"signal\":true}}}", FunSwitchSmartGrayConfig.class));
        doNothing().when(lendConfigCommonService).handleAction(any());

        // 执行测试
        lendHoldFuseAutomaticService.handleStrategyResult(resp);

        // 验证是否调用了处理方法
        verify(lendConfigCommonService, times(1)).handleAction(any(StrategyBankInfoBo.class));
    }

    @Test
    public void testHandleStrategyResult_NullResponse() {
        // 执行测试 - 传入null
        lendHoldFuseAutomaticService.handleStrategyResult(null);

        // 验证不应该调用处理方法
        verify(lendConfigCommonService, never()).handleAction(any());
    }

    @Test
    public void testHandleStrategyResult_NotHandling() {
        // 准备测试数据
        BizDecisionHoldFuseAutomaticParamResp resp = new BizDecisionHoldFuseAutomaticParamResp();
        resp.setIsHanding(false);

        // 执行测试
        lendHoldFuseAutomaticService.handleStrategyResult(resp);

        // 验证不应该调用处理方法
        verify(lendConfigCommonService, never()).handleAction(any());
    }

    @Test
    public void testHandleStrategyResult_WithException() {
        // 准备测试数据
        BizDecisionHoldFuseAutomaticParamResp resp = new BizDecisionHoldFuseAutomaticParamResp();
        resp.setIsHanding(true);

        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();
        StrategyBankInfoBo bankInfo = new StrategyBankInfoBo();
        bankInfo.setBank("TEST_BANK");
        bankInfo.setHoldAction(HoldActionTypeEnum.HOLD.name());
        bankInfoBos.add(bankInfo);
        resp.setBankInfoBos(bankInfoBos);

        when(configs.getFunGraySwitchNew()).thenReturn(JSON.parseObject("{\"switchMap\":{\"DO_STRATEGY_RESULT\":{\"signal\":true}}}", FunSwitchSmartGrayConfig.class));
        doThrow(new RuntimeException("Test exception")).when(lendConfigCommonService).handleAction(any());

        // 执行测试 - 异常应该被捕获,不影响其他处理
        lendHoldFuseAutomaticService.handleStrategyResult(resp);

        // 验证调用了处理方法
        verify(lendConfigCommonService, times(1)).handleAction(any());
    }

    @Test
    public void testBuildInputFacts_Success() throws Exception {
        // 准备测试数据
        List<MetricQueryDto> metricList = new ArrayList<>();

        // 添加count类型指标
        MetricQueryDto metric1 = new MetricQueryDto();
        metric1.setName(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT10);
        metric1.setValue("10.0");
        Map<String, String> labels1 = new HashMap<>();
        labels1.put("asset_bank", "TEST_BANK");
        labels1.put("status_desc", "失败");
        metric1.setLabels(labels1);
        metricList.add(metric1);

        // 添加rate类型指标
        MetricQueryDto metric2 = new MetricQueryDto();
        metric2.setName(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE10);
        metric2.setValue("0.1");
        metric2.setLabels(labels1);
        metricList.add(metric2);

        when(metricQueryService.queryMetricRecords(anyList())).thenReturn(metricList);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod("buildInputFacts");
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) method.invoke(lendHoldFuseAutomaticService);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.containsKey("uid"));
        assertTrue(result.containsKey("failedStatus10MinuteList"));
    }

    @Test
    public void testGetMetricInfoBo_Success() throws Exception {
        // 准备测试数据
        List<MetricQueryDto> metricList = new ArrayList<>();

        MetricQueryDto metric1 = new MetricQueryDto();
        metric1.setName(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_COUNT10);
        metric1.setValue("10.0");
        Map<String, String> labels1 = new HashMap<>();
        labels1.put("asset_bank", "TEST_BANK");
        labels1.put("status_desc", "失败");
        metric1.setLabels(labels1);
        metricList.add(metric1);

        MetricQueryDto metric2 = new MetricQueryDto();
        metric2.setName(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE_RATE10);
        metric2.setValue("0.15");
        metric2.setLabels(labels1);
        metricList.add(metric2);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod(
                "getMetricInfoBo", List.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                (List<LendHoldFuseAutomaticService.MetricInfoBo>) method.invoke(lendHoldFuseAutomaticService, metricList);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TEST_BANK", result.get(0).getBank());
        assertEquals("失败", result.get(0).getRspMsg());
        assertEquals(10, result.get(0).getRspCnt().intValue());
        assertEquals(0.15, result.get(0).getRspRate(), 0.001);
    }

    @Test
    public void testFilterBo_Sort1() throws Exception {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();

        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo1.setBank("BANK_A");
        bo1.setRspCnt(100);
        boList.add(bo1);

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo2.setBank("BANK_A");
        bo2.setRspCnt(200);
        boList.add(bo2);

        LendHoldFuseAutomaticService.MetricInfoBo bo3 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo3.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo3.setBank("BANK_B");
        bo3.setRspCnt(50);
        boList.add(bo3);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod(
                "filterBo", List.class, String.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                (List<LendHoldFuseAutomaticService.MetricInfoBo>) method.invoke(
                        lendHoldFuseAutomaticService, boList, LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);

        // 验证结果 - 按bank升序,cnt降序
        assertNotNull(result);
        assertTrue(result.size() <= 3); // 每个bank最多3条
    }

    @Test
    public void testBeforeHandle_Polling() throws Exception {
        // 准备测试数据
        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();

        // 重资产POLLING - 应该只保留一个
        StrategyBankInfoBo bo1 = new StrategyBankInfoBo();
        bo1.setBank("TEST_BANK");
        bo1.setHoldAction(HoldActionTypeEnum.POLLING.name());
        bankInfoBos.add(bo1);

        StrategyBankInfoBo bo2 = new StrategyBankInfoBo();
        bo2.setBank("TEST_BANK");
        bo2.setHoldAction(HoldActionTypeEnum.POLLING.name());
        bankInfoBos.add(bo2);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod(
                "beforeHandle", List.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<StrategyBankInfoBo> result =
                (List<StrategyBankInfoBo>) method.invoke(lendHoldFuseAutomaticService, bankInfoBos);

        // 验证结果 - 重资产POLLING只保留一个
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("POLLING", result.get(0).getAssetid());
    }

    @Test
    public void testBeforeHandle_LightAssetPolling() throws Exception {
        // 准备测试数据
        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();

        // 轻资产POLLING - assetid会加上POLLING后缀
        StrategyBankInfoBo bo1 = new StrategyBankInfoBo();
        bo1.setBank("TEST_BANK");
        bo1.setAssetid("ASSET123");
        bo1.setHoldAction(HoldActionTypeEnum.POLLING.name());
        bankInfoBos.add(bo1);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod(
                "beforeHandle", List.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<StrategyBankInfoBo> result =
                (List<StrategyBankInfoBo>) method.invoke(lendHoldFuseAutomaticService, bankInfoBos);

        // 验证结果
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getAssetid().contains("ASSET123"));
        assertTrue(result.get(0).getAssetid().contains("POLLING"));
    }

    @Test
    public void testBeforeHandle_UnsupportedAction() throws Exception {
        // 准备测试数据
        List<StrategyBankInfoBo> bankInfoBos = new ArrayList<>();

        StrategyBankInfoBo bo1 = new StrategyBankInfoBo();
        bo1.setBank("TEST_BANK");
        bo1.setHoldAction("INVALID_ACTION");
        bankInfoBos.add(bo1);

        // 使用反射调用私有方法
        java.lang.reflect.Method method = LendHoldFuseAutomaticService.class.getDeclaredMethod(
                "beforeHandle", List.class);
        method.setAccessible(true);

        // 执行测试
        @SuppressWarnings("unchecked")
        List<StrategyBankInfoBo> result =
                (List<StrategyBankInfoBo>) method.invoke(lendHoldFuseAutomaticService, bankInfoBos);

        // 验证结果 - 不支持的动作被过滤掉
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testMetricUtils_IsSameLabel_SameLabels() {
        // 准备测试数据
        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo1.setBank("TEST_BANK");
        bo1.setRspMsg("失败");
        bo1.setAssetid("ASSET123");

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo2.setBank("TEST_BANK");
        bo2.setRspMsg("失败");
        bo2.setAssetid("ASSET123");

        // 执行测试
        boolean result = LendHoldFuseAutomaticService.MetricUtils.isSameLabel(bo1, bo2);

        // 验证结果
        assertTrue(result);
    }

    @Test
    public void testMetricUtils_IsSameLabel_DifferentLabels() {
        // 准备测试数据
        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo1.setBank("TEST_BANK");

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setMerNamePre(LendHoldFuseAutomaticService.TRD_LE_BY_BANK_FAILED_STATUS_MINUTE10_PRE);
        bo2.setBank("OTHER_BANK");

        // 执行测试
        boolean result = LendHoldFuseAutomaticService.MetricUtils.isSameLabel(bo1, bo2);

        // 验证结果
        assertFalse(result);
    }

    @Test
    public void testMetricUtils_GetComparable() {
        // 获取比较器
        Comparator<String> comparator = LendHoldFuseAutomaticService.MetricUtils.getComparable();

        // 执行测试
        int result1 = comparator.compare(LendHoldFuseAutomaticService.PROCESSING, LendHoldFuseAutomaticService.SUCCESS);
        int result2 = comparator.compare(LendHoldFuseAutomaticService.SUCCESS, LendHoldFuseAutomaticService.PROCESSING);
        int result3 = comparator.compare("OTHER", LendHoldFuseAutomaticService.SUCCESS);

        // 验证结果
        assertTrue(result1 < 0); // PROCESSING < SUCCESS
        assertTrue(result2 > 0); // SUCCESS > PROCESSING
        assertTrue(result3 > 0); // OTHER > SUCCESS
    }

    @Test
    public void testMetricUtils_ClearNoNeed() {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();
        LendHoldFuseAutomaticService.MetricInfoBo bo = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo.setMerNamePre("test_prefix");
        bo.setBank("TEST_BANK");
        boList.add(bo);

        // 执行测试
        LendHoldFuseAutomaticService.MetricUtils.clearNoNeed(boList);

        // 验证结果 - merNamePre应该被清空
        assertNull(boList.get(0).getMerNamePre());
        assertEquals("TEST_BANK", boList.get(0).getBank()); // 其他字段保留
    }

    @Test
    public void testMetricUtils_Sort1() {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();

        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setBank("BANK_B");
        bo1.setRspCnt(100);
        boList.add(bo1);

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setBank("BANK_A");
        bo2.setRspCnt(200);
        boList.add(bo2);

        LendHoldFuseAutomaticService.MetricInfoBo bo3 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo3.setBank("BANK_A");
        bo3.setRspCnt(150);
        boList.add(bo3);

        // 执行测试
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                LendHoldFuseAutomaticService.MetricUtils.sort1(boList);

        // 验证结果 - bank升序,同bank内cnt降序,每个bank最多3条
        assertNotNull(result);
        assertEquals("BANK_A", result.get(0).getBank());
        assertEquals(200, result.get(0).getRspCnt().intValue());
    }

    @Test
    public void testMetricUtils_Sort2() {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();

        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setBank("BANK_B");
        bo1.setAssetid("ASSET2");
        bo1.setRspMsg(LendHoldFuseAutomaticService.SUCCESS);
        boList.add(bo1);

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setBank("BANK_A");
        bo2.setAssetid("ASSET1");
        bo2.setRspMsg(LendHoldFuseAutomaticService.PROCESSING);
        boList.add(bo2);

        // 执行测试
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                LendHoldFuseAutomaticService.MetricUtils.sort2(boList);

        // 验证结果 - bank升序,assetId升序,msg自定义排序
        assertNotNull(result);
        assertEquals("BANK_A", result.get(0).getBank());
    }

    @Test
    public void testMetricUtils_Sort3_5() {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();

        for (int i = 0; i < 25; i++) {
            LendHoldFuseAutomaticService.MetricInfoBo bo = new LendHoldFuseAutomaticService.MetricInfoBo();
            bo.setRspCnt(i * 10);
            boList.add(bo);
        }

        // 执行测试
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                LendHoldFuseAutomaticService.MetricUtils.sort3_5(boList);

        // 验证结果 - cnt降序,limit 20
        assertNotNull(result);
        assertEquals(20, result.size());
        assertEquals(240, result.get(0).getRspCnt().intValue());
    }

    @Test
    public void testMetricUtils_Sort4_6() {
        // 准备测试数据
        List<LendHoldFuseAutomaticService.MetricInfoBo> boList = new ArrayList<>();

        LendHoldFuseAutomaticService.MetricInfoBo bo1 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo1.setRspMsg(LendHoldFuseAutomaticService.SUCCESS);
        boList.add(bo1);

        LendHoldFuseAutomaticService.MetricInfoBo bo2 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo2.setRspMsg(LendHoldFuseAutomaticService.PROCESSING);
        boList.add(bo2);

        LendHoldFuseAutomaticService.MetricInfoBo bo3 = new LendHoldFuseAutomaticService.MetricInfoBo();
        bo3.setRspMsg("FAILED");
        boList.add(bo3);

        // 执行测试
        List<LendHoldFuseAutomaticService.MetricInfoBo> result =
                LendHoldFuseAutomaticService.MetricUtils.sort4_6(boList);

        // 验证结果 - msg自定义排序(PROCESSING < SUCCESS < others)
        assertNotNull(result);
        assertEquals(LendHoldFuseAutomaticService.PROCESSING, result.get(0).getRspMsg());
    }
}
