package cn.caijiajia.lendengine.service.lend.v3.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.lendengine.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.LendRouteContextV3;
import cn.caijiajia.lendengine.common.bo.LendRouteV3Bo;
import cn.caijiajia.lendengine.common.constant.BizTypeTagCode;
import cn.caijiajia.lendengine.common.constant.LEFunSwitchCode;
import cn.caijiajia.lendengine.common.constant.LendRouteWayEnum;
import cn.caijiajia.lendengine.common.util.LEGraySwitchUtil;
import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.constant.LendTypeCode;
import cn.caijiajia.lendengine.lendapply.service.threadlocalcache.LendBizCacheProxyService;
import cn.caijiajia.lendengine.lendcommonservice.configuration.LcConfigs;
import cn.caijiajia.lendengine.lendcommonservice.service.common.LendSourceService;
import cn.caijiajia.lendengine.producer.LendEngineTrackingProducer;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import cn.caijiajia.lendengine.service.lend.v3.BizFlowTestUtil;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteInputKeyV3Service;
import cn.caijiajia.lendengine.service.lend.v3.LendRouteV3FunctionService;
import org.apache.commons.collections.CollectionUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.collections.Sets;

import java.util.*;

import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_ADMISSION_LIST;
import static cn.caijiajia.lendengine.common.constant.BizFlowConstants.FACTS_ASSET_ID;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class PreFundAdV3ServiceTest extends BaseMockTest {

    @Mock
    protected Configs configs;
    @Mock
    private LcConfigs lcConfigs;
    @InjectMocks
    private PreFundAdV3Service preFundAdV3Service;
    @Mock
    private LendBizCacheProxyService lendBizCacheProxyService;
    @Mock
    private LendRouteInputKeyV3Service lendRouteInputKeyV3Service;
    @Mock
    private LendRouteV3FunctionService lendRouteV3FunctionService;
    @Mock
    private FundConfigService fundConfigService;
    @Mock
    private LendEngineTrackingProducer trackingProducer;
    @Mock
    private LendSourceService lendSourceService;

    @Before
    public void init() {
        MockitoAnnotations.initMocks(this);

        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        Map<String, Integer> unitMap = new HashMap<>();
        unitMap.put("int", 10000);
        when(configs.getLendAmountUnitMap()).thenReturn(unitMap);
        when(fundConfigService.getLendConfig(anyString())).thenReturn(null);
        when(lendRouteV3FunctionService.queryProductCdByBizType(any())).thenReturn(Arrays.asList("CASH", "CASH_ANY_REPAY", "CASH_FREE_REPAY"));
    }

    @Test
    public void testDoProcessAction() {
        System.out.println(preFundAdV3Service.getBizNodeName());
        ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
        LendRouteContextV3 context = processContext.getRequestParam();
        context.getFundInfoV3().getProcessAfterTc().addAll(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN", "JDJR-JDJR_ZSPH"));
        // 1. 未使用优惠券
        when(lendRouteInputKeyV3Service.getUseCouponType(any())).thenReturn(null);
        ProcessResult processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));

        // 2. 使用优惠券
        when(lendRouteInputKeyV3Service.getUseCouponType(any())).thenReturn("INTEREST");
        processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));
        // 3. 预借款
        context.getLendRouteBoV3().setLendType(LendTypeCode.PRELOAN.name());
        processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));
        // 4. 轮询(不支持)
        context.getLendRouteBoV3().setLendType(LendTypeCode.LOAN.name());
        context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);
        ProcessContext<LendRouteContextV3> finalProcessContext = processContext;
        LendRouteContextV3 finalContext = context;
        assertThrows(RuntimeException.class, () -> preFundAdV3Service.doProcessAction(finalProcessContext, finalContext));
        // 5. 轮询(支持)
        Map<String, LendRule> lendRuleMap = new HashMap<>();
        LendRule rule = BizFlowTestUtil.getRule();
        rule.setSupportPolling(true);
        lendRuleMap.put("HTBANK-HTBANK", rule);
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));
        // 6. 熔断
        context.getFundInfoV3().getFuseMap().put("HTBANK-HTBANK", true);
        context.getFundInfoV3().getFuseMap().put("FOCUS_LOAN-FOCUS_LOAN", true);
        context.getFundInfoV3().getFuseMap().put("JDJR-JDJR_ZSPH", false);
        processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST)));
        // 7. 极速借款
        lendRuleMap = new HashMap<>();
        processContext = BizFlowTestUtil.getProcessContext();
        context = processContext.getRequestParam();
        context.getLendRouteBoV3().setBizTypeTagCodeSet(Sets.newSet(BizTypeTagCode.QUICK_LEND_V4));
        rule = BizFlowTestUtil.getRule();
        // 设置需要开户
        rule.setSpecialProductFlow("[\"noRequest\",\"openAcct\"]");
        lendRuleMap.put("HTBANK-HTBANK", rule);
        rule = BizFlowTestUtil.getRule();
        lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
        lendRuleMap.put("JDJR-JDJR_ZSPH", rule);
        context.getFundInfoV3().getProcessAfterTc().addAll(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN", "JDJR-JDJR_ZSPH"));
        when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(),
                any())).thenReturn(lendRuleMap);
        processResult = preFundAdV3Service.doProcessAction(processContext, context);
        assert (processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS) &&
                CollectionUtils.isNotEmpty((Collection) processContext.getFacts().get(FACTS_ADMISSION_LIST))
                && ((Collection<?>) processContext.getFacts().get(FACTS_ADMISSION_LIST)).size() == 2);
    }

    /**
     * TC01: supportChannels 包含 lendSource，应返回 true
     */
    @Test
    public void testCheckSupportChannel_SourceInList_ReturnsTrue() {
        // 构造上下文
        LendRouteContextV3 context = mock(LendRouteContextV3.class);
        LendRouteV3Bo bo = mock(LendRouteV3Bo.class);
        when(context.getLendRouteBoV3()).thenReturn(bo);
        when(bo.getLendSource()).thenReturn("APP");

        // 构造支持渠道列表
        List<String> supportChannels = Arrays.asList("APP", "H5");

        // 执行测试
        boolean result = preFundAdV3Service.checkSupportChannel(context, supportChannels);

        // 验证结果
        assertTrue(result);
    }

    /**
     * TC02: supportChannels 不包含 lendSource，开关关闭，应返回 false
     */
    @Test
    public void testCheckSupportChannel_SourceNotInList_SwitchOff_ReturnsFalse() {
        // 构造上下文
        LendRouteContextV3 context = mock(LendRouteContextV3.class);
        LendRouteV3Bo bo = mock(LendRouteV3Bo.class);
        when(context.getLendRouteBoV3()).thenReturn(bo);
        when(bo.getLendSource()).thenReturn("UNKNOWN");

        // 构造支持渠道列表
        List<String> supportChannels = Arrays.asList("APP", "H5");

        // 模拟开关关闭
        when(lcConfigs.getLendSupportChannelSwitch()).thenReturn(0);

        // 执行测试
        boolean result = preFundAdV3Service.checkSupportChannel(context, supportChannels);

        // 验证结果
        assertFalse(result);
    }

    /**
     * TC03: supportChannels 不包含 lendSource，开关打开，别名匹配成功，应返回 true
     */
    @Test
    public void testCheckSupportChannel_SourceNotInList_SwitchOn_AliasMatch_ReturnsTrue() {
        // 构造上下文
        LendRouteContextV3 context = mock(LendRouteContextV3.class);
        LendRouteV3Bo bo = mock(LendRouteV3Bo.class);
        when(context.getLendRouteBoV3()).thenReturn(bo);
        when(bo.getLendSource()).thenReturn("APP_ALIAS");

        // 构造支持渠道列表
        List<String> supportChannels = Arrays.asList("H5", "APP");

        // 模拟开关打开
        when(lcConfigs.getLendSupportChannelSwitch()).thenReturn(1);

        // Mock 静态方法

        try (MockedStatic<LendSourceService> mockedStatic = mockStatic(LendSourceService.class)) {
            mockedStatic.when(() -> LendSourceService.getChannel("APP")).thenReturn("APP_CHANNEL");
            mockedStatic.when(() -> LendSourceService.getChannel("APP_ALIAS")).thenReturn("APP_CHANNEL");
            mockedStatic.when(() -> LendSourceService.getChannel("H5")).thenReturn("H5_CHANNEL");
            // 执行测试
            boolean result = preFundAdV3Service.checkSupportChannel(context, supportChannels);

            // 验证结果
            assertTrue(result);
        }

    }

    /**
     * REQ-34839 TC01: POLL + 白名单灰度开启，非白名单资金包应从准入列表中排除。
     * <p>
     * 白名单 = ["FOCUS_LOAN"]，processAfterTc = ["HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN"]。
     * 预期：仅 FOCUS_LOAN 通过 → admissionList size=1。
     */
    @Test
    public void testDoProcessAction_PollWhitelistGrayOn_ExcludesNonWhitelisted() {
        try (MockedStatic<LEGraySwitchUtil> lgUtil = mockStatic(LEGraySwitchUtil.class)) {
            // 开启轮询白名单灰度
            lgUtil.when(() -> LEGraySwitchUtil.isSwitchOn(
                    eq(LEFunSwitchCode.ROUTABLE_FUND_WHITELIST_GRAY), anyString(), any()
            )).thenReturn(true);

            ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
            LendRouteContextV3 context = processContext.getRequestParam();
            context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);
            context.getFundInfoV3().getProcessAfterTc().addAll(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN"));

            // 设置 assetId→bankAssetId 映射，用于 resolveAssetIdByBankAssetId()
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("HTBANK", "HTBANK-HTBANK");
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("FOCUS_LOAN", "FOCUS_LOAN-FOCUS_LOAN");

            // 白名单只包含 FOCUS_LOAN
            context.getLendRouteBoV3().setAllowPollAssetIds(Collections.singletonList("FOCUS_LOAN"));

            // 设置支持轮询的规则
            Map<String, LendRule> lendRuleMap = new HashMap<>();
            LendRule rule = BizFlowTestUtil.getRule();
            rule.setSupportPolling(true);
            lendRuleMap.put("HTBANK-HTBANK", rule);
            lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
            when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any())).thenReturn(lendRuleMap);

            ProcessResult processResult = preFundAdV3Service.doProcessAction(processContext, context);

            assertTrue(processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
            Collection<?> admissionList = (Collection<?>) processContext.getFacts().get(FACTS_ADMISSION_LIST);
            assertTrue(CollectionUtils.isNotEmpty(admissionList));
            assertEquals(1, admissionList.size());

            // 验证保留的是白名单内资金包
            Map<String, Object> first = (Map<String, Object>) admissionList.iterator().next();
            assertEquals("FOCUS_LOAN-FOCUS_LOAN", first.get(FACTS_ASSET_ID));
        }
    }

    /**
     * REQ-34839 TC02: POLL + 白名单灰度关闭（未命中灰度），应不过滤，所有资金包通过。
     */
    @Test
    public void testDoProcessAction_PollWhitelistGrayOff_AllPassThrough() {
        try (MockedStatic<LEGraySwitchUtil> lgUtil = mockStatic(LEGraySwitchUtil.class)) {
            // 关闭轮询白名单灰度
            lgUtil.when(() -> LEGraySwitchUtil.isSwitchOn(
                    eq(LEFunSwitchCode.ROUTABLE_FUND_WHITELIST_GRAY), anyString(), any()
            )).thenReturn(false);

            ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
            LendRouteContextV3 context = processContext.getRequestParam();
            context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);
            context.getFundInfoV3().getProcessAfterTc().addAll(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN"));

            // 设置 assetId→bankAssetId 映射
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("HTBANK", "HTBANK-HTBANK");
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("FOCUS_LOAN", "FOCUS_LOAN-FOCUS_LOAN");

            // 设置白名单（灰度关闭应不生效）
            context.getLendRouteBoV3().setAllowPollAssetIds(Collections.singletonList("FOCUS_LOAN"));

            // 设置支持轮询的规则
            Map<String, LendRule> lendRuleMap = new HashMap<>();
            LendRule rule = BizFlowTestUtil.getRule();
            rule.setSupportPolling(true);
            lendRuleMap.put("HTBANK-HTBANK", rule);
            lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
            when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any())).thenReturn(lendRuleMap);

            ProcessResult processResult = preFundAdV3Service.doProcessAction(processContext, context);

            assertTrue(processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
            Collection<?> admissionList = (Collection<?>) processContext.getFacts().get(FACTS_ADMISSION_LIST);
            assertTrue(CollectionUtils.isNotEmpty(admissionList));
            // 灰度关闭，不过滤，2个都通过
            assertEquals(2, admissionList.size());
        }
    }

    /**
     * REQ-34839 TC03: POLL + 白名单灰度开启 + allowPollAssetIds 为空，
     * 应降级不过滤（行为同现状），所有资金包通过。
     */
    @Test
    public void testDoProcessAction_PollWhitelistGrayOn_NoAllowPollAssetIds_AllPass() {
        try (MockedStatic<LEGraySwitchUtil> lgUtil = mockStatic(LEGraySwitchUtil.class)) {
            // 开启轮询白名单灰度
            lgUtil.when(() -> LEGraySwitchUtil.isSwitchOn(
                    eq(LEFunSwitchCode.ROUTABLE_FUND_WHITELIST_GRAY), anyString(), any()
            )).thenReturn(true);

            ProcessContext<LendRouteContextV3> processContext = BizFlowTestUtil.getProcessContext();
            LendRouteContextV3 context = processContext.getRequestParam();
            context.getLendRouteBoV3().setLendRouteWay(LendRouteWayEnum.POLL);
            context.getFundInfoV3().getProcessAfterTc().addAll(Arrays.asList("HTBANK-HTBANK", "FOCUS_LOAN-FOCUS_LOAN"));

            // 设置 assetId→bankAssetId 映射
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("HTBANK", "HTBANK-HTBANK");
            context.getFundInfoV3().getAssetIdWithBankAssetIdDict().put("FOCUS_LOAN", "FOCUS_LOAN-FOCUS_LOAN");

            // 不设 allowPollAssetIds（保持 null）→ 降级，不过滤
            context.getLendRouteBoV3().setAllowPollAssetIds(null);

            // 设置支持轮询的规则
            Map<String, LendRule> lendRuleMap = new HashMap<>();
            LendRule rule = BizFlowTestUtil.getRule();
            rule.setSupportPolling(true);
            lendRuleMap.put("HTBANK-HTBANK", rule);
            lendRuleMap.put("FOCUS_LOAN-FOCUS_LOAN", rule);
            when(lendBizCacheProxyService.safetyLendRuleFromFundConfig(any(), any())).thenReturn(lendRuleMap);

            ProcessResult processResult = preFundAdV3Service.doProcessAction(processContext, context);

            assertTrue(processResult.getProcessExecStatus().equals(BizFlowStatus.SUCCESS));
            Collection<?> admissionList = (Collection<?>) processContext.getFacts().get(FACTS_ADMISSION_LIST);
            assertTrue(CollectionUtils.isNotEmpty(admissionList));
            // allowPollAssetIds=null → 降级，2个都通过
            assertEquals(2, admissionList.size());
        }
    }
}