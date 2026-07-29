package cn.caijiajia.channelcore.difference.liantong.entity.webvo;

import cn.caijiajia.channelcore.difference.liantong.enums.RespLiantongSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiantongOutDTO implements Response {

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


    public static LiantongOutDTO success(String data){
        return LiantongOutDTO.builder()
                .data(data)
                .code(RespLiantongSysCode.SUCCESS.getCode())
                .msg(RespLiantongSysCode.SUCCESS.getMsg())
                .build();
    }


    public static LiantongOutDTO failure(String data,String code,String message ){
        return LiantongOutDTO.builder()
                .data(data)
                .code(code)
                .msg(message)
                .build();
    }

    public static LiantongOutDTO failure(String data){
        return LiantongOutDTO.builder()
                .data(data)
                .code(RespLiantongSysCode.FAIL.getCode())
                .msg(RespLiantongSysCode.FAIL.getMsg())
                .build();
    }


}
