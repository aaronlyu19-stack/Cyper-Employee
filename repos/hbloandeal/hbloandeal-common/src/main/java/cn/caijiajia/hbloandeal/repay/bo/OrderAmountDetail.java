package cn.caijiajia.hbloandeal.repay.bo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 功能描述： 订单金额详情
 *
 * @author liuhao
 * @email liuhao@lattebank.com
 * @date 2021/7/20 8:17 下午
 */

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderAmountDetail {

    private String uid;

    /**
     * 成功扣款金额
     */
    private Integer successAmount;

    /**
     * 本次还款减免金额
     */
    private Integer reduceAmount;
    /**
     * 本次还款返现金额
     */
    private Integer rebateAmount;
}
