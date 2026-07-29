package cn.caijiajia.repayengine.service.repayapply;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author shehong
 * @date 2018/11/27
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
     * 分期号
     */
    private short stageNo;

    /**
     * 订单号
     */
    private String stageOrderNo;

    /**
     * 金额
     */
    private Integer amount;

}
