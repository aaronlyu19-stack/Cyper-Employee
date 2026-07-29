package cn.caijiajia.repayfront.service.impl.repayruleeval;

import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.configuration.Configs;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class EarlyRepayEvaluationImplTest {

    @InjectMocks
    private EarlyRepayEvaluationImpl earlyRepayEvaluation;

    @Mock
    private Configs configs;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        setupMockData();
    }

    private void setupMockData() {
        Map<String, List<String>> mockOrderEarlyRepayGrayAssetId = new HashMap<>();
        // 模拟 assetId 和以特定字符串开头的 uid 的映射
        mockOrderEarlyRepayGrayAssetId.put("asset123", Arrays.asList("user1", "user2"));
        mockOrderEarlyRepayGrayAssetId.put("asset456", Collections.singletonList("user3"));

        // 配置模拟行为
        when(configs.getFeecalculatorOrderEarlyRepayGrayAssetId()).thenReturn(mockOrderEarlyRepayGrayAssetId);
    }

    @Test
    public void testInGray_WithGrayAssetAndMatchingUid_ShouldReturnTrue() {
        // 测试资产ID在灰度列表中，且UID匹配的情况
        assertTrue(earlyRepayEvaluation.inGray(RepayWay.MANUAL_REPAY, "asset123", "user1"));
    }

    @Test
    public void testInGray_WithGrayAssetAndNonMatchingUid_ShouldReturnFalse() {
        // 测试资产ID在灰度列表中，但UID不匹配的情况
        assertFalse(earlyRepayEvaluation.inGray(RepayWay.MANUAL_REPAY, "asset123", "user999"));
    }

    @Test
    public void testInGray_WithNonGrayAsset_ShouldReturnFalse() {
        // 测试资产ID不在灰度列表中的情况
        assertFalse(earlyRepayEvaluation.inGray(RepayWay.MANUAL_REPAY, "asset999", "user1"));
    }

    @Test
    void testEvaluation() {
        // 创建一个RepayRuleBo对象，并设置一些初始值
        RepayRuleBo inputRepayRuleBo = RepayRuleBo.builder()
                .partialRepaymentEarlyRepay(true)
                .earlyRepay(true) // 设置为true，以检查函数是否能正确将其设置为false
                .expireRepay(true)
                .build();

        // 调用待测试的方法
        RepayRuleBo resultRepayRuleBo = earlyRepayEvaluation.evaluation(inputRepayRuleBo);

        // 验证结果对象的earlyRepay字段是否已经被设置为false
        assertFalse(resultRepayRuleBo.getEarlyRepay(), "The earlyRepay field should be set to false by the evaluation method.");

        // 其他字段应该保持不变
        assertEquals(inputRepayRuleBo.getPartialRepaymentEarlyRepay(), resultRepayRuleBo.getPartialRepaymentEarlyRepay(),
                "The partialRepaymentEarlyRepay field should remain unchanged.");
        assertEquals(inputRepayRuleBo.getExpireRepay(), resultRepayRuleBo.getExpireRepay(),
                "The expireRepay field should remain unchanged.");
    }

}
