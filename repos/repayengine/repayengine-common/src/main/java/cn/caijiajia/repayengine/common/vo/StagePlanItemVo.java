package cn.caijiajia.repayengine.common.vo;

import lombok.*;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/05/13 16:20
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class StagePlanItemVo {
    /**
     * 分期编号
     */
    private String stagePlanNo;
    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 金额
     */
    private Integer amount;
}
