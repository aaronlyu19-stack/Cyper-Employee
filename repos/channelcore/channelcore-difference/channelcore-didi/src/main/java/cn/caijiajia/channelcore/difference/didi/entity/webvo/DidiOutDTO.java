package cn.caijiajia.channelcore.difference.didi.entity.webvo;

import cn.caijiajia.channelcore.difference.didi.enums.RespDidiSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DidiOutDTO implements Response {

    private static final long serialVersionUID = 2121212333122266L;
    /**
     * 相应code
     */
    @Builder.Default
    private Integer errorCode = RespDidiSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String errorMsg = RespDidiSysCode.SUCCESS.getMsg();

    private String sign;
    private String encryptKey;
    private String encryptType;
    /**
     * 业务明文
     */
    private String data;


    public static DidiOutDTO success(String data) {
        return DidiOutDTO.builder()
                .data(data)
                .errorCode(RespDidiSysCode.SUCCESS.getCode())
                .errorMsg(RespDidiSysCode.SUCCESS.getMsg())
                .build();
    }


    public static DidiOutDTO failure(String data, Integer code, String message) {
        return DidiOutDTO.builder()
                .data(data)
                .errorCode(code)
                .errorMsg(message)
                .build();
    }

    public static DidiOutDTO failure(String data, String message) {
        return DidiOutDTO.builder()
                .data(data)
                .errorCode(RespDidiSysCode.ERROR.getCode())
                .errorMsg(message)
                .build();
    }
}
