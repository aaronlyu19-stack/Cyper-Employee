package cn.caijiajia.channelcoreapi.domain.channelgw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * channelgw 响应
 *
 * @author liuchenglong
 * @date 2025-02-26 18:20
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ChannelGwResponseBO {

    /**
     * 响应体
     */
    private String messageBody;
}
