package cn.caijiajia.channelcore.difference.eleme.entity.webvo;

import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeOutDTO implements Response {
    /**
     * 相应code
     */
    @Builder.Default
    private String code = RespElemeSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String message = RespElemeSysCode.SUCCESS.getMsg();

    /**
     * 接口具体响应参数
     */
    private String data;

    private String retryable;

    private String responseId;

    @Builder.Default
    private Boolean successResponse = true;

    private String productId;

    private String channelId;

    private String secretKey;

    private String sign;


    public static ElemeOutDTO success(String data) {
        return ElemeOutDTO.builder()
                .data(data)
                .code(RespElemeSysCode.SUCCESS.getCode())
                .message(RespElemeSysCode.SUCCESS.getMsg())
                .build();
    }


    public static ElemeOutDTO failure(String data, String code, String message) {
        return ElemeOutDTO.builder()
                .data(data)
                .code(code)
                .message(message)
                .build();
    }

    public static ElemeOutDTO failure(String data) {
        return ElemeOutDTO.builder()
                .data(data)
                .code(RespElemeSysCode.FAIL.getCode())
                .message(RespElemeSysCode.FAIL.getMsg())
                .build();
    }


}
