package cn.caijiajia.loancore.component.bo.common;

import cn.caijiajia.loancore.common.type.OrderStatus;
import cn.caijiajia.loancore.common.type.PostingFlag;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/8/18 2:50 PM
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class OrderBO {

    /**
     * 订单交易流水id
     */
    private String orderId;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 订单号
     */
    private String billNo;
    /**
     * 订单交易状态
     */
    private OrderStatus orderStatus;
    /**
     * 订单交易入账标识
     */
    private PostingFlag postingFlag;
    /**
     * 锁定期详情
     */
    private String lockTermDetails;
    /**
     * 外部业务流水号
     */
    private String origOrderId;
    /**
     * 还款明细
     */
    private String repayInfo;
    /**
     * 外部入账流水号
     */
    private String extBizOrderId;
}
