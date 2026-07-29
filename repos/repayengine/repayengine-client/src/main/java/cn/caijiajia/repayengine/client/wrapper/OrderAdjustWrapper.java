package cn.caijiajia.repayengine.client.wrapper;

import cn.caijiajia.feecalculator.common.constant.DirectionEnum;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import lombok.*;

import java.util.List;

/**
 * @desc：订单调账分装类
 * @date：2019-09-05 10:17
 * @author：lujie
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderAdjustWrapper {

    /**
     * 调账流水号
     */
    private String orderAdjustNo;

    /**
     * 订单号
     */
    private String stageOrderNo;
    /**
     * 分期号
     */
    private String stagePlanNo;

    /**
     * 当前分期下的科目成份调整明细
     */
    private List<AdjustComponent> acctAdjustDetailList;

    @Getter
    @Setter
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdjustComponent {
        /**
         * 调整方向
         */
        private DirectionEnum direction;

        /**
         * 挑选科目成份
         */
        private ComponentsEnum components;

        /**
         * 调整金额-单位分
         */
        private Integer adjustAmount;
    }
}
