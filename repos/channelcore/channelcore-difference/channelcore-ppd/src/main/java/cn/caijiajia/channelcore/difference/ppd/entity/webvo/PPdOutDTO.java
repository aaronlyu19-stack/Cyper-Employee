package cn.caijiajia.channelcore.difference.ppd.entity.webvo;

import cn.caijiajia.channelcore.difference.ppd.enums.RespPPdSysCode;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.facade.Response;
import com.google.common.collect.ImmutableMap;
import lombok.*;
import lombok.experimental.Tolerate;

@Getter
@Setter
@Builder
@AllArgsConstructor
public class PPdOutDTO implements Response {
	/** 响应码 **/
	@Builder.Default
	private int code = RespPPdSysCode.SUCCESS.getCode();
	/** 响应消息 **/
	@Builder.Default
	private String msg = RespPPdSysCode.SUCCESS.getMsg();
	
	private Object data ;

	@Tolerate
	public PPdOutDTO() {
	}

    static final ImmutableMap<String,Integer> codeMap=ImmutableMap.of("S",200, "F",400);

    public static int convertCode(String defaultCode) {
        return codeMap.get(defaultCode);
    }

    public static PPdOutDTO convert(DefaultResponseBody responseBody){
        return PPdOutDTO.builder()
                .code(codeMap.get(responseBody.getResult()))
                .msg(responseBody.getReasonMsg())
                .build();
    }
	public static PPdOutDTO of(int code,String msg,Object data){
		return PPdOutDTO.builder()
				.code(code)
				.msg(msg)
				.data(data)
				.build();
	}
	public static PPdOutDTO failure(Object data){
		return of(RespPPdSysCode.ERROR_400.getCode(),RespPPdSysCode.ERROR_400.getMsg(),data);
	}
	public static PPdOutDTO success(){
		return of(RespPPdSysCode.SUCCESS.getCode(),RespPPdSysCode.SUCCESS.getMsg(),null);
	}
	public static PPdOutDTO success(Object data){
		return of(RespPPdSysCode.SUCCESS.getCode(),RespPPdSysCode.SUCCESS.getMsg(),data);
	}
}
