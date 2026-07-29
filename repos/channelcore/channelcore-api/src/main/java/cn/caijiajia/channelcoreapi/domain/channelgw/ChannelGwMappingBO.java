package cn.caijiajia.channelcoreapi.domain.channelgw;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;

/**
 * 报文网关 映射属性
 *
 * @author liuchenglong
 * @date 2025-02-26 19:56
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class ChannelGwMappingBO {

    /**
     * 接口 id
     */
    @NotBlank(message = "interfaceId缺失")
    private String interfaceId;

    /**
     * 应用 id
     */
    @NotBlank(message = "appId缺失")
    private String appId;
}
