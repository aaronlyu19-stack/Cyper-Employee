package cn.caijiajia.channelcore.entity.webvo;

import cn.caijiajia.channelcore.annotation.Signable;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.io.Serializable;

/**
 * 公参响应
 *
 * @author toyz
 */
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseWrapper implements Serializable, Response {

    private static final long serialVersionUID = -6305557160597010670L;
    /**
     * 响应码
     **/
    @Builder.Default
    private String code = RespChannelCoreCode.SUCCESS.getCode();
    /**
     * 响应消息
     **/
    @Builder.Default
    private String msg = RespChannelCoreCode.SUCCESS.getMsg();
    /**
     * 业务数据
     **/
    @Signable
    private String bizContent;
    /**
     * 签名
     **/
    private String sign;
    /**
     * AES秘钥密文
     **/
    @Signable
    private String key;

}
