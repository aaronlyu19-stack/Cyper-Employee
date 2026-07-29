package cn.caijiajia.channelcoreapi.domain.channelgw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * channelgw 请求消息体
 *
 * @author liuchenglong
 * @date 2025-02-26 18:17
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ChannelGwSendMsgBO {

    /**
     * 接口id
     */
    private String interfaceId;

    /**
     * 应用id
     */
    private String appId;

    /**
     * 请求消息体
     */
    private String message;
}
