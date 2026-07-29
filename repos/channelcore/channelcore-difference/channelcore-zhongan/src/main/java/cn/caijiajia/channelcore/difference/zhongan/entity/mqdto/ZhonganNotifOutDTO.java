package cn.caijiajia.channelcore.difference.zhongan.entity.mqdto;

import cn.caijiajia.channelcore.difference.zhongan.enums.RespZhonganSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ZhonganNotifOutDTO implements Response {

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


    public static ZhonganNotifOutDTO success(String data) {
        return ZhonganNotifOutDTO.builder()
                .bizContent(data)
                .errorCode(RespZhonganSysCode.SUCCESS.getCode())
                .errorMsg(RespZhonganSysCode.SUCCESS.getMsg())
                .build();
    }


    public static ZhonganNotifOutDTO failure(String data, String code, String message) {
        return ZhonganNotifOutDTO.builder()
                .bizContent(data)
                .errorCode(code)
                .errorMsg(message)
                .build();
    }

    public static ZhonganNotifOutDTO failure(String data) {
        return ZhonganNotifOutDTO.builder()
                .bizContent(data)
                .errorCode(RespZhonganSysCode.FAIL.getCode())
                .errorMsg(RespZhonganSysCode.FAIL.getMsg())
                .build();
    }

}
