package cn.caijiajia.channelcore.difference.didi.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiNotiInDTO implements Request {
    private static final long serialVersionUID = 1121212333122256L;
    /**
     * 滴滴分配给合作方的应用id
     */
    private String appId;
    /**
     * 签名算法类型，现阶段只支持RSA
     */
    private String signType;
    /**
     * 请求参数的签名串
     */
    private String sign;
    /**
     * 业务参数（bizContent）加密秘钥，这里是密文
     */
    private String encryptKey;
    /**
     * 业务参数加密算法，默认AES
     */
    private String encryptType;
    /**
     * 请求流水号
     */
    private String flowNo;
    /**
     * 请求参数的集合
     */
    private String bizContent;

}
