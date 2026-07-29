package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

import cn.caijiajia.channelcore.facade.Request;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganNotifInDTO implements Request {

    /**
     * 开发者appKey
     */
    private String appKey;
    /**
     * 服务名称
     */
    private String serviceName;
    /**
     * 业务请求参数加密串
     */
    private String bizContent;
    /**
     * 时间戳
     */
    private String timestamp;
    /**
     * 响应格式,目前支持格式为json
     */
    private String format;

    /**
     * API请求的签名
     */
    private String sign;

    /**
     * 签名类型，目前仅支持RSA
     */
    private String signType;

    /**
     * 字符编码，目前只支持UTF-8
     */
    private String charset;

    /**
     * api版本号，默认1.0.0
     */
    private String version;

    /**
     * 众安侧发起的接口请求不会传该字段供应商回调众安该字段必填
     */
    private String supplierNo;
}
