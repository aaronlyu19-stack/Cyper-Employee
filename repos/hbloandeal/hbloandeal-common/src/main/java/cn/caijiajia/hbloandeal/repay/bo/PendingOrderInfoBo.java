package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author hh～～
 * @BelongsPackage: cn.caijiajia.hbloandeal.repay.bo
 * @BelongsProject: hbloandeal-parent
 * @Description：对该类的描述（该类的功能）
 * @date 2024-02-19 11:30
 * @Version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PendingOrderInfoBo {

    /**
     * 订单所属月份 202401
     */
    private String billMonth;

    /**
     * 待还金额
     */
    private Integer pendingRepayAmt;

    /**
     * 是否逾期
     */
    private Boolean overdueOrder;

}
