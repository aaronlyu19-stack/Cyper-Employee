package cn.caijiajia.channelcoreapi.domain.channelgw;

import cn.caijiajia.channelcoreapi.constants.creditcore.ChannelGwStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 网关响应对象
 *
 * @author: wuqingwu
 * @create: 2025/02/27 18:05
 */
@Getter
@Setter
@ToString
public class BaseChannelGwResult implements IChannelGwBaseResult {

    /**
     * 状态值
     */
    private ChannelGwStatus status;
    /**
     * 状态码
     */
    private String retCode;
    /**
     * 返回信息
     */
    private String retMsg;
}
