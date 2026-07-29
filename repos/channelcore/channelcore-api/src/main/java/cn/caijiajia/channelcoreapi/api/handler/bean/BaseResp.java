package cn.caijiajia.channelcoreapi.api.handler.bean;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <pre>
 * api响应基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@Setter
@Accessors(chain = true)
public class BaseResp implements Serializable {
    private static final long serialVersionUID = -4029090840989530896L;

    /**
     * 响应码
     */
    private Integer code = 200;

    /**
     * 响应信息
     */
    private String msg;
}
