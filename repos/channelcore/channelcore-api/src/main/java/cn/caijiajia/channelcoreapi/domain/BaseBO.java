package cn.caijiajia.channelcoreapi.domain;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * <pre>
 * 业务对象基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2025/2/28
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class BaseBO {

    /**
     * 响应码
     */
    private ResponseEnum code;

    /**
     * 响应信息
     */
    private String msg;
}
