package cn.caijiajia.channelcore.difference.vivo.entity.webvo;

import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.difference.vivo.web.filter.AsymmetricUtil;
import cn.caijiajia.channelcore.difference.vivo.web.filter.Base64;
import cn.caijiajia.channelcore.difference.vivo.web.filter.ParamUtil;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

import java.security.PrivateKey;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoOutDTO implements Response {
    /**
     * 相应code
     */
    @Builder.Default
    private String respCode= RespVivoSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String errorMsg=RespVivoSysCode.SUCCESS.getMsg();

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

    public void sign(PrivateKey privateKey) throws RuntimeException {
        this.doSign(privateKey, (String) null, true);
    }

    public void doSign(PrivateKey privateKey, String signAlgorithm, boolean isUsingAppConfig) throws RuntimeException {
        try {
            this.sign = Base64.byteArrayToBase64(AsymmetricUtil.genSignature(this.toSignContent().getBytes("UTF-8"), privateKey, signAlgorithm));
        } catch (Exception e) {
            throw new RuntimeException("签名失败", e);
        }
    }

    public String toSignContent() {
        Map<String, Object> params = ParamUtil.beanToMap(this);
        String toVerifyStr = ParamUtil.sortContentMap(params);
        return toVerifyStr;
    }
}
