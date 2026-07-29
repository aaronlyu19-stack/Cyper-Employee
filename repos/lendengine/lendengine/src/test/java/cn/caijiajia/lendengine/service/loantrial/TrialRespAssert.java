package cn.caijiajia.lendengine.service.loantrial;

import cn.caijiajia.lendengine.service.loantrial.dto.resp.LeLoanTrialResp;
import cn.caijiajia.lendengine.service.loantrial.dto.resp.TrialStagePlanForTrialResp;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 试算响应断言工具类
 *
 * 提供可复用的断言方法，避免测试代码重复（DRY原则）
 *
 * @author Claude Code
 */
public class TrialRespAssert {

    private TrialRespAssert() {
        // 工具类，防止实例化
    }

    /**
     * 验证试算响应的基本有效性
     *
     * @param resp           试算响应
     * @param expectedStages 预期期数
     */
    public static void assertTrialRespValid(LeLoanTrialResp resp, int expectedStages) {
        assertThat(resp).as("试算响应不能为null").isNotNull();
        assertThat(resp.getProductCd()).as("产品编码不能为空").isNotNull();
        assertThat(resp.getTotalStage()).as("总期数").isEqualTo(expectedStages);
        assertThat(resp.getPrincipal()).as("本金必须大于0").isGreaterThan(0);
        assertThat(resp.getTrialStagePlanForTrialRespList())
            .as("分期计划不能为空")
            .isNotNull()
            .hasSize(expectedStages);
    }

    /**
     * 验证分期计划的期数是否连续
     *
     * @param plans 分期计划列表
     */
    public static void assertStageNoSequential(List<TrialStagePlanForTrialResp> plans) {
        assertThat(plans).as("分期计划不能为空").isNotEmpty();

        for (int i = 0; i < plans.size(); i++) {
            assertThat(plans.get(i).getStageNo())
                .as("第%d期的期数应为%d", i, i + 1)
                .isEqualTo(i + 1);
        }
    }

    /**
     * 验证总金额 = 本金 + 利息 + 担保费 + 额外费用 - 折扣金额
     *
     * @param resp 试算响应
     */
    public static void assertTotalAmountConsistency(LeLoanTrialResp resp) {
        assertThat(resp).as("试算响应不能为null").isNotNull();

        int expectedTotal = resp.getPrincipal()
            + (resp.getTotalInterest() != null ? resp.getTotalInterest() : 0)
            + (resp.getTotalWarrantyFee() != null ? resp.getTotalWarrantyFee() : 0)
            + (resp.getTotalExtraFee() != null ? resp.getTotalExtraFee() : 0)
            - (resp.getDiscountAmount() != null ? resp.getDiscountAmount() : 0);

        assertThat(resp.getTotalAmount())
            .as("总金额 = 本金(%d) + 利息(%d) + 担保费(%d) + 额外费用(%d) - 折扣(%d)",
                resp.getPrincipal(),
                resp.getTotalInterest(),
                resp.getTotalWarrantyFee(),
                resp.getTotalExtraFee(),
                resp.getDiscountAmount())
            .isEqualTo(expectedTotal);
    }

    /**
     * 验证各期总金额之和等于总应还金额
     *
     * @param resp 试算响应
     */
    public static void assertStageTotalAmountSum(LeLoanTrialResp resp) {
        assertThat(resp).as("试算响应不能为null").isNotNull();
        assertThat(resp.getTrialStagePlanForTrialRespList()).as("分期计划不能为空").isNotEmpty();

        int sumOfStages = resp.getTrialStagePlanForTrialRespList().stream()
            .mapToInt(TrialStagePlanForTrialResp::getTotalAmount)
            .sum();

        assertThat(resp.getTotalAmount())
            .as("总应还金额应等于各期总金额之和")
            .isEqualTo(sumOfStages);
    }

    /**
     * 验证各期本金之和等于总本金
     *
     * @param resp 试算响应
     */
    public static void assertPrincipalSum(LeLoanTrialResp resp) {
        assertThat(resp).as("试算响应不能为null").isNotNull();
        assertThat(resp.getTrialStagePlanForTrialRespList()).as("分期计划不能为空").isNotEmpty();

        int sumOfPrincipal = resp.getTrialStagePlanForTrialRespList().stream()
            .mapToInt(TrialStagePlanForTrialResp::getPrincipal)
            .sum();

        assertThat(resp.getPrincipal())
            .as("总本金应等于各期本金之和")
            .isEqualTo(sumOfPrincipal);
    }

    /**
     * 验证还款日期是否递增
     *
     * @param plans 分期计划列表
     */
    public static void assertRepaymentDateIncreasing(List<TrialStagePlanForTrialResp> plans) {
        assertThat(plans).as("分期计划不能为空").isNotEmpty();

        for (int i = 1; i < plans.size(); i++) {
            assertThat(plans.get(i).getRepaymentDate())
                .as("第%d期的还款日期应晚于第%d期", i + 1, i)
                .isAfter(plans.get(i - 1).getRepaymentDate());
        }
    }

    /**
     * 验证额外费用试算结果的费用更新
     *
     * @param original 原始试算结果
     * @param result   额外费用试算结果
     */
    public static void assertExtraFeeTrialUpdate(LeLoanTrialResp original, LeLoanTrialResp result) {
        assertThat(original).as("原始试算结果不能为null").isNotNull();
        assertThat(result).as("额外费用试算结果不能为null").isNotNull();

        // 验证期数不变
        assertThat(result.getTotalStage())
            .as("期数应保持不变")
            .isEqualTo(original.getTotalStage());

        // 验证本金不变
        assertThat(result.getPrincipal())
            .as("本金应保持不变")
            .isEqualTo(original.getPrincipal());

        // 验证分期计划数量一致
        assertThat(result.getTrialStagePlanForTrialRespList())
            .as("分期计划数量应一致")
            .hasSameSizeAs(original.getTrialStagePlanForTrialRespList());
    }

    /**
     * 验证每期的金额字段非负
     *
     * @param plans 分期计划列表
     */
    public static void assertAmountsNonNegative(List<TrialStagePlanForTrialResp> plans) {
        assertThat(plans).as("分期计划不能为空").isNotEmpty();

        for (int i = 0; i < plans.size(); i++) {
            TrialStagePlanForTrialResp plan = plans.get(i);
            int stageNo = i + 1;

            assertThat(plan.getPrincipal())
                .as("第%d期本金不能为负", stageNo)
                .isGreaterThanOrEqualTo(0);

            assertThat(plan.getInterest())
                .as("第%d期利息不能为负", stageNo)
                .isGreaterThanOrEqualTo(0);

            if (plan.getWarrantyFee() != null) {
                assertThat(plan.getWarrantyFee())
                    .as("第%d期担保费不能为负", stageNo)
                    .isGreaterThanOrEqualTo(0);
            }

            assertThat(plan.getTotalAmount())
                .as("第%d期总金额不能为负", stageNo)
                .isGreaterThanOrEqualTo(0);
        }
    }

    /**
     * 完整验证试算响应（综合断言）
     *
     * @param resp           试算响应
     * @param expectedStages 预期期数
     */
    public static void assertCompleteTrialResp(LeLoanTrialResp resp, int expectedStages) {
        // 基本有效性
        assertTrialRespValid(resp, expectedStages);

        // 期数连续性
        assertStageNoSequential(resp.getTrialStagePlanForTrialRespList());

        // 金额一致性
        assertPrincipalSum(resp);

        // 金额非负
        assertAmountsNonNegative(resp.getTrialStagePlanForTrialRespList());

        // 还款日期递增
        assertRepaymentDateIncreasing(resp.getTrialStagePlanForTrialRespList());
    }
}
