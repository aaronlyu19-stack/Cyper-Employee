package cn.caijiajia.channelcore.difference.vivo.entity.webvo;

import cn.caijiajia.channelcore.facade.Request;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VivoInDTO implements Request {
    /**
     * VIVO金融分配给机构的应用ID，每个合作方前期确定且唯一
     */
    private String appId;
    /**
     * VIVO金融分配给机构的机构ID，每个合作方前期确定且唯一
     */
    private String merchantId;
    /**
     * VIVO金融分配给机构的二级机构商户ID
     */
    private String subMerchantId;
    /**
     * 以appId开头的19位流水号，每次请求都是唯一的流水号
     */
    private String flowNo;
    /**
     * 字符集编码，摘要签名按此字符集编码处理，默认为UTF-8
     */
    private String encoding = "UTF-8";
    /**
     * 当前请求时间，格式为 yyyy-MM-dd HH:mm:ss
     */
    private String reqDateTime;
    /**
     * 不同的api服务的服务ID不一样，按调用接口选择。见文档中各个接口中的“接口备注”中的“服务ID”
     */
    private String reqServiceId;

    /**
     * 用公钥加密, encryptType为空时不需要
     */
    private String encryptKey;
    /**
     * 对bizconent进行加密的对称加密算法。
     * 为空时表示不加密。
     * AES/DES
     */
    private String encryptType;
    /**
     * 组 装的业务参数Map, 不同接口的详细参数见下面接口详细
     */
    private String bizContent;
    /**
     * 将上面的字段进行字典排序组装成queryString格式后按字符编码获取字节并进行SHA256withRSA摘要签名。使用SDK会自动处理此字段，开发人员无需专门处理该字段
     */
    private String sign;

}
