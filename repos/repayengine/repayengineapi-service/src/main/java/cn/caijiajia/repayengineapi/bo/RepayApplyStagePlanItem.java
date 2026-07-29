package cn.caijiajia.repayengineapi.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单信息
 * @description:
 * @author: wuqingwu
 * @create: 2024/09/25 16:01
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayApplyStagePlanItem {
    /**
     * 分期编号
     */
    private String stagePlanNo;

    /**
     * 期数
     */
    private Integer stageNo;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 金额
     */
    private Integer amount;

}
