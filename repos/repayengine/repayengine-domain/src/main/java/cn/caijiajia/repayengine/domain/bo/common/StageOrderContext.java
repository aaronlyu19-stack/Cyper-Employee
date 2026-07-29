package cn.caijiajia.repayengine.domain.bo.common;

import cn.caijiajia.feecalculator.common.constant.EarlySettleTypeEnum;
import com.google.common.collect.Lists;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 仅存储订单维度上下文信息，用于还款流程中使用
 * 注意：不可存储客户账还款计划中可以获取到的信息
 *
 * @author liMingLiang
 * @date 2021/1/4
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StageOrderContext {

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 订单是否是提前结清
     * 注：当前仅账期制有效，复用时需重新评估
     */
    private EarlySettleTypeEnum earlySettleType;

    /**
     * 分期上下文列表
     */
    private List<StagePlanContext> stagePlanContextList;

    public List<StagePlanContext> fetchStagePlanContextList() {
        if (stagePlanContextList == null) {
            stagePlanContextList = Lists.newArrayList();
        }
        return stagePlanContextList;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StagePlanContext {

        /**
         * 分期号
         */
        private String stagePlanNo;

        /**
         * 期次
         */
        private Integer stageNo;

        /**
         * 是否已理赔/代偿/回购
         */
        private Boolean claimed;

        /**
         * 是否已资方结清
         */
        private Boolean fundPayOff;

        /**
         * 是否全额结清
         */
        private Boolean planAllPayOff;
    }
}
