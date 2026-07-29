package cn.caijiajia.channelcore.difference.vivo.entity.mqdto;

import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoNotifOutDTO implements Response {

    /**
     * 相应code
     */
    private String respCode;
    /**
     * 错误原因
     */
    private String errorMsg;
    /**
     * 服务端相应时间
     */
    private String respDateTime;
    /**
     * Json格式业务返回值，返回内容见下面各个接口详细参数
     */
    private String bizContent;
    /**
     * 签名
     */
    private String sign;
    /**
     * 对bizconent进行加密的对称加密算法。
     * 为空时表示不加密。
     * AES/CBC/PKCS5Padding
     */
    private String encryptType;
    /**
     * 对bizconent进行加密的对称加密密钥。
     * 用公钥加密
     */
    private String encryptKey;


}
