package cn.caijiajia.feecalculator.common.v3.bizflow.bo;

import cn.caijiajia.feecalculator.common.v3.bo.RepayCoupon;
import cn.caijiajia.feecalculator.common.v3.bo.TrialDeductBo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * <pre>
 * sparkling策略输入
 * </pre>
 * Created by maxinyu on 2021-05-27.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RepayInputBo {

    /**
     * 试算单明细
     */
    private List<TrialDeductBo> trialDeducts;

    /**
     * 订单信息
     */
    private List<OrderInfoBo> orderList;

    /**
     * 优惠券
     */
    private RepayCoupon repayCoupon;

    /**
     * 还款日期
     */
    private Date repayDate;

    /**
     * 是否账单制
     */
    private Boolean isBill;

}
