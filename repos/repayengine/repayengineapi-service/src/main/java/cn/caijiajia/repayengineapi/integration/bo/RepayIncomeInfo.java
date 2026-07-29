package cn.caijiajia.repayengineapi.integration.bo;

import cn.caijiajia.repayengineapi.bo.DeductBill;
import cn.caijiajia.repayengineapi.bo.OrderItemBo;
import lombok.*;

import java.util.List;

/**
 * 入账对象
 * @description: 入账对象
 * @author: wuqingwu
 * @create: 2024/09/26 17:08
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RepayIncomeInfo {

    /**
     * 还款流水号
     */
    private String repayApplyNo;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 还款订单列表
     */
    private List<OrderItemBo> orderItemList;

    /**
     * 还款扣款单列表
     */
    private List<DeductBill> deductBillList;

}
