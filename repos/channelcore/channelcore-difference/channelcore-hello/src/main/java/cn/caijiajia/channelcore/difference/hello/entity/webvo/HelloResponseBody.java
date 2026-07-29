package cn.caijiajia.channelcore.difference.hello.entity.webvo;

import com.google.common.collect.ImmutableMap;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import lombok.*;
import lombok.experimental.Tolerate;

/**
 * <strong>哈啰文档返回结果</strong>
 * @see
 * @author xun.wang
 * @date 2020-09-22
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
public class HelloResponseBody extends RestFulResponseBody{
	private static final long serialVersionUID = -3967203667569987613L;
	/** 操作结果 **/
	@Builder.Default
	private int result ;
	/** 错误描述 **/
	private String errMsg ;

	@Tolerate
	public HelloResponseBody(){}

	public static HelloResponseBody success(){
		return HelloResponseBody.builder().result(0)
				.build();
	}

	public static HelloResponseBody failure(String errorCode, String errorMsg){
		return HelloResponseBody.builder().result(1)
				.errMsg(errorMsg)
				.build();
	}

	public static HelloResponseBody failure(ChannelBusinessErrorEnum errorEnum){
		return HelloResponseBody.builder().result(1)
				.errMsg(errorEnum.getMsg())
				.build();
	}

	static final ImmutableMap<String,Integer> codeMap=ImmutableMap.of("S",0, "F",2);

	public static int convertCode(String defaultCode) {
		return codeMap.get(defaultCode);
	}
	public static HelloResponseBody convert(DefaultResponseBody responseBody){

		return HelloResponseBody.builder()
				.result(codeMap.get(responseBody.getResult()))
				.errMsg(responseBody.getReasonMsg())
				.build();
	}

}
