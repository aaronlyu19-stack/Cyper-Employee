package cn.caijiajia.fundcore.bo.clearing;

import lombok.*;

import java.util.List;

/**
 * @author MJC
 * @create 2021/7/13
 * @desc 二清 还款计划变更上下文
 **/
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class ClearingPlanAmountItemContext extends ClearingContext {

    /**
     * 资方
     */
    private String bank;

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 不记录 快照
     */
    private boolean notSnapshot = false;

    /**
     * 期数集合
     */
    private List<Integer> stageNoList;


}
