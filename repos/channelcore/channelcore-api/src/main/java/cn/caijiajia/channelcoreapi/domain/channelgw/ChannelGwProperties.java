package cn.caijiajia.channelcoreapi.domain.channelgw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 报文网关 配置
 *
 * @author liuchenglong
 * @date 2025-02-26 18:49
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ChannelGwProperties {

    private String receiveSystem = "channelcore";

    private String sendSystem = "channelcore";

    private Integer msgDirect = 0;

    private String version = "1.0";
}
