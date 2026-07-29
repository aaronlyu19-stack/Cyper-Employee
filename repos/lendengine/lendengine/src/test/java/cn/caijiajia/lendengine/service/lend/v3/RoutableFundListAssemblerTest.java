package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.basic.PartnerBasicConfigModule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.lend.FundBasicConfigModule;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import cn.caijiajia.lendengine.common.constant.FundGuaranteeModel;
import cn.caijiajia.lendengine.common.constant.FundLendModeEnum;
import cn.caijiajia.lendengine.rpcservice.fundconfig.FundConfigService;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link RoutableFundListAssembler} 单元测试（REQ-34839 息费明细改造）。
 *
 * <p>覆盖支持路由的资金列表（大列表）合成规则：并集、按 assetId 去重、当前资金包置首、去 ZYB、
 * inSortableFundList/priority 标记、降级空输入。
 *
 * @author 付晓飞
 * @date 2026-06-03
 */
public class RoutableFundListAssemblerTest {

    private static final String ZYB_ROUTE_DEFAULT = "ZYB-ZYB";

    private RoutableFundListAssembler assembler;
    private Map<String, String> assetIdWithBankDict;

    @Before
    public void setUp() {
        assembler = new RoutableFundListAssembler();
        assetIdWithBankDict = new HashMap<>();
        assetIdWithBankDict.put("a1", "BANK_A");
        assetIdWithBankDict.put("a2", "BANK_A");
        assetIdWithBankDict.put("b1", "BANK_B");
        assetIdWithBankDict.put("c1", "BANK_C");
        assetIdWithBankDict.put("ZYB", "ZYB");
    }

    private List<String> assetIds(List<RoutableFundBo> list) {
        return list.stream().map(RoutableFundBo::getAssetId).collect(Collectors.toList());
    }

    @Test
    public void testAssemble_currentFirst_unionAndDedupeAndInSortableFundList() {
        List<String> sortableFundList = Arrays.asList("a1", "b1");
        List<String> noPositionFundList = Arrays.asList("c1", "b1"); // b1 与可排序资金列表重复
        List<RoutableFundBo> result = assembler.assemble(sortableFundList, noPositionFundList, "b1", assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        // 当前资金包 b1 置首，去重后顺序：b1, a1, c1
        Assert.assertEquals(Arrays.asList("b1", "a1", "c1"), assetIds(result));
        // priority 连续从 0
        Assert.assertEquals(Integer.valueOf(0), result.get(0).getPriority());
        Assert.assertEquals(Integer.valueOf(1), result.get(1).getPriority());
        Assert.assertEquals(Integer.valueOf(2), result.get(2).getPriority());
        // inSortableFundList 标记：b1/a1 在可排序资金列表，c1 仅在暂无头寸资金列表
        Assert.assertTrue(result.get(0).getInSortableFundList()); // b1
        Assert.assertTrue(result.get(1).getInSortableFundList()); // a1
        Assert.assertFalse(result.get(2).getInSortableFundList()); // c1
        // bankCode 解析
        Assert.assertEquals("BANK_B", result.get(0).getBankCode());
    }

    @Test
    public void testAssemble_removeZyb_byBankDict() {
        List<String> sortableFundList = Arrays.asList("a1", "ZYB");
        List<String> noPositionFundList = Collections.singletonList("c1");
        List<RoutableFundBo> result = assembler.assemble(sortableFundList, noPositionFundList, "a1", assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        // ZYB 被剔除，不进入支持路由的资金列表
        Assert.assertEquals(Arrays.asList("a1", "c1"), assetIds(result));
        Assert.assertFalse(assetIds(result).contains("ZYB"));
    }

    @Test
    public void testAssemble_currentAssetNotInLists_stillFirst() {
        List<String> sortableFundList = Arrays.asList("a1", "b1");
        List<String> noPositionFundList = Collections.singletonList("c1");
        // 当前资金包 a2 不在可排序资金列表/暂无头寸资金列表 中，仍置首
        List<RoutableFundBo> result = assembler.assemble(sortableFundList, noPositionFundList, "a2", assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        Assert.assertEquals("a2", result.get(0).getAssetId());
        Assert.assertFalse(result.get(0).getInSortableFundList());
        Assert.assertEquals(Arrays.asList("a2", "a1", "b1", "c1"), assetIds(result));
    }

    @Test
    public void testAssemble_noPositionOnly() {
        List<RoutableFundBo> result = assembler.assemble(
                Collections.emptyList(), Arrays.asList("c1", "b1"), null, assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        Assert.assertEquals(Arrays.asList("c1", "b1"), assetIds(result));
        Assert.assertFalse(result.get(0).getInSortableFundList());
        Assert.assertFalse(result.get(1).getInSortableFundList());
    }

    @Test
    public void testAssemble_allEmpty_returnEmpty() {
        List<RoutableFundBo> result = assembler.assemble(
                Collections.emptyList(), Collections.emptyList(), null, assetIdWithBankDict, ZYB_ROUTE_DEFAULT);
        Assert.assertTrue(result.isEmpty());
    }

    @Test
    public void testAssemble_nullZybConfig_noRemoval() {
        List<String> sortableFundList = Arrays.asList("a1", "ZYB");
        List<RoutableFundBo> result = assembler.assemble(sortableFundList, null, "a1", assetIdWithBankDict, null);
        // ZYB 配置为空时不剔除
        Assert.assertTrue(assetIds(result).contains("ZYB"));
    }

    @Test
    public void testAssemble_dedupeKeepsFirstOccurrenceOrder() {
        // a1 同时出现在 current、可排序资金列表，去重后只保留一条且在首位
        List<String> sortableFundList = Arrays.asList("a1", "b1", "a1");
        List<RoutableFundBo> result = assembler.assemble(sortableFundList, null, "a1", assetIdWithBankDict, ZYB_ROUTE_DEFAULT);
        Assert.assertEquals(Arrays.asList("a1", "b1"), assetIds(result));
    }

    /**
     * 按资金包ID填充 feeRate（资方利率）与 fundGuaranteeMode（担保模式）：
     * a1 命中利率+有担保 → INDEPENDENT；c1 无利率配置+无担保 → feeRate 为 null、UNSECURED。
     */
    @Test
    public void testAssemble_populateFeeRateAndGuaranteeMode() {
        FundConfigService fundConfigService = Mockito.mock(FundConfigService.class);

        // a1：资方利率 0.18 + 有担保 → INDEPENDENT
        FundConfigLendConfig a1Lend = new FundConfigLendConfig()
                .setFundBasicConfigModule(new FundBasicConfigModule().setRate(new BigDecimal("0.18")));
        Mockito.when(fundConfigService.getLendConfig("BANK_A", "a1")).thenReturn(a1Lend);
        Mockito.when(fundConfigService.getBasicConfig("BANK_A", "a1"))
                .thenReturn(new FundConfigBasicConfig().setPartnerBasicConfigModule(new PartnerBasicConfigModule().setGuarantee(Boolean.TRUE)));

        // c1：无利率配置（feeRate 为 null）+ 无担保 → UNSECURED
        Mockito.when(fundConfigService.getBasicConfig("BANK_C", "c1"))
                .thenReturn(new FundConfigBasicConfig().setPartnerBasicConfigModule(new PartnerBasicConfigModule().setGuarantee(Boolean.FALSE)));

        ReflectionTestUtils.setField(assembler, "fundConfigService", fundConfigService);

        List<RoutableFundBo> result = assembler.assemble(
                Collections.singletonList("a1"), Collections.singletonList("c1"), "a1", assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        RoutableFundBo a1 = result.stream().filter(x -> "a1".equals(x.getAssetId())).findFirst().orElseThrow(AssertionError::new);
        Assert.assertEquals(0, new BigDecimal("0.18").compareTo(a1.getFeeRate()));
        Assert.assertEquals(FundGuaranteeModel.INDEPENDENT.name(), a1.getFundGuaranteeMode());

        RoutableFundBo c1 = result.stream().filter(x -> "c1".equals(x.getAssetId())).findFirst().orElseThrow(AssertionError::new);
        Assert.assertNull(c1.getFeeRate());
        Assert.assertEquals(FundGuaranteeModel.UNSECURED.name(), c1.getFundGuaranteeMode());
    }

    /**
     * fundLendMode 命中断直连联保（CUT_LINE_MODE_UNION）→ 担保模式为 UNION（联合担保），直接判定不回读资方基础配置。
     */
    @Test
    public void testAssemble_unionGuaranteeMode_byFundLendMode() {
        FundConfigService fundConfigService = Mockito.mock(FundConfigService.class);
        // 资方放款模式为断直连联保（CUT_LINE_MODE_UNION）→ 担保模式应为 UNION
        Mockito.when(fundConfigService.buildDefaultFundLendMode("BANK_A", "a1"))
                .thenReturn(FundLendModeEnum.CUT_LINE_MODE_UNION.name());
        ReflectionTestUtils.setField(assembler, "fundConfigService", fundConfigService);

        List<RoutableFundBo> result = assembler.assemble(
                Collections.singletonList("a1"), Collections.emptyList(), "a1",
                assetIdWithBankDict, ZYB_ROUTE_DEFAULT);

        RoutableFundBo a1 = result.stream().filter(x -> "a1".equals(x.getAssetId())).findFirst().orElseThrow(AssertionError::new);
        // 资方放款模式直接输出到 BO
        Assert.assertEquals(FundLendModeEnum.CUT_LINE_MODE_UNION.name(), a1.getFundLendMode());
        Assert.assertEquals(FundGuaranteeModel.UNION.name(), a1.getFundGuaranteeMode());
        // UNION 直接由 fundLendMode 判定，不应回读资方基础配置
        Mockito.verify(fundConfigService, Mockito.never()).getBasicConfig(Mockito.anyString(), Mockito.anyString());
    }
}
