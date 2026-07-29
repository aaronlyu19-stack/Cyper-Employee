package cn.caijiajia.lendengine.lendapply.service.route.selectbank;

import cn.caijiajia.lendengine.configuration.Configs;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.context.LendApplyBo;
import cn.caijiajia.lendengine.lendapply.bizflow.dto.input.LendApplyCommitInput;
import com.google.common.collect.Lists;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.Silent.class)
public class SelectBankHeavyAssetServiceTest {

    @Mock
    private Configs configs;

    @InjectMocks
    private SelectBankHeavyAssetService service;

    private static String calcExcludePollBankStr(List<LendApplyBo.BankRoute.RouteBankInfo> lendFailedBankList) {
        return SelectBankHeavyAssetService.calcExcludePollBankStr(lendFailedBankList);
    }

    private static List<LendApplyBo.BankRoute.RouteBankInfo> buildBankList0() {
        return null;
    }

    private static List<LendApplyBo.BankRoute.RouteBankInfo> buildBankListEmpty() {
        return Lists.newArrayList(
        );
    }

    private static List<LendApplyBo.BankRoute.RouteBankInfo> buildBankList1() {
        return Lists.newArrayList(
                buildBank("bank1", "assetId1")
        );
    }

    private static List<LendApplyBo.BankRoute.RouteBankInfo> buildBankList2() {
        return Lists.newArrayList(
                buildBank("bank1", "assetId1"),
                buildBank("bank2", "assetId2")
        );
    }

    private static List<LendApplyBo.BankRoute.RouteBankInfo> buildBankList3() {
        return Lists.newArrayList(
                buildBank("bank1", "assetId1"),
                buildBank("bank2", "assetId2"),
                buildBank("bank3", "assetId3")
        );
    }

    private static LendApplyBo.BankRoute.RouteBankInfo buildBank(String bank, String assetId) {
        LendApplyBo.BankRoute.RouteBankInfo bankInfo = new LendApplyBo.BankRoute.RouteBankInfo();
        bankInfo.setBank(bank);
        bankInfo.setAssetId(assetId);
        return bankInfo;
    }

    @Test
    public void testCalcExcludePollBankStr() {
        Assert.assertEquals("", calcExcludePollBankStr(buildBankList0()));
        Assert.assertEquals("", calcExcludePollBankStr(buildBankListEmpty()));
        Assert.assertEquals("bank1-assetId1", calcExcludePollBankStr(buildBankList1()));
        Assert.assertEquals("bank1-assetId1,bank2-assetId2", calcExcludePollBankStr(buildBankList2()));
        Assert.assertEquals("bank1-assetId1,bank2-assetId2,bank3-assetId3", calcExcludePollBankStr(buildBankList3()));
    }

    // ======================== REQ-34839 路由资金列表白名单 ========================

    /**
     * REQ-34839 TC01: calcAllowPollAssetIds 传入非空 routableFundList，
     * 应返回 routableFundList ∪ {ZYB}。
     */
    @Test
    public void testCalcAllowPollAssetIds_WithRoutableList_IncludesZyb() {
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");

        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        when(input.getRoutableFundList()).thenReturn(Arrays.asList("FUND_A", "FUND_B"));

        List<String> result = service.calcAllowPollAssetIds(input);

        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("FUND_A"));
        assertTrue(result.contains("FUND_B"));
        assertTrue(result.contains("ZYB"));
    }

    /**
     * REQ-34839 TC02: calcAllowPollAssetIds 传入空 routableFundList，
     * 应返回 null（降级，准入前置不做白名单过滤）。
     */
    @Test
    public void testCalcAllowPollAssetIds_EmptyRoutableList_ReturnsNull() {
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");

        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        when(input.getRoutableFundList()).thenReturn(null);

        List<String> result = service.calcAllowPollAssetIds(input);

        assertNull(result);
    }

    /**
     * REQ-34839 TC03: routableFundList 中已包含 ZYB 时不应重复添加。
     */
    @Test
    public void testCalcAllowPollAssetIds_ZybAlreadyInList_NoDuplicate() {
        when(configs.getRouteDefaultAssetId()).thenReturn("ZYB-ZYB");

        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        when(input.getRoutableFundList()).thenReturn(Arrays.asList("FUND_A", "ZYB"));

        List<String> result = service.calcAllowPollAssetIds(input);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("FUND_A"));
        assertTrue(result.contains("ZYB"));
    }

    /**
     * REQ-34839 TC04: configs.getRouteDefaultAssetId() 返回 null 时，
     * calcAllowPollAssetIds 只返回 routableFundList（不含 ZYB）。
     */
    @Test
    public void testCalcAllowPollAssetIds_NullRouteDefaultAssetId_OnlyRoutableList() {
        when(configs.getRouteDefaultAssetId()).thenReturn(null);

        LendApplyCommitInput input = mock(LendApplyCommitInput.class);
        when(input.getRoutableFundList()).thenReturn(Arrays.asList("FUND_A", "FUND_B"));

        List<String> result = service.calcAllowPollAssetIds(input);

        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains("FUND_A"));
        assertTrue(result.contains("FUND_B"));
    }
}
