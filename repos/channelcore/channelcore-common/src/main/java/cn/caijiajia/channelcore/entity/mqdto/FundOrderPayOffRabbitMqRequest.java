package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Getter;
import lombok.Setter;


/**
 * 资方结清消息体
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class FundOrderPayOffRabbitMqRequest extends RabbitRequestBody {

    private static final long serialVersionUID = 3422598140856956919L;
    /**
     * 资方
     */
    private String bank;
    /**
     * 订单号
     */
    private String orderNo;
    /**
     * 订单状态
     */
    private String orderStatus;
}

