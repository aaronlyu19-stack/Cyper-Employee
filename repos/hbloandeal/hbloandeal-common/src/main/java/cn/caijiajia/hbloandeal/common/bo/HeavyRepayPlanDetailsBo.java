package cn.caijiajia.hbloandeal.common.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author: 黄昊
 * @date: 2025/11/20 1:56 PM
 * @description: 重资产还款计划详情配置Bo
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HeavyRepayPlanDetailsBo {

    /**
     * 本金
     */
    private String principal;

    /**
     * 利息
     */
    private String fee;

    /**
     * 总息费 展示
     */
    private List<FeeDetails> totalFee;

    /**
     * 担保费
     */
    private String warrantyFee;

    /**
     * amc
     */
    private String amcFee;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class FeeDetails{
        /**
         * 费项描述
         */
        private String feeDescription;

        /**
         * 费项包含信息
         */
        private List<String> feeList;

    }

}
