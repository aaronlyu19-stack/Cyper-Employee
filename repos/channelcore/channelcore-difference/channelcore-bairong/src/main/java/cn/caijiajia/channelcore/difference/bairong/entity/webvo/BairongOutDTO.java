package cn.caijiajia.channelcore.difference.bairong.entity.webvo;

import cn.caijiajia.channelcore.difference.bairong.enums.RespBairongSysCode;
import cn.caijiajia.channelcore.facade.Response;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BairongOutDTO implements Response {

    private static final long serialVersionUID = 1121212333122266L;
    /**
     * 相应code
     */
    @Builder.Default
    private Integer code = RespBairongSysCode.SUCCESS.getCode();
    /**
     * 错误原因
     */
    @Builder.Default
    private String msg = RespBairongSysCode.SUCCESS.getMsg();

    /**
     * 业务明文
     */
    private String data;


    public static BairongOutDTO success(String data){
        return BairongOutDTO.builder()
                .data(data)
                .code(RespBairongSysCode.SUCCESS.getCode())
                .msg(RespBairongSysCode.SUCCESS.getMsg())
                .build();
    }


    public static BairongOutDTO failure(String data,Integer code,String message ){
        return BairongOutDTO.builder()
                .data(data)
                .code(code)
                .msg(message)
                .build();
    }


}
