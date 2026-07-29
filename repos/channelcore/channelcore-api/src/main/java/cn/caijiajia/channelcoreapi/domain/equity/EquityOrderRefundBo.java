
package cn.caijiajia.channelcoreapi.domain.equity;

import cn.caijiajia.channelcoreapi.constants.equity.EquityRefundStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 权益订单退款信息
 *
 * @author XIAYU
 * @create 2025/02/14 16:53
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class EquityOrderRefundBo {
    /**
     * 订单号
     */
    private String equityOrderNo;

    /**
     * 退款编号
     */
    private String refundId;

    /**
     * 退款时间
     */
    private Date refundAt;

    /**
     * 退款金额
     */
    private Long amount;

    /**
     * 退款状态
     */
    private EquityRefundStatusEnum status;

    /**
     * 退款方式
     */
    private String refundType;

    /**
     * 退款结果
     */
    private String message;

    /**
     * 退款信息
     */
    private EquityOrderRefundInfoBo refundInfo;

}
