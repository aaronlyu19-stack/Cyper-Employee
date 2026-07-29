package cn.caijiajia.channelcore.openapi.entity.msxj;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.io.Serializable;

/**
 * 马上消金响应
 * @author wuxiaoxing
 * @date 2023/7/28 15:38
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MsxjResponse implements Serializable, Response {

    private static final long serialVersionUID = -8680570779486808165L;

    //响应码
    private String code = "0";
    //描述
    private String message = "成功";
    //业务参数
    private Object data;
    //数字签名
    private String sign;
    //加密秘钥
    private String secretKey;
    //请求ID
    private String requestId;
}
