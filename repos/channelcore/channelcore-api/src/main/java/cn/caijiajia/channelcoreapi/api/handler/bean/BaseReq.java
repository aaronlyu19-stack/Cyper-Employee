package cn.caijiajia.channelcoreapi.api.handler.bean;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * <pre>
 * api请求基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/17
 */
@Getter
@Setter
@Accessors(chain = true)
public class BaseReq implements Serializable {
    private static final long serialVersionUID = 5558261387743740752L;

    /**
     * 方法
     */
    @NotBlank(message = "method不能为空")
    private String method;
    /**
     * 渠道
     */
    @NotBlank(message = "channel不能为空")
    private String channel;
    /**
     * 渠道用户id
     */
    private String cuid;
    /**
     * 内部用户id
     */
    private String uid;

    /**
     * 渠道授信流水号
     */
    private String channelCreditSerial;

    /**
     * 网关参数校验错误
     */
    private String paramCheckError;
}
