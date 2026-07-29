package cn.caijiajia.channelcore.entity.mqdto;

import cn.caijiajia.channelcore.entity.RabbitRequestBody;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 重资产账户有效期过期消息体
 *
 * @author wangtaotao
 */
@Getter
@Setter
public class AccountExpireRabbitMqRequest extends RabbitRequestBody {

    private static final long serialVersionUID = -3766260314384853451L;
    /**
     * 用户id
     */
    private String uid;
    /**
     * 业务类型
     */
    private String businessType;
    /**
     * 渠道
     */
    private String channel;
    /**
     * 过期时间
     */
    private Date expireDate;
    /**
     * 备注
     */
    private String activatedStatus;

}
