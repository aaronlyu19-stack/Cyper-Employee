package cn.caijiajia.repayengineapi.bo;

import lombok.*;

import java.util.List;

/**
 * 订单
 * @description: 订单
 * @author: wuqingwu
 * @create: 2024/10/15 16:58
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderItemBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 分期信息
     */
    private List<PlanItemBo> planItemBoList;
}
