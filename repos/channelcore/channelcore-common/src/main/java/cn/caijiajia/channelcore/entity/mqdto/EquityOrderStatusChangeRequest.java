package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 权益订单状态变更消息
 * @author xiayu
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EquityOrderStatusChangeRequest extends RabbitRequestBody {

    /**
     * 订单状态变更类型
     */
    private String changeType;

    /**
     * 权益订单号
     */
    private String orderNo;

    /**
     * 权益状态
     */
    private String status;


}
