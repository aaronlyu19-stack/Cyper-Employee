package cn.caijiajia.channelcore.openapi.entity.hello;

import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 卡验码
 */
@Data
@NoArgsConstructor
public class HelloCardSignResponse extends DefaultResponseBody {
    private static final long serialVersionUID = -3624406658139545983L;
    /**
     * 0：验证成功
     * 1：验证失败
     */
    private Integer resultCode;

    /**
     * 失败原因
     */
    private String msg;
}
