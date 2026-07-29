package cn.caijiajia.hbloandeal.common.bo;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

/**
 * 分区确认弹窗配置 BO 单测（REQ-35108）
 * <p>
 * 覆盖灰度开关判定与息费明示表 contractType 识别（含 null / 空列表 / 命中 / 未命中 / 多类型）。
 *
 * @author huanghao
 * @date 2026/07/14
 */
public class CostDetailSeparateConfigTest {

    @Test
    public void isGrayEnabledShouldBeTrueOnlyWhenGrayIsOne() {
        Assert.assertTrue(CostDetailSeparateConfig.builder().gray(1).build().isGrayEnabled());
        Assert.assertFalse(CostDetailSeparateConfig.builder().gray(0).build().isGrayEnabled());
        Assert.assertFalse(new CostDetailSeparateConfig().isGrayEnabled());
    }

    @Test
    public void isCostDetailContractShouldMatchAnyConfiguredType() {
        CostDetailSeparateConfig config = CostDetailSeparateConfig.builder()
                .gray(1)
                .costDetailContractTypes(Arrays.asList("COST_DETAIL", "COST_DETAIL_V2"))
                .build();
        // 命中列表任一
        Assert.assertTrue(config.isCostDetailContract("COST_DETAIL"));
        Assert.assertTrue(config.isCostDetailContract("COST_DETAIL_V2"));
        // 未命中
        Assert.assertFalse(config.isCostDetailContract("LOAN"));
        // contractType 为 null
        Assert.assertFalse(config.isCostDetailContract(null));
    }

    @Test
    public void isCostDetailContractShouldBeFalseWhenTypesNullOrEmpty() {
        // 未配置 contractType 列表
        Assert.assertFalse(new CostDetailSeparateConfig().isCostDetailContract("COST_DETAIL"));
        // 空列表
        Assert.assertFalse(CostDetailSeparateConfig.builder()
                .costDetailContractTypes(Collections.emptyList()).build()
                .isCostDetailContract("COST_DETAIL"));
    }
}
