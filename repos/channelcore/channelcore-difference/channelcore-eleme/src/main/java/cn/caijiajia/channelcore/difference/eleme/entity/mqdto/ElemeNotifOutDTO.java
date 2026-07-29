package cn.caijiajia.channelcore.difference.eleme.entity.mqdto;

import cn.caijiajia.channelcore.difference.eleme.enums.RespElemeSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ElemeNotifOutDTO implements Response {

    private static final long serialVersionUID = 1121212333122266L;
    /**
     * 相应code
     */
    @Builder.Default
    private String code = RespElemeSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String messasge = RespElemeSysCode.SUCCESS.getMsg();

    /**
     * 接口具体响应参数
     */
    private String data;

    @Builder.Default
    private String retryable = "false";

    private String responseId;

    private Boolean successResponse;

    private String productId;

    private String channelId;

    private String secretKey;

    private String sign;


    public static ElemeNotifOutDTO success(String data) {
        return ElemeNotifOutDTO.builder()
                .data(data)
                .code(RespElemeSysCode.SUCCESS.getCode())
                .messasge(RespElemeSysCode.SUCCESS.getMsg())
                .build();
    }


    public static ElemeNotifOutDTO failure(String data, String code, String message) {
        return ElemeNotifOutDTO.builder()
                .data(data)
                .code(code)
                .messasge(message)
                .build();
    }

}
