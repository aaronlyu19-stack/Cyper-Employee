package cn.caijiajia.accountingoperation.bo.chargeup;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


/**
 * 订单匹配信息对象
 * @author xiayu
 */
@Getter
@Setter
@AllArgsConstructor
public class OrderMatchInfoBo {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 还款金额
     */
    private int amount;



}
