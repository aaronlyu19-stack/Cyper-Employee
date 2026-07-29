package cn.caijiajia.lendengine.producer.bo;

import cn.caijiajia.loan.common.req.order.CancelOrderReq;
import lombok.Data;

/**
 * @Auther: houjun
 * @Date: 2018/5/28 18:06
 * @Description:
 */
@Data
public class CancelOrderDtoWrapper extends CancelOrderReq {

    private String msgSender;
}
