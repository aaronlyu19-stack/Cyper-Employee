package cn.caijiajia.hbloandeal.service.costdetail;

import cn.caijiajia.hbloandeal.service.base.BaseMockTest;
import cn.caijiajia.lendengine.common.bo.RoutableFundBo;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * CostDetailLenderResolver 单元测试（REQ-34839）
 */
public class CostDetailLenderResolverTest extends BaseMockTest {

    private final CostDetailLenderResolver resolver = new CostDetailLenderResolver();

    private static RoutableFundBo asset(String bank, String assetId) {
        RoutableFundBo bo = new RoutableFundBo();
        bo.setBankCode(bank);
        bo.setAssetId(assetId);
        return bo;
    }

    @Test
    public void testResolveExposedLenders_limitByLenderCount_success() {
        List<RoutableFundBo> bigList = Arrays.asList(
                asset("BANK_A", "ASSET_001"),
                asset("BANK_B", "ASSET_002"),
                asset("BANK_C", "ASSET_003"),
                asset("BANK_D", "ASSET_004"));

        List<RoutableFundBo> result = resolver.resolveExposedLenders(bigList, 2);

        assertEquals(2, result.size());
        assertEquals("BANK_A", result.get(0).getBankCode());
        assertEquals("ASSET_001", result.get(0).getAssetId());
        assertEquals("BANK_B", result.get(1).getBankCode());
    }

    @Test
    public void testResolveExposedLenders_lenderCountExceedsList_returnAll() {
        List<RoutableFundBo> bigList = Arrays.asList(
                asset("BANK_A", "ASSET_001"),
                asset("BANK_B", "ASSET_002"));

        List<RoutableFundBo> result = resolver.resolveExposedLenders(bigList, 5);
        assertEquals(2, result.size());
    }

    @Test
    public void testResolveExposedLenders_emptyInputs_returnsEmpty() {
        assertTrue(resolver.resolveExposedLenders(null, 3).isEmpty());
        assertTrue(resolver.resolveExposedLenders(Collections.emptyList(), 3).isEmpty());
    }

    @Test
    public void testResolveExposedLenders_deduplicateByBank_preservesFirstAssetId() {
        // 同一 bank (BANK_A) 出现在两个 assetId 下，去重后保留首次出现的
        List<RoutableFundBo> bigList = Arrays.asList(
                asset("BANK_A", "ASSET_001"),
                asset("BANK_B", "ASSET_002"),
                asset("BANK_A", "ASSET_003"),  // 重复 bank
                asset("BANK_C", "ASSET_004"));

        List<RoutableFundBo> result = resolver.resolveExposedLenders(bigList, 10);

        assertEquals(3, result.size());
        assertEquals("BANK_A", result.get(0).getBankCode());
        assertEquals("ASSET_001", result.get(0).getAssetId());  // 保留首次出现的 assetId
        assertEquals("BANK_B", result.get(1).getBankCode());
        assertEquals("BANK_C", result.get(2).getBankCode());
    }

    @Test
    public void testResolveExposedLenders_loadsFromMockData_success() {
        List<RoutableFundBo> bigList = toList("mockData/costdetail/strategySortedAssetList.json", RoutableFundBo.class);

        List<RoutableFundBo> result = resolver.resolveExposedLenders(bigList, 3);

        assertEquals(3, result.size());
        assertEquals("BANK_A", result.get(0).getBankCode());
        assertEquals("BANK_B", result.get(1).getBankCode());
        assertEquals("BANK_C", result.get(2).getBankCode());
    }
}
