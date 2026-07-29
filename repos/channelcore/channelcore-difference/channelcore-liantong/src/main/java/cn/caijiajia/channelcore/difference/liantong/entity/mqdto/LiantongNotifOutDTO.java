package cn.caijiajia.channelcore.difference.liantong.entity.mqdto;

import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongNotifOutDTO implements Response {

    private static final long serialVersionUID = 1121212333122266L;
    /**
     * 相应code
     */
    @Builder.Default
    private String code = RespLiantongSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String msg = RespLiantongSysCode.SUCCESS.getMsg();

    /**
     * 接口具体响应参数
     */
    private String data;


    public static LiantongNotifOutDTO success(String data) {
        return LiantongNotifOutDTO.builder()
                .data(data)
                .code(RespLiantongSysCode.SUCCESS.getCode())
                .msg(RespLiantongSysCode.SUCCESS.getMsg())
                .build();
    }


    public static LiantongNotifOutDTO failure(String data, String code, String message) {
        return LiantongNotifOutDTO.builder()
                .data(data)
                .code(code)
                .msg(message)
                .build();
    }

}
