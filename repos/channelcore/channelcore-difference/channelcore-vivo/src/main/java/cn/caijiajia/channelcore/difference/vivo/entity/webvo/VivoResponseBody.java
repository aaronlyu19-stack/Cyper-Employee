package cn.caijiajia.channelcore.difference.vivo.entity.webvo;

import cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode;
import cn.caijiajia.channelcore.entity.RestFulResponseBody;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import static cn.caijiajia.channelcore.difference.vivo.enums.RespVivoSysCode.BIZ_SUCCESS;

@Setter
@Getter
@Builder
public class VivoResponseBody extends RestFulResponseBody {
	private static final long serialVersionUID = -7811606449562122921L;
	/** 操作结果 **/
    @Builder.Default
    private String resultCode =BIZ_SUCCESS.getCode();
    /** 错误描述 **/
    @Builder.Default
    private String errorMsg =BIZ_SUCCESS.getMsg();
    /** bizContent **/
    private Object data;

	public VivoResponseBody() {
		super();
	} 
	
	public VivoResponseBody(String resultCode, String errorMsg, Object data) {
		super();
		this.resultCode = resultCode;
		this.errorMsg = errorMsg;
		this.data = data;
	}
    
    public static VivoResponseBody success(Object data){
        return VivoResponseBody.builder()
                .resultCode(BIZ_SUCCESS.getCode())
                .errorMsg(BIZ_SUCCESS.getMsg())
                .data(data)
                .build();
    } 

    public static VivoResponseBody failure(String errorCode,String errorMsg){
        return VivoResponseBody.builder()
                .resultCode(errorCode)
                .errorMsg(errorMsg)
                .build();
    } 

    public static VivoResponseBody failure(RespVivoSysCode respVivoSysCode){
        return VivoResponseBody.builder()
                .resultCode(respVivoSysCode.getCode())
                .errorMsg(respVivoSysCode.getMsg())
                .build();
    }
}
