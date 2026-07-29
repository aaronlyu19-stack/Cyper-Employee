package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Getter;
import lombok.Setter;

/**
 * <pre>
 * API渠道发放优惠券通知消息
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/2/22
 */
@Getter
@Setter
public class CreateCouponRabbitMqRequest extends RabbitRequestBody {

    private static final long serialVersionUID = -6705475495098493026L;

    /**
     * 用户ID
     */
    private String uid;
    /**
     * 优惠券模板编码
     */
    private String templateCode;
    /**
     * 优惠券模板类型
     */
    private String type;
    /**
     * 发给用户的券唯一id
     */
    private String couponId;
    /**
     * 适用(app)渠道
     */
    private String applyToApp;
}

