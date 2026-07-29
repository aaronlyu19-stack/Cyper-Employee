package cn.caijiajia.channelcore.entity.webvo;

import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.enums.RespChannelCoreCode;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Tolerate;

/**
 * <strong>数禾标准文档返回结果</strong>
 * @see http://wiki.caijj.net/pages/viewpage.action?pageId=95936963
 * @author shaowei.duan
 */
@Getter
@Setter
@Builder
public class DefaultResponseBody extends RestFulResponseBody{
	private static final long serialVersionUID = -3967203667569987613L;
	/** 操作结果 **/
	@Builder.Default
	private String result = RespChannelCoreCode.STATUS_S.getCode();
	/** 错误码 **/
	private String reasonCode ;
	/** 错误描述 **/
	private String reasonMsg ;
	/** 通用扩展参数 **/
	private CommonExtendInfo extendInfo ;

	@Tolerate
	public DefaultResponseBody(){}
	
	public DefaultResponseBody(String result, String reasonCode, String reasonMsg) {
		super();
		this.result = result;
		this.reasonCode = reasonCode;
		this.reasonMsg = reasonMsg;
	}

	public DefaultResponseBody(String result, String reasonCode, String reasonMsg, CommonExtendInfo extendInfo) {
		super();
		this.result = result;
		this.reasonCode = reasonCode;
		this.reasonMsg = reasonMsg;
		this.extendInfo = extendInfo;
	}

	public static DefaultResponseBody success(){
		return DefaultResponseBody.builder()
				.reasonCode(RespChannelCoreCode.SUCCESS.getCode())
				.reasonMsg(RespChannelCoreCode.SUCCESS.getMsg())
				.result(RespChannelCoreCode.STATUS_S.getCode())
				.build();
	}

	public static DefaultResponseBody failure(String errorCode,String errorMsg){
		return DefaultResponseBody.builder()
				.result(RespChannelCoreCode.STATUS_F.getCode())
				.reasonCode(errorCode)
				.reasonMsg(errorMsg)
				.build();
	}
	public static DefaultResponseBody failure(ChannelBusinessErrorEnum errorEnum){
		return DefaultResponseBody.builder()
				.result(RespChannelCoreCode.STATUS_F.getCode())
				.reasonCode(errorEnum.getCode())
				.reasonMsg(errorEnum.getMsg())
				.build();
	}

}
