package cn.caijiajia.channelcore.difference.zhongan.entity.webvo;

import cn.caijiajia.channelcore.difference.zhongan.enums.RespZhonganSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganOutDTO implements Response {

    private static final long serialVersionUID = 1121212333122266L;

    /**
     * 业务返回参数加密串
     */
    private String bizContent;

    /**
     * 字符编码，目前只支持UTF-8
     */
    private String charset;

    /**
     * 响应格式,目前支持格式为json
     */
    private String format;

    /**
     * 时间戳
     */
    private String timestamp;

    /**
     * 签名
     */
    private String sign;

    /**
     * 签名类型，目前仅支持RSA
     */
    private String signType;


    /**
     * 相应code
     */
    @Builder.Default
    private String errorCode = RespZhonganSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String errorMsg = RespZhonganSysCode.SUCCESS.getMsg();


}
